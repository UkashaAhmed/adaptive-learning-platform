import { useState, useEffect, useCallback, useRef } from 'react';

interface EmotionalCue {
  emotion: 'happy' | 'sad' | 'angry' | 'surprised' | 'fearful' | 'disgusted' | 'neutral';
  intensity: number; // 0-1 scale
  confidence: number; // 0-1 scale
  timestamp: number;
}

interface FacialExpression {
  emotions: EmotionalCue[];
  dominantEmotion: EmotionalCue;
  facialLandmarks?: Array<{ x: number; y: number }>;
  eyeContact: boolean;
  attentionLevel: number; // 0-1 scale based on face orientation and eye contact
}

interface EmotionalPattern {
  emotionalState: 'regulated' | 'dysregulated' | 'transitioning';
  stressLevel: number; // 0-1 scale
  engagementLevel: number; // 0-1 scale
  socialReadiness: number; // 0-1 scale for social interaction
  recommendations: string[];
}

interface FacialRecognitionConfig {
  enabled: boolean;
  emotionDetection: boolean;
  eyeContactTracking: boolean;
  privacyMode: boolean; // Only process locally, don't store images
  samplingRate: number; // Hz
}

interface EmotionalExercise {
  id: string;
  type: 'emotion_identification' | 'emotion_matching' | 'social_scenario' | 'empathy_building';
  title: string;
  description: string;
  targetEmotion: EmotionalCue['emotion'];
  difficulty: 'easy' | 'medium' | 'hard';
  content: {
    images?: string[];
    scenarios?: string[];
    questions?: string[];
    responses?: string[];
  };
}

/**
 * Custom hook for facial expression recognition and emotional cue exercises
 * **Feature: adaptive-learning-platform, Property 13: Facial Recognition Integration**
 * **Validates: Requirements 5.5**
 */
