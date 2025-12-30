import React, { useState, useEffect, useCallback, useRef } from 'react';
import {
  Box,
  Typography,
  Button,
  Card,
  CardContent,
  Grid,
  LinearProgress,
  Fade,
  Alert,
  useTheme,
} from '@mui/material';
import { styled } from '@mui/material/styles';

interface MemoryGameProps {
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

interface MemoryCard {
  id: string;
  content: string;
  emoji: string;
  isFlipped: boolean;
  isMatched: boolean;
  pairId: string;
}

interface MemoryLevel {
  gridSize: number;
  pairs: number;
  timeLimit?: number;
  theme: string;
}

const GameContainer = styled(Box)(({ theme }) => ({
  width: '100%',
  maxWidth: '800px',
  margin: '0 auto',
  padding: theme.spacing(2),
}));

const GameBoard = styled(Box)(({ theme }) => ({
  display: 'grid',
  gap: theme.spacing(1),
  margin: theme.spacing(3, 0),
  justifyContent: 'center',
  maxWidth: '600px',
  marginLeft: 'auto',
  marginRight: 'auto',
}));

const MemoryCardComponent = styled(Card)<{ 
  isFlipped: boolean; 
  isMatched: boolean; 
  animationSpeed: string;
}>(({ theme, isFlipped, isMatched, animationSpeed }) => {
  const getTransitionDuration = () => {
    switch (animationSpeed) {
      case 'slow': return '0.8s';
      case 'fast': return '0.2s';
      default: return '0.4s';
    }
  };

  return {
    aspectRatio: '1',
    cursor: isMatched ? 'default' : 'pointer',
    transition: `all ${getTransitionDuration()} ease-in-out`,
    transform: isFlipped ? 'rotateY(0deg)' : 'rotateY(180deg)',
    transformStyle: 'preserve-3d',
    position: 'relative',
    minHeight: '80px',
    backgroundColor: isMatched 
      ? theme.palette.success.light 
      : isFlipped 
        ? theme.palette.primary.light 
        : theme.palette.grey[300],
    border: isMatched 
      ? `3px solid ${theme.palette.success.main}` 
      : `2px solid ${theme.palette.divider}`,
    borderRadius: theme.spacing(1),
    '&:hover': {
      transform: !isMatched && !isFlipped ? 'rotateY(180deg) scale(1.05)' : undefined,
      boxShadow: !isMatched ? theme.shadows[4] : undefined,
    },
    '&:focus': {
      outline: `3px solid ${theme.palette.primary.main}`,
      outlineOffset: '2px',
    },
  };
});

const MemoryCardContent = styled(Box)(({ theme }) => ({
  position: 'absolute',
  width: '100%',
  height: '100%',
  display: 'flex',
  alignItems: 'center',
  justifyContent: 'center',
  backfaceVisibility: 'hidden',
  borderRadius: theme.spacing(1),
}));

const CardFront = styled(MemoryCardContent)({
  transform: 'rotateY(0deg)',
});

const CardBack = styled(MemoryCardContent)({
  transform: 'rotateY(180deg)',
  backgroundColor: 'rgba(0, 0, 0, 0.1)',
});

export const MemoryGameComponent: React.FC<MemoryGameProps> = ({
  activity,
  childId,
  sensoryProfile,
  onComplete,
  onInteraction,
  isPaused,
}) => {
  const theme = useTheme();
  const [cards, setCards] = useState<MemoryCard[]>([]);
  const [flippedCards, setFlippedCards] = useState<string[]>([]);
  const [matchedPairs, setMatchedPairs] = useState(0);
  const [moves, setMoves] = useState(0);
  const [startTime] = useState(new Date());
  const [gameStartTime, setGameStartTime] = useState<Date | null>(null);
  const [hintsUsed, setHintsUsed] = useState(0);
  const [showHint, setShowHint] = useState(false);
  const [hintCards, setHintCards] = useState<string[]>([]);
  const [attentionScore, setAttentionScore] = useState(1.0);
  const [frustrationLevel, setFrustrationLevel] = useState(0);
  const [consecutiveFailures, setConsecutiveFailures] = useState(0);
  const [gameLevel, setGameLevel] = useState<MemoryLevel | null>(null);
  const [feedback, setFeedback] = useState<{ type: 'success' | 'error' | null; message: string }>({ type: null, message: '' });
  
  const lastInteractionRef = useRef(new Date());
  const matchCheckTimeoutRef = useRef<NodeJS.Timeout | null>(null);

  // Generate memory level based on difficulty
  const generateLevel = useCallback((difficulty: string): MemoryLevel => {
    const levels = {
      VERY_EASY: { gridSize: 2, pairs: 2, theme: 'animals' },
      EASY: { gridSize: 3, pairs: 4, theme: 'fruits' },
      NORMAL: { gridSize: 4, pairs: 8, theme: 'shapes' },
      HARD: { gridSize: 4, pairs: 12, theme: 'numbers' },
      VERY_HARD: { gridSize: 5, pairs: 16, theme: 'letters' },
    };

    return levels[difficulty as keyof typeof levels] || levels.EASY;
  }, []);

  // Generate card content based on theme
  const generateCardContent = useCallback((theme: string, pairs: number) => {
    const themes = {
      animals: ['🐶', '🐱', '🐭', '🐹', '🐰', '🦊', '🐻', '🐼', '🐨', '🐯', '🦁', '🐸', '🐵', '🐧', '🐦', '🦋'],
      fruits: ['🍎', '🍌', '🍊', '🍇', '🍓', '🥝', '🍑', '🍒', '🥭', '🍍', '🥥', '🍈', '🍉', '🍋', '🥑', '🍐'],
      shapes: ['⭐', '🔴', '🔵', '🟡', '🟢', '🟣', '🟠', '⚫', '⚪', '🔶', '🔷', '🔸', '🔹', '🔺', '🔻', '💎'],
      numbers: ['1️⃣', '2️⃣', '3️⃣', '4️⃣', '5️⃣', '6️⃣', '7️⃣', '8️⃣', '9️⃣', '🔟', '🅰️', '🅱️', '🆎', '🅾️', '💯', '🔢'],
      letters: ['🅰️', '🅱️', '🆎', '🅾️', '🔤', '🔡', '🔠', '📝', '📄', '📃', '📑', '📊', '📈', '📉', '📋', '📌'],
    };

    const themeEmojis = themes[theme as keyof typeof themes] || themes.animals;
    const selectedEmojis = themeEmojis.slice(0, pairs);
    
    return selectedEmojis;
  }, []);

  // Initialize game
  useEffect(() => {
    if (!gameLevel && !isPaused) {
      const level = generateLevel(activity.difficulty);
      setGameLevel(level);
      
      const cardContent = generateCardContent(level.theme, level.pairs);
      const gameCards: MemoryCard[] = [];
      
      // Create pairs of cards
      cardContent.forEach((emoji, index) => {
        const pairId = `pair-${index}`;
        gameCards.push(
          {
            id: `card-${index}-1`,
            content: emoji,
            emoji,
            isFlipped: false,
            isMatched: false,
            pairId,
          },
          {
            id: `card-${index}-2`,
            content: emoji,
            emoji,
            isFlipped: false,
            isMatched: false,
            pairId,
          }
        );
      });
      
      // Shuffle cards
      const shuffledCards = gameCards.sort(() => Math.random() - 0.5);
      setCards(shuffledCards);
      setGameStartTime(new Date());
      
      onInteraction('game_started', { 
        difficulty: activity.difficulty, 
        pairs: level.pairs,
        theme: level.theme 
      });
    }
  }, [gameLevel, isPaused, activity.difficulty, generateLevel, generateCardContent, onInteraction]);

  // Monitor attention
  useEffect(() => {
    const attentionTimer = setInterval(() => {
      const timeSinceLastInteraction = new Date().getTime() - lastInteractionRef.current.getTime();
      
      if (timeSinceLastInteraction > 15000) { // 15 seconds of inactivity
        setAttentionScore(prev => Math.max(0.1, prev - 0.1));
        onInteraction('attention_decrease', { timeSinceLastInteraction });
      }
    }, 5000);

    return () => clearInterval(attentionTimer);
  }, [onInteraction]);

  // Handle card click
  const handleCardClick = useCallback((cardId: string) => {
    if (isPaused || flippedCards.length >= 2) return;
    
    const card = cards.find(c => c.id === cardId);
    if (!card || card.isFlipped || card.isMatched) return;

    lastInteractionRef.current = new Date();
    setFlippedCards(prev => [...prev, cardId]);
    
    // Update card state
    setCards(prev => prev.map(c => 
      c.id === cardId ? { ...c, isFlipped: true } : c
    ));

    onInteraction('card_flipped', { cardId, emoji: card.emoji });

    // Check for match when two cards are flipped
    if (flippedCards.length === 1) {
      const firstCard = cards.find(c => c.id === flippedCards[0]);
      const secondCard = card;
      
      setMoves(prev => prev + 1);
      
      // Delay match check for visual feedback
      matchCheckTimeoutRef.current = setTimeout(() => {
        if (firstCard && secondCard && firstCard.pairId === secondCard.pairId) {
          // Match found!
          setCards(prev => prev.map(c => 
            c.pairId === firstCard.pairId ? { ...c, isMatched: true } : c
          ));
          setMatchedPairs(prev => prev + 1);
          setConsecutiveFailures(0);
          setAttentionScore(prev => Math.min(1.0, prev + 0.1));
          setFeedback({ type: 'success', message: '🎉 Great match! Well done!' });
          
          onInteraction('match_found', { 
            pairId: firstCard.pairId, 
            emoji: firstCard.emoji,
            moves 
          });
        } else {
          // No match
          setCards(prev => prev.map(c => 
            flippedCards.includes(c.id) || c.id === cardId ? { ...c, isFlipped: false } : c
          ));
          setConsecutiveFailures(prev => prev + 1);
          setFrustrationLevel(prev => Math.min(1.0, prev + 0.1));
          setFeedback({ type: 'error', message: 'Not a match. Try again!' });
          
          onInteraction('match_failed', { 
            card1: firstCard?.emoji, 
            card2: secondCard?.emoji,
            consecutiveFailures: consecutiveFailures + 1 
          });
        }
        
        setFlippedCards([]);
        
        // Clear feedback after delay
        setTimeout(() => {
          setFeedback({ type: null, message: '' });
        }, 2000);
      }, 1000);
    }
  }, [cards, flippedCards, isPaused, moves, consecutiveFailures, onInteraction]);

  // Handle hint request
  const handleHint = () => {
    if (!gameLevel || hintsUsed >= 3) return;
    
    // Find an unmatched pair
    const unmatchedCards = cards.filter(c => !c.isMatched);
    const availablePairs = Array.from(new Set(unmatchedCards.map(c => c.pairId)));
    
    if (availablePairs.length > 0) {
      const randomPairId = availablePairs[Math.floor(Math.random() * availablePairs.length)];
      const pairCards = cards.filter(c => c.pairId === randomPairId).map(c => c.id);
      
      setHintCards(pairCards);
      setShowHint(true);
      setHintsUsed(prev => prev + 1);
      
      onInteraction('hint_requested', { pairId: randomPairId, hintsUsed: hintsUsed + 1 });
      
      // Hide hint after 3 seconds
      setTimeout(() => {
        setShowHint(false);
        setHintCards([]);
      }, 3000);
    }
  };

  // Check for game completion
  useEffect(() => {
    if (gameLevel && matchedPairs === gameLevel.pairs && gameStartTime) {
      const completionTime = new Date().getTime() - gameStartTime.getTime();
      const accuracy = gameLevel.pairs / Math.max(moves, gameLevel.pairs);
      
      const performance: ActivityPerformance = {
        accuracy,
        responseTime: completionTime / moves,
        attentionLevel: attentionScore,
        frustrationLevel,
        completionTime,
        hintsUsed,
      };
      
      setTimeout(() => {
        onComplete(performance);
      }, 1000);
    }
  }, [matchedPairs, gameLevel, gameStartTime, moves, attentionScore, frustrationLevel, hintsUsed, onComplete]);

  // Get animation speed based on sensory profile
  const getAnimationSpeed = (): string => {
    if (sensoryProfile?.animationSpeed) {
      return sensoryProfile.animationSpeed;
    }
    return 'normal';
  };

  // Clean up timeout on unmount
  useEffect(() => {
    return () => {
      if (matchCheckTimeoutRef.current) {
        clearTimeout(matchCheckTimeoutRef.current);
      }
    };
  }, []);

  if (isPaused) {
    return (
      <Box textAlign="center">
        <Typography variant="h6" gutterBottom>
          Memory Game Paused
        </Typography>
        <Typography variant="body1" color="text.secondary">
          Resume when you're ready to continue matching!
        </Typography>
      </Box>
    );
  }

  if (!gameLevel || cards.length === 0) {
    return (
      <Box textAlign="center">
        <Typography variant="h6">Setting up your memory game...</Typography>
      </Box>
    );
  }

  const progress = (matchedPairs / gameLevel.pairs) * 100;

  return (
    <GameContainer>
      <Typography variant="h4" component="h2" textAlign="center" gutterBottom>
        {activity.title}
      </Typography>

      {/* Game Stats */}
      <Box mb={3}>
        <Box display="flex" justifyContent="space-between" alignItems="center" mb={1}>
          <Typography variant="body1">
            Pairs Found: {matchedPairs} / {gameLevel.pairs}
          </Typography>
          <Typography variant="body1">
            Moves: {moves}
          </Typography>
          <Typography variant="body1">
            Hints: {hintsUsed} / 3
          </Typography>
        </Box>
        <LinearProgress 
          variant="determinate" 
          value={progress} 
          sx={{ height: 8, borderRadius: 4 }}
        />
      </Box>

      {/* Hint Button */}
      <Box textAlign="center" mb={2}>
        <Button
          variant="outlined"
          onClick={handleHint}
          disabled={hintsUsed >= 3 || showHint}
          sx={{ mr: 2 }}
        >
          💡 Hint ({3 - hintsUsed} left)
        </Button>
      </Box>

      {/* Game Board */}
      <GameBoard
        sx={{
          gridTemplateColumns: `repeat(${Math.ceil(Math.sqrt(cards.length))}, 1fr)`,
        }}
      >
        {cards.map((card) => (
          <MemoryCardComponent
            key={card.id}
            isFlipped={card.isFlipped || card.isMatched}
            isMatched={card.isMatched}
            animationSpeed={getAnimationSpeed()}
            onClick={() => handleCardClick(card.id)}
            tabIndex={0}
            role="button"
            aria-label={`Memory card ${card.isMatched ? `matched ${card.emoji}` : card.isFlipped ? card.emoji : 'face down'}`}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault();
                handleCardClick(card.id);
              }
            }}
            sx={{
              outline: showHint && hintCards.includes(card.id) ? `4px solid ${theme.palette.warning.main}` : undefined,
              animation: showHint && hintCards.includes(card.id) ? 'pulse 1s infinite' : undefined,
            }}
          >
            <CardFront>
              <Typography 
                variant="h3" 
                component="span"
                sx={{ 
                  fontSize: sensoryProfile?.textSize === 'large' ? '3rem' : '2.5rem',
                }}
              >
                {card.isFlipped || card.isMatched ? card.emoji : ''}
              </Typography>
            </CardFront>
            <CardBack>
              <Typography variant="h4" component="span" color="text.secondary">
                ?
              </Typography>
            </CardBack>
          </MemoryCardComponent>
        ))}
      </GameBoard>

      {/* Feedback */}
      {feedback.type && (
        <Fade in={feedback.type !== null}>
          <Alert 
            severity={feedback.type} 
            sx={{ mt: 2 }}
            role="alert"
            aria-live="polite"
          >
            <Typography variant="body1" sx={{ fontWeight: 'bold' }}>
              {feedback.message}
            </Typography>
          </Alert>
        </Fade>
      )}

      {/* Hint Alert */}
      {showHint && (
        <Fade in={showHint}>
          <Alert severity="info" sx={{ mt: 2 }}>
            <Typography variant="body1">
              💡 Look for the glowing cards - they're a matching pair!
            </Typography>
          </Alert>
        </Fade>
      )}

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
          Memory game progress: {matchedPairs} pairs found out of {gameLevel.pairs}. 
          {moves} moves made. 
          {feedback.type && feedback.message}
        </span>
      </Box>
    </GameContainer>
  );
};

export default MemoryGameComponent;