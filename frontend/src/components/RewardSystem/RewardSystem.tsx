import React, { useState, useEffect } from 'react';
import {
  Box,
  Dialog,
  DialogContent,
  Typography,
  Button,
  Fade,
  Zoom,
  useTheme,
  keyframes,
} from '@mui/material';
import { styled } from '@mui/material/styles';

interface RewardSystemProps {
  show: boolean;
  message: string;
  onClose: () => void;
  rewardType: 'completion' | 'accuracy' | 'focus' | 'effort' | 'milestone';
  childProfile: {
    neurodivergences: string[];
    age?: number;
    preferences?: {
      rewardStyle?: 'visual' | 'auditory' | 'tactile';
      animationSpeed?: 'slow' | 'normal' | 'fast';
    };
  };
  customReward?: {
    icon?: string;
    color?: string;
    sound?: string;
  };
}

// ADHD-optimized animations
const sparkleAnimation = keyframes`
  0% { transform: scale(0) rotate(0deg); opacity: 0; }
  50% { transform: scale(1.2) rotate(180deg); opacity: 1; }
  100% { transform: scale(1) rotate(360deg); opacity: 0.8; }
`;

const bounceAnimation = keyframes`
  0%, 20%, 53%, 80%, 100% { transform: translateY(0); }
  40%, 43% { transform: translateY(-15px); }
  70% { transform: translateY(-7px); }
  90% { transform: translateY(-3px); }
`;

const pulseAnimation = keyframes`
  0% { transform: scale(1); }
  50% { transform: scale(1.1); }
  100% { transform: scale(1); }
`;

const RewardDialog = styled(Dialog)(({ theme }) => ({
  '& .MuiDialog-paper': {
    borderRadius: theme.spacing(3),
    padding: theme.spacing(2),
    background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    color: 'white',
    textAlign: 'center',
    minWidth: '300px',
    maxWidth: '500px',
    overflow: 'visible',
    position: 'relative',
  },
}));

const RewardIcon = styled(Box)<{ rewardType: string; animationSpeed: string }>(({ theme, rewardType, animationSpeed }) => {
  const getAnimationDuration = () => {
    switch (animationSpeed) {
      case 'slow': return '2s';
      case 'fast': return '0.5s';
      default: return '1s';
    }
  };

  return {
    fontSize: '4rem',
    marginBottom: theme.spacing(2),
    animation: `${bounceAnimation} ${getAnimationDuration()} ease-in-out`,
    filter: 'drop-shadow(0 4px 8px rgba(0,0,0,0.3))',
  };
});

const SparkleContainer = styled(Box)({
  position: 'absolute',
  top: 0,
  left: 0,
  right: 0,
  bottom: 0,
  pointerEvents: 'none',
  overflow: 'hidden',
});

const Sparkle = styled(Box)<{ delay: number; size: number; left: number; top: number }>(({ delay, size, left, top }) => ({
  position: 'absolute',
  left: `${left}%`,
  top: `${top}%`,
  width: `${size}px`,
  height: `${size}px`,
  backgroundColor: '#FFD700',
  borderRadius: '50%',
  animation: `${sparkleAnimation} 2s ease-in-out ${delay}s infinite`,
  '&::before': {
    content: '""',
    position: 'absolute',
    top: '50%',
    left: '50%',
    width: '2px',
    height: `${size}px`,
    backgroundColor: '#FFD700',
    transform: 'translate(-50%, -50%)',
  },
  '&::after': {
    content: '""',
    position: 'absolute',
    top: '50%',
    left: '50%',
    width: `${size}px`,
    height: '2px',
    backgroundColor: '#FFD700',
    transform: 'translate(-50%, -50%)',
  },
}));

const RewardButton = styled(Button)(({ theme }) => ({
  marginTop: theme.spacing(3),
  padding: theme.spacing(1.5, 4),
  fontSize: '1.2rem',
  fontWeight: 'bold',
  borderRadius: theme.spacing(3),
  background: 'rgba(255, 255, 255, 0.2)',
  color: 'white',
  border: '2px solid rgba(255, 255, 255, 0.3)',
  backdropFilter: 'blur(10px)',
  transition: 'all 0.3s ease',
  animation: `${pulseAnimation} 2s ease-in-out infinite`,
  '&:hover': {
    background: 'rgba(255, 255, 255, 0.3)',
    transform: 'scale(1.05)',
  },
  '&:focus': {
    outline: '3px solid #FFD700',
    outlineOffset: '2px',
  },
}));

