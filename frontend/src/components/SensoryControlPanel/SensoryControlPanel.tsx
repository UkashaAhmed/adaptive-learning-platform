import React, { useState, useCallback } from 'react';
import {
  Box,
  Paper,
  Typography,
  Slider,
  Switch,
  FormControlLabel,
  Button,
  ButtonGroup,
  Divider,
  IconButton,
  Collapse,
  Alert,
  useTheme,
} from '@mui/material';
import {
  VolumeUp,
  VolumeOff,
  Brightness6,
  Speed,
  Palette,
  Close,
  Visibility,
  Animation,
} from '@mui/icons-material';
import { styled } from '@mui/material/styles';

interface SensoryProfile {
  soundSensitivity: 'low' | 'medium' | 'high';
  visualSensitivity: 'low' | 'medium' | 'high';
  motionSensitivity: 'low' | 'medium' | 'high';
  preferredColors?: {
    background: string;
    text: string;
    accent: string;
  };
  animationSpeed: 'slow' | 'normal' | 'fast' | 'none';
  contrastLevel: 'low' | 'normal' | 'high';
  textSize: 'small' | 'normal' | 'large';
  soundEnabled: boolean;
  volume: number; // 0-100
}

interface SensoryControlPanelProps {
  sensoryProfile: SensoryProfile | null;
  onProfileUpdate: (profile: Partial<SensoryProfile>) => void;
  onClose?: () => void;
  className?: string;
}

const StyledPanel = styled(Paper)(({ theme }) => ({
  padding: theme.spacing(3),
  borderRadius: theme.spacing(2),
  backgroundColor: theme.palette.background.paper,
  border: `2px solid ${theme.palette.primary.main}`,
  maxWidth: '600px',
  margin: '0 auto',
}));

const ControlSection = styled(Box)(({ theme }) => ({
  marginBottom: theme.spacing(3),
  '&:last-child': {
    marginBottom: 0,
  },
}));

const SliderContainer = styled(Box)(({ theme }) => ({
  padding: theme.spacing(1, 2),
  '& .MuiSlider-root': {
    '& .MuiSlider-thumb': {
      width: 24,
      height: 24,
      '&:focus, &:hover, &.Mui-active': {
        boxShadow: `0 0 0 8px ${theme.palette.primary.main}33`,
      },
    },
    '& .MuiSlider-track': {
      height: 6,
    },
    '& .MuiSlider-rail': {
      height: 6,
    },
  },
}));

const ColorPresetButton = styled(Button)(({ theme }) => ({
  minWidth: '60px',
  minHeight: '44px',
  margin: theme.spacing(0.5),
  border: '2px solid transparent',
  '&:focus': {
    border: `2px solid ${theme.palette.primary.main}`,
  },
}));

const colorPresets = [
  { name: 'Default', background: '#ffffff', text: '#000000', accent: '#1976d2' },
  { name: 'High Contrast', background: '#000000', text: '#ffffff', accent: '#ffff00' },
  { name: 'Warm', background: '#fdf6e3', text: '#657b83', accent: '#cb4b16' },
  { name: 'Cool', background: '#f0f8ff', text: '#2f4f4f', accent: '#4682b4' },
  { name: 'Soft', background: '#f5f5f5', text: '#555555', accent: '#9c27b0' },
];

