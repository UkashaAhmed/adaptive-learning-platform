import React, { useState, useEffect, useCallback, useRef } from 'react';
import {
  Box,
  Typography,
  Button,
  Card,
  CardContent,
  LinearProgress,
  Fade,
  Alert,
  Slider,
  useTheme,
  keyframes,
} from '@mui/material';
import { styled } from '@mui/material/styles';

interface EmotionalRegulationModuleProps {
  activity: {
    id: string;
    title: string;
    difficulty: string;
    content: any;
    estimatedDurationMinutes: number;
  };
  childId: number;
  sensoryProfile?: any;
  onComplete: (performance: ActivityPerformance) => void;
  onInteraction: (type: string, data?: any) => void;
  isPaused: boolean;
}

interface ActivityPerformance {
  accuracy: number;
  responseTime: number;
  attentionLevel: number;
  frustrationLevel: number;
  completionTime: number;
  hintsUsed: number;
}

interface EmotionalExercise {
  id: string;
  type: 'breathing' | 'emotion_identification' | 'coping_strategy' | 'mindfulness' | 'self_regulation';
  title: string;
  description: string;
  instructions: string[];
  duration?: number;
  difficulty: string;
  targetEmotion?: string;
}

interface EmotionState {
  name: string;
  intensity: number;
  color: string;
  emoji: string;
}

// Breathing animation
const breatheAnimation = keyframes`
  0%, 100% { transform: scale(1); opacity: 0.7; }
  50% { transform: scale(1.3); opacity: 1; }
`;

const pulseAnimation = keyframes`
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
`;

const ModuleContainer = styled(Box)(({ theme }) => ({
  width: '100%',
  maxWidth: '800px',
  margin: '0 auto',
  padding: theme.spacing(2),
}));

const ExerciseCard = styled(Card)(({ theme }) => ({
  padding: theme.spacing(3),
  margin: theme.spacing(2, 0),
  borderRadius: theme.spacing(2),
  background: 'linear-gradient(135deg, #fff8e1 0%, #ffecb3 100%)',
  border: '2px solid transparent',
  transition: 'all 0.3s ease',
}));

const BreathingCircle = styled(Box)<{ isActive: boolean; size: number }>(({ theme, isActive, size }) => ({
  width: `${size}px`,
  height: `${size}px`,
  borderRadius: '50%',
  background: 'radial-gradient(circle, #81c784 0%, #4caf50 100%)',
  display: 'flex',
  alignItems: 'center',
  justifyContent: 'center',
  margin: '0 auto',
  animation: isActive ? `${breatheAnimation} 4s ease-in-out infinite` : 'none',
  boxShadow: theme.shadows[8],
  cursor: 'pointer',
  transition: 'all 0.3s ease',
  '&:hover': {
    transform: 'scale(1.05)',
  },
}));

const EmotionCard = styled(Card)<{ emotion: string; isSelected: boolean }>(({ theme, emotion, isSelected }) => {
  const getEmotionColor = (emotion: string) => {
    const colors = {
      happy: '#4caf50',
      sad: '#2196f3',
      angry: '#f44336',
      worried: '#ff9800',
      excited: '#e91e63',
      calm: '#00bcd4',
      frustrated: '#ff5722',
      proud: '#9c27b0',
    };
    return colors[emotion as keyof typeof colors] || '#9e9e9e';
  };

  return {
    padding: theme.spacing(2),
    margin: theme.spacing(1),
    borderRadius: theme.spacing(2),
    cursor: 'pointer',
    transition: 'all 0.3s ease',
    border: `3px solid ${isSelected ? getEmotionColor(emotion) : 'transparent'}`,
    backgroundColor: isSelected ? `${getEmotionColor(emotion)}20` : theme.palette.background.paper,
    transform: isSelected ? 'scale(1.05)' : 'scale(1)',
    boxShadow: isSelected ? theme.shadows[8] : theme.shadows[2],
    '&:hover': {
      transform: 'scale(1.05)',
      boxShadow: theme.shadows[4],
    },
  };
});

