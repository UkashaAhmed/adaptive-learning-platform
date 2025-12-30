import React, { useState, useEffect } from 'react';
import {
  Box,
  Typography,
  Card,
  CardContent,
  CardActionArea,
  Grid,
  Button,
  Avatar,
  Chip,
  LinearProgress,
  useTheme,
} from '@mui/material';
import { styled } from '@mui/material/styles';
import axios from 'axios';
import { CreateChildDialog } from './CreateChildDialog';

interface Child {
  id: number;
  name: string;
  age: number;
  avatar: string;
  neurodivergences: string[];
  learningPreferences: {
    preferredSubjects: string[];
    difficultyLevel: string;
    sessionLength: string;
  };
  progress: {
    totalActivitiesCompleted: number;
    currentStreak: number;
    favoriteSubject: string;
    averageAccuracy: number;
  };
}

interface UserSelectionProps {
  onChildSelect: (child: Child) => void;
  selectedChildId?: number;
}

const UserCard = styled(Card)(({ theme }) => ({
  height: '100%',
  transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
  border: '2px solid transparent',
  borderRadius: '16px',
  background: 'linear-gradient(135deg, #ffffff 0%, #f9fafb 100%)',
  boxShadow: '0 4px 16px rgba(0,0,0,0.08)',
  '&:hover': {
    transform: 'translateY(-8px)',
    boxShadow: '0 12px 40px rgba(0,0,0,0.15)',
    border: `2px solid ${theme.palette.primary.main}`,
  },
  '&:focus-within': {
    outline: `3px solid ${theme.palette.primary.main}`,
    outlineOffset: '2px',
  },
}));

const SelectedCard = styled(UserCard)(({ theme }) => ({
  border: `3px solid ${theme.palette.primary.main}`,
  background: 'linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%)',
  boxShadow: '0 8px 32px rgba(37, 99, 235, 0.2)',
  '&:hover': {
    border: `3px solid ${theme.palette.primary.dark}`,
    boxShadow: '0 12px 40px rgba(37, 99, 235, 0.3)',
  },
}));

const StatsBox = styled(Box)(({ theme }) => ({
  background: 'linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%)',
  borderRadius: '12px',
  padding: theme.spacing(2),
  margin: theme.spacing(1.5, 0),
  border: '1px solid #cbd5e1',
}));

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8081';

