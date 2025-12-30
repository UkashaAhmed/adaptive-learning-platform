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
  useTheme,
} from '@mui/material';
import { styled } from '@mui/material/styles';
import { MathGameComponent } from '../games/MathGameComponent';
import { ReadingGameComponent } from '../games/ReadingGameComponent';
import { MemoryGameComponent } from '../games/MemoryGameComponent';
import { ReasoningGameComponent } from '../games/ReasoningGameComponent';
import { SocialSkillsModule } from '../modules/SocialSkillsModule';
import { EmotionalRegulationModule } from '../modules/EmotionalRegulationModule';
import { RewardSystem } from '../RewardSystem/RewardSystem';

interface LearningModuleData {
  id: string;
  title: string;
  subject: 'MATH' | 'READING' | 'MEMORY' | 'REASONING' | 'SOCIAL_SKILLS' | 'EMOTIONAL_REGULATION';
  difficulty: 'VERY_EASY' | 'EASY' | 'NORMAL' | 'HARD' | 'VERY_HARD';
  activities: LearningActivityData[];
  adaptationRules: {
    maxDuration: number;
    breakThreshold: number;
    difficultyAdjustment: number;
    rewardFrequency: number;
  };
  sensoryRequirements?: {
    soundLevel: number;
    visualComplexity: number;
    motionIntensity: number;
  };
}

interface LearningActivityData {
  id: string;
  title: string;
  activityType: string;
  difficulty: string;
  content: any;
  instructions: any;
  estimatedDurationMinutes: number;
}

interface LearningModuleRendererProps {
  module: LearningModuleData;
  childId: number;
  sensoryProfile?: any;
  onActivityComplete: (activityId: string, performance: ActivityPerformance) => void;
  onModuleComplete: (moduleId: string, overallPerformance: ModulePerformance) => void;
  onInteraction: (interaction: InteractionEvent) => void;
  className?: string;
}

interface ActivityPerformance {
  accuracy: number;
  responseTime: number;
  attentionLevel: number;
  frustrationLevel: number;
  completionTime: number;
  hintsUsed: number;
}

interface ModulePerformance {
  overallAccuracy: number;
  totalTime: number;
  activitiesCompleted: number;
  averageAttention: number;
  rewardsEarned: number;
}

interface InteractionEvent {
  type: 'start_activity' | 'complete_activity' | 'pause' | 'resume' | 'hint_requested' | 'reward_earned';
  timestamp: Date;
  activityId?: string;
  data?: any;
}

const ModuleContainer = styled(Card)(({ theme }) => ({
  maxWidth: '100%',
  margin: theme.spacing(2, 0),
  borderRadius: theme.spacing(2),
  overflow: 'hidden',
  position: 'relative',
  transition: 'all 0.3s ease-in-out',
  backgroundColor: theme.palette.background.paper,
  boxShadow: theme.shadows[2],
  border: `1px solid ${theme.palette.divider}`,
  '&:focus-within': {
    outline: `2px solid ${theme.palette.primary.main}`,
    outlineOffset: '2px',
  },
}));

const ActivityContainer = styled(Box)(({ theme }) => ({
  minHeight: '500px',
  padding: theme.spacing(4),
  position: 'relative',
  display: 'flex',
  flexDirection: 'column',
  alignItems: 'center',
  justifyContent: 'center',
  backgroundColor: theme.palette.background.default,
}));

const ProgressContainer = styled(Box)(({ theme }) => ({
  padding: theme.spacing(3),
  backgroundColor: theme.palette.primary.main,
  color: theme.palette.primary.contrastText,
  borderBottom: `1px solid ${theme.palette.divider}`,
}));

