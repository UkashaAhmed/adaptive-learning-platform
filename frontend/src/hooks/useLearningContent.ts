import { useQuery, useMutation, useQueryClient } from 'react-query';
import { useEffect } from 'react';
import axios from 'axios';

interface LearningContent {
  id: string;
  title: string;
  type: 'game' | 'exercise' | 'story' | 'puzzle';
  difficulty: number;
  subject: string;
  content: any;
  adaptationRules: {
    maxDuration: number;
    breakThreshold: number;
    difficultyAdjustment: number;
  };
  sensoryRequirements?: {
    soundLevel: number;
    visualComplexity: number;
    motionIntensity: number;
  };
  metadata?: {
    estimatedDuration: number;
    skillsTargeted: string[];
    ageRange: [number, number];
  };
}

interface InteractionEvent {
  childId: number;
  contentId: string;
  sessionId: string;
  type: 'click' | 'pause' | 'rapid_tapping' | 'correct_answer' | 'incorrect_answer' | 'timeout';
  timestamp: Date;
  duration?: number;
  accuracy?: number;
  responseTime?: number;
  context: Record<string, any>;
}

interface ContentRecommendation {
  contentId: string;
  reason: string;
  confidence: number;
  adaptations: {
    difficulty: number;
    sensoryAdjustments: Record<string, any>;
    timeLimit?: number;
  };
}

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8081';

/**
 * Create default learning content when backend is not available
 */
const createDefaultContent = (): LearningContent => ({
  id: 'default-1',
  title: 'Welcome to Adaptive Learning!',
  type: 'game' as const,
  difficulty: 1,
  subject: 'Social Skills',
  content: {
    description: 'A welcoming interactive activity to get started with your personalized learning journey',
    instructions: 'Click to interact and begin exploring the adaptive learning platform designed just for you!',
    activities: [
      {
        id: 'welcome-1',
        type: 'interactive',
        title: 'Getting Started',
        description: 'Learn how to use the platform',
      }
    ]
  },
  adaptationRules: {
    maxDuration: 300, // 5 minutes
    breakThreshold: 10, // 10 seconds of inactivity
    difficultyAdjustment: 0.1,
  },
  sensoryRequirements: {
    soundLevel: 50,
    visualComplexity: 3,
    motionIntensity: 2,
  },
  metadata: {
    estimatedDuration: 300,
    skillsTargeted: ['attention', 'interaction', 'social-skills'],
    ageRange: [5, 14] as [number, number],
  },
});

/**
 * Custom hook for managing learning content
 * Handles fetching adaptive content, recording interactions, and getting recommendations
 */
export const useLearningContent = (childId: number) => {
  const queryClient = useQueryClient();

  // Fetch adapted content for the child
  const {
    data: content,
    isLoading,
    error,
    refetch,
  } = useQuery<LearningContent>(
    ['learningContent', childId],
    async () => {
      console.log('Fetching learning content for child:', childId);
      const response = await axios.get(`${API_BASE_URL}/api/content/modules/${childId}`);
      console.log('Learning content response:', response.data);
      // For now, return the first module or a default one
      const result = response.data[0] || createDefaultContent();
      console.log('Returning content:', result);
      return result;
    },
    {
      enabled: !!childId,
      staleTime: 2 * 60 * 1000, // 2 minutes
      cacheTime: 5 * 60 * 1000, // 5 minutes
      retry: 1, // Reduce retries to fail faster
      onError: (error) => {
        console.warn('Failed to load learning content from backend, using default content:', error);
      },
      // Provide fallback data
      placeholderData: createDefaultContent(),
    }
  );

  // Record interaction mutation
  const recordInteractionMutation = useMutation<void, Error, InteractionEvent>(
    async (interaction) => {
      await axios.post(`${API_BASE_URL}/api/content/interactions`, interaction);
    },
    {
      onSuccess: () => {
        // Invalidate content query to potentially get new recommendations
        queryClient.invalidateQueries(['learningContent', childId]);
        queryClient.invalidateQueries(['contentRecommendations', childId]);
      },
      onError: (error, variables) => {
        console.error('Failed to record interaction:', error);
        // Store failed interactions locally for retry
        const failedInteractions = JSON.parse(
          localStorage.getItem('failedInteractions') || '[]'
        );
        failedInteractions.push({
          ...variables,
          timestamp: new Date().toISOString(),
        });
        localStorage.setItem('failedInteractions', JSON.stringify(failedInteractions));
      },
    }
  );

  // Get content recommendations
  const {
    data: recommendations,
    isLoading: recommendationsLoading,
    refetch: refetchRecommendations,
  } = useQuery<ContentRecommendation[]>(
    ['contentRecommendations', childId],
    async () => {
      const response = await axios.get(`${API_BASE_URL}/api/content/recommendations/${childId}`);
      return response.data;
    },
    {
      enabled: !!childId,
      staleTime: 5 * 60 * 1000, // 5 minutes
      retry: 2,
    }
  );

  // Request new content based on current performance
  const requestAdaptedContentMutation = useMutation<LearningContent, Error, {
    currentDifficulty: number;
    performanceMetrics: {
      accuracy: number;
      responseTime: number;
      engagementLevel: number;
    };
  }>(
    async ({ currentDifficulty, performanceMetrics }) => {
      const response = await axios.post(`${API_BASE_URL}/api/content/adapt/${childId}`, {
        currentDifficulty,
        performanceMetrics,
      });
      return response.data;
    },
    {
      onSuccess: (newContent) => {
        // Update the current content
        queryClient.setQueryData(['learningContent', childId], newContent);
      },
    }
  );

  // Helper function to record interaction with error handling
  const recordInteraction = (interaction: Omit<InteractionEvent, 'childId'>) => {
    const fullInteraction: InteractionEvent = {
      ...interaction,
      childId,
    };
    
    recordInteractionMutation.mutate(fullInteraction);
  };

  // Helper function to request adapted content
  const requestAdaptedContent = (
    currentDifficulty: number,
    performanceMetrics: {
      accuracy: number;
      responseTime: number;
      engagementLevel: number;
    }
  ) => {
    requestAdaptedContentMutation.mutate({
      currentDifficulty,
      performanceMetrics,
    });
  };

  // Retry failed interactions on mount
  useEffect(() => {
    const retryFailedInteractions = async () => {
      const failedInteractions = JSON.parse(
        localStorage.getItem('failedInteractions') || '[]'
      );
      
      if (failedInteractions.length > 0) {
        for (const interaction of failedInteractions) {
          try {
            await axios.post(`${API_BASE_URL}/api/content/interactions`, {
              ...interaction,
              timestamp: new Date(interaction.timestamp),
            });
          } catch (error) {
            console.error('Failed to retry interaction:', error);
            // Keep failed interaction for next retry
            continue;
          }
        }
        
        // Clear successfully retried interactions
        localStorage.removeItem('failedInteractions');
      }
    };

    retryFailedInteractions();
  }, []);

  return {
    content,
    isLoading,
    error,
    refetch,
    recommendations,
    recommendationsLoading,
    refetchRecommendations,
    recordInteraction,
    isRecordingInteraction: recordInteractionMutation.isLoading,
    recordingError: recordInteractionMutation.error,
    requestAdaptedContent,
    isRequestingContent: requestAdaptedContentMutation.isLoading,
    requestError: requestAdaptedContentMutation.error,
  };
};