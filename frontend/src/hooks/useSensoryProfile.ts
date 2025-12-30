import { useState, useEffect, useCallback } from 'react';
import { useQuery, useMutation, useQueryClient } from 'react-query';
import axios from 'axios';

interface SensoryProfile {
  id?: number;
  childId: number;
  soundSensitivity: 'low' | 'medium' | 'high';
  visualSensitivity: 'low' | 'medium' | 'high';
  motionSensitivity: 'low' | 'medium' | 'high';
  preferredColors?: {
    background: string;
    text: string;
    accent: string;
  };
  animationSpeed: 'slow' | 'normal' | 'fast' | 'none';
  contrastLevel: 'low' | 'normal' | 'high';
  textSize: 'small' | 'normal' | 'large';
  soundEnabled: boolean;
  volume: number; // 0-100
  createdAt?: Date;
  updatedAt?: Date;
}

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8081';

/**
 * Custom hook for managing sensory profiles
 * Handles fetching, updating, and caching sensory preferences for neurodivergent children
 */
export const useSensoryProfile = (childId: number) => {
  const queryClient = useQueryClient();
  const [localProfile, setLocalProfile] = useState<SensoryProfile | null>(null);

  // Default sensory profile
  const defaultProfile: Omit<SensoryProfile, 'id' | 'createdAt' | 'updatedAt'> = {
    childId,
    soundSensitivity: 'medium',
    visualSensitivity: 'medium',
    motionSensitivity: 'medium',
    preferredColors: {
      background: '#ffffff',
      text: '#000000',
      accent: '#1976d2',
    },
    animationSpeed: 'normal',
    contrastLevel: 'normal',
    textSize: 'normal',
    soundEnabled: true,
    volume: 50,
  };

  // Fetch sensory profile from API
  const {
    data: sensoryProfile,
    isLoading,
    error,
    refetch,
  } = useQuery<SensoryProfile>(
    ['sensoryProfile', childId],
    async () => {
      try {
        const response = await axios.get(`${API_BASE_URL}/api/users/children/${childId}/sensory-profile`);
        return response.data;
      } catch (error: any) {
        if (error.response?.status === 404) {
          // Profile doesn't exist, return default
          return { ...defaultProfile, id: undefined };
        }
        throw error;
      }
    },
    {
      enabled: !!childId,
      staleTime: 5 * 60 * 1000, // 5 minutes
      cacheTime: 10 * 60 * 1000, // 10 minutes
      retry: (failureCount, error: any) => {
        // Don't retry on 404 (profile not found)
        if (error?.response?.status === 404) return false;
        return failureCount < 3;
      },
    }
  );

  // Update sensory profile mutation
  const updateMutation = useMutation<SensoryProfile, Error, Partial<SensoryProfile>>(
    async (updates) => {
      const profileToUpdate = { ...sensoryProfile, ...updates };
      
      if (profileToUpdate.id) {
        // Update existing profile
        const response = await axios.put(
          `${API_BASE_URL}/api/users/children/${childId}/sensory-profile`,
          profileToUpdate
        );
        return response.data;
      } else {
        // Create new profile
        const response = await axios.post(
          `${API_BASE_URL}/api/users/children/${childId}/sensory-profile`,
          profileToUpdate
        );
        return response.data;
      }
    },
    {
      onSuccess: (updatedProfile) => {
        // Update the cache
        queryClient.setQueryData(['sensoryProfile', childId], updatedProfile);
        setLocalProfile(updatedProfile);
        
        // Apply changes immediately to localStorage for instant feedback
        localStorage.setItem(`sensoryProfile_${childId}`, JSON.stringify(updatedProfile));
      },
      onError: (error) => {
        console.error('Failed to update sensory profile:', error);
        // Revert local changes on error
        if (sensoryProfile) {
          setLocalProfile(sensoryProfile);
        }
      },
    }
  );

  // Load from localStorage on mount for instant loading
  useEffect(() => {
    const stored = localStorage.getItem(`sensoryProfile_${childId}`);
    if (stored) {
      try {
        const parsedProfile = JSON.parse(stored);
        setLocalProfile(parsedProfile);
      } catch (error) {
        console.error('Failed to parse stored sensory profile:', error);
      }
    }
  }, [childId]);

  // Update local profile when API data changes
  useEffect(() => {
    if (sensoryProfile) {
      setLocalProfile(sensoryProfile);
      // Update localStorage
      localStorage.setItem(`sensoryProfile_${childId}`, JSON.stringify(sensoryProfile));
    }
  }, [sensoryProfile, childId]);

  // Optimistic update function
  const updateSensoryProfile = useCallback((updates: Partial<SensoryProfile>) => {
    // Apply changes immediately for better UX
    const currentProfile = localProfile || { ...defaultProfile };
    const optimisticProfile = { ...currentProfile, ...updates };
    setLocalProfile(optimisticProfile);
    
    // Update localStorage immediately
    localStorage.setItem(`sensoryProfile_${childId}`, JSON.stringify(optimisticProfile));
    
    // Trigger API update
    updateMutation.mutate(updates);
  }, [localProfile, defaultProfile, childId, updateMutation]);

  // Reset to default profile
  const resetToDefault = useCallback(() => {
    updateSensoryProfile(defaultProfile);
  }, [updateSensoryProfile, defaultProfile]);

  // Apply sensory settings to document for global effects
  useEffect(() => {
    if (!localProfile) return;

    const root = document.documentElement;
    
    // Apply CSS custom properties for global theming
    root.style.setProperty('--sensory-bg-color', localProfile.preferredColors?.background || '#ffffff');
    root.style.setProperty('--sensory-text-color', localProfile.preferredColors?.text || '#000000');
    root.style.setProperty('--sensory-accent-color', localProfile.preferredColors?.accent || '#1976d2');
    
    // Apply animation speed
    const animationDuration = {
      'none': '0s',
      'slow': '0.8s',
      'normal': '0.3s',
      'fast': '0.1s',
    }[localProfile.animationSpeed];
    root.style.setProperty('--sensory-animation-duration', animationDuration);
    
    // Apply text size
    const textSizeMultiplier = {
      'small': '0.9',
      'normal': '1',
      'large': '1.2',
    }[localProfile.textSize];
    root.style.setProperty('--sensory-text-size-multiplier', textSizeMultiplier);
    
    // Apply contrast filter
    const contrastValue = {
      'low': '0.8',
      'normal': '1',
      'high': '1.5',
    }[localProfile.contrastLevel];
    root.style.setProperty('--sensory-contrast', contrastValue);

    // Apply reduced motion preference
    if (localProfile.animationSpeed === 'none' || localProfile.motionSensitivity === 'high') {
      root.style.setProperty('--sensory-reduce-motion', 'reduce');
    } else {
      root.style.setProperty('--sensory-reduce-motion', 'no-preference');
    }

    return () => {
      // Cleanup on unmount
      root.style.removeProperty('--sensory-bg-color');
      root.style.removeProperty('--sensory-text-color');
      root.style.removeProperty('--sensory-accent-color');
      root.style.removeProperty('--sensory-animation-duration');
      root.style.removeProperty('--sensory-text-size-multiplier');
      root.style.removeProperty('--sensory-contrast');
      root.style.removeProperty('--sensory-reduce-motion');
    };
  }, [localProfile]);

  return {
    sensoryProfile: localProfile || { ...defaultProfile },
    isLoading,
    error,
    isUpdating: updateMutation.isLoading,
    updateError: updateMutation.error,
    updateSensoryProfile,
    resetToDefault,
    refetch,
  };
};