export const LearningModuleRenderer: React.FC<LearningModuleRendererProps> = ({
  module,
  childId,
  sensoryProfile,
  onActivityComplete,
  onModuleComplete,
  onInteraction,
  className,
}) => {
  const theme = useTheme();
  const [currentActivityIndex, setCurrentActivityIndex] = useState(0);
  const [moduleStartTime] = useState(new Date());
  const [activityStartTime, setActivityStartTime] = useState<Date | null>(null);
  const [completedActivities, setCompletedActivities] = useState<Set<string>>(new Set());
  const [modulePerformance, setModulePerformance] = useState<Partial<ModulePerformance>>({
    overallAccuracy: 0,
    totalTime: 0,
    activitiesCompleted: 0,
    averageAttention: 0,
    rewardsEarned: 0,
  });
  const [showReward, setShowReward] = useState(false);
  const [rewardMessage, setRewardMessage] = useState('');
  const [isPaused, setIsPaused] = useState(false);
  
  const currentActivity = module.activities[currentActivityIndex];
  const progress = (completedActivities.size / module.activities.length) * 100;
  
  // Track interaction events
  const trackInteraction = useCallback((type: InteractionEvent['type'], data?: any) => {
    const interaction: InteractionEvent = {
      type,
      timestamp: new Date(),
      activityId: currentActivity?.id,
      data,
    };
    onInteraction(interaction);
  }, [currentActivity?.id, onInteraction]);

  // Start activity tracking
  useEffect(() => {
    if (currentActivity && !activityStartTime) {
      setActivityStartTime(new Date());
      trackInteraction('start_activity', {
        activityTitle: currentActivity.title,
        activityType: currentActivity.activityType,
        difficulty: currentActivity.difficulty,
      });
    }
  }, [currentActivity, activityStartTime, trackInteraction]);

  // Handle activity completion
  const handleActivityComplete = useCallback((performance: ActivityPerformance) => {
    if (!currentActivity) return;

    const activityId = currentActivity.id;
    setCompletedActivities(prev => new Set(Array.from(prev).concat(activityId)));
    
    // Update module performance
    setModulePerformance(prev => ({
      overallAccuracy: ((prev.overallAccuracy || 0) * (prev.activitiesCompleted || 0) + performance.accuracy) / ((prev.activitiesCompleted || 0) + 1),
      totalTime: (prev.totalTime || 0) + performance.completionTime,
      activitiesCompleted: (prev.activitiesCompleted || 0) + 1,
      averageAttention: ((prev.averageAttention || 0) * (prev.activitiesCompleted || 0) + performance.attentionLevel) / ((prev.activitiesCompleted || 0) + 1),
      rewardsEarned: prev.rewardsEarned || 0,
    }));

    // Trigger reward based on performance and ADHD optimization
    const shouldShowReward = performance.accuracy > 0.7 || performance.attentionLevel > 0.8;
    if (shouldShowReward) {
      setModulePerformance(prev => ({
        ...prev,
        rewardsEarned: (prev.rewardsEarned || 0) + 1,
      }));
      setRewardMessage(getRewardMessage(performance));
      setShowReward(true);
      trackInteraction('reward_earned', { performance });
    }

    onActivityComplete(activityId, performance);
    trackInteraction('complete_activity', { performance });

    // Move to next activity or complete module
    setTimeout(() => {
      if (currentActivityIndex < module.activities.length - 1) {
        setCurrentActivityIndex(prev => prev + 1);
        setActivityStartTime(null);
      } else {
        // Module completed
        const finalPerformance: ModulePerformance = {
          overallAccuracy: modulePerformance.overallAccuracy || 0,
          totalTime: new Date().getTime() - moduleStartTime.getTime(),
          activitiesCompleted: completedActivities.size + 1,
          averageAttention: modulePerformance.averageAttention || 0,
          rewardsEarned: modulePerformance.rewardsEarned || 0,
        };
        onModuleComplete(module.id, finalPerformance);
      }
    }, showReward ? 3000 : 1000); // Delay for reward display
  }, [currentActivity, currentActivityIndex, module, modulePerformance, completedActivities, moduleStartTime, onActivityComplete, onModuleComplete, trackInteraction]);

  // Generate ADHD-optimized reward messages
  const getRewardMessage = (performance: ActivityPerformance): string => {
    const messages = [
      "🌟 Amazing focus! You're doing great!",
      "🎉 Fantastic work! Your brain is super strong!",
      "⭐ Incredible! You solved that like a champion!",
      "🚀 Wow! You're learning so fast!",
      "💪 Outstanding effort! Keep it up!",
      "🎯 Perfect! You hit the target!",
      "🏆 You're a learning superstar!",
      "✨ Brilliant thinking! Well done!",
    ];
    
    if (performance.accuracy > 0.9) {
      return messages[Math.floor(Math.random() * 3)]; // Top tier messages
    } else if (performance.attentionLevel > 0.8) {
      return messages[3 + Math.floor(Math.random() * 3)]; // Focus-based messages
    } else {
      return messages[6 + Math.floor(Math.random() * 2)]; // Effort-based messages
    }
  };

  // Handle pause/resume
  const handlePause = () => {
    setIsPaused(true);
    trackInteraction('pause');
  };

  const handleResume = () => {
    setIsPaused(false);
    trackInteraction('resume');
  };

  // Render activity component based on subject
  const renderActivityComponent = () => {
    if (!currentActivity) {
      console.log('No current activity');
      return null;
    }

    console.log('Rendering activity:', currentActivity.title, 'Subject:', module.subject);

    const commonProps = {
      activity: currentActivity,
      childId,
      sensoryProfile,
      onComplete: handleActivityComplete,
      onInteraction: (type: string, data?: any) => trackInteraction(type as any, data),
      isPaused,
    };

    switch (module.subject) {
      case 'MATH':
        console.log('Rendering MathGameComponent');
        return <MathGameComponent {...commonProps} />;
      case 'READING':
        console.log('Rendering ReadingGameComponent');
        return <ReadingGameComponent {...commonProps} />;
      case 'MEMORY':
        console.log('Rendering MemoryGameComponent');
        return <MemoryGameComponent {...commonProps} />;
      case 'REASONING':
        console.log('Rendering ReasoningGameComponent');
        return <ReasoningGameComponent {...commonProps} />;
      case 'SOCIAL_SKILLS':
        console.log('Rendering SocialSkillsModule');
        return <SocialSkillsModule {...commonProps} />;
      case 'EMOTIONAL_REGULATION':
        console.log('Rendering EmotionalRegulationModule');
        return <EmotionalRegulationModule {...commonProps} />;
      default:
        console.log('Rendering default activity component for subject:', module.subject);
        return (
          <Box textAlign="center" sx={{ p: 4, border: '2px solid red' }}>
            <Typography variant="h6" gutterBottom>
              {currentActivity.title}
            </Typography>
            <Typography variant="body1" color="text.secondary">
              Activity type: {currentActivity.activityType}
            </Typography>
            <Typography variant="body2" color="text.secondary">
              Subject: {module.subject}
            </Typography>
            <Button
              variant="contained"
              onClick={() => handleActivityComplete({
                accuracy: 0.8,
                responseTime: 5000,
                attentionLevel: 0.7,
                frustrationLevel: 0.2,
                completionTime: 30000,
                hintsUsed: 0,
              })}
              sx={{ mt: 2 }}
            >
              Complete Activity
            </Button>
          </Box>
        );
    }
  };

  return (
    <ModuleContainer className={className}>
      {/* Progress Header */}
      <ProgressContainer>
        <Typography variant="h5" component="h2" gutterBottom sx={{ color: 'inherit', fontWeight: 600 }}>
          {module.title}
        </Typography>
        <Box display="flex" alignItems="center" gap={2} mb={1}>
          <Typography variant="body2" sx={{ color: 'inherit', opacity: 0.9 }}>
            Progress: {completedActivities.size} of {module.activities.length} activities
          </Typography>
          <Box flex={1}>
            <LinearProgress 
              variant="determinate" 
              value={progress} 
              sx={{ 
                height: 8, 
                borderRadius: 4,
                backgroundColor: 'rgba(255, 255, 255, 0.3)',
                '& .MuiLinearProgress-bar': {
                  backgroundColor: 'rgba(255, 255, 255, 0.9)',
                }
              }}
            />
          </Box>
          <Typography variant="body2" sx={{ color: 'inherit', opacity: 0.9 }}>
            {Math.round(progress)}%
          </Typography>
        </Box>
        
        {/* Control buttons */}
        <Box display="flex" gap={1} mt={2}>
          {!isPaused ? (
            <Button
              variant="outlined"
              size="small"
              onClick={handlePause}
              aria-label="Pause activity"
              sx={{ 
                color: 'inherit', 
                borderColor: 'rgba(255, 255, 255, 0.5)',
                '&:hover': {
                  borderColor: 'rgba(255, 255, 255, 0.8)',
                  backgroundColor: 'rgba(255, 255, 255, 0.1)',
                }
              }}
            >
              ⏸️ Pause
            </Button>
          ) : (
            <Button
              variant="contained"
              size="small"
              onClick={handleResume}
              aria-label="Resume activity"
              sx={{ 
                backgroundColor: 'rgba(255, 255, 255, 0.9)',
                color: 'primary.main',
                '&:hover': {
                  backgroundColor: 'rgba(255, 255, 255, 1)',
                }
              }}
            >
              ▶️ Resume
            </Button>
          )}
        </Box>
      </ProgressContainer>

      {/* Activity Content */}
      <ActivityContainer>
        {isPaused ? (
          <Box textAlign="center">
            <Typography variant="h6" gutterBottom>
              Activity Paused
            </Typography>
            <Typography variant="body1" color="text.secondary" gutterBottom>
              Take a break! Click Resume when you're ready to continue.
            </Typography>
            <Button
              variant="contained"
              onClick={handleResume}
              sx={{ mt: 2 }}
            >
              Resume Learning
            </Button>
          </Box>
        ) : (
          renderActivityComponent()
        )}
      </ActivityContainer>

      {/* Reward System */}
      <RewardSystem
        show={showReward}
        message={rewardMessage}
        onClose={() => setShowReward(false)}
        rewardType="completion"
        childProfile={{ neurodivergences: ['ADHD'] }} // This would come from props in real implementation
      />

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
        {currentActivity && (
          <span>
            Now showing: {currentActivity.title}. 
            Activity {currentActivityIndex + 1} of {module.activities.length}.
          </span>
        )}
        {showReward && (
          <span>Reward earned: {rewardMessage}</span>
        )}
      </Box>
    </ModuleContainer>
  );
};

export default LearningModuleRenderer;