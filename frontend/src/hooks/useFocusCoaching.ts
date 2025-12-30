import { useState, useEffect, useCallback, useRef } from 'react';

interface AttentionMetrics {
  focusScore: number; // 0-1 scale
  distractionCount: number;
  attentionSpan: number; // in seconds
  taskSwitchingFrequency: number;
  hyperactivityLevel: number; // 0-1 scale
  impulsivityScore: number; // 0-1 scale
}

interface FocusStrategy {
  id: string;
  name: string;
  type: 'breathing' | 'movement' | 'sensory' | 'cognitive' | 'environmental';
  description: string;
  duration: number; // in seconds
  instructions: string[];
  effectiveness: number; // 0-1 scale based on past usage
}

interface FocusSession {
  id: string;
  startTime: Date;
  endTime?: Date;
  targetDuration: number; // in seconds
  actualDuration?: number;
  strategies: FocusStrategy[];
  attentionMetrics: AttentionMetrics;
  interruptions: Array<{
    timestamp: Date;
    type: 'distraction' | 'hyperactivity' | 'impulsivity' | 'fatigue';
    severity: number; // 0-1 scale
    intervention: string;
  }>;
  success: boolean;
}

interface RedirectionStrategy {
  trigger: 'distraction' | 'hyperactivity' | 'impulsivity' | 'fatigue';
  intervention: 'gentle_reminder' | 'movement_break' | 'breathing_exercise' | 'sensory_adjustment' | 'task_modification';
  message: string;
  action: () => void;
}

interface FocusCoachingConfig {
  enabled: boolean;
  realTimeSupport: boolean;
  adaptiveStrategies: boolean;
  personalizedReminders: boolean;
  attentionMonitoring: boolean;
  interventionThreshold: number; // 0-1 scale
}

/**
 * Custom hook for focus coaching with real-time attention support
 * **Feature: adaptive-learning-platform, Property 16: Focus Coaching Support**
 * **Validates: Requirements 6.5**
 */