export const useFacialRecognition = (childId: number, enabled: boolean = false) => {
  const [isInitialized, setIsInitialized] = useState(false);
  const [isDetecting, setIsDetecting] = useState(false);
  const [currentExpression, setCurrentExpression] = useState<FacialExpression | null>(null);
  const [emotionalPattern, setEmotionalPattern] = useState<EmotionalPattern | null>(null);
  const [availableExercises, setAvailableExercises] = useState<EmotionalExercise[]>([]);
  const [currentExercise, setCurrentExercise] = useState<EmotionalExercise | null>(null);
  const [error, setError] = useState<string | null>(null);
  
  const videoRef = useRef<HTMLVideoElement | null>(null);
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const detectionIntervalRef = useRef<NodeJS.Timeout | null>(null);
  const emotionHistoryRef = useRef<EmotionalCue[]>([]);

  const config: FacialRecognitionConfig = {
    enabled,
    emotionDetection: true,
    eyeContactTracking: true,
    privacyMode: true, // Always respect privacy
    samplingRate: 10, // 10 Hz for emotion detection
  };

  // Initialize facial recognition
  const initializeFacialRecognition = useCallback(async () => {
    if (!config.enabled) return false;

    try {
      console.log('Initializing facial recognition for child:', childId);
      
      // Check for camera support
      if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
        throw new Error('Facial recognition requires camera access');
      }

      // Request camera permission
      const stream = await navigator.mediaDevices.getUserMedia({ 
        video: { 
          width: 640, 
          height: 480,
          facingMode: 'user' 
        } 
      });

      // Create video element if not exists
      if (!videoRef.current) {
        videoRef.current = document.createElement('video');
        videoRef.current.autoplay = true;
        videoRef.current.playsInline = true;
        videoRef.current.muted = true;
      }

      videoRef.current.srcObject = stream;
      
      // Create canvas for processing
      if (!canvasRef.current) {
        canvasRef.current = document.createElement('canvas');
        canvasRef.current.width = 640;
        canvasRef.current.height = 480;
      }

      setIsInitialized(true);
      setError(null);
      console.log('Facial recognition initialized successfully');
      return true;
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to initialize facial recognition';
      setError(errorMessage);
      console.error('Facial recognition initialization failed:', errorMessage);
      return false;
    }
  }, [childId, config.enabled]);

  // Mock emotion detection (in real implementation, would use TensorFlow.js or similar)
  const detectEmotions = useCallback((): FacialExpression => {
    // Generate mock emotional data for demonstration
    const emotions: EmotionalCue[] = [
      {
        emotion: 'happy',
        intensity: Math.random() * 0.8 + 0.1,
        confidence: Math.random() * 0.3 + 0.7,
        timestamp: Date.now(),
      },
      {
        emotion: 'neutral',
        intensity: Math.random() * 0.6 + 0.2,
        confidence: Math.random() * 0.4 + 0.6,
        timestamp: Date.now(),
      },
      {
        emotion: 'surprised',
        intensity: Math.random() * 0.4 + 0.1,
        confidence: Math.random() * 0.3 + 0.5,
        timestamp: Date.now(),
      },
    ];

    // Find dominant emotion
    const dominantEmotion = emotions.reduce((prev, current) => 
      (prev.intensity * prev.confidence) > (current.intensity * current.confidence) ? prev : current
    );

    // Mock eye contact detection
    const eyeContact = Math.random() > 0.3; // 70% chance of eye contact
    
    // Calculate attention level based on face orientation and eye contact
    const attentionLevel = eyeContact ? Math.random() * 0.4 + 0.6 : Math.random() * 0.5 + 0.2;

    return {
      emotions,
      dominantEmotion,
      eyeContact,
      attentionLevel,
    };
  }, []);

  // Start emotion detection
  const startDetection = useCallback(() => {
    if (!config.enabled || !isInitialized || isDetecting) return;

    console.log('Starting facial expression detection...');
    setIsDetecting(true);
    
    detectionIntervalRef.current = setInterval(() => {
      const expression = detectEmotions();
      setCurrentExpression(expression);
      
      // Add to emotion history
      emotionHistoryRef.current.push(expression.dominantEmotion);
      if (emotionHistoryRef.current.length > 100) {
        emotionHistoryRef.current = emotionHistoryRef.current.slice(-100); // Keep last 100 emotions
      }
    }, 1000 / config.samplingRate);
  }, [config.enabled, config.samplingRate, isInitialized, isDetecting, detectEmotions]);

  // Stop emotion detection
  const stopDetection = useCallback(() => {
    if (!isDetecting) return;

    console.log('Stopping facial expression detection...');
    setIsDetecting(false);
    
    if (detectionIntervalRef.current) {
      clearInterval(detectionIntervalRef.current);
      detectionIntervalRef.current = null;
    }

    // Stop video stream
    if (videoRef.current && videoRef.current.srcObject) {
      const stream = videoRef.current.srcObject as MediaStream;
      stream.getTracks().forEach(track => track.stop());
      videoRef.current.srcObject = null;
    }
  }, [isDetecting]);

  // Analyze emotional patterns
  const analyzeEmotionalPattern = useCallback((emotionHistory: EmotionalCue[]): EmotionalPattern => {
    if (emotionHistory.length < 10) {
      return {
        emotionalState: 'regulated',
        stressLevel: 0.3,
        engagementLevel: 0.7,
        socialReadiness: 0.8,
        recommendations: ['Continue current activities'],
      };
    }

    // Calculate emotional stability
    const recentEmotions = emotionHistory.slice(-20); // Last 20 emotions
    const emotionVariability = calculateEmotionVariability(recentEmotions);
    const negativeEmotionRatio = recentEmotions.filter(e => 
      ['sad', 'angry', 'fearful', 'disgusted'].includes(e.emotion)
    ).length / recentEmotions.length;

    // Determine emotional state
    let emotionalState: EmotionalPattern['emotionalState'] = 'regulated';
    if (emotionVariability > 0.7 || negativeEmotionRatio > 0.4) {
      emotionalState = 'dysregulated';
    } else if (emotionVariability > 0.4 || negativeEmotionRatio > 0.2) {
      emotionalState = 'transitioning';
    }

    // Calculate stress level
    const stressLevel = Math.min(
      emotionVariability * 0.6 + negativeEmotionRatio * 0.4,
      1
    );

    // Calculate engagement level
    const positiveEmotions = recentEmotions.filter(e => 
      ['happy', 'surprised'].includes(e.emotion)
    );
    const avgIntensity = recentEmotions.reduce((sum, e) => sum + e.intensity, 0) / recentEmotions.length;
    const engagementLevel = Math.min(
      (positiveEmotions.length / recentEmotions.length) * 0.7 + avgIntensity * 0.3,
      1
    );

    // Calculate social readiness
    const neutralEmotions = recentEmotions.filter(e => e.emotion === 'neutral');
    const socialReadiness = Math.min(
      (1 - stressLevel) * 0.6 + 
      (neutralEmotions.length / recentEmotions.length) * 0.4,
      1
    );

    // Generate recommendations
    const recommendations: string[] = [];
    if (emotionalState === 'dysregulated') {
      recommendations.push('Provide calming activities and emotional regulation support');
      recommendations.push('Consider a break or transition to less stimulating content');
    } else if (emotionalState === 'transitioning') {
      recommendations.push('Monitor emotional state closely');
      recommendations.push('Provide gentle emotional support if needed');
    }

    if (stressLevel > 0.6) {
      recommendations.push('Implement stress reduction techniques');
      recommendations.push('Reduce cognitive load and sensory stimulation');
    }

    if (engagementLevel < 0.4) {
      recommendations.push('Increase interactive elements and positive reinforcement');
      recommendations.push('Consider switching to more engaging content');
    }

    if (socialReadiness < 0.5) {
      recommendations.push('Focus on individual activities rather than social scenarios');
      recommendations.push('Build emotional regulation before social interaction');
    }

    return {
      emotionalState,
      stressLevel,
      engagementLevel,
      socialReadiness,
      recommendations,
    };
  }, []);

  // Helper function to calculate emotion variability
  const calculateEmotionVariability = (emotions: EmotionalCue[]): number => {
    if (emotions.length < 2) return 0;

    const emotionCounts: Record<string, number> = {};
    emotions.forEach(emotion => {
      emotionCounts[emotion.emotion] = (emotionCounts[emotion.emotion] || 0) + 1;
    });

    const uniqueEmotions = Object.keys(emotionCounts).length;
    const maxPossibleEmotions = 7; // Number of emotion categories
    
    return uniqueEmotions / maxPossibleEmotions;
  };

  // Generate emotional exercises based on current state
  const generateEmotionalExercises = useCallback((pattern: EmotionalPattern): EmotionalExercise[] => {
    const exercises: EmotionalExercise[] = [];

    // Basic emotion identification exercises
    exercises.push({
      id: 'emotion-identification-1',
      type: 'emotion_identification',
      title: 'Identify the Emotion',
      description: 'Look at the facial expression and identify the emotion',
      targetEmotion: 'happy',
      difficulty: 'easy',
      content: {
        images: ['/images/emotions/happy-face.jpg'],
        questions: ['What emotion is this person showing?'],
        responses: ['Happy', 'Sad', 'Angry', 'Surprised'],
      },
    });

    // Emotion matching exercises
    exercises.push({
      id: 'emotion-matching-1',
      type: 'emotion_matching',
      title: 'Match the Emotions',
      description: 'Match the facial expression with the correct emotion word',
      targetEmotion: 'sad',
      difficulty: 'medium',
      content: {
        images: ['/images/emotions/sad-face.jpg', '/images/emotions/happy-face.jpg'],
        questions: ['Match each face with the correct emotion'],
        responses: ['Happy', 'Sad'],
      },
    });

    // Social scenario exercises (if socially ready)
    if (pattern.socialReadiness > 0.6) {
      exercises.push({
        id: 'social-scenario-1',
        type: 'social_scenario',
        title: 'Understanding Social Cues',
        description: 'Learn to recognize emotions in social situations',
        targetEmotion: 'surprised',
        difficulty: 'hard',
        content: {
          scenarios: [
            'Your friend just received a surprise gift. How do you think they feel?',
            'Someone is frowning and has their arms crossed. What might they be feeling?',
          ],
          questions: ['How would you respond in this situation?'],
          responses: ['Ask if they need help', 'Give them space', 'Share in their excitement'],
        },
      });
    }

    // Empathy building exercises (if emotionally regulated)
    if (pattern.emotionalState === 'regulated') {
      exercises.push({
        id: 'empathy-building-1',
        type: 'empathy_building',
        title: 'How Would You Feel?',
        description: 'Practice understanding how others might feel in different situations',
        targetEmotion: 'neutral',
        difficulty: 'medium',
        content: {
          scenarios: [
            'Your classmate dropped their lunch on the floor',
            'Someone is sitting alone at recess',
          ],
          questions: ['How do you think they feel?', 'What could you do to help?'],
          responses: ['Sad', 'Embarrassed', 'Lonely', 'Offer to share', 'Invite them to play'],
        },
      });
    }

    return exercises;
  }, []);

  // Start an emotional exercise
  const startExercise = useCallback((exerciseId: string) => {
    const exercise = availableExercises.find(ex => ex.id === exerciseId);
    if (exercise) {
      setCurrentExercise(exercise);
      console.log('Started emotional exercise:', exercise.title);
    }
  }, [availableExercises]);

  // Complete current exercise
  const completeExercise = useCallback((results: { correct: number; total: number; timeSpent: number }) => {
    if (currentExercise) {
      console.log('Completed exercise:', currentExercise.title, 'Results:', results);
      
      // In a real implementation, this would send results to the backend
      // for progress tracking and adaptation
      
      setCurrentExercise(null);
    }
  }, [currentExercise]);

  // Update emotional pattern when emotion history changes
  useEffect(() => {
    if (emotionHistoryRef.current.length > 10) {
      const pattern = analyzeEmotionalPattern(emotionHistoryRef.current);
      setEmotionalPattern(pattern);
      
      // Generate new exercises based on current emotional state
      const exercises = generateEmotionalExercises(pattern);
      setAvailableExercises(exercises);
    }
  }, [currentExpression, analyzeEmotionalPattern, generateEmotionalExercises]);

  // Cleanup on unmount
  useEffect(() => {
    return () => {
      if (detectionIntervalRef.current) {
        clearInterval(detectionIntervalRef.current);
      }
      
      // Stop video stream
      if (videoRef.current && videoRef.current.srcObject) {
        const stream = videoRef.current.srcObject as MediaStream;
        stream.getTracks().forEach(track => track.stop());
      }
    };
  }, []);

  return {
    // State
    isInitialized,
    isDetecting,
    currentExpression,
    emotionalPattern,
    availableExercises,
    currentExercise,
    error,
    config,
    
    // Actions
    initializeFacialRecognition,
    startDetection,
    stopDetection,
    startExercise,
    completeExercise,
    
    // Utilities
    analyzeEmotionalPattern,
    generateEmotionalExercises,
    
    // Refs for external access
    videoRef,
    canvasRef,
  };
};