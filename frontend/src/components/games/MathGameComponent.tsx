import React, { useState, useEffect, useCallback, useRef } from 'react';
import {
  Box,
  Typography,
  Button,
  TextField,
  Grid,
  Card,
  CardContent,
  LinearProgress,
  Fade,
  Alert,
  useTheme,
} from '@mui/material';
import { styled } from '@mui/material/styles';

interface MathGameProps {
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

interface MathProblem {
  id: string;
  question: string;
  answer: number;
  operation: '+' | '-' | '×' | '÷';
  operands: number[];
  difficulty: number;
  visualAid?: string;
}

const GameContainer = styled(Box)(({ theme }) => ({
  width: '100%',
  maxWidth: '800px',
  margin: '0 auto',
  padding: theme.spacing(2),
}));

const ProblemCard = styled(Card)(({ theme }) => ({
  padding: theme.spacing(3),
  margin: theme.spacing(2, 0),
  borderRadius: theme.spacing(2),
  background: 'linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%)',
  border: '2px solid transparent',
  transition: 'all 0.3s ease',
  '&:focus-within': {
    border: `2px solid ${theme.palette.primary.main}`,
    boxShadow: `0 0 0 4px ${theme.palette.primary.main}20`,
  },
}));

const AnswerInput = styled(TextField)(({ theme }) => ({
  '& .MuiOutlinedInput-root': {
    fontSize: '2rem',
    fontWeight: 'bold',
    textAlign: 'center',
    '& input': {
      textAlign: 'center',
      padding: theme.spacing(2),
    },
    '&:focus-within': {
      '& fieldset': {
        borderWidth: '3px',
      },
    },
  },
}));

const VisualAid = styled(Box)(({ theme }) => ({
  display: 'flex',
  flexWrap: 'wrap',
  justifyContent: 'center',
  gap: theme.spacing(1),
  margin: theme.spacing(2, 0),
  minHeight: '60px',
}));

const CountingDot = styled(Box)<{ color?: string }>(({ theme, color = '#2196f3' }) => ({
  width: '20px',
  height: '20px',
  borderRadius: '50%',
  backgroundColor: color,
  border: `2px solid ${theme.palette.common.white}`,
  boxShadow: '0 2px 4px rgba(0,0,0,0.2)',
  transition: 'transform 0.2s ease',
  '&:hover': {
    transform: 'scale(1.1)',
  },
}));

export const MathGameComponent: React.FC<MathGameProps> = ({
  activity,
  childId,
  sensoryProfile,
  onComplete,
  onInteraction,
  isPaused,
}) => {
  const theme = useTheme();
  const [currentProblem, setCurrentProblem] = useState<MathProblem | null>(null);
  const [userAnswer, setUserAnswer] = useState('');
  const [problemIndex, setProblemIndex] = useState(0);
  const [correctAnswers, setCorrectAnswers] = useState(0);
  const [totalProblems] = useState(10);
  const [startTime] = useState(new Date());
  const [problemStartTime, setProblemStartTime] = useState(new Date());
  const [responseTimes, setResponseTimes] = useState<number[]>([]);
  const [hintsUsed, setHintsUsed] = useState(0);
  const [showHint, setShowHint] = useState(false);
  const [feedback, setFeedback] = useState<{ type: 'success' | 'error' | null; message: string }>({ type: null, message: '' });
  const [attentionScore, setAttentionScore] = useState(1.0);
  const [frustrationLevel, setFrustrationLevel] = useState(0);
  const [consecutiveErrors, setConsecutiveErrors] = useState(0);
  
  const inputRef = useRef<HTMLInputElement>(null);
  const lastInteractionRef = useRef(new Date());

  // Generate math problems based on difficulty
  const generateProblem = useCallback((difficulty: string, index: number): MathProblem => {
    const getDifficultyRange = (diff: string) => {
      switch (diff) {
        case 'VERY_EASY': return { min: 1, max: 5, operations: ['+'] };
        case 'EASY': return { min: 1, max: 10, operations: ['+', '-'] };
        case 'NORMAL': return { min: 1, max: 20, operations: ['+', '-', '×'] };
        case 'HARD': return { min: 1, max: 50, operations: ['+', '-', '×', '÷'] };
        case 'VERY_HARD': return { min: 1, max: 100, operations: ['+', '-', '×', '÷'] };
        default: return { min: 1, max: 10, operations: ['+', '-'] };
      }
    };

    const range = getDifficultyRange(difficulty);
    const operation = range.operations[Math.floor(Math.random() * range.operations.length)] as '+' | '-' | '×' | '÷';
    
    let operand1: number, operand2: number, answer: number;
    
    switch (operation) {
      case '+':
        operand1 = Math.floor(Math.random() * range.max) + range.min;
        operand2 = Math.floor(Math.random() * range.max) + range.min;
        answer = operand1 + operand2;
        break;
      case '-':
        operand1 = Math.floor(Math.random() * range.max) + range.min + 5;
        operand2 = Math.floor(Math.random() * Math.min(operand1, range.max)) + range.min;
        answer = operand1 - operand2;
        break;
      case '×':
        operand1 = Math.floor(Math.random() * Math.min(range.max / 2, 12)) + 1;
        operand2 = Math.floor(Math.random() * Math.min(range.max / 2, 12)) + 1;
        answer = operand1 * operand2;
        break;
      case '÷':
        answer = Math.floor(Math.random() * Math.min(range.max / 2, 12)) + 1;
        operand2 = Math.floor(Math.random() * Math.min(range.max / 2, 12)) + 1;
        operand1 = answer * operand2;
        break;
      default:
        operand1 = 1;
        operand2 = 1;
        answer = 2;
    }

    return {
      id: `math-${index}`,
      question: `${operand1} ${operation} ${operand2} = ?`,
      answer,
      operation,
      operands: [operand1, operand2],
      difficulty: range.max,
      visualAid: (operation === '+' || operation === '-') && operand1 <= 20 && operand2 <= 20 ? 'dots' : undefined,
    };
  }, []);

  // Initialize first problem
  useEffect(() => {
    if (!currentProblem && !isPaused) {
      const problem = generateProblem(activity.difficulty, problemIndex);
      setCurrentProblem(problem);
      setProblemStartTime(new Date());
      onInteraction('problem_generated', { problem: problem.question });
    }
  }, [currentProblem, isPaused, activity.difficulty, problemIndex, generateProblem, onInteraction]);

  // Monitor attention based on interaction timing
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

  // Handle answer submission
  const handleSubmitAnswer = useCallback(() => {
    if (!currentProblem || userAnswer.trim() === '' || isPaused) return;

    const responseTime = new Date().getTime() - problemStartTime.getTime();
    const isCorrect = parseInt(userAnswer) === currentProblem.answer;
    
    setResponseTimes(prev => [...prev, responseTime]);
    lastInteractionRef.current = new Date();

    if (isCorrect) {
      setCorrectAnswers(prev => prev + 1);
      setConsecutiveErrors(0);
      setFeedback({ type: 'success', message: '🎉 Correct! Great job!' });
      setAttentionScore(prev => Math.min(1.0, prev + 0.1));
      onInteraction('correct_answer', { 
        problem: currentProblem.question, 
        answer: userAnswer, 
        responseTime 
      });
    } else {
      setConsecutiveErrors(prev => prev + 1);
      setFrustrationLevel(prev => Math.min(1.0, prev + 0.2));
      setFeedback({ 
        type: 'error', 
        message: `Not quite right. The answer is ${currentProblem.answer}. Keep trying!` 
      });
      onInteraction('incorrect_answer', { 
        problem: currentProblem.question, 
        userAnswer, 
        correctAnswer: currentProblem.answer, 
        responseTime 
      });
    }

    // Move to next problem or complete activity
    setTimeout(() => {
      setFeedback({ type: null, message: '' });
      setUserAnswer('');
      setShowHint(false);
      
      if (problemIndex + 1 >= totalProblems) {
        // Activity completed
        const performance: ActivityPerformance = {
          accuracy: correctAnswers / totalProblems,
          responseTime: responseTimes.reduce((a, b) => a + b, 0) / responseTimes.length,
          attentionLevel: attentionScore,
          frustrationLevel,
          completionTime: new Date().getTime() - startTime.getTime(),
          hintsUsed,
        };
        onComplete(performance);
      } else {
        setProblemIndex(prev => prev + 1);
        const nextProblem = generateProblem(activity.difficulty, problemIndex + 1);
        setCurrentProblem(nextProblem);
        setProblemStartTime(new Date());
      }
    }, 2000);
  }, [currentProblem, userAnswer, isPaused, problemStartTime, problemIndex, totalProblems, correctAnswers, responseTimes, attentionScore, frustrationLevel, startTime, hintsUsed, onComplete, onInteraction, generateProblem, activity.difficulty]);

  // Handle hint request
  const handleHint = () => {
    if (!currentProblem) return;
    
    setHintsUsed(prev => prev + 1);
    setShowHint(true);
    onInteraction('hint_requested', { problem: currentProblem.question });
  };

  // Generate visual aid for counting
  const renderVisualAid = () => {
    if (!currentProblem?.visualAid || currentProblem.visualAid !== 'dots') return null;

    const [operand1, operand2] = currentProblem.operands;
    const operation = currentProblem.operation;

    if (operation === '+') {
      return (
        <VisualAid>
          <Box>
            <Typography variant="body2" gutterBottom>First number:</Typography>
            <Box display="flex" flexWrap="wrap" gap={0.5} mb={1}>
              {Array.from({ length: operand1 }, (_, i) => (
                <CountingDot key={`first-${i}`} color="#2196f3" />
              ))}
            </Box>
          </Box>
          <Box>
            <Typography variant="body2" gutterBottom>Second number:</Typography>
            <Box display="flex" flexWrap="wrap" gap={0.5}>
              {Array.from({ length: operand2 }, (_, i) => (
                <CountingDot key={`second-${i}`} color="#4caf50" />
              ))}
            </Box>
          </Box>
        </VisualAid>
      );
    }

    if (operation === '-') {
      return (
        <VisualAid>
          <Box>
            <Typography variant="body2" gutterBottom>Start with {operand1} dots:</Typography>
            <Box display="flex" flexWrap="wrap" gap={0.5}>
              {Array.from({ length: operand1 }, (_, i) => (
                <CountingDot 
                  key={`subtract-${i}`} 
                  color={i < operand2 ? "#f44336" : "#2196f3"}
                  style={{ 
                    opacity: i < operand2 ? 0.3 : 1,
                    textDecoration: i < operand2 ? 'line-through' : 'none'
                  }}
                />
              ))}
            </Box>
            <Typography variant="body2" sx={{ mt: 1 }}>
              Cross out {operand2} dots
            </Typography>
          </Box>
        </VisualAid>
      );
    }

    return null;
  };

  // Handle keyboard input
  const handleKeyPress = (event: React.KeyboardEvent) => {
    if (event.key === 'Enter') {
      handleSubmitAnswer();
    }
  };

  if (isPaused) {
    return (
      <Box textAlign="center">
        <Typography variant="h6" gutterBottom>
          Math Game Paused
        </Typography>
        <Typography variant="body1" color="text.secondary">
          Resume when you're ready to continue solving problems!
        </Typography>
      </Box>
    );
  }

  return (
    <GameContainer>
      <Typography variant="h4" component="h2" textAlign="center" gutterBottom>
        {activity.title}
      </Typography>

      {/* Progress */}
      <Box mb={3}>
        <Box display="flex" justifyContent="space-between" alignItems="center" mb={1}>
          <Typography variant="body1">
            Problem {problemIndex + 1} of {totalProblems}
          </Typography>
          <Typography variant="body1">
            Score: {correctAnswers}/{problemIndex + (feedback.type === 'success' ? 1 : 0)}
          </Typography>
        </Box>
        <LinearProgress 
          variant="determinate" 
          value={(problemIndex / totalProblems) * 100} 
          sx={{ height: 8, borderRadius: 4 }}
        />
      </Box>

      {/* Current Problem */}
      {currentProblem && (
        <ProblemCard>
          <CardContent>
            <Typography 
              variant="h3" 
              component="h3" 
              textAlign="center" 
              gutterBottom
              sx={{ 
                fontWeight: 'bold',
                color: theme.palette.primary.main,
                fontSize: sensoryProfile?.textSize === 'large' ? '3.5rem' : '3rem',
              }}
            >
              {currentProblem.question}
            </Typography>

            {/* Visual Aid */}
            {renderVisualAid()}

            {/* Answer Input */}
            <Box display="flex" justifyContent="center" alignItems="center" gap={2} mt={3}>
              <AnswerInput
                ref={inputRef}
                value={userAnswer}
                onChange={(e) => {
                  setUserAnswer(e.target.value);
                  lastInteractionRef.current = new Date();
                }}
                onKeyPress={handleKeyPress}
                placeholder="?"
                type="number"
                variant="outlined"
                disabled={feedback.type !== null}
                inputProps={{
                  'aria-label': 'Enter your answer',
                  style: { fontSize: '2rem', fontWeight: 'bold' },
                }}
              />
              <Button
                variant="contained"
                size="large"
                onClick={handleSubmitAnswer}
                disabled={userAnswer.trim() === '' || feedback.type !== null}
                sx={{ 
                  minHeight: '56px',
                  fontSize: '1.2rem',
                  px: 3,
                }}
              >
                Submit
              </Button>
            </Box>

            {/* Hint Button */}
            <Box textAlign="center" mt={2}>
              <Button
                variant="outlined"
                onClick={handleHint}
                disabled={showHint || feedback.type !== null}
                sx={{ mr: 1 }}
              >
                💡 Need a Hint?
              </Button>
            </Box>

            {/* Hint Display */}
            {showHint && (
              <Fade in={showHint}>
                <Alert severity="info" sx={{ mt: 2 }}>
                  <Typography variant="body1">
                    {currentProblem.operation === '+' && "Try counting all the dots together!"}
                    {currentProblem.operation === '-' && "Count how many dots are left after crossing out!"}
                    {currentProblem.operation === '×' && `Think of ${currentProblem.operands[0]} groups of ${currentProblem.operands[1]}`}
                    {currentProblem.operation === '÷' && `How many groups of ${currentProblem.operands[1]} fit into ${currentProblem.operands[0]}?`}
                  </Typography>
                </Alert>
              </Fade>
            )}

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
          </CardContent>
        </ProblemCard>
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
        {currentProblem && (
          <span>
            Math problem: {currentProblem.question}. 
            Problem {problemIndex + 1} of {totalProblems}.
            Current score: {correctAnswers} correct.
          </span>
        )}
        {feedback.type && (
          <span>{feedback.message}</span>
        )}
      </Box>
    </GameContainer>
  );
};

export default MathGameComponent;