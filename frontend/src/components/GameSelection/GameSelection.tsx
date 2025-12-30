import React, { useState, useEffect } from 'react';
import {
  Box,
  Typography,
  Card,
  CardContent,
  CardActionArea,
  Grid,
  Button,
  Chip,
  LinearProgress,
  useTheme,
} from '@mui/material';
import { styled } from '@mui/material/styles';
import axios from 'axios';

interface GameOption {
  id: string;
  title: string;
  subject: string;
  description: string;
  icon: string;
  difficulty: number;
  estimatedDuration: number;
  skillsTargeted: string[];
  ageRange: [number, number];
}

interface GameSelectionProps {
  childId: number;
  onGameSelect: (gameId: string) => void;
  selectedGameId?: string;
}

const GameCard = styled(Card)(({ theme }) => ({
  height: '100%',
  transition: 'all 0.3s ease-in-out',
  border: '2px solid transparent',
  '&:hover': {
    transform: 'translateY(-4px)',
    boxShadow: theme.shadows[8],
    border: `2px solid ${theme.palette.primary.main}`,
  },
  '&:focus-within': {
    outline: `3px solid ${theme.palette.primary.main}`,
    outlineOffset: '2px',
  },
}));

const SelectedCard = styled(GameCard)(({ theme }) => ({
  border: `3px solid ${theme.palette.primary.main}`,
  backgroundColor: theme.palette.primary.light + '10',
  '&:hover': {
    border: `3px solid ${theme.palette.primary.dark}`,
  },
}));

const GameIcon = styled(Box)(({ theme }) => ({
  fontSize: '4rem',
  textAlign: 'center',
  marginBottom: theme.spacing(2),
}));

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8081';

