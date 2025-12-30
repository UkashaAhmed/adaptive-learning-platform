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
  Avatar,
  Chip,
  useTheme,
} from '@mui/material';
import { styled } from '@mui/material/styles';

interface SocialSkillsModuleProps {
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

interface SocialScenario {
  id: string;
  title: string;
  context: string;
  situation: string;
  characters: Character[];
  responses: SocialResponse[];
  learningObjective: string;
  difficulty: string;
}

interface Character {
  name: string;
  avatar: string;
  emotion: string;
  role: string;
}

interface SocialResponse {
  id: string;
  text: string;
  type: 'appropriate' | 'inappropriate' | 'neutral';
  explanation: string;
  socialSkill: string;
  points: number;
}

const ModuleContainer = styled(Box)(({ theme }) => ({
  width: '100%',
  maxWidth: '900px',
  margin: '0 auto',
  padding: theme.spacing(2),
}));

const ScenarioCard = styled(Card)(({ theme }) => ({
  padding: theme.spacing(3),
  margin: theme.spacing(2, 0),
  borderRadius: theme.spacing(2),
  background: 'linear-gradient(135deg, #e8f5e8 0%, #c8e6c9 100%)',
  border: '2px solid transparent',
  transition: 'all 0.3s ease',
}));

const CharacterArea = styled(Box)(({ theme }) => ({
  display: 'flex',
  justifyContent: 'center',
  alignItems: 'center',
  gap: theme.spacing(3),
  padding: theme.spacing(2),
  backgroundColor: 'rgba(255, 255, 255, 0.8)',
  borderRadius: theme.spacing(2),
  margin: theme.spacing(2, 0),
}));

const CharacterCard = styled(Box)(({ theme }) => ({
  display: 'flex',
  flexDirection: 'column',
  alignItems: 'center',
  padding: theme.spacing(2),
  borderRadius: theme.spacing(1),
  backgroundColor: theme.palette.background.paper,
  boxShadow: theme.shadows[2],
  minWidth: '120px',
}));

const ResponseButton = styled(Button)<{ 
  responseType: 'appropriate' | 'inappropriate' | 'neutral';
  isSelected?: boolean; 
  showResult?: boolean;
}>(({ theme, responseType, isSelected, showResult }) => {
  const getColor = () => {
    if (showResult) {
      switch (responseType) {
        case 'appropriate': return theme.palette.success;
        case 'inappropriate': return theme.palette.error;
        case 'neutral': return theme.palette.warning;
      }
    }
    return isSelected ? theme.palette.primary : theme.palette.grey;
  };

  const color = getColor();

  return {
    width: '100%',
    padding: theme.spacing(2),
    margin: theme.spacing(1, 0),
    fontSize: '1.1rem',
    textAlign: 'left',
    justifyContent: 'flex-start',
    borderRadius: theme.spacing(1),
    textTransform: 'none',
    minHeight: '80px',
    border: `2px solid ${(color as any).main || theme.palette.grey[500]}`,
    backgroundColor: showResult ? (color as any).light || theme.palette.grey[100] : (isSelected ? (color as any).light || theme.palette.grey[100] : theme.palette.background.paper),
    color: showResult || isSelected ? (color as any).contrastText || theme.palette.text.primary : theme.palette.text.primary,
    '&:hover': {
      backgroundColor: showResult ? (color as any).light || theme.palette.grey[100] : (color as any).light || theme.palette.grey[100],
      transform: 'translateY(-2px)',
      boxShadow: theme.shadows[4],
    },
  };
});

const EmotionChip = styled(Chip)(({ theme }) => ({
  margin: theme.spacing(0.5),
  fontWeight: 'bold',
}));

export const SocialSkillsModule: React.FC<SocialSkillsModuleProps> = ({
  activity,
  childId,
  sensoryProfile,
  onComplete,
  onInteraction,
  isPaused,
}) => {
  const theme = useTheme();
  const [currentScenario, setCurrentScenario] = useState<SocialScenario | null>(null);
  const [scenarioIndex, setScenarioIndex] = useState(0);
  const [selectedResponse, setSelectedResponse] = useState<string | null>(null);
  const [showResult, setShowResult] = useState(false);
  const [totalPoints, setTotalPoints] = useState(0);
  const [totalScenarios] = useState(6);
  const [startTime] = useState(new Date());
  const [scenarioStartTime, setScenarioStartTime] = useState(new Date());
  const [responseTimes, setResponseTimes] = useState<number[]>([]);
  const [hintsUsed, setHintsUsed] = useState(0);
  const [showHint, setShowHint] = useState(false);
  const [attentionScore, setAttentionScore] = useState(1.0);
  const [frustrationLevel, setFrustrationLevel] = useState(0);
  const [socialSkillsLearned, setSocialSkillsLearned] = useState<Set<string>>(new Set());
  
  const lastInteractionRef = useRef(new Date());

  // Generate social scenarios based on difficulty
  const generateScenario = useCallback((difficulty: string, index: number): SocialScenario => {
    const scenarios = {
      VERY_EASY: [
        {
          title: "Saying Hello",
          context: "You see your friend at the playground.",
          situation: "Your friend Emma is playing on the swings. You want to join her.",
          characters: [
            { name: "You", avatar: "😊", emotion: "happy", role: "self" },
            { name: "Emma", avatar: "👧", emotion: "happy", role: "friend" }
          ],
          responses: [
            {
              id: "r1",
              text: "Hi Emma! Can I play with you?",
              type: "appropriate" as const,
              explanation: "This is a friendly way to greet someone and ask to join them.",
              socialSkill: "greeting",
              points: 10
            },
            {
              id: "r2", 
              text: "Move! I want to swing!",
              type: "inappropriate" as const,
              explanation: "This is rude and might hurt Emma's feelings.",
              socialSkill: "greeting",
              points: 0
            },
            {
              id: "r3",
              text: "Can I swing too?",
              type: "neutral" as const,
              explanation: "This is okay, but saying hello first would be more friendly.",
              socialSkill: "greeting",
              points: 5
            }
          ],
          learningObjective: "Learn how to greet friends politely"
        },
        {
          title: "Sharing Toys",
          context: "You have a toy that another child wants to play with.",
          situation: "You're playing with blocks when Sam asks if they can play too.",
          characters: [
            { name: "You", avatar: "😊", emotion: "neutral", role: "self" },
            { name: "Sam", avatar: "👦", emotion: "hopeful", role: "peer" }
          ],
          responses: [
            {
              id: "r1",
              text: "Sure! We can build something together!",
              type: "appropriate" as const,
              explanation: "Sharing and including others makes everyone happy.",
              socialSkill: "sharing",
              points: 10
            },
            {
              id: "r2",
              text: "No! These are mine!",
              type: "inappropriate" as const,
              explanation: "Not sharing can make others feel sad and left out.",
              socialSkill: "sharing",
              points: 0
            },
            {
              id: "r3",
              text: "Maybe later...",
              type: "neutral" as const,
              explanation: "This isn't mean, but sharing now would be kinder.",
              socialSkill: "sharing",
              points: 3
            }
          ],
          learningObjective: "Learn the importance of sharing with others"
        }
      ],
      EASY: [
        {
          title: "Asking for Help",
          context: "You're having trouble with a puzzle in class.",
          situation: "The puzzle is really hard and you're feeling frustrated. Your teacher is helping other students.",
          characters: [
            { name: "You", avatar: "😟", emotion: "frustrated", role: "self" },
            { name: "Ms. Johnson", avatar: "👩‍🏫", emotion: "helpful", role: "teacher" }
          ],
          responses: [
            {
              id: "r1",
              text: "Excuse me, Ms. Johnson. Could you help me when you have a moment?",
              type: "appropriate" as const,
              explanation: "This is a polite way to ask for help without interrupting.",
              socialSkill: "help-seeking",
              points: 10
            },
            {
              id: "r2",
              text: "This is stupid! I can't do it!",
              type: "inappropriate" as const,
              explanation: "Getting angry doesn't solve the problem and might disturb others.",
              socialSkill: "help-seeking",
              points: 0
            },
            {
              id: "r3",
              text: "I'll just wait until she notices me.",
              type: "neutral" as const,
              explanation: "Waiting is okay, but asking politely is more effective.",
              socialSkill: "help-seeking",
              points: 5
            }
          ],
          learningObjective: "Learn how to ask for help appropriately"
        }
      ],
      NORMAL: [
        {
          title: "Resolving Conflicts",
          context: "Two friends are arguing about what game to play.",
          situation: "Alex wants to play tag, but Jordan wants to play hide-and-seek. They're both getting upset.",
          characters: [
            { name: "Alex", avatar: "😤", emotion: "frustrated", role: "friend" },
            { name: "Jordan", avatar: "😠", emotion: "angry", role: "friend" },
            { name: "You", avatar: "😐", emotion: "concerned", role: "mediator" }
          ],
          responses: [
            {
              id: "r1",
              text: "How about we play tag first, then hide-and-seek? That way everyone gets to play their favorite game.",
              type: "appropriate" as const,
              explanation: "This is a great compromise that considers both friends' feelings.",
              socialSkill: "conflict-resolution",
              points: 10
            },
            {
              id: "r2",
              text: "Stop fighting! You're both being babies!",
              type: "inappropriate" as const,
              explanation: "Name-calling makes conflicts worse and hurts feelings.",
              socialSkill: "conflict-resolution",
              points: 0
            },
            {
              id: "r3",
              text: "I don't want to get involved.",
              type: "neutral" as const,
              explanation: "Sometimes it's okay to step back, but helping friends is usually better.",
              socialSkill: "conflict-resolution",
              points: 3
            }
          ],
          learningObjective: "Learn how to help resolve conflicts between friends"
        }
      ]
    };

    const difficultyScenarios = scenarios[difficulty as keyof typeof scenarios] || scenarios.EASY;
    const scenario = difficultyScenarios[index % difficultyScenarios.length];
    
    return {
      id: `social-${difficulty}-${index}`,
      difficulty,
      ...scenario
    };
  }, []);

  // Initialize first scenario
  useEffect(() => {
    if (!currentScenario && !isPaused) {
      const scenario = generateScenario(activity.difficulty, scenarioIndex);
      setCurrentScenario(scenario);
      setScenarioStartTime(new Date());
      onInteraction('scenario_started', { 
        title: scenario.title,
        learningObjective: scenario.learningObjective,
        difficulty: activity.difficulty 
      });
    }
  }, [currentScenario, isPaused, activity.difficulty, scenarioIndex, generateScenario, onInteraction]);

  // Monitor attention
  useEffect(() => {
    const attentionTimer = setInterval(() => {
      const timeSinceLastInteraction = new Date().getTime() - lastInteractionRef.current.getTime();
      
      if (timeSinceLastInteraction > 25000) { // 25 seconds of inactivity
        setAttentionScore(prev => Math.max(0.1, prev - 0.1));
        onInteraction('attention_decrease', { timeSinceLastInteraction });
      }
    }, 5000);

    return () => clearInterval(attentionTimer);
  }, [onInteraction]);

  // Handle response selection
  const handleResponseSelect = (responseId: string) => {
    setSelectedResponse(responseId);
    lastInteractionRef.current = new Date();
    onInteraction('response_selected', { responseId, scenarioTitle: currentScenario?.title });
  };

  // Handle response submission
  const handleSubmitResponse = useCallback(() => {
    if (!currentScenario || !selectedResponse || isPaused) return;

    const response = currentScenario.responses.find(r => r.id === selectedResponse);
    if (!response) return;

    const responseTime = new Date().getTime() - scenarioStartTime.getTime();
    setResponseTimes(prev => [...prev, responseTime]);
    setShowResult(true);

    // Update scores and learning
    setTotalPoints(prev => prev + response.points);
    setSocialSkillsLearned(prev => new Set(Array.from(prev).concat(response.socialSkill)));

    if (response.type === 'appropriate') {
      setAttentionScore(prev => Math.min(1.0, prev + 0.15));
    } else if (response.type === 'inappropriate') {
      setFrustrationLevel(prev => Math.min(1.0, prev + 0.1));
    }

    onInteraction('response_submitted', {
      scenarioId: currentScenario.id,
      responseId: selectedResponse,
      responseType: response.type,
      points: response.points,
      socialSkill: response.socialSkill,
      responseTime
    });

    // Move to next scenario or complete activity
    setTimeout(() => {
      setShowResult(false);
      setSelectedResponse(null);
      setShowHint(false);
      
      if (scenarioIndex + 1 >= totalScenarios) {
        // Activity completed
        const performance: ActivityPerformance = {
          accuracy: totalPoints / (totalScenarios * 10), // Max 10 points per scenario
          responseTime: responseTimes.reduce((a, b) => a + b, 0) / responseTimes.length,
          attentionLevel: attentionScore,
          frustrationLevel,
          completionTime: new Date().getTime() - startTime.getTime(),
          hintsUsed,
        };
        onComplete(performance);
      } else {
        setScenarioIndex(prev => prev + 1);
        const nextScenario = generateScenario(activity.difficulty, scenarioIndex + 1);
        setCurrentScenario(nextScenario);
        setScenarioStartTime(new Date());
      }
    }, 4000);
  }, [currentScenario, selectedResponse, isPaused, scenarioStartTime, scenarioIndex, totalScenarios, totalPoints, responseTimes, attentionScore, frustrationLevel, startTime, hintsUsed, onComplete, onInteraction, generateScenario, activity.difficulty]);

  // Handle hint request
  const handleHint = () => {
    if (!currentScenario) return;
    
    setHintsUsed(prev => prev + 1);
    setShowHint(true);
    onInteraction('hint_requested', { scenarioTitle: currentScenario.title });
  };

  // Get emotion color
  const getEmotionColor = (emotion: string) => {
    const colors = {
      happy: theme.palette.success.main,
      sad: theme.palette.info.main,
      angry: theme.palette.error.main,
      frustrated: theme.palette.warning.main,
      excited: theme.palette.secondary.main,
      worried: theme.palette.warning.dark,
      hopeful: theme.palette.primary.main,
      helpful: theme.palette.success.dark,
      concerned: theme.palette.info.dark,
      neutral: theme.palette.grey[500],
    };
    return colors[emotion as keyof typeof colors] || theme.palette.grey[500];
  };

  if (isPaused) {
    return (
      <Box textAlign="center">
        <Typography variant="h6" gutterBottom>
          Social Skills Practice Paused
        </Typography>
        <Typography variant="body1" color="text.secondary">
          Resume when you're ready to continue learning social skills!
        </Typography>
      </Box>
    );
  }

  if (!currentScenario) {
    return (
      <Box textAlign="center">
        <Typography variant="h6">Loading social scenario...</Typography>
      </Box>
    );
  }

  const progress = (scenarioIndex / totalScenarios) * 100;

  return (
    <ModuleContainer>
      <Typography variant="h4" component="h2" textAlign="center" gutterBottom>
        {activity.title}
      </Typography>

      {/* Progress */}
      <Box mb={3}>
        <Box display="flex" justifyContent="space-between" alignItems="center" mb={1}>
          <Typography variant="body1">
            Scenario {scenarioIndex + 1} of {totalScenarios}
          </Typography>
          <Typography variant="body1">
            Points: {totalPoints}
          </Typography>
          <Typography variant="body1">
            Skills Learned: {socialSkillsLearned.size}
          </Typography>
        </Box>
        <LinearProgress 
          variant="determinate" 
          value={progress} 
          sx={{ height: 8, borderRadius: 4 }}
        />
      </Box>

      {/* Current Scenario */}
      <ScenarioCard>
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
            {currentScenario.title}
          </Typography>

          <Typography 
            variant="body1" 
            textAlign="center" 
            color="text.secondary" 
            gutterBottom
            sx={{ fontStyle: 'italic' }}
          >
            Learning Goal: {currentScenario.learningObjective}
          </Typography>

          {/* Context */}
          <Box sx={{ mb: 3, p: 2, backgroundColor: 'rgba(0,0,0,0.05)', borderRadius: 2 }}>
            <Typography variant="h6" gutterBottom>
              📍 Setting
            </Typography>
            <Typography variant="body1">
              {currentScenario.context}
            </Typography>
          </Box>

          {/* Characters */}
          <CharacterArea>
            {currentScenario.characters.map((character, index) => (
              <CharacterCard key={index}>
                <Avatar 
                  sx={{ 
                    width: 60, 
                    height: 60, 
                    fontSize: '2rem',
                    mb: 1,
                    backgroundColor: 'transparent'
                  }}
                >
                  {character.avatar}
                </Avatar>
                <Typography variant="body2" fontWeight="bold" gutterBottom>
                  {character.name}
                </Typography>
                <EmotionChip
                  label={character.emotion}
                  size="small"
                  sx={{ 
                    backgroundColor: getEmotionColor(character.emotion),
                    color: 'white',
                    fontSize: '0.75rem'
                  }}
                />
              </CharacterCard>
            ))}
          </CharacterArea>

          {/* Situation */}
          <Box sx={{ mb: 3, p: 2, backgroundColor: 'rgba(33, 150, 243, 0.1)', borderRadius: 2 }}>
            <Typography variant="h6" gutterBottom>
              🎭 What's Happening
            </Typography>
            <Typography 
              variant="body1"
              sx={{ 
                fontSize: sensoryProfile?.textSize === 'large' ? '1.2rem' : '1rem',
              }}
            >
              {currentScenario.situation}
            </Typography>
          </Box>

          {/* Response Options */}
          <Typography variant="h6" gutterBottom sx={{ mt: 3 }}>
            🤔 How would you respond?
          </Typography>
          
          {currentScenario.responses.map((response) => {
            const isSelected = selectedResponse === response.id;
            
            return (
              <ResponseButton
                key={response.id}
                onClick={() => handleResponseSelect(response.id)}
                disabled={showResult}
                responseType={response.type}
                isSelected={isSelected}
                showResult={showResult}
              >
                {response.text}
              </ResponseButton>
            );
          })}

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
              onClick={handleSubmitResponse}
              disabled={!selectedResponse || showResult}
              sx={{ fontSize: '1.1rem', px: 3 }}
            >
              Choose This Response
            </Button>
          </Box>

          {/* Hint Display */}
          {showHint && (
            <Fade in={showHint}>
              <Alert severity="info" sx={{ mt: 2 }}>
                <Typography variant="body1">
                  💡 Think about how each response might make the other person feel. 
                  What would you want someone to say to you in this situation?
                </Typography>
              </Alert>
            </Fade>
          )}

          {/* Result Feedback */}
          {showResult && selectedResponse && (
            <Fade in={showResult}>
              <Box sx={{ mt: 2 }}>
                {currentScenario.responses.map((response) => {
                  if (response.id !== selectedResponse) return null;
                  
                  return (
                    <Alert 
                      key={response.id}
                      severity={
                        response.type === 'appropriate' ? 'success' : 
                        response.type === 'inappropriate' ? 'error' : 'warning'
                      }
                    >
                      <Typography variant="h6" gutterBottom>
                        {response.type === 'appropriate' ? '🌟 Great Choice!' : 
                         response.type === 'inappropriate' ? '🤔 Let\'s Think About This' : '👍 That\'s Okay'}
                      </Typography>
                      <Typography variant="body1" sx={{ fontWeight: 'bold' }}>
                        {response.explanation}
                      </Typography>
                      <Typography variant="body2" sx={{ mt: 1 }}>
                        Points earned: {response.points}/10
                      </Typography>
                    </Alert>
                  );
                })}
              </Box>
            </Fade>
          )}
        </CardContent>
      </ScenarioCard>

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
          Social skills scenario {scenarioIndex + 1} of {totalScenarios}: {currentScenario.title}. 
          Current points: {totalPoints}. 
          {showResult && selectedResponse && (
            `Response feedback: ${currentScenario.responses.find(r => r.id === selectedResponse)?.explanation}`
          )}
        </span>
      </Box>
    </ModuleContainer>
  );
};

export default SocialSkillsModule;