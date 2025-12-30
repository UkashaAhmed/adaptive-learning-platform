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

interface ReasoningGameProps {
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

interface ReasoningPuzzle {
  id: string;
  type: 'pattern' | 'logic' | 'sequence' | 'classification' | 'spatial';
  question: string;
  visual: string[];
  options: string[];
  correctAnswer: number;
  explanation: string;
  hint: string;
  difficulty: number;
}

const GameContainer = styled(Box)(({ theme }) => ({
  width: '100%',
  maxWidth: '900px',
  margin: '0 auto',
  padding: theme.spacing(3),
}));

const PuzzleCard = styled(Card)(({ theme }) => ({
  padding: theme.spacing(4),
  margin: theme.spacing(3, 0),
  borderRadius: theme.spacing(2),
  background: theme.palette.background.paper,
  border: `1px solid ${theme.palette.divider}`,
  transition: 'all 0.3s ease',
  boxShadow: theme.shadows[3],
  '&:hover': {
    boxShadow: theme.shadows[6],
  },
}));

const VisualArea = styled(Box)(({ theme }) => ({
  display: 'flex',
  alignItems: 'center',
  justifyContent: 'center',
  minHeight: '200px',
  backgroundColor: theme.palette.grey[50],
  borderRadius: theme.spacing(2),
  margin: theme.spacing(3, 0),
  padding: theme.spacing(3),
  border: `2px solid ${theme.palette.divider}`,
}));

const PatternElement = styled(Box, {
  shouldForwardProp: (prop) => prop !== 'isHighlighted',
})<{ isHighlighted?: boolean }>(({ theme, isHighlighted }) => ({
  display: 'flex',
  alignItems: 'center',
  justifyContent: 'center',
  width: '60px',
  height: '60px',
  margin: theme.spacing(0.5),
  borderRadius: theme.spacing(1),
  backgroundColor: isHighlighted ? theme.palette.warning.light : theme.palette.background.paper,
  border: `2px solid ${isHighlighted ? theme.palette.warning.main : theme.palette.divider}`,
  fontSize: '2rem',
  fontWeight: 'bold',
  transition: 'all 0.3s ease',
  boxShadow: isHighlighted ? theme.shadows[4] : theme.shadows[1],
}));

const OptionButton = styled(Button, {
  shouldForwardProp: (prop) => !['isSelected', 'isCorrect', 'isIncorrect'].includes(prop as string),
})<{ isSelected?: boolean; isCorrect?: boolean; isIncorrect?: boolean }>(({ theme, isSelected, isCorrect, isIncorrect }) => ({
  width: '100%',
  minHeight: '80px',
  padding: theme.spacing(2),
  margin: theme.spacing(1, 0),
  fontSize: '1.5rem',
  textAlign: 'center',
  borderRadius: theme.spacing(1),
  textTransform: 'none',
  border: '2px solid transparent',
  backgroundColor: isSelected ? theme.palette.primary.light : theme.palette.background.paper,
  color: isSelected ? theme.palette.primary.contrastText : theme.palette.text.primary,
  '&:hover': {
    backgroundColor: isSelected ? theme.palette.primary.main : theme.palette.action.hover,
  },
  ...(isCorrect && {
    backgroundColor: theme.palette.success.light,
    color: theme.palette.success.contrastText,
    border: `2px solid ${theme.palette.success.main}`,
  }),
  ...(isIncorrect && {
    backgroundColor: theme.palette.error.light,
    color: theme.palette.error.contrastText,
    border: `2px solid ${theme.palette.error.main}`,
  }),
}));

export const ReasoningGameComponent: React.FC<ReasoningGameProps> = ({
  activity,
  childId,
  sensoryProfile,
  onComplete,
  onInteraction,
  isPaused,
}) => {
  const theme = useTheme();
  const [currentPuzzle, setCurrentPuzzle] = useState<ReasoningPuzzle | null>(null);
  const [puzzleIndex, setPuzzleIndex] = useState(0);
  const [selectedAnswer, setSelectedAnswer] = useState<number | null>(null);
  const [showResult, setShowResult] = useState(false);
  const [correctAnswers, setCorrectAnswers] = useState(0);
  const [totalPuzzles] = useState(8);
  const [startTime] = useState(new Date());
  const [puzzleStartTime, setPuzzleStartTime] = useState(new Date());
  const [responseTimes, setResponseTimes] = useState<number[]>([]);
  const [hintsUsed, setHintsUsed] = useState(0);
  const [showHint, setShowHint] = useState(false);
  const [attentionScore, setAttentionScore] = useState(1.0);
  const [frustrationLevel, setFrustrationLevel] = useState(0);
  const [consecutiveErrors, setConsecutiveErrors] = useState(0);
  const [highlightedElements, setHighlightedElements] = useState<number[]>([]);
  
  const lastInteractionRef = useRef(new Date());

  // Generate reasoning puzzles based on difficulty
  const generatePuzzle = useCallback((difficulty: string, index: number): ReasoningPuzzle => {
    const puzzleTypes = ['pattern', 'logic', 'sequence', 'classification', 'spatial'];
    const type = puzzleTypes[index % puzzleTypes.length] as ReasoningPuzzle['type'];
    
    const getDifficultyLevel = (diff: string) => {
      switch (diff) {
        case 'VERY_EASY': return 1;
        case 'EASY': return 2;
        case 'NORMAL': return 3;
        case 'HARD': return 4;
        case 'VERY_HARD': return 5;
        default: return 2;
      }
    };

    const difficultyLevel = getDifficultyLevel(difficulty);

    switch (type) {
      case 'pattern':
        return generatePatternPuzzle(difficultyLevel, index);
      case 'logic':
        return generateLogicPuzzle(difficultyLevel, index);
      case 'sequence':
        return generateSequencePuzzle(difficultyLevel, index);
      case 'classification':
        return generateClassificationPuzzle(difficultyLevel, index);
      case 'spatial':
        return generateSpatialPuzzle(difficultyLevel, index);
      default:
        return generatePatternPuzzle(difficultyLevel, index);
    }
  }, []);

  // Generate pattern recognition puzzles
  const generatePatternPuzzle = (difficulty: number, index: number): ReasoningPuzzle => {
    const shapes = ['🔴', '🔵', '🟡', '🟢', '🟣', '🟠'];
    const patterns = [
      ['🔴', '🔵', '🔴', '🔵', '?'],
      ['🟡', '🟡', '🔵', '🔵', '?'],
      ['🔴', '🔵', '🟡', '🔴', '🔵', '?'],
      ['🟢', '🟢', '🟣', '🟢', '🟢', '?'],
    ];
    
    const selectedPattern = patterns[index % patterns.length];
    const correctAnswer = selectedPattern[selectedPattern.length - 2]; // Second to last element
    
    const options = [correctAnswer, ...shapes.filter(s => s !== correctAnswer).slice(0, 3)];
    const shuffledOptions = options.sort(() => Math.random() - 0.5);
    const correctIndex = shuffledOptions.indexOf(correctAnswer);

    return {
      id: `pattern-${index}`,
      type: 'pattern',
      question: 'What comes next in this pattern?',
      visual: selectedPattern,
      options: shuffledOptions,
      correctAnswer: correctIndex,
      explanation: `The pattern repeats: ${selectedPattern.slice(0, -1).join(' → ')}`,
      hint: 'Look for what repeats in the sequence!',
      difficulty,
    };
  };

  // Generate logic puzzles
  const generateLogicPuzzle = (difficulty: number, index: number): ReasoningPuzzle => {
    const logicPuzzles = [
      {
        question: 'If all cats have tails, and Fluffy is a cat, what can we say about Fluffy?',
        visual: ['🐱', '→', '🐾'],
        options: ['Fluffy has a tail', 'Fluffy is orange', 'Fluffy likes fish', 'Fluffy is small'],
        correctAnswer: 0,
        explanation: 'Since all cats have tails and Fluffy is a cat, Fluffy must have a tail.',
        hint: 'What do ALL cats have?',
      },
      {
        question: 'Sarah is taller than Mike. Mike is taller than Emma. Who is the tallest?',
        visual: ['👧', '>', '👦', '>', '👧'],
        options: ['Sarah', 'Mike', 'Emma', 'They are all the same height'],
        correctAnswer: 0,
        explanation: 'Sarah > Mike > Emma, so Sarah is the tallest.',
        hint: 'Compare the heights step by step!',
      },
    ];

    const puzzle = logicPuzzles[index % logicPuzzles.length];
    return {
      id: `logic-${index}`,
      type: 'logic',
      ...puzzle,
      difficulty,
    };
  };

  // Generate sequence puzzles
  const generateSequencePuzzle = (difficulty: number, index: number): ReasoningPuzzle => {
    const sequences = [
      {
        question: 'What number comes next?',
        visual: ['2', '4', '6', '8', '?'],
        options: ['9', '10', '11', '12'],
        correctAnswer: 1,
        explanation: 'The sequence increases by 2 each time: 2, 4, 6, 8, 10',
        hint: 'What number is added each time?',
      },
      {
        question: 'Complete the sequence:',
        visual: ['🌙', '⭐', '🌙', '⭐', '?'],
        options: ['🌙', '⭐', '☀️', '🌍'],
        correctAnswer: 0,
        explanation: 'The pattern alternates: moon, star, moon, star, moon',
        hint: 'What comes after star?',
      },
    ];

    const sequence = sequences[index % sequences.length];
    return {
      id: `sequence-${index}`,
      type: 'sequence',
      ...sequence,
      difficulty,
    };
  };

  // Generate classification puzzles
  const generateClassificationPuzzle = (difficulty: number, index: number): ReasoningPuzzle => {
    const classifications = [
      {
        question: 'Which one doesn\'t belong?',
        visual: ['🍎', '🍌', '🥕', '🍇'],
        options: ['🍎 Apple', '🍌 Banana', '🥕 Carrot', '🍇 Grapes'],
        correctAnswer: 2,
        explanation: 'Carrot is a vegetable, while the others are fruits.',
        hint: 'Think about what category each item belongs to!',
      },
      {
        question: 'Which animal is different?',
        visual: ['🐶', '🐱', '🐭', '🐠'],
        options: ['🐶 Dog', '🐱 Cat', '🐭 Mouse', '🐠 Fish'],
        correctAnswer: 3,
        explanation: 'Fish lives in water, while the others live on land.',
        hint: 'Where does each animal live?',
      },
    ];

    const classification = classifications[index % classifications.length];
    return {
      id: `classification-${index}`,
      type: 'classification',
      ...classification,
      difficulty,
    };
  };

  // Generate spatial reasoning puzzles
  const generateSpatialPuzzle = (difficulty: number, index: number): ReasoningPuzzle => {
    const spatialPuzzles = [
      {
        question: 'Which shape would complete the puzzle?',
        visual: ['⬜', '⬛', '⬜', '?'],
        options: ['⬛', '⬜', '🔴', '🔵'],
        correctAnswer: 0,
        explanation: 'The pattern alternates between white and black squares.',
        hint: 'Look at the pattern of colors!',
      },
      {
        question: 'What comes next in this spatial sequence?',
        visual: ['◀️', '🔼', '▶️', '?'],
        options: ['🔽', '◀️', '🔼', '▶️'],
        correctAnswer: 0,
        explanation: 'The arrows rotate clockwise: left, up, right, down.',
        hint: 'Which direction are the arrows pointing?',
      },
    ];

    const spatial = spatialPuzzles[index % spatialPuzzles.length];
    return {
      id: `spatial-${index}`,
      type: 'spatial',
      ...spatial,
      difficulty,
    };
  };

  // Initialize first puzzle
  useEffect(() => {
    if (!currentPuzzle && !isPaused) {
      const puzzle = generatePuzzle(activity.difficulty, puzzleIndex);
      setCurrentPuzzle(puzzle);
      setPuzzleStartTime(new Date());
      onInteraction('puzzle_started', { 
        type: puzzle.type, 
        question: puzzle.question,
        difficulty: activity.difficulty 
      });
    }
  }, [currentPuzzle, isPaused, activity.difficulty, puzzleIndex, generatePuzzle, onInteraction]);

  // Monitor attention
  useEffect(() => {
    const attentionTimer = setInterval(() => {
      const timeSinceLastInteraction = new Date().getTime() - lastInteractionRef.current.getTime();
      
      if (timeSinceLastInteraction > 20000) { // 20 seconds of inactivity
        setAttentionScore(prev => Math.max(0.1, prev - 0.1));
        onInteraction('attention_decrease', { timeSinceLastInteraction });
      }
    }, 5000);

    return () => clearInterval(attentionTimer);
  }, [onInteraction]);

  // Handle answer selection
  const handleAnswerSelect = (answerIndex: number) => {
    setSelectedAnswer(answerIndex);
    lastInteractionRef.current = new Date();
    onInteraction('answer_selected', { answerIndex, puzzleType: currentPuzzle?.type });
  };

  // Handle answer submission
  const handleSubmitAnswer = useCallback(() => {
    if (!currentPuzzle || selectedAnswer === null || isPaused) return;

    const responseTime = new Date().getTime() - puzzleStartTime.getTime();
    const isCorrect = selectedAnswer === currentPuzzle.correctAnswer;
    
    setResponseTimes(prev => [...prev, responseTime]);
    setShowResult(true);

    if (isCorrect) {
      setCorrectAnswers(prev => prev + 1);
      setConsecutiveErrors(0);
      setAttentionScore(prev => Math.min(1.0, prev + 0.1));
      onInteraction('correct_answer', { 
        puzzleId: currentPuzzle.id,
        puzzleType: currentPuzzle.type,
        responseTime 
      });
    } else {
      setConsecutiveErrors(prev => prev + 1);
      setFrustrationLevel(prev => Math.min(1.0, prev + 0.15));
      onInteraction('incorrect_answer', { 
        puzzleId: currentPuzzle.id,
        selectedAnswer,
        correctAnswer: currentPuzzle.correctAnswer,
        responseTime 
      });
    }

    // Move to next puzzle or complete activity
    setTimeout(() => {
      setShowResult(false);
      setSelectedAnswer(null);
      setShowHint(false);
      setHighlightedElements([]);
      
      if (puzzleIndex + 1 >= totalPuzzles) {
        // Activity completed
        const performance: ActivityPerformance = {
          accuracy: correctAnswers / totalPuzzles,
          responseTime: responseTimes.reduce((a, b) => a + b, 0) / responseTimes.length,
          attentionLevel: attentionScore,
          frustrationLevel,
          completionTime: new Date().getTime() - startTime.getTime(),
          hintsUsed,
        };
        onComplete(performance);
      } else {
        setPuzzleIndex(prev => prev + 1);
        const nextPuzzle = generatePuzzle(activity.difficulty, puzzleIndex + 1);
        setCurrentPuzzle(nextPuzzle);
        setPuzzleStartTime(new Date());
      }
    }, 3000);
  }, [currentPuzzle, selectedAnswer, isPaused, puzzleStartTime, puzzleIndex, totalPuzzles, correctAnswers, responseTimes, attentionScore, frustrationLevel, startTime, hintsUsed, onComplete, onInteraction, generatePuzzle, activity.difficulty]);

  // Handle hint request
  const handleHint = () => {
    if (!currentPuzzle) return;
    
    setHintsUsed(prev => prev + 1);
    setShowHint(true);
    
    // Highlight relevant elements for pattern puzzles
    if (currentPuzzle.type === 'pattern' && currentPuzzle.visual.length > 2) {
      const patternLength = Math.floor(currentPuzzle.visual.length / 2);
      setHighlightedElements(Array.from({ length: patternLength }, (_, i) => i));
    }
    
    onInteraction('hint_requested', { puzzleType: currentPuzzle.type });
  };

  if (isPaused) {
    return (
      <Box textAlign="center">
        <Typography variant="h6" gutterBottom>
          Reasoning Game Paused
        </Typography>
        <Typography variant="body1" color="text.secondary">
          Resume when you're ready to continue solving puzzles!
        </Typography>
      </Box>
    );
  }

  if (!currentPuzzle) {
    return (
      <Box textAlign="center">
        <Typography variant="h6">Loading reasoning puzzle...</Typography>
      </Box>
    );
  }

  const progress = (puzzleIndex / totalPuzzles) * 100;

  return (
    <GameContainer>
      <Typography variant="h4" component="h2" textAlign="center" gutterBottom>
        {activity.title}
      </Typography>

      {/* Progress */}
      <Box mb={3}>
        <Box display="flex" justifyContent="space-between" alignItems="center" mb={1}>
          <Typography variant="body1">
            Puzzle {puzzleIndex + 1} of {totalPuzzles}
          </Typography>
          <Typography variant="body1">
            Score: {correctAnswers}/{puzzleIndex}
          </Typography>
          <Typography variant="body1">
            Type: {currentPuzzle.type.charAt(0).toUpperCase() + currentPuzzle.type.slice(1)}
          </Typography>
        </Box>
        <LinearProgress 
          variant="determinate" 
          value={progress} 
          sx={{ height: 8, borderRadius: 4 }}
        />
      </Box>

      {/* Current Puzzle */}
      <PuzzleCard>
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
            {currentPuzzle.question}
          </Typography>

          {/* Visual Area */}
          <VisualArea>
            <Box display="flex" alignItems="center" flexWrap="wrap" justifyContent="center">
              {currentPuzzle.visual.map((element, index) => (
                <PatternElement 
                  key={index}
                  isHighlighted={highlightedElements.includes(index)}
                >
                  {element}
                </PatternElement>
              ))}
            </Box>
          </VisualArea>

          {/* Answer Options */}
          <Grid container spacing={2} sx={{ mt: 2 }}>
            {currentPuzzle.options.map((option, index) => {
              const isSelected = selectedAnswer === index;
              const showingResults = showResult;
              const isCorrect = showingResults && index === currentPuzzle.correctAnswer;
              const isIncorrect = showingResults && isSelected && index !== currentPuzzle.correctAnswer;

              return (
                <Grid item xs={12} sm={6} key={index}>
                  <OptionButton
                    onClick={() => handleAnswerSelect(index)}
                    disabled={showingResults}
                    isSelected={isSelected && !showingResults}
                    isCorrect={isCorrect}
                    isIncorrect={isIncorrect}
                  >
                    {String.fromCharCode(65 + index)}. {option}
                  </OptionButton>
                </Grid>
              );
            })}
          </Grid>

          {/* Action Buttons */}
          <Box display="flex" justifyContent="center" gap={2} mt={3}>
            <Button
              variant="outlined"
              onClick={handleHint}
              disabled={showHint || showResult}
            >
              💡 Hint
            </Button>
            <Button
              variant="contained"
              onClick={handleSubmitAnswer}
              disabled={selectedAnswer === null || showResult}
              sx={{ fontSize: '1.1rem', px: 3 }}
            >
              Submit Answer
            </Button>
          </Box>

          {/* Hint Display */}
          {showHint && (
            <Fade in={showHint}>
              <Alert severity="info" sx={{ mt: 2 }}>
                <Typography variant="body1">
                  💡 {currentPuzzle.hint}
                </Typography>
              </Alert>
            </Fade>
          )}

          {/* Result Feedback */}
          {showResult && (
            <Fade in={showResult}>
              <Alert 
                severity={selectedAnswer === currentPuzzle.correctAnswer ? 'success' : 'error'} 
                sx={{ mt: 2 }}
              >
                <Typography variant="body1" sx={{ fontWeight: 'bold' }}>
                  {selectedAnswer === currentPuzzle.correctAnswer
                    ? '🎉 Excellent reasoning! You got it right!'
                    : `Not quite right. ${currentPuzzle.explanation}`
                  }
                </Typography>
              </Alert>
            </Fade>
          )}
        </CardContent>
      </PuzzleCard>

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
          Reasoning puzzle {puzzleIndex + 1} of {totalPuzzles}. 
          Type: {currentPuzzle.type}. 
          Current score: {correctAnswers} correct.
          {showResult && selectedAnswer !== null && (
            selectedAnswer === currentPuzzle.correctAnswer 
              ? ' Correct answer!' 
              : ` Incorrect. ${currentPuzzle.explanation}`
          )}
        </span>
      </Box>
    </GameContainer>
  );
};

export default ReasoningGameComponent;