export const GameSelection: React.FC<GameSelectionProps> = ({
  childId,
  onGameSelect,
  selectedGameId,
}) => {
  console.log('GameSelection rendering with childId:', childId);
  
  const games = [
    { 
      id: 'math-basics-1', 
      title: 'Math Adventures', 
      icon: '🧮',
      subject: 'Mathematics',
      description: 'Explore numbers through fun addition, subtraction, and multiplication challenges',
      difficulty: 'Beginner',
      duration: '15 min',
      skills: ['Arithmetic', 'Problem Solving']
    },
    { 
      id: 'reading-adventure-1', 
      title: 'Reading Quest', 
      icon: '📚',
      subject: 'Language Arts',
      description: 'Build vocabulary and reading skills through interactive word games',
      difficulty: 'Beginner',
      duration: '12 min',
      skills: ['Vocabulary', 'Comprehension']
    },
    { 
      id: 'memory-challenge-1', 
      title: 'Memory Master', 
      icon: '🧠',
      subject: 'Cognitive Skills',
      description: 'Strengthen memory and recall abilities with pattern recognition',
      difficulty: 'Intermediate',
      duration: '10 min',
      skills: ['Memory', 'Pattern Recognition']
    },
    { 
      id: 'reasoning-puzzles-1', 
      title: 'Brain Teasers', 
      icon: '🧩',
      subject: 'Logic & Reasoning',
      description: 'Develop critical thinking through logic puzzles and brain teasers',
      difficulty: 'Intermediate',
      duration: '18 min',
      skills: ['Logic', 'Critical Thinking']
    },
    { 
      id: 'social-skills-1', 
      title: 'Social Adventures', 
      icon: '👥',
      subject: 'Social Skills',
      description: 'Learn social interaction and communication skills through scenarios',
      difficulty: 'Beginner',
      duration: '15 min',
      skills: ['Communication', 'Empathy']
    },
    { 
      id: 'emotional-regulation-1', 
      title: 'Emotion Explorer', 
      icon: '😊',
      subject: 'Emotional Intelligence',
      description: 'Understand and manage emotions through interactive activities',
      difficulty: 'Beginner',
      duration: '12 min',
      skills: ['Self-Awareness', 'Emotional Control']
    },
  ];

  const getDifficultyColor = (difficulty: string) => {
    switch (difficulty) {
      case 'Beginner': return '#10b981'; // Green
      case 'Intermediate': return '#f59e0b'; // Amber
      case 'Advanced': return '#ef4444'; // Red
      default: return '#06b6d4'; // Cyan
    }
  };

  return (
    <Box sx={{ 
      maxWidth: '1200px', 
      mx: 'auto', 
      p: 3,
      background: 'linear-gradient(135deg, #ffffff 0%, #f8fafc 100%)',
      borderRadius: '16px',
      boxShadow: '0 4px 20px rgba(0,0,0,0.08)'
    }}>
      <Box textAlign="center" mb={4}>
        <Typography 
          variant="h3" 
          component="h1" 
          sx={{ 
            fontWeight: 700,
            background: 'linear-gradient(135deg, #2563eb 0%, #7c3aed 100%)',
            backgroundClip: 'text',
            WebkitBackgroundClip: 'text',
            WebkitTextFillColor: 'transparent',
            mb: 2
          }}
        >
          🎮 Choose Your Learning Adventure
        </Typography>
        <Typography 
          variant="h6" 
          color="text.secondary"
          sx={{ fontWeight: 400 }}
        >
          Select a game that interests you and start learning!
        </Typography>
      </Box>
      
      <Grid container spacing={3}>
        {games.map((game) => (
          <Grid item xs={12} sm={6} md={4} key={game.id}>
            <Card
              sx={{
                height: '100%',
                cursor: 'pointer',
                transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                border: selectedGameId === game.id ? '3px solid #2563eb' : '2px solid transparent',
                borderRadius: '16px',
                background: selectedGameId === game.id 
                  ? 'linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%)'
                  : 'linear-gradient(135deg, #ffffff 0%, #f9fafb 100%)',
                boxShadow: selectedGameId === game.id 
                  ? '0 8px 32px rgba(37, 99, 235, 0.2)'
                  : '0 4px 16px rgba(0,0,0,0.08)',
                '&:hover': {
                  transform: 'translateY(-8px)',
                  boxShadow: '0 12px 40px rgba(0,0,0,0.15)',
                  border: '2px solid #2563eb',
                },
              }}
              onClick={() => {
                console.log('Game clicked:', game.id);
                onGameSelect(game.id);
              }}
            >
              <CardContent sx={{ p: 3, height: '100%', display: 'flex', flexDirection: 'column' }}>
                {/* Game Icon */}
                <Box textAlign="center" mb={2}>
                  <Box 
                    sx={{ 
                      fontSize: '4rem', 
                      mb: 1,
                      filter: selectedGameId === game.id ? 'drop-shadow(0 4px 8px rgba(37, 99, 235, 0.3))' : 'none'
                    }}
                  >
                    {game.icon}
                  </Box>
                  <Typography 
                    variant="h5" 
                    component="h2" 
                    sx={{ 
                      fontWeight: 600,
                      color: selectedGameId === game.id ? '#1d4ed8' : '#1e293b',
                      mb: 1
                    }}
                  >
                    {game.title}
                  </Typography>
                  <Chip
                    label={game.subject}
                    size="small"
                    sx={{
                      backgroundColor: '#e0e7ff',
                      color: '#3730a3',
                      fontWeight: 500,
                      fontSize: '0.75rem'
                    }}
                  />
                </Box>

                {/* Description */}
                <Typography 
                  variant="body2" 
                  color="text.secondary"
                  sx={{ 
                    mb: 2, 
                    lineHeight: 1.6,
                    flexGrow: 1
                  }}
                >
                  {game.description}
                </Typography>

                {/* Game Details */}
                <Box sx={{ mt: 'auto' }}>
                  <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
                    <Chip
                      label={game.difficulty}
                      size="small"
                      sx={{
                        backgroundColor: getDifficultyColor(game.difficulty) + '20',
                        color: getDifficultyColor(game.difficulty),
                        fontWeight: 600,
                        fontSize: '0.7rem'
                      }}
                    />
                    <Typography variant="caption" color="text.secondary" sx={{ fontWeight: 500 }}>
                      ⏱️ {game.duration}
                    </Typography>
                  </Box>

                  {/* Skills */}
                  <Box display="flex" flexWrap="wrap" gap={0.5} mb={2}>
                    {game.skills.map((skill) => (
                      <Chip
                        key={skill}
                        label={skill}
                        size="small"
                        variant="outlined"
                        sx={{
                          fontSize: '0.65rem',
                          height: '24px',
                          borderColor: '#cbd5e1',
                          color: '#475569'
                        }}
                      />
                    ))}
                  </Box>

                  {/* Selection Indicator */}
                  {selectedGameId === game.id && (
                    <Box 
                      textAlign="center" 
                      sx={{
                        backgroundColor: '#10b981',
                        color: 'white',
                        borderRadius: '8px',
                        py: 1,
                        fontWeight: 600
                      }}
                    >
                      ✓ Selected
                    </Box>
                  )}
                </Box>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>
      
      {selectedGameId && (
        <Box textAlign="center" mt={4}>
          <Button
            variant="contained"
            size="large"
            onClick={() => onGameSelect(selectedGameId)}
            sx={{
              background: 'linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%)',
              borderRadius: '12px',
              px: 4,
              py: 1.5,
              fontSize: '1.1rem',
              fontWeight: 600,
              textTransform: 'none',
              boxShadow: '0 4px 16px rgba(37, 99, 235, 0.3)',
              '&:hover': {
                background: 'linear-gradient(135deg, #1d4ed8 0%, #1e40af 100%)',
                boxShadow: '0 6px 24px rgba(37, 99, 235, 0.4)',
                transform: 'translateY(-2px)',
              },
            }}
          >
            🚀 Start Learning Adventure!
          </Button>
        </Box>
      )}
    </Box>
  );
};

export default GameSelection;