const CopingStrategyButton = styled(Button)<{ strategyType: string }>(({ theme, strategyType }) => {
  const getStrategyColor = (type: string) => {
    const colors = {
      breathing: theme.palette.success,
      counting: theme.palette.primary,
      movement: theme.palette.secondary,
      visualization: theme.palette.info,
      talking: theme.palette.warning,
    };
    return colors[type as keyof typeof colors] || theme.palette.primary;
  };

  const color = getStrategyColor(strategyType);

  return {
    width: '100%',
    padding: theme.spacing(2),
    margin: theme.spacing(1, 0),
    fontSize: '1.1rem',
    borderRadius: theme.spacing(2),
    textTransform: 'none',
    backgroundColor: color.light,
    color: color.contrastText,
    border: `2px solid ${color.main}`,
    '&:hover': {
      backgroundColor: color.main,
      transform: 'translateY(-2px)',
      boxShadow: theme.shadows[4],
    },
  };
});

export const EmotionalRegulationModule: React.FC<EmotionalRegulationModuleProps> = ({
  activity,
  childId,
  sensoryProfile,
  onComplete,
  onInteraction,
  isPaused,
}) => {
  const theme = useTheme();
  const [currentExercise, setCurrentExercise] = useState<EmotionalExercise | null>(null);
  const [exerciseIndex, setExerciseIndex] = useState(0);
  const [totalExercises] = useState(5);
  const [startTime] = useState(new Date());
  const [exerciseStartTime, setExerciseStartTime] = useState(new Date());
  const [completedExercises, setCompletedExercises] = useState<Set<string>>(new Set());
  const [attentionScore, setAttentionScore] = useState(1.0);
  const [frustrationLevel, setFrustrationLevel] = useState(0);
  const [hintsUsed, setHintsUsed] = useState(0);
  
  // Breathing exercise state
  const [isBreathing, setIsBreathing] = useState(false);
  const [breathingPhase, setBreathingPhase] = useState<'inhale' | 'hold' | 'exhale' | 'pause'>('inhale');
  const [breathingCount, setBreathingCount] = useState(0);
  const [breathingTimer, setBreathingTimer] = useState<NodeJS.Timeout | null>(null);
  
  // Emotion identification state
  const [selectedEmotion, setSelectedEmotion] = useState<string | null>(null);
  const [emotionIntensity, setEmotionIntensity] = useState(5);
  const [currentEmotionState, setCurrentEmotionState] = useState<EmotionState | null>(null);
  
  // Coping strategy state
  const [selectedStrategy, setSelectedStrategy] = useState<string | null>(null);
  const [strategyProgress, setStrategyProgress] = useState(0);
  
  const lastInteractionRef = useRef(new Date());

  // Generate emotional regulation exercises
  const generateExercise = useCallback((difficulty: string, index: number): EmotionalExercise => {
    const exercises = {
      VERY_EASY: [
        {
          type: 'breathing' as const,
          title: 'Calm Breathing',
          description: 'Let\'s practice calm breathing to help you feel better.',
          instructions: [
            'Sit comfortably and relax your shoulders',
            'Watch the circle grow and shrink',
            'Breathe in when it grows, breathe out when it shrinks',
            'Do this 5 times'
          ],
          duration: 60,
          targetEmotion: 'calm'
        },
        {
          type: 'emotion_identification' as const,
          title: 'How Are You Feeling?',
          description: 'Let\'s identify how you\'re feeling right now.',
          instructions: [
            'Look at the emotion faces',
            'Pick the one that matches how you feel',
            'Use the slider to show how strong the feeling is'
          ],
          targetEmotion: 'awareness'
        }
      ],
      EASY: [
        {
          type: 'coping_strategy' as const,
          title: 'Feeling Better Strategies',
          description: 'When we feel upset, we can use special strategies to feel better.',
          instructions: [
            'Think about a time you felt upset',
            'Choose a strategy that might help',
            'Practice using that strategy'
          ],
          targetEmotion: 'regulation'
        },
        {
          type: 'mindfulness' as const,
          title: 'Mindful Moments',
          description: 'Let\'s practice paying attention to the present moment.',
          instructions: [
            'Close your eyes or look at the screen',
            'Notice 3 things you can hear',
            'Notice how your body feels',
            'Take 3 deep breaths'
          ],
          duration: 90,
          targetEmotion: 'awareness'
        }
      ],
      NORMAL: [
        {
          type: 'self_regulation' as const,
          title: 'Managing Big Feelings',
          description: 'Sometimes we have really big feelings. Let\'s learn how to manage them.',
          instructions: [
            'Think about a situation that made you feel a big emotion',
            'Identify what you felt and how strong it was',
            'Choose and practice a coping strategy',
            'Notice how you feel after using the strategy'
          ],
          targetEmotion: 'regulation'
        }
      ]
    };

    const difficultyExercises = exercises[difficulty as keyof typeof exercises] || exercises.EASY;
    const exercise = difficultyExercises[index % difficultyExercises.length];
    
    return {
      id: `emotion-${difficulty}-${index}`,
      difficulty,
      ...exercise
    };
  }, []);

  // Initialize first exercise
  useEffect(() => {
    if (!currentExercise && !isPaused) {
      const exercise = generateExercise(activity.difficulty, exerciseIndex);
      setCurrentExercise(exercise);
      setExerciseStartTime(new Date());
      onInteraction('exercise_started', { 
        type: exercise.type,
        title: exercise.title,
        difficulty: activity.difficulty 
      });
    }
  }, [currentExercise, isPaused, activity.difficulty, exerciseIndex, generateExercise, onInteraction]);

  // Monitor attention
  useEffect(() => {
    const attentionTimer = setInterval(() => {
      const timeSinceLastInteraction = new Date().getTime() - lastInteractionRef.current.getTime();
      
      if (timeSinceLastInteraction > 30000) { // 30 seconds of inactivity
        setAttentionScore(prev => Math.max(0.1, prev - 0.1));
        onInteraction('attention_decrease', { timeSinceLastInteraction });
      }
    }, 5000);

    return () => clearInterval(attentionTimer);
  }, [onInteraction]);

  // Breathing exercise logic
  const startBreathingExercise = () => {
    setIsBreathing(true);
    setBreathingCount(0);
    setBreathingPhase('inhale');
    lastInteractionRef.current = new Date();
    onInteraction('breathing_started');
    
    const breathingCycle = () => {
      const phases = [
        { phase: 'inhale', duration: 4000, instruction: 'Breathe in...' },
        { phase: 'hold', duration: 2000, instruction: 'Hold...' },
        { phase: 'exhale', duration: 4000, instruction: 'Breathe out...' },
        { phase: 'pause', duration: 2000, instruction: 'Pause...' }
      ];
      
      let currentPhaseIndex = 0;
      let cycleCount = 0;
      
      const nextPhase = () => {
        if (cycleCount >= 5) {
          setIsBreathing(false);
          setBreathingCount(5);
          completeExercise();
          return;
        }
        
        const phase = phases[currentPhaseIndex];
        setBreathingPhase(phase.phase as any);
        
        const timer = setTimeout(() => {
          currentPhaseIndex = (currentPhaseIndex + 1) % phases.length;
          if (currentPhaseIndex === 0) {
            cycleCount++;
            setBreathingCount(cycleCount);
          }
          nextPhase();
        }, phase.duration);
        
        setBreathingTimer(timer);
      };
      
      nextPhase();
    };
    
    breathingCycle();
  };

  // Handle emotion selection
  const handleEmotionSelect = (emotion: string) => {
    setSelectedEmotion(emotion);
    lastInteractionRef.current = new Date();
    onInteraction('emotion_selected', { emotion, intensity: emotionIntensity });
  };

  // Handle coping strategy selection
  const handleStrategySelect = (strategy: string) => {
    setSelectedStrategy(strategy);
    setStrategyProgress(0);
    lastInteractionRef.current = new Date();
    onInteraction('strategy_selected', { strategy });
    
    // Simulate strategy practice
    const progressInterval = setInterval(() => {
      setStrategyProgress(prev => {
        if (prev >= 100) {
          clearInterval(progressInterval);
          setTimeout(completeExercise, 1000);
          return 100;
        }
        return prev + 10;
      });
    }, 500);
  };

  // Complete current exercise
  const completeExercise = useCallback(() => {
    if (!currentExercise) return;
    
    setCompletedExercises(prev => new Set(Array.from(prev).concat(currentExercise.id)));
    setAttentionScore(prev => Math.min(1.0, prev + 0.2));
    
    onInteraction('exercise_completed', {
      exerciseId: currentExercise.id,
      type: currentExercise.type,
      completionTime: new Date().getTime() - exerciseStartTime.getTime()
    });

    // Move to next exercise or complete activity
    setTimeout(() => {
      if (exerciseIndex + 1 >= totalExercises) {
        // Activity completed
        const performance: ActivityPerformance = {
          accuracy: completedExercises.size / totalExercises,
          responseTime: 0, // Not applicable for emotional regulation
          attentionLevel: attentionScore,
          frustrationLevel,
          completionTime: new Date().getTime() - startTime.getTime(),
          hintsUsed,
        };
        onComplete(performance);
      } else {
        setExerciseIndex(prev => prev + 1);
        const nextExercise = generateExercise(activity.difficulty, exerciseIndex + 1);
        setCurrentExercise(nextExercise);
        setExerciseStartTime(new Date());
        // Reset exercise-specific state
        setSelectedEmotion(null);
        setSelectedStrategy(null);
        setStrategyProgress(0);
        setEmotionIntensity(5);
      }
    }, 2000);
  }, [currentExercise, exerciseStartTime, exerciseIndex, totalExercises, completedExercises, attentionScore, frustrationLevel, startTime, hintsUsed, onComplete, onInteraction, generateExercise, activity.difficulty]);

  // Clean up timers
  useEffect(() => {
    return () => {
      if (breathingTimer) {
        clearTimeout(breathingTimer);
      }
    };
  }, [breathingTimer]);

  // Render exercise content based on type
  const renderExerciseContent = () => {
    if (!currentExercise) return null;

    switch (currentExercise.type) {
      case 'breathing':
        return (
          <Box textAlign="center">
            <BreathingCircle 
              isActive={isBreathing}
              size={200}
              onClick={!isBreathing ? startBreathingExercise : undefined}
            >
              <Typography 
                variant="h4" 
                color="white" 
                sx={{ fontWeight: 'bold', textShadow: '0 2px 4px rgba(0,0,0,0.3)' }}
              >
                {isBreathing ? breathingPhase.toUpperCase() : 'START'}
              </Typography>
            </BreathingCircle>
            
            <Typography variant="h6" sx={{ mt: 2 }}>
              {isBreathing 
                ? `${breathingPhase === 'inhale' ? 'Breathe In' : 
                     breathingPhase === 'hold' ? 'Hold' : 
                     breathingPhase === 'exhale' ? 'Breathe Out' : 'Pause'}`
                : 'Click the circle to start breathing'
              }
            </Typography>
            
            <Typography variant="body1" color="text.secondary" sx={{ mt: 1 }}>
              Breaths completed: {breathingCount} / 5
            </Typography>
            
            {breathingCount >= 5 && (
              <Alert severity="success" sx={{ mt: 2 }}>
                <Typography variant="body1" sx={{ fontWeight: 'bold' }}>
                  🌟 Great job! You completed the breathing exercise!
                </Typography>
              </Alert>
            )}
          </Box>
        );

      case 'emotion_identification':
        const emotions = [
          { name: 'happy', emoji: '😊', color: '#4caf50' },
          { name: 'sad', emoji: '😢', color: '#2196f3' },
          { name: 'angry', emoji: '😠', color: '#f44336' },
          { name: 'worried', emoji: '😰', color: '#ff9800' },
          { name: 'excited', emoji: '🤩', color: '#e91e63' },
          { name: 'calm', emoji: '😌', color: '#00bcd4' },
        ];

        return (
          <Box>
            <Typography variant="h6" textAlign="center" gutterBottom>
              How are you feeling right now?
            </Typography>
            
            <Box display="flex" flexWrap="wrap" justifyContent="center" gap={1} mb={3}>
              {emotions.map((emotion) => (
                <EmotionCard
                  key={emotion.name}
                  emotion={emotion.name}
                  isSelected={selectedEmotion === emotion.name}
                  onClick={() => handleEmotionSelect(emotion.name)}
                >
                  <Box textAlign="center">
                    <Typography variant="h3" component="div">
                      {emotion.emoji}
                    </Typography>
                    <Typography variant="body2" sx={{ textTransform: 'capitalize' }}>
                      {emotion.name}
                    </Typography>
                  </Box>
                </EmotionCard>
              ))}
            </Box>

            {selectedEmotion && (
              <Box sx={{ mt: 3 }}>
                <Typography variant="body1" gutterBottom textAlign="center">
                  How strong is this feeling? (1 = a little, 10 = very strong)
                </Typography>
                <Slider
                  value={emotionIntensity}
                  onChange={(_, value) => setEmotionIntensity(value as number)}
                  min={1}
                  max={10}
                  marks
                  valueLabelDisplay="on"
                  sx={{ mt: 2 }}
                />
                <Box textAlign="center" mt={3}>
                  <Button
                    variant="contained"
                    onClick={completeExercise}
                    sx={{ fontSize: '1.1rem', px: 3 }}
                  >
                    That's How I Feel
                  </Button>
                </Box>
              </Box>
            )}
          </Box>
        );

      case 'coping_strategy':
        const strategies = [
          { id: 'breathing', name: 'Deep Breathing', icon: '🫁', description: 'Take slow, deep breaths' },
          { id: 'counting', name: 'Count to 10', icon: '🔢', description: 'Count slowly from 1 to 10' },
          { id: 'movement', name: 'Move Your Body', icon: '🏃', description: 'Do jumping jacks or stretch' },
          { id: 'visualization', name: 'Happy Place', icon: '🌈', description: 'Think of your favorite place' },
          { id: 'talking', name: 'Talk to Someone', icon: '💬', description: 'Share your feelings with someone you trust' },
        ];

        return (
          <Box>
            <Typography variant="h6" textAlign="center" gutterBottom>
              Choose a strategy to help you feel better:
            </Typography>
            
            {strategies.map((strategy) => (
              <CopingStrategyButton
                key={strategy.id}
                strategyType={strategy.id}
                onClick={() => handleStrategySelect(strategy.id)}
                disabled={selectedStrategy !== null}
              >
                <Box display="flex" alignItems="center" width="100%">
                  <Typography variant="h4" sx={{ mr: 2 }}>
                    {strategy.icon}
                  </Typography>
                  <Box textAlign="left">
                    <Typography variant="h6">
                      {strategy.name}
                    </Typography>
                    <Typography variant="body2">
                      {strategy.description}
                    </Typography>
                  </Box>
                </Box>
              </CopingStrategyButton>
            ))}

            {selectedStrategy && (
              <Box sx={{ mt: 3 }}>
                <Typography variant="h6" textAlign="center" gutterBottom>
                  Great choice! Let's practice this strategy.
                </Typography>
                <LinearProgress 
                  variant="determinate" 
                  value={strategyProgress} 
                  sx={{ height: 12, borderRadius: 6, mt: 2 }}
                />
                <Typography variant="body2" textAlign="center" sx={{ mt: 1 }}>
                  Progress: {strategyProgress}%
                </Typography>
              </Box>
            )}
          </Box>
        );

      default:
        return (
          <Box textAlign="center">
            <Typography variant="h6" gutterBottom>
              {currentExercise.title}
            </Typography>
            <Typography variant="body1" gutterBottom>
              {currentExercise.description}
            </Typography>
            <Button
              variant="contained"
              onClick={completeExercise}
              sx={{ mt: 2 }}
            >
              Complete Exercise
            </Button>
          </Box>
        );
    }
  };

  if (isPaused) {
    return (
      <Box textAlign="center">
        <Typography variant="h6" gutterBottom>
          Emotional Regulation Practice Paused
        </Typography>
        <Typography variant="body1" color="text.secondary">
          Resume when you're ready to continue learning about emotions!
        </Typography>
      </Box>
    );
  }

  if (!currentExercise) {
    return (
      <Box textAlign="center">
        <Typography variant="h6">Loading emotional regulation exercise...</Typography>
      </Box>
    );
  }

  const progress = (exerciseIndex / totalExercises) * 100;

  return (
    <ModuleContainer>
      <Typography variant="h4" component="h2" textAlign="center" gutterBottom>
        {activity.title}
      </Typography>

      {/* Progress */}
      <Box mb={3}>
        <Box display="flex" justifyContent="space-between" alignItems="center" mb={1}>
          <Typography variant="body1">
            Exercise {exerciseIndex + 1} of {totalExercises}
          </Typography>
          <Typography variant="body1">
            Completed: {completedExercises.size}
          </Typography>
        </Box>
        <LinearProgress 
          variant="determinate" 
          value={progress} 
          sx={{ height: 8, borderRadius: 4 }}
        />
      </Box>

      {/* Current Exercise */}
      <ExerciseCard>
        <CardContent>
          <Typography 
            variant="h5" 
            component="h3" 
            textAlign="center" 
            gutterBottom
            sx={{ 
              fontSize: sensoryProfile?.textSize === 'large' ? '1.8rem' : '1.5rem',
            }}
          >
            {currentExercise.title}
          </Typography>

          <Typography 
            variant="body1" 
            textAlign="center" 
            color="text.secondary" 
            gutterBottom
            sx={{ mb: 3 }}
          >
            {currentExercise.description}
          </Typography>

          {/* Instructions */}
          <Box sx={{ mb: 3, p: 2, backgroundColor: 'rgba(0,0,0,0.05)', borderRadius: 2 }}>
            <Typography variant="h6" gutterBottom>
              📋 Instructions
            </Typography>
            {currentExercise.instructions.map((instruction, index) => (
              <Typography key={index} variant="body2" sx={{ mb: 1 }}>
                {index + 1}. {instruction}
              </Typography>
            ))}
          </Box>

          {/* Exercise Content */}
          {renderExerciseContent()}
        </CardContent>
      </ExerciseCard>

      {/* Accessibility announcements */}
      <Box
        role="status"
        aria-live="polite"
        aria-atomic="true"
        sx={{
          position: 'absolute',
          left: '-9999px',
          width: '1px',
          height: '1px',
          overflow: 'hidden',
        }}
      >
        <span>
          Emotional regulation exercise {exerciseIndex + 1} of {totalExercises}: {currentExercise.title}. 
          {isBreathing && `Breathing exercise: ${breathingPhase}. ${breathingCount} breaths completed.`}
          {selectedEmotion && `Selected emotion: ${selectedEmotion} with intensity ${emotionIntensity}.`}
          {selectedStrategy && `Selected coping strategy. Progress: ${strategyProgress}%.`}
        </span>
      </Box>
    </ModuleContainer>
  );
};

export default EmotionalRegulationModule;