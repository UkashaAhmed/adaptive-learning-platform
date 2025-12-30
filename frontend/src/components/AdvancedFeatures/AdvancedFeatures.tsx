import React, { useState, useEffect, useCallback } from 'react';
import {
  Box,
  Paper,
  Typography,
  Button,
  Switch,
  FormControlLabel,
  Tabs,
  Tab,
  Alert,
  CircularProgress,
  Chip,
  Card,
  CardContent,
  CardActions,
  List,
  ListItem,
  ListItemText,
  ListItemIcon,
  Divider,
  useTheme,
} from '@mui/material';
import {
  Visibility,
  Face,
  Psychology,
  Language,
  Settings,
  PlayArrow,
  Stop,
  Refresh,
} from '@mui/icons-material';
import { styled } from '@mui/material/styles';
import { useEyeTracking } from '../../hooks/useEyeTracking';
import { useFacialRecognition } from '../../hooks/useFacialRecognition';
import { useFocusCoaching } from '../../hooks/useFocusCoaching';
import { useMultilingualLocalization } from '../../hooks/useMultilingualLocalization';

interface AdvancedFeaturesProps {
  childId: number;
  onFeatureToggle?: (feature: string, enabled: boolean) => void;
  className?: string;
}

interface TabPanelProps {
  children?: React.ReactNode;
  index: number;
  value: number;
}

const StyledPaper = styled(Paper)(({ theme }) => ({
  padding: theme.spacing(3),
  borderRadius: theme.spacing(2),
  marginBottom: theme.spacing(2),
}));

const FeatureCard = styled(Card)(({ theme }) => ({
  marginBottom: theme.spacing(2),
  border: `1px solid ${theme.palette.divider}`,
  '&:hover': {
    boxShadow: theme.shadows[4],
  },
}));

const StatusChip = styled(Chip)<{ status: 'active' | 'inactive' | 'error' }>(({ theme, status }) => ({
  backgroundColor: 
    status === 'active' ? theme.palette.success.light :
    status === 'error' ? theme.palette.error.light :
    theme.palette.grey[300],
  color: 
    status === 'active' ? theme.palette.success.contrastText :
    status === 'error' ? theme.palette.error.contrastText :
    theme.palette.text.primary,
}));

function TabPanel(props: TabPanelProps) {
  const { children, value, index, ...other } = props;

  return (
    <div
      role="tabpanel"
      hidden={value !== index}
      id={`advanced-features-tabpanel-${index}`}
      aria-labelledby={`advanced-features-tab-${index}`}
      {...other}
    >
      {value === index && (
        <Box sx={{ p: 3 }}>
          {children}
        </Box>
      )}
    </div>
  );
}