export const UserSelection: React.FC<UserSelectionProps> = ({
  onChildSelect,
  selectedChildId,
}) => {
  const theme = useTheme();
  const [children, setChildren] = useState<Child[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [createDialogOpen, setCreateDialogOpen] = useState(false);

  const getAvatarForChild = (firstName: string) => {
    const avatars = ['🧒', '👧', '🧑', '👶', '🧑', '👨', '👩'];
    const index = (firstName?.length || 0) % avatars.length;
    return avatars[index];
  };

  const fetchChildren = async () => {
    try {
      setLoading(true);
      const response = await axios.get(`${API_BASE_URL}/api/users/children`);
      const transformedChildren = response.data.map((child: any) => ({
        id: child.id,
        name: child.name || `${child.firstName || 'User'} ${child.lastName || ''}`.trim(),
        age: child.age || 8,
        avatar: getAvatarForChild(child.firstName || child.name || 'User'),
        neurodivergences: child.neurodivergences || [],
        learningPreferences: {
          preferredSubjects: child.learningProfile?.preferredSubjects || ['Math', 'Reading'],
          difficultyLevel: child.learningProfile?.difficultyLevel || 'NORMAL',
          sessionLength: child.learningProfile?.sessionLength || '30 minutes',
        },
        progress: {
          totalActivitiesCompleted: child.progress?.totalActivitiesCompleted || 0,
          currentStreak: child.progress?.currentStreak || 0,
          favoriteSubject: child.progress?.favoriteSubject || 'Math',
          averageAccuracy: child.progress?.averageAccuracy || 0.75,
        },
      }));
      setChildren(transformedChildren);
      setError(null);
    } catch (err) {
      console.error('Failed to fetch children:', err);
      setError('Failed to load user profiles. Please try logging in again.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchChildren();
  }, []);

  const handleChildSelect = (child: Child) => {
    onChildSelect(child);
  };

  const getDifficultyColor = (level: string) => {
    switch (level) {
      case 'EASY': return theme.palette.success.main;
      case 'NORMAL': return theme.palette.warning.main;
      case 'HARD': return theme.palette.error.main;
      default: return theme.palette.info.main;
    }
  };

  const getNeurodivergenceColor = (type: string) => {
    switch (type) {
      case 'ADHD': return theme.palette.primary.main;
      case 'Autism': return theme.palette.secondary.main;
      case 'Dyslexia': return theme.palette.info.main;
      default: return theme.palette.grey[500];
    }
  };

  if (loading) {
    return (
      <Box textAlign="center" py={4}>
        <Typography variant="h6" gutterBottom>
          Loading user profiles...
        </Typography>
        <LinearProgress sx={{ maxWidth: 300, mx: 'auto' }} />
      </Box>
    );
  }

  if (error) {
    return (
      <Box textAlign="center" py={4}>
        <Typography variant="h6" color="error" gutterBottom>
          {error}
        </Typography>
        <Button variant="contained" onClick={() => window.location.reload()}>
          Try Again
        </Button>
      </Box>
    );
  }

  return (
    <Box sx={{ 
      maxWidth: '1200px', 
      mx: 'auto', 
      p: 3,
      background: 'linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%)',
      borderRadius: '20px',
      minHeight: 'calc(100vh - 120px)'
    }}>
      <Box textAlign="center" mb={5}>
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
          👋 Welcome to Adaptive Learning!
        </Typography>
        <Typography 
          variant="h5" 
          color="text.secondary"
          sx={{ fontWeight: 400 }}
        >
          Choose your profile to start your learning journey
        </Typography>
      </Box>

      <Grid container spacing={3} sx={{ mt: 2 }}>
        {children.map((child) => {
          const CardComponent = selectedChildId === child.id ? SelectedCard : UserCard;
          
          return (
            <Grid item xs={12} sm={6} md={4} key={child.id}>
              <CardComponent>
                <CardActionArea
                  onClick={() => handleChildSelect(child)}
                  sx={{ height: '100%', p: 0 }}
                >
                  <CardContent sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
                    {/* Avatar and Basic Info */}
                    <Box textAlign="center" mb={2}>
                      <Avatar
                        sx={{
                          width: 90,
                          height: 90,
                          fontSize: '3.5rem',
                          mx: 'auto',
                          mb: 2,
                          background: selectedChildId === child.id 
                            ? 'linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%)'
                            : 'linear-gradient(135deg, #60a5fa 0%, #3b82f6 100%)',
                          boxShadow: '0 4px 16px rgba(37, 99, 235, 0.3)',
                        }}
                      >
                        {child.avatar}
                      </Avatar>
                      <Typography 
                        variant="h5" 
                        component="h2" 
                        sx={{ 
                          fontWeight: 600,
                          color: selectedChildId === child.id ? '#1d4ed8' : '#1e293b',
                          mb: 1
                        }}
                      >
                        {child.name}
                      </Typography>
                      <Chip
                        label={`Age ${child.age}`}
                        size="small"
                        sx={{
                          backgroundColor: '#e0e7ff',
                          color: '#3730a3',
                          fontWeight: 500
                        }}
                      />
                    </Box>

                    {/* Neurodivergences */}
                    <Box mb={2}>
                      <Typography variant="body2" gutterBottom sx={{ fontWeight: 500, color: '#374151' }}>
                        Learning Profile:
                      </Typography>
                      <Box display="flex" flexWrap="wrap" gap={0.5}>
                        {child.neurodivergences.map((nd) => (
                          <Chip
                            key={nd}
                            label={nd}
                            size="small"
                            sx={{
                              backgroundColor: getNeurodivergenceColor(nd) + '20',
                              color: getNeurodivergenceColor(nd),
                              fontWeight: 600,
                              fontSize: '0.75rem',
                              borderRadius: '8px'
                            }}
                          />
                        ))}
                      </Box>
                    </Box>

                    {/* Learning Preferences */}
                    <Box mb={2}>
                      <Typography variant="body2" gutterBottom sx={{ fontWeight: 500, color: '#374151' }}>
                        Favorite Subjects:
                      </Typography>
                      <Box display="flex" flexWrap="wrap" gap={0.5}>
                        {child.learningPreferences.preferredSubjects.map((subject) => (
                          <Chip
                            key={subject}
                            label={subject}
                            size="small"
                            variant="outlined"
                            sx={{
                              borderColor: '#2563eb',
                              color: '#2563eb',
                              fontWeight: 500,
                              fontSize: '0.75rem',
                              borderRadius: '8px',
                              '&:hover': {
                                backgroundColor: '#eff6ff'
                              }
                            }}
                          />
                        ))}
                      </Box>
                    </Box>

                    {/* Progress Stats */}
                    <StatsBox sx={{ mt: 'auto' }}>
                      <Typography variant="body2" gutterBottom sx={{ fontWeight: 600, color: '#374151' }}>
                        📊 Progress Stats
                      </Typography>
                      <Box display="flex" justifyContent="space-between" mb={1}>
                        <Typography variant="caption" sx={{ color: '#6b7280', fontWeight: 500 }}>
                          Activities: {child.progress.totalActivitiesCompleted}
                        </Typography>
                        <Typography variant="caption" sx={{ color: '#6b7280', fontWeight: 500 }}>
                          Streak: {child.progress.currentStreak} 🔥
                        </Typography>
                      </Box>
                      <Box display="flex" justifyContent="space-between" mb={1}>
                        <Typography variant="caption" sx={{ color: '#6b7280', fontWeight: 500 }}>
                          Accuracy: {Math.round(child.progress.averageAccuracy * 100)}%
                        </Typography>
                        <Typography variant="caption" sx={{ color: '#6b7280', fontWeight: 500 }}>
                          ❤️ {child.progress.favoriteSubject}
                        </Typography>
                      </Box>
                      
                      {/* Difficulty Level */}
                      <Box display="flex" alignItems="center" gap={1} mt={1.5}>
                        <Typography variant="caption" sx={{ color: '#6b7280', fontWeight: 500 }}>
                          Level:
                        </Typography>
                        <Chip
                          label={child.learningPreferences.difficultyLevel}
                          size="small"
                          sx={{
                            backgroundColor: getDifficultyColor(child.learningPreferences.difficultyLevel) + '20',
                            color: getDifficultyColor(child.learningPreferences.difficultyLevel),
                            fontWeight: 600,
                            fontSize: '0.7rem',
                            borderRadius: '6px'
                          }}
                        />
                      </Box>
                    </StatsBox>

                    {selectedChildId === child.id && (
                      <Box textAlign="center" mt={2}>
                        <Chip
                          label="✓ Selected"
                          sx={{
                            backgroundColor: '#10b981',
                            color: 'white',
                            fontWeight: 600,
                            fontSize: '0.8rem'
                          }}
                        />
                      </Box>
                    )}
                  </CardContent>
                </CardActionArea>
              </CardComponent>
            </Grid>
          );
        })}
      </Grid>

      {/* Add New User Button */}
      <Box textAlign="center" mt={4}>
        <Button
          variant="outlined"
          size="large"
          sx={{
            minHeight: '70px',
            px: 4,
            borderStyle: 'dashed',
            borderWidth: 2,
            borderColor: '#94a3b8',
            color: '#64748b',
            borderRadius: '16px',
            fontSize: '1.1rem',
            fontWeight: 500,
            '&:hover': {
              borderColor: '#2563eb',
              color: '#2563eb',
              backgroundColor: '#eff6ff',
              transform: 'translateY(-2px)',
            },
            transition: 'all 0.2s ease'
          }}
          onClick={() => setCreateDialogOpen(true)}
        >
          ➕ Add New Learner
        </Button>
      </Box>

      {selectedChildId && (
        <Box textAlign="center" mt={4}>
          <Button
            variant="contained"
            size="large"
            sx={{
              minHeight: '60px',
              px: 6,
              fontSize: '1.2rem',
              fontWeight: 600,
              borderRadius: '16px',
              background: 'linear-gradient(135deg, #10b981 0%, #059669 100%)',
              boxShadow: '0 4px 16px rgba(16, 185, 129, 0.3)',
              textTransform: 'none',
              '&:hover': {
                background: 'linear-gradient(135deg, #059669 0%, #047857 100%)',
                boxShadow: '0 6px 24px rgba(16, 185, 129, 0.4)',
                transform: 'translateY(-2px)',
              },
              transition: 'all 0.2s ease'
            }}
            onClick={() => {
              const selectedChild = children.find(c => c.id === selectedChildId);
              if (selectedChild) {
                onChildSelect(selectedChild);
              }
            }}
          >
            Start Learning Journey! 🚀
          </Button>
        </Box>
      )}

      <CreateChildDialog
        open={createDialogOpen}
        onClose={() => setCreateDialogOpen(false)}
        onChildCreated={fetchChildren}
      />
    </Box>
  );
};

export default UserSelection;