export const useFocusCoaching = (childId: number, enabled: boolean = false) => {
  const [isActive, setIsActive] = useState(false);
  const [currentSession, setCurrentSession] = useState<FocusSession | null>(null);
  const [attentionMetrics, setAttentionMetrics] = useState<AttentionMetrics | null>(null);
  const [availableStrategies, setAvailableStrategies] = useState<FocusStrategy[]>([]);
  const [activeStrategies, setActiveStrategies] = useState<FocusStrategy[]>([]);
  const [redirectionStrategies, setRedirectionStrategies] = useState<RedirectionStrategy[]>([]);
  const [currentIntervention, setCurrentIntervention] = useState<string | null>(null);
  const [focusHistory, setFocusHistory] = useState<FocusSession[]>([]);
  
  const monitoringIntervalRef = useRef<NodeJS.Timeout | null>(null);
  const sessionStartTimeRef = useRef<Date | null>(null);
  const lastInteractionRef = useRef<Date>(new Date());
  const distractionCountRef = useRef<number>(0);
  const taskSwitchCountRef = useRef<number>(0);

  const config: FocusCoachingConfig = {
    enabled,
    realTimeSupport: true,
    adaptiveStrategies: true,
    personalizedReminders: true,
    attentionMonitoring: true,
    interventionThreshold: 0.6, // Intervene when attention drops below 60%
  };

  // Initialize focus strategies
  const initializeFocusStrategies = useCallback(() => {
    const strategies: FocusStrategy[] = [
      {
        id: 'deep-breathing',
        name: 'Deep Breathing',
        type: 'breathing',
        description: 'Calm your mind with deep breathing exercises',
        duration: 60,
        instructions: [
          'Sit comfortably and close your eyes',
          'Breathe in slowly through your nose for 4 counts',
          'Hold your breath for 4 counts',
          'Breathe out slowly through your mouth for 6 counts',
          'Repeat this pattern 5 times',
        ],
        effectiveness: 0.8,
      },
      {
        id: 'movement-break',
        name: 'Movement Break',
        type: 'movement',
        description: 'Get your body moving to reset your focus',
        duration: 120,
        instructions: [
          'Stand up and stretch your arms above your head',
          'Do 10 jumping jacks',
          'March in place for 30 seconds',
          'Do 5 arm circles forward and backward',
          'Take 3 deep breaths and sit back down',
        ],
        effectiveness: 0.9,
      },
      {
        id: 'sensory-reset',
        name: 'Sensory Reset',
        type: 'sensory',
        description: 'Use your senses to refocus your attention',
        duration: 90,
        instructions: [
          'Look around and name 5 things you can see',
          'Listen carefully and name 4 things you can hear',
          'Touch 3 different textures around you',
          'Take 2 deep breaths and notice any smells',
          'Focus on 1 thing that makes you feel calm',
        ],
        effectiveness: 0.7,
      },
      {
        id: 'mindful-moment',
        name: 'Mindful Moment',
        type: 'cognitive',
        description: 'Practice mindfulness to improve concentration',
        duration: 180,
        instructions: [
          'Sit quietly and focus on your breathing',
          'Notice when your mind wanders - that\'s okay!',
          'Gently bring your attention back to your breath',
          'Count your breaths from 1 to 10',
          'If you lose count, just start over at 1',
        ],
        effectiveness: 0.75,
      },
      {
        id: 'environment-check',
        name: 'Environment Check',
        type: 'environmental',
        description: 'Optimize your surroundings for better focus',
        duration: 60,
        instructions: [
          'Remove any distracting items from your workspace',
          'Adjust lighting to a comfortable level',
          'Check that your seating is comfortable',
          'Ensure you have water nearby',
          'Set up any tools you need for your task',
        ],
        effectiveness: 0.6,
      },
    ];

    setAvailableStrategies(strategies);
  }, []);

  // Initialize redirection strategies
  const initializeRedirectionStrategies = useCallback(() => {
    const strategies: RedirectionStrategy[] = [
      {
        trigger: 'distraction',
        intervention: 'gentle_reminder',
        message: 'I notice you might be getting distracted. Let\'s refocus on your current task.',
        action: () => {
          // Gentle visual or audio cue to refocus
          console.log('Gentle refocus reminder triggered');
        },
      },
      {
        trigger: 'hyperactivity',
        intervention: 'movement_break',
        message: 'You seem to have lots of energy! Let\'s do a quick movement break to help you focus.',
        action: () => {
          const movementStrategy = availableStrategies.find(s => s.id === 'movement-break');
          if (movementStrategy) {
            startStrategy(movementStrategy);
          }
        },
      },
      {
        trigger: 'impulsivity',
        intervention: 'breathing_exercise',
        message: 'Take a moment to pause and breathe before continuing.',
        action: () => {
          const breathingStrategy = availableStrategies.find(s => s.id === 'deep-breathing');
          if (breathingStrategy) {
            startStrategy(breathingStrategy);
          }
        },
      },
      {
        trigger: 'fatigue',
        intervention: 'sensory_adjustment',
        message: 'You might be feeling tired. Let\'s adjust your environment to help you stay alert.',
        action: () => {
          const sensoryStrategy = availableStrategies.find(s => s.id === 'sensory-reset');
          if (sensoryStrategy) {
            startStrategy(sensoryStrategy);
          }
        },
      },
    ];

    setRedirectionStrategies(strategies);
  }, [availableStrategies]);

  // Start a focus coaching session
  const startFocusSession = useCallback((targetDuration: number = 1800) => { // Default 30 minutes
    if (!config.enabled || isActive) return;

    const session: FocusSession = {
      id: `session-${Date.now()}`,
      startTime: new Date(),
      targetDuration,
      strategies: [],
      attentionMetrics: {
        focusScore: 1.0,
        distractionCount: 0,
        attentionSpan: 0,
        taskSwitchingFrequency: 0,
        hyperactivityLevel: 0,
        impulsivityScore: 0,
      },
      interruptions: [],
      success: false,
    };

    setCurrentSession(session);
    setIsActive(true);
    sessionStartTimeRef.current = new Date();
    distractionCountRef.current = 0;
    taskSwitchCountRef.current = 0;
    lastInteractionRef.current = new Date();

    console.log('Focus coaching session started:', session.id);
    startAttentionMonitoring();
  }, [config.enabled, isActive]);

  // End current focus session
  const endFocusSession = useCallback(() => {
    if (!currentSession || !isActive) return;

    const endTime = new Date();
    const actualDuration = (endTime.getTime() - currentSession.startTime.getTime()) / 1000;
    const success = actualDuration >= currentSession.targetDuration * 0.8; // 80% completion = success

    const completedSession: FocusSession = {
      ...currentSession,
      endTime,
      actualDuration,
      success,
    };

    setFocusHistory(prev => [...prev, completedSession]);
    setCurrentSession(null);
    setIsActive(false);
    stopAttentionMonitoring();

    console.log('Focus coaching session ended:', completedSession.id, 'Success:', success);
  }, [currentSession, isActive]);

  // Start attention monitoring
  const startAttentionMonitoring = useCallback(() => {
    if (!config.attentionMonitoring || monitoringIntervalRef.current) return;

    monitoringIntervalRef.current = setInterval(() => {
      const now = new Date();
      const timeSinceLastInteraction = (now.getTime() - lastInteractionRef.current.getTime()) / 1000;
      
      // Calculate current attention metrics
      const sessionDuration = sessionStartTimeRef.current ? 
        (now.getTime() - sessionStartTimeRef.current.getTime()) / 1000 : 0;

      // Focus score decreases with time since last interaction
      const focusScore = Math.max(0, 1 - (timeSinceLastInteraction / 30)); // 30 seconds = full distraction
      
      // Update attention metrics
      const metrics: AttentionMetrics = {
        focusScore,
        distractionCount: distractionCountRef.current,
        attentionSpan: sessionDuration,
        taskSwitchingFrequency: taskSwitchCountRef.current / Math.max(sessionDuration / 60, 1), // per minute
        hyperactivityLevel: Math.min(taskSwitchCountRef.current / 10, 1), // Normalize to 0-1
        impulsivityScore: Math.min(distractionCountRef.current / 5, 1), // Normalize to 0-1
      };

      setAttentionMetrics(metrics);

      // Check if intervention is needed
      if (config.realTimeSupport && focusScore < config.interventionThreshold) {
        triggerIntervention(metrics);
      }
    }, 5000); // Check every 5 seconds
  }, [config.attentionMonitoring, config.realTimeSupport, config.interventionThreshold]);

  // Stop attention monitoring
  const stopAttentionMonitoring = useCallback(() => {
    if (monitoringIntervalRef.current) {
      clearInterval(monitoringIntervalRef.current);
      monitoringIntervalRef.current = null;
    }
  }, []);

  // Trigger intervention based on attention metrics
  const triggerIntervention = useCallback((metrics: AttentionMetrics) => {
    if (currentIntervention) return; // Don't interrupt ongoing intervention

    let triggerType: RedirectionStrategy['trigger'] = 'distraction';
    
    if (metrics.hyperactivityLevel > 0.7) {
      triggerType = 'hyperactivity';
    } else if (metrics.impulsivityScore > 0.6) {
      triggerType = 'impulsivity';
    } else if (metrics.focusScore < 0.3 && metrics.attentionSpan > 600) { // Low focus after 10+ minutes
      triggerType = 'fatigue';
    }

    const strategy = redirectionStrategies.find(s => s.trigger === triggerType);
    if (strategy) {
      setCurrentIntervention(strategy.message);
      console.log('Intervention triggered:', strategy.message);
      
      // Execute intervention action
      strategy.action();
      
      // Record interruption
      if (currentSession) {
        const interruption = {
          timestamp: new Date(),
          type: triggerType,
          severity: 1 - metrics.focusScore,
          intervention: strategy.intervention,
        };
        
        setCurrentSession(prev => prev ? {
          ...prev,
          interruptions: [...prev.interruptions, interruption],
        } : null);
      }

      // Clear intervention message after 5 seconds
      setTimeout(() => {
        setCurrentIntervention(null);
      }, 5000);
    }
  }, [currentIntervention, redirectionStrategies, currentSession]);

  // Start a specific focus strategy
  const startStrategy = useCallback((strategy: FocusStrategy) => {
    if (!isActive) return;

    setActiveStrategies(prev => [...prev, strategy]);
    
    // Update session with strategy
    if (currentSession) {
      setCurrentSession(prev => prev ? {
        ...prev,
        strategies: [...prev.strategies, strategy],
      } : null);
    }

    console.log('Started focus strategy:', strategy.name);

    // Auto-complete strategy after its duration
    setTimeout(() => {
      completeStrategy(strategy.id);
    }, strategy.duration * 1000);
  }, [isActive, currentSession]);

  // Complete a focus strategy
  const completeStrategy = useCallback((strategyId: string) => {
    setActiveStrategies(prev => prev.filter(s => s.id !== strategyId));
    
    const strategy = availableStrategies.find(s => s.id === strategyId);
    if (strategy) {
      console.log('Completed focus strategy:', strategy.name);
      
      // Update strategy effectiveness based on outcome
      // In a real implementation, this would be based on actual attention improvement
      const effectivenessBoost = Math.random() * 0.1 - 0.05; // ±5% random adjustment
      const updatedStrategy = {
        ...strategy,
        effectiveness: Math.max(0, Math.min(1, strategy.effectiveness + effectivenessBoost)),
      };
      
      setAvailableStrategies(prev => 
        prev.map(s => s.id === strategyId ? updatedStrategy : s)
      );
    }
  }, [availableStrategies]);

  // Record user interaction (to track attention)
  const recordInteraction = useCallback((type: 'click' | 'keypress' | 'focus' | 'blur') => {
    lastInteractionRef.current = new Date();
    
    if (type === 'blur') {
      distractionCountRef.current += 1;
    } else if (type === 'click' && Date.now() - lastInteractionRef.current.getTime() < 1000) {
      // Rapid clicking might indicate hyperactivity or impulsivity
      taskSwitchCountRef.current += 1;
    }
  }, []);

  // Get personalized strategy recommendations
  const getRecommendedStrategies = useCallback((metrics: AttentionMetrics): FocusStrategy[] => {
    if (!config.adaptiveStrategies) {
      return availableStrategies.slice(0, 3); // Return first 3 strategies
    }

    // Sort strategies by effectiveness and relevance to current state
    const scoredStrategies = availableStrategies.map(strategy => {
      let relevanceScore = strategy.effectiveness;
      
      // Boost relevance based on current metrics
      if (metrics.hyperactivityLevel > 0.6 && strategy.type === 'movement') {
        relevanceScore += 0.3;
      } else if (metrics.impulsivityScore > 0.6 && strategy.type === 'breathing') {
        relevanceScore += 0.3;
      } else if (metrics.focusScore < 0.4 && strategy.type === 'cognitive') {
        relevanceScore += 0.2;
      } else if (metrics.distractionCount > 3 && strategy.type === 'environmental') {
        relevanceScore += 0.2;
      }
      
      return { strategy, score: relevanceScore };
    });

    return scoredStrategies
      .sort((a, b) => b.score - a.score)
      .slice(0, 3)
      .map(item => item.strategy);
  }, [config.adaptiveStrategies, availableStrategies]);

  // Initialize strategies on mount
  useEffect(() => {
    initializeFocusStrategies();
  }, [initializeFocusStrategies]);

  // Initialize redirection strategies when focus strategies are available
  useEffect(() => {
    if (availableStrategies.length > 0) {
      initializeRedirectionStrategies();
    }
  }, [availableStrategies, initializeRedirectionStrategies]);

  // Cleanup on unmount
  useEffect(() => {
    return () => {
      if (monitoringIntervalRef.current) {
        clearInterval(monitoringIntervalRef.current);
      }
    };
  }, []);

  return {
    // State
    isActive,
    currentSession,
    attentionMetrics,
    availableStrategies,
    activeStrategies,
    currentIntervention,
    focusHistory,
    config,
    
    // Actions
    startFocusSession,
    endFocusSession,
    startStrategy,
    completeStrategy,
    recordInteraction,
    
    // Utilities
    getRecommendedStrategies,
    triggerIntervention,
    
    // Monitoring
    startAttentionMonitoring,
    stopAttentionMonitoring,
  };
};