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
  Chip,
  useTheme,
} from '@mui/material';
import { styled } from '@mui/material/styles';

interface ReadingGameProps {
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

interface ReadingStory {
  id: string;
  title: string;
  content: string[];
  questions: ReadingQuestion[];
  vocabulary: VocabularyWord[];
  difficulty: string;
  theme: string;
}

interface ReadingQuestion {
  id: string;
  question: string;
  options: string[];
  correctAnswer: number;
  type: 'comprehension' | 'vocabulary' | 'inference';
  hint?: string;
}

interface VocabularyWord {
  word: string;
  definition: string;
  sentence: string;
}

const GameContainer = styled(Box)(({ theme }) => ({
  width: '100%',
  maxWidth: '900px',
  margin: '0 auto',
  padding: theme.spacing(2),
}));

const StoryCard = styled(Card)(({ theme }) => ({
  padding: theme.spacing(3),
  margin: theme.spacing(2, 0),
  borderRadius: theme.spacing(2),
  background: 'linear-gradient(135deg, #fff3e0 0%, #ffe0b2 100%)',
  border: '2px solid transparent',
  transition: 'all 0.3s ease',
}));

const StoryText = styled(Typography)(({ theme }) => ({
  fontSize: '1.3rem',
  lineHeight: 1.8,
  marginBottom: theme.spacing(2),
  padding: theme.spacing(2),
  backgroundColor: 'rgba(255, 255, 255, 0.7)',
  borderRadius: theme.spacing(1),
  border: '1px solid rgba(0, 0, 0, 0.1)',
}));

const QuestionCard = styled(Card)(({ theme }) => ({
  padding: theme.spacing(2),
  margin: theme.spacing(2, 0),
  borderRadius: theme.spacing(2),
  background: 'linear-gradient(135deg, #e8f5e8 0%, #c8e6c9 100%)',
  border: '2px solid transparent',
  transition: 'all 0.3s ease',
  '&:focus-within': {
    border: `2px solid ${theme.palette.primary.main}`,
    boxShadow: `0 0 0 4px ${theme.palette.primary.main}20`,
  },
}));

const OptionButton = styled(Button)<{ isSelected?: boolean; isCorrect?: boolean; isIncorrect?: boolean }>(({ theme, isSelected, isCorrect, isIncorrect }) => ({
  width: '100%',
  padding: theme.spacing(2),
  margin: theme.spacing(1, 0),
  fontSize: '1.1rem',
  textAlign: 'left',
  justifyContent: 'flex-start',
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

const VocabularyChip = styled(Chip)(({ theme }) => ({
  margin: theme.spacing(0.5),
  cursor: 'pointer',
  '&:hover': {
    backgroundColor: theme.palette.primary.light,
    color: theme.palette.primary.contrastText,
  },
}));

export const ReadingGameComponent: React.FC<ReadingGameProps> = ({
  activity,
  childId,
  sensoryProfile,
  onComplete,
  onInteraction,
  isPaused,
}) => {
  const theme = useTheme();
  const [currentStory, setCurrentStory] = useState<ReadingStory | null>(null);
  const [currentPhase, setCurrentPhase] = useState<'story' | 'questions'>('story');
  const [currentQuestionIndex, setCurrentQuestionIndex] = useState(0);
  const [selectedAnswers, setSelectedAnswers] = useState<{ [key: string]: number }>({});
  const [showResults, setShowResults] = useState<{ [key: string]: boolean }>({});
  const [correctAnswers, setCorrectAnswers] = useState(0);
  const [startTime] = useState(new Date());
  const [questionStartTime, setQuestionStartTime] = useState(new Date());
  const [responseTimes, setResponseTimes] = useState<number[]>([]);
  const [hintsUsed, setHintsUsed] = useState(0);
  const [showHint, setShowHint] = useState(false);
  const [attentionScore, setAttentionScore] = useState(1.0);
  const [frustrationLevel, setFrustrationLevel] = useState(0);
  const [readingProgress, setReadingProgress] = useState(0);
  const [vocabularyHelp, setVocabularyHelp] = useState<{ word: string; definition: string } | null>(null);
  
  const lastInteractionRef = useRef(new Date());

  // Generate reading story based on difficulty
  const generateStory = useCallback((difficulty: string): ReadingStory => {
    const stories = {
      VERY_EASY: {
        title: "The Happy Cat",
        content: [
          "There was a cat named Fluffy.",
          "Fluffy was orange and white.",
          "She liked to play with a red ball.",
          "Every day, Fluffy would run and jump.",
          "She was a very happy cat."
        ],
        questions: [
          {
            id: "q1",
            question: "What was the cat's name?",
            options: ["Fluffy", "Mittens", "Whiskers", "Shadow"],
            correctAnswer: 0,
            type: "comprehension" as const,
            hint: "Look at the first sentence!"
          },
          {
            id: "q2",
            question: "What colors was Fluffy?",
            options: ["Black and white", "Orange and white", "Gray and brown", "All black"],
            correctAnswer: 1,
            type: "comprehension" as const,
            hint: "Check the second sentence."
          },
          {
            id: "q3",
            question: "How did Fluffy feel?",
            options: ["Sad", "Angry", "Happy", "Tired"],
            correctAnswer: 2,
            type: "inference" as const,
            hint: "Look at the last sentence!"
          }
        ],
        vocabulary: [
          { word: "orange", definition: "A bright color like a pumpkin", sentence: "The orange cat was beautiful." },
          { word: "happy", definition: "Feeling good and joyful", sentence: "The happy child smiled." }
        ]
      },
      EASY: {
        title: "The Garden Adventure",
        content: [
          "Emma loved spending time in her grandmother's garden.",
          "The garden was full of colorful flowers and green vegetables.",
          "One sunny morning, Emma discovered something amazing.",
          "A tiny butterfly had made its home on a bright sunflower.",
          "Emma watched quietly as the butterfly danced from flower to flower.",
          "She learned that being patient and gentle helps us see wonderful things."
        ],
        questions: [
          {
            id: "q1",
            question: "Where did Emma like to spend time?",
            options: ["At school", "In the garden", "At the park", "In her room"],
            correctAnswer: 1,
            type: "comprehension" as const,
            hint: "Look at the first sentence."
          },
          {
            id: "q2",
            question: "What did Emma discover?",
            options: ["A lost toy", "A butterfly", "A treasure", "A new flower"],
            correctAnswer: 1,
            type: "comprehension" as const,
            hint: "Check what was on the sunflower."
          },
          {
            id: "q3",
            question: "What lesson did Emma learn?",
            options: ["To run fast", "To be patient and gentle", "To pick flowers", "To make noise"],
            correctAnswer: 1,
            type: "inference" as const,
            hint: "Look at the last sentence."
          }
        ],
        vocabulary: [
          { word: "discovered", definition: "Found something new or interesting", sentence: "She discovered a hidden treasure." },
          { word: "patient", definition: "Able to wait calmly", sentence: "The patient teacher helped everyone learn." }
        ]
      },
      NORMAL: {
        title: "The Mystery of the Missing Cookies",
        content: [
          "Detective Sam was called to solve an unusual case at the local bakery.",
          "Mrs. Baker reported that her famous chocolate chip cookies kept disappearing overnight.",
          "Sam examined the scene carefully, looking for clues.",
          "There were no signs of a break-in, but Sam noticed something interesting.",
          "Small crumbs led from the cookie jar to a tiny hole in the wall.",
          "Following the trail, Sam discovered a family of mice had been enjoying midnight snacks.",
          "Instead of being angry, Mrs. Baker decided to leave out special mouse-sized cookies each night."
        ],
        questions: [
          {
            id: "q1",
            question: "What was Detective Sam asked to solve?",
            options: ["A robbery", "Missing cookies", "A broken window", "A lost cat"],
            correctAnswer: 1,
            type: "comprehension" as const,
            hint: "What was Mrs. Baker's problem?"
          },
          {
            id: "q2",
            question: "What clue helped Sam solve the mystery?",
            options: ["Fingerprints", "A broken lock", "Crumbs and a hole", "Security cameras"],
            correctAnswer: 2,
            type: "comprehension" as const,
            hint: "What did Sam notice that was interesting?"
          },
          {
            id: "q3",
            question: "How did Mrs. Baker react to finding out about the mice?",
            options: ["She was very angry", "She called an exterminator", "She decided to help them", "She moved away"],
            correctAnswer: 2,
            type: "inference" as const,
            hint: "What did she decide to do each night?"
          }
        ],
        vocabulary: [
          { word: "examined", definition: "Looked at something very carefully", sentence: "The doctor examined the patient." },
          { word: "mystery", definition: "Something that is hard to understand or explain", sentence: "The mystery book had many surprises." }
        ]
      }
    };

    const storyData = stories[difficulty as keyof typeof stories] || stories.EASY;
    
    return {
      id: `story-${difficulty}`,
      title: storyData.title,
      content: storyData.content,
      questions: storyData.questions,
      vocabulary: storyData.vocabulary,
      difficulty,
      theme: "adventure"
    };
  }, []);

  // Initialize story
  useEffect(() => {
    if (!currentStory && !isPaused) {
      const story = generateStory(activity.difficulty);
      setCurrentStory(story);
      onInteraction('story_started', { title: story.title, difficulty: activity.difficulty });
    }
  }, [currentStory, isPaused, activity.difficulty, generateStory, onInteraction]);

  // Monitor reading progress and attention
  useEffect(() => {
    if (currentPhase === 'story') {
      const progressTimer = setInterval(() => {
        setReadingProgress(prev => {
          const newProgress = Math.min(100, prev + 2);
          if (newProgress === 100 && prev < 100) {
            onInteraction('story_completed', { timeSpent: new Date().getTime() - startTime.getTime() });
          }
          return newProgress;
        });
      }, 1000);

      return () => clearInterval(progressTimer);
    }
  }, [currentPhase, startTime, onInteraction]);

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

  // Handle vocabulary word click
  const handleVocabularyClick = (word: VocabularyWord) => {
    setVocabularyHelp({ word: word.word, definition: word.definition });
    lastInteractionRef.current = new Date();
    onInteraction('vocabulary_help', { word: word.word });
  };

  // Handle moving to questions
  const handleStartQuestions = () => {
    setCurrentPhase('questions');
    setQuestionStartTime(new Date());
    onInteraction('questions_started');
  };

  // Handle answer selection
  const handleAnswerSelect = (questionId: string, answerIndex: number) => {
    setSelectedAnswers(prev => ({ ...prev, [questionId]: answerIndex }));
    lastInteractionRef.current = new Date();
    onInteraction('answer_selected', { questionId, answerIndex });
  };

  // Handle answer submission
  const handleSubmitAnswer = () => {
    if (!currentStory) return;

    const currentQuestion = currentStory.questions[currentQuestionIndex];
    const selectedAnswer = selectedAnswers[currentQuestion.id];
    const isCorrect = selectedAnswer === currentQuestion.correctAnswer;
    const responseTime = new Date().getTime() - questionStartTime.getTime();

    setResponseTimes(prev => [...prev, responseTime]);
    setShowResults(prev => ({ ...prev, [currentQuestion.id]: true }));

    if (isCorrect) {
      setCorrectAnswers(prev => prev + 1);
      setAttentionScore(prev => Math.min(1.0, prev + 0.1));
    } else {
      setFrustrationLevel(prev => Math.min(1.0, prev + 0.15));
    }

    onInteraction(isCorrect ? 'correct_answer' : 'incorrect_answer', {
      questionId: currentQuestion.id,
      selectedAnswer,
      correctAnswer: currentQuestion.correctAnswer,
      responseTime
    });

    // Move to next question or complete activity
    setTimeout(() => {
      if (currentQuestionIndex + 1 >= currentStory.questions.length) {
        // Activity completed
        const performance: ActivityPerformance = {
          accuracy: correctAnswers / currentStory.questions.length,
          responseTime: responseTimes.reduce((a, b) => a + b, 0) / responseTimes.length,
          attentionLevel: attentionScore,
          frustrationLevel,
          completionTime: new Date().getTime() - startTime.getTime(),
          hintsUsed,
        };
        onComplete(performance);
      } else {
        setCurrentQuestionIndex(prev => prev + 1);
        setQuestionStartTime(new Date());
        setShowHint(false);
      }
    }, 3000);
  };

  // Handle hint request
  const handleHint = () => {
    setHintsUsed(prev => prev + 1);
    setShowHint(true);
    onInteraction('hint_requested', { questionIndex: currentQuestionIndex });
  };

  if (isPaused) {
    return (
      <Box textAlign="center">
        <Typography variant="h6" gutterBottom>
          Reading Activity Paused
        </Typography>
        <Typography variant="body1" color="text.secondary">
          Resume when you're ready to continue reading!
        </Typography>
      </Box>
    );
  }

  if (!currentStory) {
    return (
      <Box textAlign="center">
        <Typography variant="h6">Loading story...</Typography>
      </Box>
    );
  }

  return (
    <GameContainer>
      <Typography variant="h4" component="h2" textAlign="center" gutterBottom>
        {activity.title}
      </Typography>

      {currentPhase === 'story' && (
        <>
          {/* Reading Progress */}
          <Box mb={3}>
            <Typography variant="body1" gutterBottom>
              Reading Progress
            </Typography>
            <LinearProgress 
              variant="determinate" 
              value={readingProgress} 
              sx={{ height: 8, borderRadius: 4 }}
            />
          </Box>

          {/* Story Content */}
          <StoryCard>
            <CardContent>
              <Typography variant="h5" component="h3" gutterBottom textAlign="center">
                {currentStory.title}
              </Typography>
              
              {currentStory.content.map((paragraph, index) => (
                <StoryText 
                  key={index}
                  variant="body1"
                  sx={{
                    fontSize: sensoryProfile?.textSize === 'large' ? '1.5rem' : '1.3rem',
                  }}
                >
                  {paragraph}
                </StoryText>
              ))}

              {/* Vocabulary Help */}
              <Box mt={3}>
                <Typography variant="h6" gutterBottom>
                  📚 Vocabulary Helper
                </Typography>
                <Box>
                  {currentStory.vocabulary.map((word, index) => (
                    <VocabularyChip
                      key={index}
                      label={word.word}
                      onClick={() => handleVocabularyClick(word)}
                      variant="outlined"
                    />
                  ))}
                </Box>
              </Box>

              {/* Vocabulary Definition */}
              {vocabularyHelp && (
                <Fade in={!!vocabularyHelp}>
                  <Alert severity="info" sx={{ mt: 2 }}>
                    <Typography variant="h6" gutterBottom>
                      {vocabularyHelp.word}
                    </Typography>
                    <Typography variant="body1">
                      {vocabularyHelp.definition}
                    </Typography>
                    <Button 
                      size="small" 
                      onClick={() => setVocabularyHelp(null)}
                      sx={{ mt: 1 }}
                    >
                      Got it!
                    </Button>
                  </Alert>
                </Fade>
              )}

              {/* Continue Button */}
              <Box textAlign="center" mt={4}>
                <Button
                  variant="contained"
                  size="large"
                  onClick={handleStartQuestions}
                  disabled={readingProgress < 100}
                  sx={{ fontSize: '1.2rem', px: 4 }}
                >
                  {readingProgress < 100 ? 'Keep Reading...' : 'Answer Questions! 🤔'}
                </Button>
              </Box>
            </CardContent>
          </StoryCard>
        </>
      )}

      {currentPhase === 'questions' && (
        <>
          {/* Question Progress */}
          <Box mb={3}>
            <Box display="flex" justifyContent="space-between" alignItems="center" mb={1}>
              <Typography variant="body1">
                Question {currentQuestionIndex + 1} of {currentStory.questions.length}
              </Typography>
              <Typography variant="body1">
                Score: {correctAnswers}/{currentQuestionIndex}
              </Typography>
            </Box>
            <LinearProgress 
              variant="determinate" 
              value={(currentQuestionIndex / currentStory.questions.length) * 100} 
              sx={{ height: 8, borderRadius: 4 }}
            />
          </Box>

          {/* Current Question */}
          <QuestionCard>
            <CardContent>
              <Typography 
                variant="h5" 
                component="h3" 
                gutterBottom
                sx={{ 
                  fontSize: sensoryProfile?.textSize === 'large' ? '1.8rem' : '1.5rem',
                }}
              >
                {currentStory.questions[currentQuestionIndex].question}
              </Typography>

              {/* Answer Options */}
              <Box mt={3}>
                {currentStory.questions[currentQuestionIndex].options.map((option, index) => {
                  const questionId = currentStory.questions[currentQuestionIndex].id;
                  const isSelected = selectedAnswers[questionId] === index;
                  const showingResults = showResults[questionId];
                  const isCorrect = showingResults && index === currentStory.questions[currentQuestionIndex].correctAnswer;
                  const isIncorrect = showingResults && isSelected && index !== currentStory.questions[currentQuestionIndex].correctAnswer;

                  return (
                    <OptionButton
                      key={index}
                      onClick={() => handleAnswerSelect(questionId, index)}
                      disabled={showingResults}
                      isSelected={isSelected && !showingResults}
                      isCorrect={isCorrect}
                      isIncorrect={isIncorrect}
                    >
                      {String.fromCharCode(65 + index)}. {option}
                    </OptionButton>
                  );
                })}
              </Box>

              {/* Action Buttons */}
              <Box display="flex" justifyContent="center" gap={2} mt={3}>
                <Button
                  variant="outlined"
                  onClick={handleHint}
                  disabled={showHint || showResults[currentStory.questions[currentQuestionIndex].id]}
                >
                  💡 Hint
                </Button>
                <Button
                  variant="contained"
                  onClick={handleSubmitAnswer}
                  disabled={
                    selectedAnswers[currentStory.questions[currentQuestionIndex].id] === undefined ||
                    showResults[currentStory.questions[currentQuestionIndex].id]
                  }
                  sx={{ fontSize: '1.1rem', px: 3 }}
                >
                  Submit Answer
                </Button>
              </Box>

              {/* Hint Display */}
              {showHint && currentStory.questions[currentQuestionIndex].hint && (
                <Fade in={showHint}>
                  <Alert severity="info" sx={{ mt: 2 }}>
                    <Typography variant="body1">
                      💡 {currentStory.questions[currentQuestionIndex].hint}
                    </Typography>
                  </Alert>
                </Fade>
              )}

              {/* Result Feedback */}
              {showResults[currentStory.questions[currentQuestionIndex].id] && (
                <Fade in={showResults[currentStory.questions[currentQuestionIndex].id]}>
                  <Alert 
                    severity={
                      selectedAnswers[currentStory.questions[currentQuestionIndex].id] === 
                      currentStory.questions[currentQuestionIndex].correctAnswer ? 'success' : 'error'
                    } 
                    sx={{ mt: 2 }}
                  >
                    <Typography variant="body1" sx={{ fontWeight: 'bold' }}>
                      {selectedAnswers[currentStory.questions[currentQuestionIndex].id] === 
                       currentStory.questions[currentQuestionIndex].correctAnswer
                        ? '🎉 Excellent! You understood the story well!'
                        : `Not quite right. The correct answer was: ${currentStory.questions[currentQuestionIndex].options[currentStory.questions[currentQuestionIndex].correctAnswer]}`
                      }
                    </Typography>
                  </Alert>
                </Fade>
              )}
            </CardContent>
          </QuestionCard>
        </>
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
        {currentPhase === 'story' && (
          <span>Reading story: {currentStory.title}. Progress: {Math.round(readingProgress)}%</span>
        )}
        {currentPhase === 'questions' && (
          <span>
            Question {currentQuestionIndex + 1} of {currentStory.questions.length}. 
            Score: {correctAnswers} correct answers.
          </span>
        )}
        {vocabularyHelp && (
          <span>Vocabulary help: {vocabularyHelp.word} means {vocabularyHelp.definition}</span>
        )}
      </Box>
    </GameContainer>
  );
};

export default ReadingGameComponent;