export const SensoryControlPanel: React.FC<SensoryControlPanelProps> = ({
  sensoryProfile,
  onProfileUpdate,
  onClose,
  className,
}) => {
  const theme = useTheme();
  const [expandedSections, setExpandedSections] = useState<Set<string>>(new Set(['audio', 'visual']));
  const [showPreview, setShowPreview] = useState(false);

  const toggleSection = useCallback((section: string) => {
    setExpandedSections(prev => {
      const newSet = new Set(prev);
      if (newSet.has(section)) {
        newSet.delete(section);
      } else {
        newSet.add(section);
      }
      return newSet;
    });
  }, []);

  const handleVolumeChange = useCallback((event: Event, newValue: number | number[]) => {
    const volume = Array.isArray(newValue) ? newValue[0] : newValue;
    onProfileUpdate({ volume });
  }, [onProfileUpdate]);

  const handleSoundToggle = useCallback((event: React.ChangeEvent<HTMLInputElement>) => {
    onProfileUpdate({ soundEnabled: event.target.checked });
  }, [onProfileUpdate]);

  const handleAnimationSpeedChange = useCallback((speed: SensoryProfile['animationSpeed']) => {
    onProfileUpdate({ animationSpeed: speed });
  }, [onProfileUpdate]);

  const handleContrastChange = useCallback((level: SensoryProfile['contrastLevel']) => {
    onProfileUpdate({ contrastLevel: level });
  }, [onProfileUpdate]);

  const handleTextSizeChange = useCallback((size: SensoryProfile['textSize']) => {
    onProfileUpdate({ textSize: size });
  }, [onProfileUpdate]);

  const handleColorPresetSelect = useCallback((preset: typeof colorPresets[0]) => {
    onProfileUpdate({
      preferredColors: {
        background: preset.background,
        text: preset.text,
        accent: preset.accent,
      },
    });
  }, [onProfileUpdate]);

  const handleSensitivityChange = useCallback((
    type: 'soundSensitivity' | 'visualSensitivity' | 'motionSensitivity',
    level: 'low' | 'medium' | 'high'
  ) => {
    onProfileUpdate({ [type]: level });
  }, [onProfileUpdate]);

  if (!sensoryProfile) {
    return (
      <Alert severity="info" sx={{ maxWidth: '600px', margin: '0 auto' }}>
        Loading sensory preferences...
      </Alert>
    );
  }

  return (
    <StyledPanel
      className={className}
      role="region"
      aria-label="Sensory Control Panel"
      id="sensory-control-panel"
    >
      {/* Header */}
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
        <Typography variant="h5" component="h2">
          🎛️ Sensory Controls
        </Typography>
        {onClose && (
          <IconButton
            onClick={onClose}
            aria-label="Close sensory controls"
            size="large"
          >
            <Close />
          </IconButton>
        )}
      </Box>

      <Typography variant="body2" color="text.secondary" mb={3}>
        Adjust these settings to make your learning experience more comfortable.
        Press Escape to quickly access these controls anytime.
      </Typography>

      {/* Audio Controls */}
      <ControlSection>
        <Button
          onClick={() => toggleSection('audio')}
          startIcon={<VolumeUp />}
          variant="text"
          fullWidth
          sx={{ justifyContent: 'flex-start', mb: 1 }}
          aria-expanded={expandedSections.has('audio')}
          aria-controls="audio-controls"
        >
          <Typography variant="h6">Audio Settings</Typography>
        </Button>
        
        <Collapse in={expandedSections.has('audio')} id="audio-controls">
          <Box pl={2}>
            <FormControlLabel
              control={
                <Switch
                  checked={sensoryProfile.soundEnabled}
                  onChange={handleSoundToggle}
                  inputProps={{ 'aria-label': 'Enable sound' }}
                />
              }
              label="Enable Sound"
              sx={{ mb: 2 }}
            />
            
            <Box mb={2}>
              <Typography variant="body2" gutterBottom>
                Volume Level
              </Typography>
              <SliderContainer>
                <Slider
                  value={sensoryProfile.volume}
                  onChange={handleVolumeChange}
                  min={0}
                  max={100}
                  step={5}
                  disabled={!sensoryProfile.soundEnabled}
                  valueLabelDisplay="auto"
                  valueLabelFormat={(value) => `${value}%`}
                  aria-label="Volume level"
                  marks={[
                    { value: 0, label: '0%' },
                    { value: 50, label: '50%' },
                    { value: 100, label: '100%' },
                  ]}
                />
              </SliderContainer>
            </Box>

            <Box>
              <Typography variant="body2" gutterBottom>
                Sound Sensitivity
              </Typography>
              <ButtonGroup variant="outlined" size="small" fullWidth>
                {(['low', 'medium', 'high'] as const).map((level) => (
                  <Button
                    key={level}
                    variant={sensoryProfile.soundSensitivity === level ? 'contained' : 'outlined'}
                    onClick={() => handleSensitivityChange('soundSensitivity', level)}
                    aria-pressed={sensoryProfile.soundSensitivity === level}
                  >
                    {level.charAt(0).toUpperCase() + level.slice(1)}
                  </Button>
                ))}
              </ButtonGroup>
            </Box>
          </Box>
        </Collapse>
      </ControlSection>

      <Divider sx={{ my: 2 }} />

      {/* Visual Controls */}
      <ControlSection>
        <Button
          onClick={() => toggleSection('visual')}
          startIcon={<Visibility />}
          variant="text"
          fullWidth
          sx={{ justifyContent: 'flex-start', mb: 1 }}
          aria-expanded={expandedSections.has('visual')}
          aria-controls="visual-controls"
        >
          <Typography variant="h6">Visual Settings</Typography>
        </Button>
        
        <Collapse in={expandedSections.has('visual')} id="visual-controls">
          <Box pl={2}>
            <Box mb={2}>
              <Typography variant="body2" gutterBottom>
                Text Size
              </Typography>
              <ButtonGroup variant="outlined" size="small" fullWidth>
                {(['small', 'normal', 'large'] as const).map((size) => (
                  <Button
                    key={size}
                    variant={sensoryProfile.textSize === size ? 'contained' : 'outlined'}
                    onClick={() => handleTextSizeChange(size)}
                    aria-pressed={sensoryProfile.textSize === size}
                  >
                    {size.charAt(0).toUpperCase() + size.slice(1)}
                  </Button>
                ))}
              </ButtonGroup>
            </Box>

            <Box mb={2}>
              <Typography variant="body2" gutterBottom>
                Contrast Level
              </Typography>
              <ButtonGroup variant="outlined" size="small" fullWidth>
                {(['low', 'normal', 'high'] as const).map((level) => (
                  <Button
                    key={level}
                    variant={sensoryProfile.contrastLevel === level ? 'contained' : 'outlined'}
                    onClick={() => handleContrastChange(level)}
                    aria-pressed={sensoryProfile.contrastLevel === level}
                  >
                    {level.charAt(0).toUpperCase() + level.slice(1)}
                  </Button>
                ))}
              </ButtonGroup>
            </Box>

            <Box mb={2}>
              <Typography variant="body2" gutterBottom>
                Visual Sensitivity
              </Typography>
              <ButtonGroup variant="outlined" size="small" fullWidth>
                {(['low', 'medium', 'high'] as const).map((level) => (
                  <Button
                    key={level}
                    variant={sensoryProfile.visualSensitivity === level ? 'contained' : 'outlined'}
                    onClick={() => handleSensitivityChange('visualSensitivity', level)}
                    aria-pressed={sensoryProfile.visualSensitivity === level}
                  >
                    {level.charAt(0).toUpperCase() + level.slice(1)}
                  </Button>
                ))}
              </ButtonGroup>
            </Box>

            <Box>
              <Typography variant="body2" gutterBottom>
                Color Themes
              </Typography>
              <Box display="flex" flexWrap="wrap" gap={1}>
                {colorPresets.map((preset) => (
                  <ColorPresetButton
                    key={preset.name}
                    onClick={() => handleColorPresetSelect(preset)}
                    sx={{
                      backgroundColor: preset.background,
                      color: preset.text,
                      border: `2px solid ${preset.accent}`,
                      '&:hover': {
                        backgroundColor: preset.background,
                        opacity: 0.8,
                      },
                    }}
                    aria-label={`Apply ${preset.name} color theme`}
                  >
                    {preset.name}
                  </ColorPresetButton>
                ))}
              </Box>
            </Box>
          </Box>
        </Collapse>
      </ControlSection>

      <Divider sx={{ my: 2 }} />

      {/* Motion Controls */}
      <ControlSection>
        <Button
          onClick={() => toggleSection('motion')}
          startIcon={<Animation />}
          variant="text"
          fullWidth
          sx={{ justifyContent: 'flex-start', mb: 1 }}
          aria-expanded={expandedSections.has('motion')}
          aria-controls="motion-controls"
        >
          <Typography variant="h6">Motion Settings</Typography>
        </Button>
        
        <Collapse in={expandedSections.has('motion')} id="motion-controls">
          <Box pl={2}>
            <Box mb={2}>
              <Typography variant="body2" gutterBottom>
                Animation Speed
              </Typography>
              <ButtonGroup variant="outlined" size="small" fullWidth>
                {(['none', 'slow', 'normal', 'fast'] as const).map((speed) => (
                  <Button
                    key={speed}
                    variant={sensoryProfile.animationSpeed === speed ? 'contained' : 'outlined'}
                    onClick={() => handleAnimationSpeedChange(speed)}
                    aria-pressed={sensoryProfile.animationSpeed === speed}
                  >
                    {speed.charAt(0).toUpperCase() + speed.slice(1)}
                  </Button>
                ))}
              </ButtonGroup>
            </Box>

            <Box>
              <Typography variant="body2" gutterBottom>
                Motion Sensitivity
              </Typography>
              <ButtonGroup variant="outlined" size="small" fullWidth>
                {(['low', 'medium', 'high'] as const).map((level) => (
                  <Button
                    key={level}
                    variant={sensoryProfile.motionSensitivity === level ? 'contained' : 'outlined'}
                    onClick={() => handleSensitivityChange('motionSensitivity', level)}
                    aria-pressed={sensoryProfile.motionSensitivity === level}
                  >
                    {level.charAt(0).toUpperCase() + level.slice(1)}
                  </Button>
                ))}
              </ButtonGroup>
            </Box>
          </Box>
        </Collapse>
      </ControlSection>

      {/* Quick Actions */}
      <Box mt={3} pt={2} borderTop={1} borderColor="divider">
        <Typography variant="body2" gutterBottom>
          Quick Actions
        </Typography>
        <Box display="flex" gap={1} flexWrap="wrap">
          <Button
            variant="outlined"
            size="small"
            onClick={() => setShowPreview(!showPreview)}
            aria-pressed={showPreview}
          >
            {showPreview ? 'Hide' : 'Show'} Preview
          </Button>
          <Button
            variant="outlined"
            size="small"
            onClick={() => {
              // Reset to default settings
              onProfileUpdate({
                soundEnabled: true,
                volume: 50,
                soundSensitivity: 'medium',
                visualSensitivity: 'medium',
                motionSensitivity: 'medium',
                animationSpeed: 'normal',
                contrastLevel: 'normal',
                textSize: 'normal',
                preferredColors: colorPresets[0],
              });
            }}
          >
            Reset to Default
          </Button>
        </Box>
      </Box>

      {/* Preview Area */}
      <Collapse in={showPreview}>
        <Box
          mt={2}
          p={2}
          borderRadius={1}
          sx={{
            backgroundColor: sensoryProfile.preferredColors?.background || theme.palette.background.default,
            color: sensoryProfile.preferredColors?.text || theme.palette.text.primary,
            border: `1px solid ${sensoryProfile.preferredColors?.accent || theme.palette.primary.main}`,
            fontSize: sensoryProfile.textSize === 'large' ? '1.2rem' : 
                     sensoryProfile.textSize === 'small' ? '0.9rem' : '1rem',
            filter: sensoryProfile.contrastLevel === 'high' ? 'contrast(150%)' : 'none',
          }}
          role="region"
          aria-label="Settings preview"
        >
          <Typography variant="h6" gutterBottom>
            Preview
          </Typography>
          <Typography variant="body1">
            This is how your learning content will look with the current settings.
            The text size, colors, and contrast have been applied.
          </Typography>
        </Box>
      </Collapse>
    </StyledPanel>
  );
};

export default SensoryControlPanel;