export const AdvancedFeatures: React.FC<AdvancedFeaturesProps> = ({
  childId,
  onFeatureToggle,
  className,
}) => {
  const theme = useTheme();
  const [activeTab, setActiveTab] = useState(0);
  const [featuresEnabled, setFeaturesEnabled] = useState({
    eyeTracking: false,
    facialRecognition: false,
    focusCoaching: false,
    multilingual: true, // Default enabled
  });

  // Initialize advanced features hooks
  const eyeTracking = useEyeTracking(childId, featuresEnabled.eyeTracking);
  const facialRecognition = useFacialRecognition(childId, featuresEnabled.facialRecognition);
  const focusCoaching = useFocusCoaching(childId, featuresEnabled.focusCoaching);
  const localization = useMultilingualLocalization();

  const handleTabChange = (event: React.SyntheticEvent, newValue: number) => {
    setActiveTab(newValue);
  };

  const handleFeatureToggle = useCallback((feature: keyof typeof featuresEnabled, enabled: boolean) => {
    setFeaturesEnabled(prev => ({ ...prev, [feature]: enabled }));
    onFeatureToggle?.(feature, enabled);
  }, [onFeatureToggle]);

  // Eye-tracking controls
  const handleEyeTrackingToggle = useCallback(async (enabled: boolean) => {
    if (enabled) {
      const initialized = await eyeTracking.initializeEyeTracking();
      if (initialized) {
        const calibrated = await eyeTracking.calibrate();
        if (calibrated) {
          eyeTracking.startTracking();
          handleFeatureToggle('eyeTracking', true);
        }
      }
    } else {
      eyeTracking.stopTracking();
      handleFeatureToggle('eyeTracking', false);
    }
  }, [eyeTracking, handleFeatureToggle]);

  // Facial recognition controls
  const handleFacialRecognitionToggle = useCallback(async (enabled: boolean) => {
    if (enabled) {
      const initialized = await facialRecognition.initializeFacialRecognition();
      if (initialized) {
        facialRecognition.startDetection();
        handleFeatureToggle('facialRecognition', true);
      }
    } else {
      facialRecognition.stopDetection();
      handleFeatureToggle('facialRecognition', false);
    }
  }, [facialRecognition, handleFeatureToggle]);

  // Focus coaching controls
  const handleFocusCoachingToggle = useCallback((enabled: boolean) => {
    if (enabled) {
      focusCoaching.startFocusSession(1800); // 30 minutes
      handleFeatureToggle('focusCoaching', true);
    } else {
      focusCoaching.endFocusSession();
      handleFeatureToggle('focusCoaching', false);
    }
  }, [focusCoaching, handleFeatureToggle]);

  return (
    <Box className={className}>
      <StyledPaper>
        <Typography variant="h4" component="h1" gutterBottom>
          🚀 Advanced Features
        </Typography>
        <Typography variant="body1" color="text.secondary" paragraph>
          Enhance your learning experience with cutting-edge adaptive technologies designed specifically for neurodivergent learners.
        </Typography>

        <Box sx={{ borderBottom: 1, borderColor: 'divider', mb: 2 }}>
          <Tabs value={activeTab} onChange={handleTabChange} aria-label="Advanced features tabs">
            <Tab 
              icon={<Visibility />} 
              label="Eye Tracking" 
              id="advanced-features-tab-0"
              aria-controls="advanced-features-tabpanel-0"
            />
            <Tab 
              icon={<Face />} 
              label="Facial Recognition" 
              id="advanced-features-tab-1"
              aria-controls="advanced-features-tabpanel-1"
            />
            <Tab 
              icon={<Psychology />} 
              label="Focus Coaching" 
              id="advanced-features-tab-2"
              aria-controls="advanced-features-tabpanel-2"
            />
            <Tab 
              icon={<Language />} 
              label="Languages" 
              id="advanced-features-tab-3"
              aria-controls="advanced-features-tabpanel-3"
            />
          </Tabs>
        </Box>

        {/* Eye Tracking Tab */}
        <TabPanel value={activeTab} index={0}>
          <FeatureCard>
            <CardContent>
              <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
                <Typography variant="h6" component="h3">
                  👁️ Eye-Tracking Visual Optimization
                </Typography>
                <StatusChip 
                  status={eyeTracking.isTracking ? 'active' : eyeTracking.error ? 'error' : 'inactive'}
                  label={eyeTracking.isTracking ? 'Active' : eyeTracking.error ? 'Error' : 'Inactive'}
                  size="small"
                />
              </Box>
              
              <Typography variant="body2" color="text.secondary" paragraph>
                Uses gaze patterns to optimize visual layout and reduce cognitive load for better learning outcomes.
              </Typography>

              {eyeTracking.error && (
                <Alert severity="error" sx={{ mb: 2 }}>
                  {eyeTracking.error}
                </Alert>
              )}

              <FormControlLabel
                control={
                  <Switch
                    checked={featuresEnabled.eyeTracking}
                    onChange={(e) => handleEyeTrackingToggle(e.target.checked)}
                    disabled={eyeTracking.isTracking}
                  />
                }
                label="Enable Eye-Tracking Optimization"
              />

              {eyeTracking.isTracking && eyeTracking.currentGaze && (
                <Box mt={2}>
                  <Typography variant="subtitle2" gutterBottom>
                    Current Gaze Data:
                  </Typography>
                  <Typography variant="body2">
                    Position: ({Math.round(eyeTracking.currentGaze.x)}, {Math.round(eyeTracking.currentGaze.y)})
                  </Typography>
                  <Typography variant="body2">
                    Fixation Duration: {eyeTracking.currentGaze.fixationDuration?.toFixed(0)}ms
                  </Typography>
                </Box>
              )}

              {eyeTracking.visualOptimization && (
                <Box mt={2}>
                  <Typography variant="subtitle2" gutterBottom>
                    Visual Optimization Recommendations:
                  </Typography>
                  <List dense>
                    <ListItem>
                      <ListItemText 
                        primary="Recommended Layout" 
                        secondary={eyeTracking.visualOptimization.recommendedLayout}
                      />
                    </ListItem>
                    <ListItem>
                      <ListItemText 
                        primary="Optimal Font Size" 
                        secondary={`${eyeTracking.visualOptimization.optimalFontSize}px`}
                      />
                    </ListItem>
                    <ListItem>
                      <ListItemText 
                        primary="Cognitive Load Reduction" 
                        secondary={
                          Object.entries(eyeTracking.visualOptimization.cognitiveLoadReduction)
                            .filter(([_, value]) => value)
                            .map(([key]) => key.replace(/([A-Z])/g, ' $1').toLowerCase())
                            .join(', ') || 'None needed'
                        }
                      />
                    </ListItem>
                  </List>
                </Box>
              )}
            </CardContent>
            <CardActions>
              {eyeTracking.isCalibrated && !eyeTracking.isTracking && (
                <Button 
                  startIcon={<PlayArrow />}
                  onClick={() => eyeTracking.startTracking()}
                  variant="contained"
                  size="small"
                >
                  Start Tracking
                </Button>
              )}
              {eyeTracking.isTracking && (
                <Button 
                  startIcon={<Stop />}
                  onClick={() => eyeTracking.stopTracking()}
                  variant="outlined"
                  size="small"
                >
                  Stop Tracking
                </Button>
              )}
              {!eyeTracking.isCalibrated && featuresEnabled.eyeTracking && (
                <Button 
                  startIcon={<Settings />}
                  onClick={() => eyeTracking.calibrate()}
                  variant="contained"
                  size="small"
                >
                  Calibrate
                </Button>
              )}
            </CardActions>
          </FeatureCard>
        </TabPanel>

        {/* Facial Recognition Tab */}
        <TabPanel value={activeTab} index={1}>
          <FeatureCard>
            <CardContent>
              <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
                <Typography variant="h6" component="h3">
                  😊 Facial Expression Recognition
                </Typography>
                <StatusChip 
                  status={facialRecognition.isDetecting ? 'active' : facialRecognition.error ? 'error' : 'inactive'}
                  label={facialRecognition.isDetecting ? 'Active' : facialRecognition.error ? 'Error' : 'Inactive'}
                  size="small"
                />
              </Box>
              
              <Typography variant="body2" color="text.secondary" paragraph>
                Helps children identify and understand emotional cues through interactive exercises and real-time feedback.
              </Typography>

              {facialRecognition.error && (
                <Alert severity="error" sx={{ mb: 2 }}>
                  {facialRecognition.error}
                </Alert>
              )}

              <FormControlLabel
                control={
                  <Switch
                    checked={featuresEnabled.facialRecognition}
                    onChange={(e) => handleFacialRecognitionToggle(e.target.checked)}
                  />
                }
                label="Enable Facial Expression Recognition"
              />

              {facialRecognition.currentExpression && (
                <Box mt={2}>
                  <Typography variant="subtitle2" gutterBottom>
                    Current Expression Analysis:
                  </Typography>
                  <Typography variant="body2">
                    Dominant Emotion: {facialRecognition.currentExpression.dominantEmotion.emotion} 
                    ({Math.round(facialRecognition.currentExpression.dominantEmotion.confidence * 100)}% confidence)
                  </Typography>
                  <Typography variant="body2">
                    Eye Contact: {facialRecognition.currentExpression.eyeContact ? 'Yes' : 'No'}
                  </Typography>
                  <Typography variant="body2">
                    Attention Level: {Math.round(facialRecognition.currentExpression.attentionLevel * 100)}%
                  </Typography>
                </Box>
              )}

              {facialRecognition.emotionalPattern && (
                <Box mt={2}>
                  <Typography variant="subtitle2" gutterBottom>
                    Emotional Pattern Analysis:
                  </Typography>
                  <Typography variant="body2">
                    State: {facialRecognition.emotionalPattern.emotionalState}
                  </Typography>
                  <Typography variant="body2">
                    Engagement: {Math.round(facialRecognition.emotionalPattern.engagementLevel * 100)}%
                  </Typography>
                  <Typography variant="body2">
                    Social Readiness: {Math.round(facialRecognition.emotionalPattern.socialReadiness * 100)}%
                  </Typography>
                </Box>
              )}

              {facialRecognition.availableExercises.length > 0 && (
                <Box mt={2}>
                  <Typography variant="subtitle2" gutterBottom>
                    Available Emotional Exercises:
                  </Typography>
                  <List dense>
                    {facialRecognition.availableExercises.slice(0, 3).map((exercise) => (
                      <ListItem key={exercise.id}>
                        <ListItemIcon>
                          {exercise.type === 'emotion_identification' && '🎯'}
                          {exercise.type === 'emotion_matching' && '🔗'}
                          {exercise.type === 'social_scenario' && '👥'}
                          {exercise.type === 'empathy_building' && '💝'}
                        </ListItemIcon>
                        <ListItemText 
                          primary={exercise.title}
                          secondary={exercise.description}
                        />
                        <Button 
                          size="small"
                          onClick={() => facialRecognition.startExercise(exercise.id)}
                          disabled={!!facialRecognition.currentExercise}
                        >
                          Start
                        </Button>
                      </ListItem>
                    ))}
                  </List>
                </Box>
              )}
            </CardContent>
          </FeatureCard>
        </TabPanel>

        {/* Focus Coaching Tab */}
        <TabPanel value={activeTab} index={2}>
          <FeatureCard>
            <CardContent>
              <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
                <Typography variant="h6" component="h3">
                  🎯 Focus Coaching & Attention Support
                </Typography>
                <StatusChip 
                  status={focusCoaching.isActive ? 'active' : 'inactive'}
                  label={focusCoaching.isActive ? 'Active Session' : 'No Session'}
                  size="small"
                />
              </Box>
              
              <Typography variant="body2" color="text.secondary" paragraph>
                Provides real-time attention support and redirection strategies tailored to ADHD and attention challenges.
              </Typography>

              <FormControlLabel
                control={
                  <Switch
                    checked={featuresEnabled.focusCoaching}
                    onChange={(e) => handleFocusCoachingToggle(e.target.checked)}
                  />
                }
                label="Enable Focus Coaching"
              />

              {focusCoaching.currentSession && (
                <Box mt={2}>
                  <Typography variant="subtitle2" gutterBottom>
                    Current Focus Session:
                  </Typography>
                  <Typography variant="body2">
                    Duration: {Math.round((Date.now() - focusCoaching.currentSession.startTime.getTime()) / 1000 / 60)} minutes
                  </Typography>
                  <Typography variant="body2">
                    Target: {Math.round(focusCoaching.currentSession.targetDuration / 60)} minutes
                  </Typography>
                  <Typography variant="body2">
                    Interruptions: {focusCoaching.currentSession.interruptions.length}
                  </Typography>
                </Box>
              )}

              {focusCoaching.attentionMetrics && (
                <Box mt={2}>
                  <Typography variant="subtitle2" gutterBottom>
                    Attention Metrics:
                  </Typography>
                  <Typography variant="body2">
                    Focus Score: {Math.round(focusCoaching.attentionMetrics.focusScore * 100)}%
                  </Typography>
                  <Typography variant="body2">
                    Attention Span: {Math.round(focusCoaching.attentionMetrics.attentionSpan)} seconds
                  </Typography>
                  <Typography variant="body2">
                    Distractions: {focusCoaching.attentionMetrics.distractionCount}
                  </Typography>
                </Box>
              )}

              {focusCoaching.currentIntervention && (
                <Alert severity="info" sx={{ mt: 2 }}>
                  <Typography variant="body2">
                    {focusCoaching.currentIntervention}
                  </Typography>
                </Alert>
              )}

              {focusCoaching.attentionMetrics && (
                <Box mt={2}>
                  <Typography variant="subtitle2" gutterBottom>
                    Recommended Focus Strategies:
                  </Typography>
                  <List dense>
                    {focusCoaching.getRecommendedStrategies(focusCoaching.attentionMetrics).map((strategy) => (
                      <ListItem key={strategy.id}>
                        <ListItemIcon>
                          {strategy.type === 'breathing' && '🫁'}
                          {strategy.type === 'movement' && '🏃'}
                          {strategy.type === 'sensory' && '👋'}
                          {strategy.type === 'cognitive' && '🧠'}
                          {strategy.type === 'environmental' && '🌍'}
                        </ListItemIcon>
                        <ListItemText 
                          primary={strategy.name}
                          secondary={`${strategy.duration}s - ${strategy.description}`}
                        />
                        <Button 
                          size="small"
                          onClick={() => focusCoaching.startStrategy(strategy)}
                          disabled={focusCoaching.activeStrategies.some(s => s.id === strategy.id)}
                        >
                          Start
                        </Button>
                      </ListItem>
                    ))}
                  </List>
                </Box>
              )}
            </CardContent>
          </FeatureCard>
        </TabPanel>

        {/* Multilingual Tab */}
        <TabPanel value={activeTab} index={3}>
          <FeatureCard>
            <CardContent>
              <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
                <Typography variant="h6" component="h3">
                  🌍 Multilingual Support
                </Typography>
                <StatusChip 
                  status="active"
                  label={`Active: ${localization.currentLanguage.toUpperCase()}`}
                  size="small"
                />
              </Box>
              
              <Typography variant="body2" color="text.secondary" paragraph>
                Provides localization capabilities for content and interface elements with neurodivergent-friendly features.
              </Typography>

              {localization.isLoading && (
                <Box display="flex" alignItems="center" gap={1} mb={2}>
                  <CircularProgress size={16} />
                  <Typography variant="body2">Loading language...</Typography>
                </Box>
              )}

              {localization.error && (
                <Alert severity="error" sx={{ mb: 2 }}>
                  {localization.error}
                </Alert>
              )}

              <Box mt={2}>
                <Typography variant="subtitle2" gutterBottom>
                  Available Languages:
                </Typography>
                <Box display="flex" flexWrap="wrap" gap={1}>
                  {localization.availableLanguages.map((language) => (
                    <Chip
                      key={language.code}
                      label={`${language.flag} ${language.nativeName}`}
                      variant={localization.currentLanguage === language.code ? 'filled' : 'outlined'}
                      onClick={() => localization.changeLanguage(language.code)}
                      disabled={localization.isLoading}
                    />
                  ))}
                </Box>
              </Box>

              <Box mt={2}>
                <Typography variant="subtitle2" gutterBottom>
                  Current Language Features:
                </Typography>
                <List dense>
                  <ListItem>
                    <ListItemText 
                      primary="Text Direction" 
                      secondary={localization.getLanguageDirection().toUpperCase()}
                    />
                  </ListItem>
                  <ListItem>
                    <ListItemText 
                      primary="Dyslexia-Friendly Fonts" 
                      secondary={localization.getNeurodivergentSupport().dyslexiaFriendlyFonts.join(', ') || 'None'}
                    />
                  </ListItem>
                  <ListItem>
                    <ListItemText 
                      primary="Visual Supports" 
                      secondary={localization.getNeurodivergentSupport().visualSupports ? 'Available' : 'Not available'}
                    />
                  </ListItem>
                  <ListItem>
                    <ListItemText 
                      primary="Simplified Grammar" 
                      secondary={localization.getNeurodivergentSupport().simplifiedGrammar ? 'Available' : 'Not available'}
                    />
                  </ListItem>
                  <ListItem>
                    <ListItemText 
                      primary="Pictorial Support" 
                      secondary={localization.getNeurodivergentSupport().pictorialSupport ? 'Available' : 'Not available'}
                    />
                  </ListItem>
                </List>
              </Box>

              <Box mt={2}>
                <Typography variant="subtitle2" gutterBottom>
                  Sample Translations:
                </Typography>
                <Typography variant="body2">
                  Welcome: {localization.translate('instructions.general.welcome')}
                </Typography>
                <Typography variant="body2">
                  Start Button: {localization.translate('buttons.start')}
                </Typography>
                <Typography variant="body2">
                  Great Job: {localization.translate('feedback.positive.greatJob')}
                </Typography>
              </Box>
            </CardContent>
          </FeatureCard>
        </TabPanel>
      </StyledPaper>
    </Box>
  );
};

export default AdvancedFeatures;