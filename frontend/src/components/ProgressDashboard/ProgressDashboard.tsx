import React, { useState, useMemo } from 'react';
import {
  Box,
  Container,
  Paper,
  Typography,
  Grid,
  Card,
  CardContent,
  Button,
  Tabs,
  Tab,
  Chip,
  LinearProgress,
  Alert,
  CircularProgress,
  useTheme,
} from '@mui/material';
import {
  TrendingUp,
  School,
  Timer,
  EmojiEvents,
  Assessment,
  Download,
  Visibility,
  VisibilityOff,
} from '@mui/icons-material';
import { LineChart, Line, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import { styled } from '@mui/material/styles';

interface ProgressDashboardProps {
  childId: number;
  userRole: 'parent' | 'teacher';
  className?: string;
}

interface ProgressData {
  learningAchievements: Achievement[];
  timeSpent: TimeSpentData[];
  skillDevelopment: SkillMetric[];
  attentionPatterns: AttentionData[];
  behavioralAdaptations: AdaptationLog[];
  milestones: Milestone[];
}

interface Achievement {
  id: string;
  title: string;
  description: string;
  dateEarned: Date;
  category: string;
  icon: string;
}

interface TimeSpentData {
  date: string;
  minutes: number;
  subject: string;
}

interface SkillMetric {
  skill: string;
  level: number;
  progress: number;
  trend: 'up' | 'down' | 'stable';
}

interface AttentionData {
  date: string;
  focusDuration: number;
  distractionCount: number;
  optimalTime: string;
}

interface AdaptationLog {
  timestamp: Date;
  trigger: string;
  response: string;
  effectiveness: number;
}

interface Milestone {
  id: string;
  title: string;
  description: string;
  achievedDate: Date;
  category: string;
}

const StyledContainer = styled(Container)(({ theme }) => ({
  padding: theme.spacing(3),
  minHeight: '100vh',
}));

const DashboardCard = styled(Card)(({ theme }) => ({
  height: '100%',
  display: 'flex',
  flexDirection: 'column',
  transition: 'transform 0.2s, box-shadow 0.2s',
  '&:hover': {
    transform: 'translateY(-4px)',
    boxShadow: theme.shadows[8],
  },
  '&:focus-within': {
    outline: `3px solid ${theme.palette.primary.main}`,
    outlineOffset: '2px',
  },
}));

const MetricCard = styled(Paper)(({ theme }) => ({
  padding: theme.spacing(2),
  display: 'flex',
  alignItems: 'center',
  gap: theme.spacing(2),
  height: '100%',
}));

const IconWrapper = styled(Box)(({ theme }) => ({
  width: 56,
  height: 56,
  borderRadius: '50%',
  display: 'flex',
  alignItems: 'center',
  justifyContent: 'center',
  backgroundColor: theme.palette.primary.light,
  color: theme.palette.primary.contrastText,
}));

export const ProgressDashboard: React.FC<ProgressDashboardProps> = ({
  childId,
  userRole,
  className,
}) => {
  const theme = useTheme();
  const [activeTab, setActiveTab] = useState(0);
  const [isLoading, setIsLoading] = useState(false);
  const [showSensitiveData, setShowSensitiveData] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Mock data - in real implementation, this would come from API
  const progressData: ProgressData = useMemo(() => ({
    learningAchievements: [
      {
        id: '1',
        title: 'Math Master',
        description: 'Completed 10 math exercises',
        dateEarned: new Date('2024-01-15'),
        category: 'Math',
        icon: '🏆',
      },
      {
        id: '2',
        title: 'Reading Star',
        description: 'Read 5 stories',
        dateEarned: new Date('2024-01-20'),
        category: 'Reading',
        icon: '⭐',
      },
    ],
    timeSpent: [
      { date: '2024-01-15', minutes: 45, subject: 'Math' },
      { date: '2024-01-16', minutes: 30, subject: 'Reading' },
      { date: '2024-01-17', minutes: 60, subject: 'Math' },
      { date: '2024-01-18', minutes: 40, subject: 'Science' },
      { date: '2024-01-19', minutes: 50, subject: 'Reading' },
    ],
    skillDevelopment: [
      { skill: 'Addition', level: 3, progress: 75, trend: 'up' },
      { skill: 'Reading Comprehension', level: 2, progress: 60, trend: 'up' },
      { skill: 'Pattern Recognition', level: 4, progress: 85, trend: 'stable' },
      { skill: 'Memory', level: 3, progress: 70, trend: 'up' },
    ],
    attentionPatterns: [
      { date: '2024-01-15', focusDuration: 12, distractionCount: 3, optimalTime: '10:00 AM' },
      { date: '2024-01-16', focusDuration: 15, distractionCount: 2, optimalTime: '10:00 AM' },
      { date: '2024-01-17', focusDuration: 18, distractionCount: 1, optimalTime: '10:30 AM' },
      { date: '2024-01-18', focusDuration: 14, distractionCount: 2, optimalTime: '10:00 AM' },
    ],
    behavioralAdaptations: [
      {
        timestamp: new Date('2024-01-15T10:30:00'),
        trigger: 'Distraction detected (pause > 10s)',
        response: 'Switched to micro-games, increased reward frequency',
        effectiveness: 85,
      },
      {
        timestamp: new Date('2024-01-16T11:00:00'),
        trigger: 'Sustained focus for 5+ minutes',
        response: 'Gradually increased task complexity',
        effectiveness: 90,
      },
    ],
    milestones: [
      {
        id: '1',
        title: 'First Week Complete',
        description: 'Completed first week of learning activities',
        achievedDate: new Date('2024-01-21'),
        category: 'General',
      },
    ],
  }), []);

  const handleTabChange = (event: React.SyntheticEvent, newValue: number) => {
    setActiveTab(newValue);
  };

  const handleExportReport = () => {
    // In real implementation, this would generate and download an IEP-compatible report
    console.log('Exporting IEP-compatible report for child:', childId);
  };

  const calculateTotalTime = useMemo(() => {
    return progressData.timeSpent.reduce((total, day) => total + day.minutes, 0);
  }, [progressData.timeSpent]);

  const calculateAverageAttention = useMemo(() => {
    const total = progressData.attentionPatterns.reduce((sum, day) => sum + day.focusDuration, 0);
    return Math.round(total / progressData.attentionPatterns.length);
  }, [progressData.attentionPatterns]);

  if (isLoading) {
    return (
      <StyledContainer maxWidth="xl">
        <Box display="flex" justifyContent="center" alignItems="center" minHeight="50vh">
          <CircularProgress size={60} />
          <Typography variant="h6" sx={{ ml: 2 }}>
            Loading progress data...
          </Typography>
        </Box>
      </StyledContainer>
    );
  }

  if (error) {
    return (
      <StyledContainer maxWidth="xl">
        <Alert severity="error" sx={{ mt: 2 }}>
          <Typography variant="h6">Unable to load progress data</Typography>
          <Typography variant="body2">{error}</Typography>
        </Alert>
      </StyledContainer>
    );
  }

  return (
    <StyledContainer 
      maxWidth="xl" 
      className={className}
      role="main"
      aria-label={`Progress Dashboard for ${userRole}`}
    >
      {/* Header */}
      <Box mb={4}>
        <Typography variant="h3" component="h1" gutterBottom>
          📊 Progress Dashboard
        </Typography>
        <Typography variant="subtitle1" color="text.secondary">
          {userRole === 'parent' ? 'Track your child\'s learning journey' : 'Monitor student progress and insights'}
        </Typography>
      </Box>

      {/* Quick Stats */}
      <Grid container spacing={3} mb={4}>
        <Grid item xs={12} sm={6} md={3}>
          <MetricCard elevation={2}>
            <IconWrapper>
              <Timer fontSize="large" />
            </IconWrapper>
            <Box>
              <Typography variant="h4" component="div">
                {calculateTotalTime}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Minutes Learned
              </Typography>
            </Box>
          </MetricCard>
        </Grid>

        <Grid item xs={12} sm={6} md={3}>
          <MetricCard elevation={2}>
            <IconWrapper sx={{ backgroundColor: theme.palette.success.light }}>
              <EmojiEvents fontSize="large" />
            </IconWrapper>
            <Box>
              <Typography variant="h4" component="div">
                {progressData.learningAchievements.length}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Achievements
              </Typography>
            </Box>
          </MetricCard>
        </Grid>

        <Grid item xs={12} sm={6} md={3}>
          <MetricCard elevation={2}>
            <IconWrapper sx={{ backgroundColor: theme.palette.info.light }}>
              <TrendingUp fontSize="large" />
            </IconWrapper>
            <Box>
              <Typography variant="h4" component="div">
                {calculateAverageAttention}m
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Avg Focus Time
              </Typography>
            </Box>
          </MetricCard>
        </Grid>

        <Grid item xs={12} sm={6} md={3}>
          <MetricCard elevation={2}>
            <IconWrapper sx={{ backgroundColor: theme.palette.warning.light }}>
              <School fontSize="large" />
            </IconWrapper>
            <Box>
              <Typography variant="h4" component="div">
                {progressData.skillDevelopment.length}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Skills Tracked
              </Typography>
            </Box>
          </MetricCard>
        </Grid>
      </Grid>

      {/* Action Buttons */}
      <Box mb={3} display="flex" gap={2} flexWrap="wrap">
        <Button
          variant="contained"
          startIcon={<Download />}
          onClick={handleExportReport}
          aria-label="Export IEP-compatible report"
        >
          Export IEP Report
        </Button>
        {userRole === 'teacher' && (
          <Button
            variant="outlined"
            startIcon={showSensitiveData ? <VisibilityOff /> : <Visibility />}
            onClick={() => setShowSensitiveData(!showSensitiveData)}
            aria-label={showSensitiveData ? "Hide sensitive data" : "Show sensitive data"}
            aria-pressed={showSensitiveData}
          >
            {showSensitiveData ? 'Hide' : 'Show'} Detailed Data
          </Button>
        )}
      </Box>

      {/* Tabs */}
      <Paper sx={{ mb: 3 }}>
        <Tabs
          value={activeTab}
          onChange={handleTabChange}
          variant="scrollable"
          scrollButtons="auto"
          aria-label="Progress dashboard tabs"
        >
          <Tab label="Overview" id="tab-0" aria-controls="tabpanel-0" />
          <Tab label="Skills" id="tab-1" aria-controls="tabpanel-1" />
          <Tab label="Attention Patterns" id="tab-2" aria-controls="tabpanel-2" />
          <Tab label="Adaptations" id="tab-3" aria-controls="tabpanel-3" />
          <Tab label="Achievements" id="tab-4" aria-controls="tabpanel-4" />
        </Tabs>
      </Paper>

      {/* Tab Panels */}
      {/* Overview Tab */}
      <Box role="tabpanel" hidden={activeTab !== 0} id="tabpanel-0" aria-labelledby="tab-0">
        {activeTab === 0 && (
          <Grid container spacing={3}>
            <Grid item xs={12} md={8}>
              <DashboardCard>
                <CardContent>
                  <Typography variant="h6" gutterBottom>
                    Learning Time by Day
                  </Typography>
                  <ResponsiveContainer width="100%" height={300}>
                    <BarChart data={progressData.timeSpent}>
                      <CartesianGrid strokeDasharray="3 3" />
                      <XAxis dataKey="date" />
                      <YAxis label={{ value: 'Minutes', angle: -90, position: 'insideLeft' }} />
                      <Tooltip />
                      <Legend />
                      <Bar dataKey="minutes" fill={theme.palette.primary.main} name="Time Spent (minutes)" />
                    </BarChart>
                  </ResponsiveContainer>
                </CardContent>
              </DashboardCard>
            </Grid>

            <Grid item xs={12} md={4}>
              <DashboardCard>
                <CardContent>
                  <Typography variant="h6" gutterBottom>
                    Recent Milestones
                  </Typography>
                  <Box>
                    {progressData.milestones.map((milestone) => (
                      <Box key={milestone.id} mb={2}>
                        <Typography variant="subtitle2" gutterBottom>
                          {milestone.title}
                        </Typography>
                        <Typography variant="body2" color="text.secondary">
                          {milestone.description}
                        </Typography>
                        <Typography variant="caption" color="text.secondary">
                          {milestone.achievedDate.toLocaleDateString()}
                        </Typography>
                      </Box>
                    ))}
                  </Box>
                </CardContent>
              </DashboardCard>
            </Grid>
          </Grid>
        )}
      </Box>

      {/* Skills Tab */}
      <Box role="tabpanel" hidden={activeTab !== 1} id="tabpanel-1" aria-labelledby="tab-1">
        {activeTab === 1 && (
          <Grid container spacing={3}>
            {progressData.skillDevelopment.map((skill) => (
              <Grid item xs={12} md={6} key={skill.skill}>
                <DashboardCard>
                  <CardContent>
                    <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
                      <Typography variant="h6">{skill.skill}</Typography>
                      <Chip
                        label={`Level ${skill.level}`}
                        color="primary"
                        size="small"
                      />
                    </Box>
                    <Box mb={1}>
                      <Box display="flex" justifyContent="space-between" mb={0.5}>
                        <Typography variant="body2" color="text.secondary">
                          Progress
                        </Typography>
                        <Typography variant="body2" color="text.secondary">
                          {skill.progress}%
                        </Typography>
                      </Box>
                      <LinearProgress
                        variant="determinate"
                        value={skill.progress}
                        sx={{ height: 8, borderRadius: 4 }}
                      />
                    </Box>
                    <Box display="flex" alignItems="center" gap={1}>
                      <Typography variant="caption" color="text.secondary">
                        Trend:
                      </Typography>
                      <Chip
                        label={skill.trend}
                        size="small"
                        color={skill.trend === 'up' ? 'success' : skill.trend === 'down' ? 'error' : 'default'}
                        icon={skill.trend === 'up' ? <TrendingUp /> : undefined}
                      />
                    </Box>
                  </CardContent>
                </DashboardCard>
              </Grid>
            ))}
          </Grid>
        )}
      </Box>

      {/* Attention Patterns Tab */}
      <Box role="tabpanel" hidden={activeTab !== 2} id="tabpanel-2" aria-labelledby="tab-2">
        {activeTab === 2 && (
          <Grid container spacing={3}>
            <Grid item xs={12}>
              <DashboardCard>
                <CardContent>
                  <Typography variant="h6" gutterBottom>
                    Focus Duration Over Time
                  </Typography>
                  <ResponsiveContainer width="100%" height={300}>
                    <LineChart data={progressData.attentionPatterns}>
                      <CartesianGrid strokeDasharray="3 3" />
                      <XAxis dataKey="date" />
                      <YAxis label={{ value: 'Minutes', angle: -90, position: 'insideLeft' }} />
                      <Tooltip />
                      <Legend />
                      <Line
                        type="monotone"
                        dataKey="focusDuration"
                        stroke={theme.palette.primary.main}
                        strokeWidth={2}
                        name="Focus Duration (min)"
                      />
                      <Line
                        type="monotone"
                        dataKey="distractionCount"
                        stroke={theme.palette.error.main}
                        strokeWidth={2}
                        name="Distractions"
                      />
                    </LineChart>
                  </ResponsiveContainer>
                </CardContent>
              </DashboardCard>
            </Grid>

            <Grid item xs={12}>
              <DashboardCard>
                <CardContent>
                  <Typography variant="h6" gutterBottom>
                    Optimal Learning Times
                  </Typography>
                  <Alert severity="info" sx={{ mt: 2 }}>
                    Based on attention patterns, the optimal learning time is around{' '}
                    <strong>{progressData.attentionPatterns[0]?.optimalTime}</strong>
                  </Alert>
                </CardContent>
              </DashboardCard>
            </Grid>
          </Grid>
        )}
      </Box>

      {/* Adaptations Tab */}
      <Box role="tabpanel" hidden={activeTab !== 3} id="tabpanel-3" aria-labelledby="tab-3">
        {activeTab === 3 && (
          <Grid container spacing={3}>
            <Grid item xs={12}>
              <DashboardCard>
                <CardContent>
                  <Typography variant="h6" gutterBottom>
                    Behavioral Adaptations Log
                  </Typography>
                  <Typography variant="body2" color="text.secondary" mb={2}>
                    Track how the system adapts to behavioral patterns
                  </Typography>
                  {progressData.behavioralAdaptations.map((adaptation, index) => (
                    <Paper key={index} sx={{ p: 2, mb: 2 }} variant="outlined">
                      <Box display="flex" justifyContent="space-between" alignItems="start" mb={1}>
                        <Typography variant="subtitle2">
                          {adaptation.timestamp.toLocaleString()}
                        </Typography>
                        <Chip
                          label={`${adaptation.effectiveness}% effective`}
                          size="small"
                          color={adaptation.effectiveness >= 80 ? 'success' : 'warning'}
                        />
                      </Box>
                      <Typography variant="body2" color="text.secondary" gutterBottom>
                        <strong>Trigger:</strong> {adaptation.trigger}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        <strong>Response:</strong> {adaptation.response}
                      </Typography>
                    </Paper>
                  ))}
                </CardContent>
              </DashboardCard>
            </Grid>
          </Grid>
        )}
      </Box>

      {/* Achievements Tab */}
      <Box role="tabpanel" hidden={activeTab !== 4} id="tabpanel-4" aria-labelledby="tab-4">
        {activeTab === 4 && (
          <Grid container spacing={3}>
            {progressData.learningAchievements.map((achievement) => (
              <Grid item xs={12} sm={6} md={4} key={achievement.id}>
                <DashboardCard>
                  <CardContent sx={{ textAlign: 'center' }}>
                    <Typography variant="h1" component="div" mb={2}>
                      {achievement.icon}
                    </Typography>
                    <Typography variant="h6" gutterBottom>
                      {achievement.title}
                    </Typography>
                    <Typography variant="body2" color="text.secondary" mb={2}>
                      {achievement.description}
                    </Typography>
                    <Chip
                      label={achievement.category}
                      size="small"
                      color="primary"
                    />
                    <Typography variant="caption" display="block" mt={1} color="text.secondary">
                      Earned: {achievement.dateEarned.toLocaleDateString()}
                    </Typography>
                  </CardContent>
                </DashboardCard>
              </Grid>
            ))}
          </Grid>
        )}
      </Box>
    </StyledContainer>
  );
};

export default ProgressDashboard;