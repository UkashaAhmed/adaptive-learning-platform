import React, { useState, useEffect, useCallback, useRef } from 'react';
import {
  Box,
  Container,
  Paper,
  Typography,
  Button,
  CircularProgress,
  Alert,
  Fade,
  useTheme,
  LinearProgress,
  Chip,
} from '@mui/material';
import { styled } from '@mui/material/styles';
import { SensoryControlPanel } from '../SensoryControlPanel/SensoryControlPanel';
import { LearningModuleRenderer } from '../LearningModuleRenderer/LearningModuleRenderer';
import { GameSelection } from '../GameSelection/GameSelection';
import { useKeyboardNavigation } from '../../hooks/useKeyboardNavigation';
import { useSensoryProfile } from '../../hooks/useSensoryProfile';
import axios from 'axios';

interface AdaptiveLearningInterfaceProps {
  childId: number;
  onInteraction?: (interaction: InteractionEvent) => void;
  className?: string;
}

interface InteractionEvent {
  type: 'click' | 'pause' | 'rapid_tapping' | 'correct_answer' | 'incorrect_answer' | 'timeout';
  timestamp: Date;
  duration?: number;
  accuracy?: number;
  responseTime?: number;
  context: Record<string, any>;
}

interface LearningContent {
  id: string;
  title: string;
  type: 'game' | 'exercise' | 'story' | 'puzzle';
  difficulty: number;
  subject?: string;
  content: any;
  adaptationRules?: {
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

const StyledContainer = styled(Container)(({ theme }) => ({
  padding: theme.spacing(2),
  minHeight: '100vh',
  display: 'flex',
  flexDirection: 'column',
  position: 'relative',
  paddingTop: theme.spacing(1), // Add some top padding to account for navbar
}));

export const AdaptiveLearningInterface: React.FC<AdaptiveLearningInterfaceProps> = ({
  childId,
  onInteraction,
}) => {
  const [showGameSelection, setShowGameSelection] = useState(true);
  const [selectedGameId, setSelectedGameId] = useState<string | null>(null);
  const [currentContent, setCurrentContent] = useState<LearningContent | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [gameStarted, setGameStarted] = useState(false);
  const [currentQuestion, setCurrentQuestion] = useState(0);
  const [score, setScore] = useState(0);
  const [selectedAnswer, setSelectedAnswer] = useState<string | null>(null);
  const [showResult, setShowResult] = useState(false);
  
  const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8081';
  
  console.log('AdaptiveLearningInterface rendering with childId:', childId);
  console.log('showGameSelection:', showGameSelection, 'selectedGameId:', selectedGameId);
  
  // Game questions for different subjects
  const getGameQuestions = (gameId: string) => {
    const questionSets: Record<string, any[]> = {
      'math-basics-1': [
        {
          question: "What is 5 + 3?",
          options: ["6", "7", "8", "9"],
          correct: "8",
          explanation: "5 + 3 = 8"
        },
        {
          question: "What is 10 - 4?",
          options: ["5", "6", "7", "8"],
          correct: "6",
          explanation: "10 - 4 = 6"
        },
        {
          question: "What is 2 × 4?",
          options: ["6", "7", "8", "9"],
          correct: "8",
          explanation: "2 × 4 = 8"
        }
      ],
      'reading-adventure-1': [
        {
          question: "What is the opposite of 'hot'?",
          options: ["warm", "cold", "cool", "freezing"],
          correct: "cold",
          explanation: "Cold is the opposite of hot"
        },
        {
          question: "Which word rhymes with 'cat'?",
          options: ["dog", "hat", "car", "sun"],
          correct: "hat",
          explanation: "Hat rhymes with cat"
        },
        {
          question: "What comes after 'A' in the alphabet?",
          options: ["B", "C", "D", "E"],
          correct: "B",
          explanation: "B comes after A in the alphabet"
        }
      ],
      'memory-challenge-1': [
        {
          question: "Remember this sequence: 🍎🍌🍊. What was the second item?",
          options: ["🍎", "🍌", "🍊", "🍇"],
          correct: "🍌",
          explanation: "The sequence was 🍎🍌🍊, so 🍌 was second"
        },
        {
          question: "I showed you: RED, BLUE, GREEN. What was the first color?",
          options: ["RED", "BLUE", "GREEN", "YELLOW"],
          correct: "RED",
          explanation: "RED was the first color in the sequence"
        },
        {
          question: "Remember: 2, 4, 6. What number came last?",
          options: ["2", "4", "6", "8"],
          correct: "6",
          explanation: "The sequence was 2, 4, 6, so 6 came last"
        }
      ],
      'reasoning-puzzles-1': [
        {
          question: "If all cats have tails, and Fluffy is a cat, then Fluffy has a:",
          options: ["tail", "wing", "fin", "horn"],
          correct: "tail",
          explanation: "Since all cats have tails and Fluffy is a cat, Fluffy has a tail"
        },
        {
          question: "What comes next in this pattern: ⭐⭐🌙⭐⭐🌙⭐⭐?",
          options: ["⭐", "🌙", "☀️", "🌟"],
          correct: "🌙",
          explanation: "The pattern is ⭐⭐🌙, so 🌙 comes next"
        },
        {
          question: "If it's raining, you need an:",
          options: ["umbrella", "sunglasses", "shorts", "ice cream"],
          correct: "umbrella",
          explanation: "You need an umbrella when it's raining"
        }
      ],
      'social-skills-1': [
        {
          question: "When you meet someone new, what should you do?",
          options: ["ignore them", "say hello", "run away", "be rude"],
          correct: "say hello",
          explanation: "Saying hello is a polite way to greet someone new"
        },
        {
          question: "If someone is sad, what should you do?",
          options: ["laugh at them", "ignore them", "ask if they're okay", "make fun of them"],
          correct: "ask if they're okay",
          explanation: "Asking if someone is okay shows you care about their feelings"
        },
        {
          question: "What do you say when someone helps you?",
          options: ["nothing", "thank you", "go away", "that's wrong"],
          correct: "thank you",
          explanation: "Saying thank you shows appreciation when someone helps you"
        }
      ],
      'emotional-regulation-1': [
        {
          question: "When you feel angry, what's a good thing to do?",
          options: ["hit someone", "take deep breaths", "scream loudly", "break things"],
          correct: "take deep breaths",
          explanation: "Taking deep breaths helps you calm down when angry"
        },
        {
          question: "How can you tell if someone is happy?",
          options: ["they're crying", "they're smiling", "they're frowning", "they're sleeping"],
          correct: "they're smiling",
          explanation: "Smiling is a common sign that someone is happy"
        },
        {
          question: "What should you do when you feel scared?",
          options: ["hide forever", "talk to someone you trust", "pretend nothing happened", "get angry"],
          correct: "talk to someone you trust",
          explanation: "Talking to someone you trust can help when you feel scared"
        }
      ]
    };
    
    return questionSets[gameId] || [];
  };
  
  // Load specific game content
  const loadGameContent = async (gameId: string) => {
    try {
      console.log('Loading game content for:', gameId);
      setIsLoading(true);
      setError(null);
      const response = await axios.get(`${API_BASE_URL}/api/content/module/${gameId}`);
      const gameContent = response.data as LearningContent;
      console.log('Loaded game content:', gameContent);
      setCurrentContent(gameContent);
    } catch (err) {
      console.error('Failed to load game content:', err);
      setError('Failed to load selected game. Please try again.');
    } finally {
      setIsLoading(false);
    }
  };
  
  const handleGameSelect = (gameId: string) => {
    console.log('Game selected:', gameId);
    setSelectedGameId(gameId);
    setShowGameSelection(false);
    loadGameContent(gameId);
  };
  
  const handleBackToGameSelection = () => {
    console.log('Back to game selection');
    setShowGameSelection(true);
    setCurrentContent(null);
    setSelectedGameId(null);
    setGameStarted(false);
    setCurrentQuestion(0);
    setScore(0);
    setSelectedAnswer(null);
    setShowResult(false);
  };
  
  const startGame = () => {
    setGameStarted(true);
    setCurrentQuestion(0);
    setScore(0);
    setSelectedAnswer(null);
    setShowResult(false);
  };
  
  const handleAnswerSelect = (answer: string) => {
    setSelectedAnswer(answer);
  };
  
  const submitAnswer = () => {
    if (!selectedAnswer || !selectedGameId) return;
    
    const questions = getGameQuestions(selectedGameId);
    const currentQ = questions[currentQuestion];
    
    if (selectedAnswer === currentQ.correct) {
      setScore(score + 1);
      onInteraction?.({
        type: 'correct_answer',
        timestamp: new Date(),
        context: { 
          gameId: selectedGameId, 
          question: currentQuestion,
          answer: selectedAnswer,
          correct: true
        }
      });
    } else {
      onInteraction?.({
        type: 'incorrect_answer',
        timestamp: new Date(),
        context: { 
          gameId: selectedGameId, 
          question: currentQuestion,
          answer: selectedAnswer,
          correct: false
        }
      });
    }
    
    setShowResult(true);
    
    setTimeout(() => {
      if (currentQuestion < questions.length - 1) {
        setCurrentQuestion(currentQuestion + 1);
        setSelectedAnswer(null);
        setShowResult(false);
      } else {
        // Game completed
        alert(`Game completed! Your score: ${selectedAnswer === currentQ.correct ? score + 1 : score}/${questions.length}`);
        setTimeout(() => {
          handleBackToGameSelection();
        }, 2000);
      }
    }, 2000);
  };
  
  const questions = selectedGameId ? getGameQuestions(selectedGameId) : [];
  const currentQ = questions[currentQuestion];
  
  return (
    <Container maxWidth="xl" sx={{ py: 2 }}>
      <Box sx={{ 
        minHeight: 'calc(100vh - 120px)',
        background: 'linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%)',
        borderRadius: '16px',
        overflow: 'hidden'
      }}>
        {showGameSelection ? (
          <Box sx={{ p: 3 }}>
            <GameSelection
              childId={childId}
              onGameSelect={handleGameSelect}
              selectedGameId={selectedGameId || undefined}
            />
          </Box>
        ) : (
          <Box sx={{ 
            background: 'linear-gradient(135deg, #ffffff 0%, #f8fafc 100%)',
            minHeight: '100%',
            p: 3
          }}>
            {/* Back Button */}
            <Button 
              onClick={handleBackToGameSelection}
              startIcon={<span>←</span>}
              sx={{ 
                mb: 3,
                backgroundColor: '#f1f5f9',
                color: '#475569',
                borderRadius: '10px',
                px: 3,
                py: 1,
                fontWeight: 500,
                '&:hover': {
                  backgroundColor: '#e2e8f0',
                  transform: 'translateX(-2px)',
                },
                transition: 'all 0.2s ease'
              }}
            >
              Back to Game Selection
            </Button>
            
            {isLoading && (
              <Box textAlign="center" py={6}>
                <CircularProgress size={60} sx={{ color: '#2563eb', mb: 2 }} />
                <Typography variant="h6" color="text.secondary">
                  Loading your learning adventure...
                </Typography>
              </Box>
            )}
            
            {error && (
              <Alert 
                severity="error" 
                sx={{ 
                  mb: 3,
                  borderRadius: '12px',
                  '& .MuiAlert-icon': {
                    fontSize: '1.5rem'
                  }
                }}
              >
                <Typography variant="body1" fontWeight={500}>
                  {error}
                </Typography>
              </Alert>
            )}
            
            {currentContent && !isLoading && !gameStarted && (
              <Paper 
                elevation={0}
                sx={{ 
                  p: 4,
                  borderRadius: '16px',
                  background: 'linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%)',
                  border: '1px solid #bfdbfe',
                  textAlign: 'center'
                }}
              >
                <Typography 
                  variant="h4" 
                  component="h2" 
                  sx={{ 
                    fontWeight: 700,
                    color: '#1e40af',
                    mb: 2
                  }}
                >
                  🎯 Ready to Learn!
                </Typography>
                <Typography 
                  variant="h5" 
                  sx={{ 
                    fontWeight: 600,
                    color: '#1e293b',
                    mb: 1
                  }}
                >
                  {currentContent.title}
                </Typography>
                <Chip
                  label={currentContent.subject}
                  sx={{
                    backgroundColor: '#2563eb',
                    color: 'white',
                    fontWeight: 600,
                    mb: 3
                  }}
                />
                <Typography 
                  variant="body1" 
                  color="text.secondary"
                  sx={{ mb: 2, fontSize: '1.1rem' }}
                >
                  <strong>Instructions:</strong> {currentContent.content?.instructions || 'Answer the questions correctly to earn points!'}
                </Typography>
                <Typography 
                  variant="body1" 
                  color="text.secondary"
                  sx={{ mb: 4, fontSize: '1.1rem' }}
                >
                  <strong>Questions:</strong> {questions.length} exciting challenges await you!
                </Typography>
                
                <Button 
                  onClick={startGame}
                  variant="contained"
                  size="large"
                  sx={{
                    background: 'linear-gradient(135deg, #10b981 0%, #059669 100%)',
                    borderRadius: '12px',
                    px: 4,
                    py: 1.5,
                    fontSize: '1.2rem',
                    fontWeight: 600,
                    textTransform: 'none',
                    boxShadow: '0 4px 16px rgba(16, 185, 129, 0.3)',
                    '&:hover': {
                      background: 'linear-gradient(135deg, #059669 0%, #047857 100%)',
                      boxShadow: '0 6px 24px rgba(16, 185, 129, 0.4)',
                      transform: 'translateY(-2px)',
                    },
                  }}
                >
                  🚀 Start Game!
                </Button>
              </Paper>
            )}
            
            {gameStarted && currentQ && (
              <Paper 
                elevation={0}
                sx={{ 
                  p: 4,
                  borderRadius: '16px',
                  background: 'linear-gradient(135deg, #ffffff 0%, #f9fafb 100%)',
                  border: '1px solid #e5e7eb',
                  maxWidth: '800px',
                  mx: 'auto'
                }}
              >
                {/* Progress Bar */}
                <Box sx={{ mb: 3 }}>
                  <Box display="flex" justifyContent="space-between" alignItems="center" mb={1}>
                    <Typography variant="body2" color="text.secondary" fontWeight={500}>
                      Question {currentQuestion + 1} of {questions.length}
                    </Typography>
                    <Typography variant="body2" color="text.secondary" fontWeight={500}>
                      Score: {score}/{questions.length}
                    </Typography>
                  </Box>
                  <LinearProgress 
                    variant="determinate" 
                    value={(currentQuestion / questions.length) * 100}
                    sx={{
                      height: 8,
                      borderRadius: 4,
                      backgroundColor: '#e5e7eb',
                      '& .MuiLinearProgress-bar': {
                        backgroundColor: '#2563eb',
                        borderRadius: 4,
                      }
                    }}
                  />
                </Box>

                {/* Question */}
                <Typography 
                  variant="h5" 
                  component="h3"
                  sx={{ 
                    fontWeight: 600,
                    color: '#1e293b',
                    mb: 4,
                    textAlign: 'center',
                    lineHeight: 1.4
                  }}
                >
                  {currentQ.question}
                </Typography>
                
                {/* Answer Options */}
                <Box sx={{ mb: 3 }}>
                  {currentQ.options.map((option: string, index: number) => (
                    <Button
                      key={index}
                      onClick={() => handleAnswerSelect(option)}
                      fullWidth
                      variant={selectedAnswer === option ? "contained" : "outlined"}
                      sx={{
                        mb: 2,
                        p: 2,
                        fontSize: '1rem',
                        fontWeight: 500,
                        textAlign: 'left',
                        justifyContent: 'flex-start',
                        borderRadius: '12px',
                        textTransform: 'none',
                        border: selectedAnswer === option ? 'none' : '2px solid #e5e7eb',
                        backgroundColor: selectedAnswer === option ? '#2563eb' : 'transparent',
                        color: selectedAnswer === option ? 'white' : '#374151',
                        '&:hover': {
                          backgroundColor: selectedAnswer === option ? '#1d4ed8' : '#f3f4f6',
                          borderColor: selectedAnswer === option ? 'none' : '#2563eb',
                          transform: 'translateX(4px)',
                        },
                        transition: 'all 0.2s ease'
                      }}
                    >
                      <Box component="span" sx={{ mr: 2, fontWeight: 600 }}>
                        {String.fromCharCode(65 + index)}.
                      </Box>
                      {option}
                    </Button>
                  ))}
                </Box>
                
                {selectedAnswer && !showResult && (
                  <Box textAlign="center">
                    <Button
                      onClick={submitAnswer}
                      variant="contained"
                      size="large"
                      sx={{
                        background: 'linear-gradient(135deg, #7c3aed 0%, #5b21b6 100%)',
                        borderRadius: '12px',
                        px: 4,
                        py: 1.5,
                        fontSize: '1.1rem',
                        fontWeight: 600,
                        textTransform: 'none',
                        boxShadow: '0 4px 16px rgba(124, 58, 237, 0.3)',
                        '&:hover': {
                          background: 'linear-gradient(135deg, #5b21b6 0%, #4c1d95 100%)',
                          boxShadow: '0 6px 24px rgba(124, 58, 237, 0.4)',
                          transform: 'translateY(-2px)',
                        },
                      }}
                    >
                      ✅ Submit Answer
                    </Button>
                  </Box>
                )}
                
                {showResult && (
                  <Fade in={showResult}>
                    <Paper 
                      elevation={0}
                      sx={{ 
                        p: 3,
                        borderRadius: '12px',
                        background: selectedAnswer === currentQ.correct 
                          ? 'linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%)'
                          : 'linear-gradient(135deg, #fee2e2 0%, #fecaca 100%)',
                        border: selectedAnswer === currentQ.correct 
                          ? '2px solid #10b981'
                          : '2px solid #ef4444',
                        textAlign: 'center'
                      }}
                    >
                      <Typography 
                        variant="h5" 
                        sx={{ 
                          fontWeight: 700,
                          color: selectedAnswer === currentQ.correct ? '#065f46' : '#991b1b',
                          mb: 2
                        }}
                      >
                        {selectedAnswer === currentQ.correct ? '🎉 Excellent!' : '💪 Keep Learning!'}
                      </Typography>
                      <Typography 
                        variant="body1" 
                        sx={{ 
                          color: selectedAnswer === currentQ.correct ? '#047857' : '#dc2626',
                          fontWeight: 500,
                          mb: 1
                        }}
                      >
                        <strong>Explanation:</strong> {currentQ.explanation}
                      </Typography>
                      <Typography 
                        variant="body2" 
                        color="text.secondary"
                        sx={{ fontStyle: 'italic' }}
                      >
                        {currentQuestion < questions.length - 1 
                          ? 'Moving to next question...' 
                          : 'Calculating final score...'}
                      </Typography>
                    </Paper>
                  </Fade>
                )}
              </Paper>
            )}
          </Box>
        )}
      </Box>
    </Container>
  );
};

export default AdaptiveLearningInterface;