export const RewardSystem: React.FC<RewardSystemProps> = ({
  show,
  message,
  onClose,
  rewardType,
  childProfile,
  customReward,
}) => {
  const theme = useTheme();
  const [sparkles, setSparkles] = useState<Array<{ id: number; delay: number; size: number; left: number; top: number }>>([]);
  const [showContent, setShowContent] = useState(false);

  // Generate sparkles for visual reward
  useEffect(() => {
    if (show && childProfile.preferences?.rewardStyle !== 'auditory') {
      const newSparkles = Array.from({ length: 12 }, (_, i) => ({
        id: i,
        delay: Math.random() * 2,
        size: Math.random() * 8 + 4,
        left: Math.random() * 100,
        top: Math.random() * 100,
      }));
      setSparkles(newSparkles);
      
      // Delay content appearance for dramatic effect
      setTimeout(() => setShowContent(true), 300);
    } else {
      setShowContent(show);
    }
  }, [show, childProfile.preferences?.rewardStyle]);

  // Play reward sound for ADHD optimization
  useEffect(() => {
    if (show && childProfile.preferences?.rewardStyle !== 'visual') {
      // In a real implementation, this would play an actual sound
      console.log('🔊 Playing reward sound:', customReward?.sound || 'success-chime');
    }
  }, [show, childProfile.preferences?.rewardStyle, customReward?.sound]);

  // Get reward icon based on type and neurodivergence
  const getRewardIcon = (): string => {
    if (customReward?.icon) return customReward.icon;

    // ADHD-optimized icons (more stimulating and engaging)
    if (childProfile.neurodivergences.includes('ADHD')) {
      switch (rewardType) {
        case 'completion': return '🎉';
        case 'accuracy': return '🎯';
        case 'focus': return '🧠';
        case 'effort': return '💪';
        case 'milestone': return '🏆';
        default: return '⭐';
      }
    }

    // Autism-optimized icons (more predictable and calming)
    if (childProfile.neurodivergences.includes('AUTISM')) {
      switch (rewardType) {
        case 'completion': return '✅';
        case 'accuracy': return '🎯';
        case 'focus': return '🔍';
        case 'effort': return '👍';
        case 'milestone': return '🏅';
        default: return '⭐';
      }
    }

    // Default icons
    switch (rewardType) {
      case 'completion': return '🌟';
      case 'accuracy': return '🎯';
      case 'focus': return '🧠';
      case 'effort': return '💪';
      case 'milestone': return '🏆';
      default: return '⭐';
    }
  };

  // Get animation speed based on profile
  const getAnimationSpeed = (): string => {
    if (childProfile.preferences?.animationSpeed) {
      return childProfile.preferences.animationSpeed;
    }
    
    // ADHD children often benefit from faster, more engaging animations
    if (childProfile.neurodivergences.includes('ADHD')) {
      return 'normal';
    }
    
    // Autistic children may prefer slower, more predictable animations
    if (childProfile.neurodivergences.includes('AUTISM')) {
      return 'slow';
    }
    
    return 'normal';
  };

  // Handle close with delay for ADHD attention optimization
  const handleClose = () => {
    setShowContent(false);
    setTimeout(() => {
      onClose();
      setSparkles([]);
    }, 300);
  };

  // Auto-close after optimal duration for ADHD (not too short, not too long)
  useEffect(() => {
    if (show) {
      const duration = childProfile.neurodivergences.includes('ADHD') ? 4000 : 3000;
      const timer = setTimeout(handleClose, duration);
      return () => clearTimeout(timer);
    }
  }, [show, childProfile.neurodivergences]);

  return (
    <RewardDialog
      open={show}
      onClose={handleClose}
      TransitionComponent={Zoom}
      TransitionProps={{
        timeout: 500,
      }}
      aria-labelledby="reward-title"
      aria-describedby="reward-message"
      role="dialog"
      aria-modal="true"
    >
      <DialogContent sx={{ position: 'relative', overflow: 'visible' }}>
        {/* Sparkle effects */}
        {childProfile.preferences?.rewardStyle !== 'auditory' && (
          <SparkleContainer>
            {sparkles.map((sparkle) => (
              <Sparkle
                key={sparkle.id}
                delay={sparkle.delay}
                size={sparkle.size}
                left={sparkle.left}
                top={sparkle.top}
              />
            ))}
          </SparkleContainer>
        )}

        <Fade in={showContent} timeout={500}>
          <Box>
            {/* Reward Icon */}
            <RewardIcon 
              rewardType={rewardType} 
              animationSpeed={getAnimationSpeed()}
              role="img"
              aria-label={`Reward icon: ${getRewardIcon()}`}
            >
              {getRewardIcon()}
            </RewardIcon>

            {/* Reward Message */}
            <Typography
              id="reward-title"
              variant="h4"
              component="h2"
              gutterBottom
              sx={{
                fontWeight: 'bold',
                textShadow: '0 2px 4px rgba(0,0,0,0.3)',
                fontSize: childProfile.age && childProfile.age < 8 ? '2rem' : '2.5rem',
              }}
            >
              Great Job!
            </Typography>

            <Typography
              id="reward-message"
              variant="h6"
              sx={{
                mb: 2,
                textShadow: '0 1px 2px rgba(0,0,0,0.3)',
                fontSize: childProfile.age && childProfile.age < 8 ? '1.2rem' : '1.5rem',
              }}
            >
              {message}
            </Typography>

            {/* Continue Button */}
            <RewardButton
              onClick={handleClose}
              aria-label="Continue learning"
            >
              Keep Going! 🚀
            </RewardButton>
          </Box>
        </Fade>
      </DialogContent>
    </RewardDialog>
  );
};

export default RewardSystem;