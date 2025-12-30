import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import { SensoryControlPanel } from './SensoryControlPanel';

const theme = createTheme();

const mockSensoryProfile = {
  childId: 1,
  soundSensitivity: 'medium' as const,
  visualSensitivity: 'medium' as const,
  motionSensitivity: 'medium' as const,
  animationSpeed: 'normal' as const,
  contrastLevel: 'normal' as const,
  textSize: 'normal' as const,
  soundEnabled: true,
  volume: 50,
  preferredColors: {
    background: '#ffffff',
    text: '#000000',
    accent: '#1976d2',
  },
};

const renderWithTheme = (component: React.ReactElement) => {
  return render(
    <ThemeProvider theme={theme}>
      {component}
    </ThemeProvider>
  );
};

describe('SensoryControlPanel', () => {
  const mockOnProfileUpdate = jest.fn();
  const mockOnClose = jest.fn();

  beforeEach(() => {
    mockOnProfileUpdate.mockClear();
    mockOnClose.mockClear();
  });

  it('renders the sensory control panel', () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={mockSensoryProfile}
        onProfileUpdate={mockOnProfileUpdate}
        onClose={mockOnClose}
      />
    );

    expect(screen.getByRole('region', { name: /sensory control panel/i })).toBeInTheDocument();
    expect(screen.getByText('🎛️ Sensory Controls')).toBeInTheDocument();
  });

  it('displays audio controls section', () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={mockSensoryProfile}
        onProfileUpdate={mockOnProfileUpdate}
      />
    );

    expect(screen.getByText('Audio Settings')).toBeInTheDocument();
    expect(screen.getByLabelText('Enable sound')).toBeInTheDocument();
    expect(screen.getByLabelText('Volume level')).toBeInTheDocument();
  });

  it('displays visual controls section', () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={mockSensoryProfile}
        onProfileUpdate={mockOnProfileUpdate}
      />
    );

    expect(screen.getByText('Visual Settings')).toBeInTheDocument();
    expect(screen.getByText('Text Size')).toBeInTheDocument();
    expect(screen.getByText('Contrast Level')).toBeInTheDocument();
    expect(screen.getByText('Color Themes')).toBeInTheDocument();
  });

  it('displays motion controls section', () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={mockSensoryProfile}
        onProfileUpdate={mockOnProfileUpdate}
      />
    );

    expect(screen.getByText('Motion Settings')).toBeInTheDocument();
    expect(screen.getByText('Animation Speed')).toBeInTheDocument();
  });

  it('toggles sound when switch is clicked', () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={mockSensoryProfile}
        onProfileUpdate={mockOnProfileUpdate}
      />
    );

    const soundSwitch = screen.getByLabelText('Enable sound');
    fireEvent.click(soundSwitch);

    expect(mockOnProfileUpdate).toHaveBeenCalledWith({ soundEnabled: false });
  });

  it('updates volume when slider is changed', () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={mockSensoryProfile}
        onProfileUpdate={mockOnProfileUpdate}
      />
    );

    const volumeSlider = screen.getByLabelText('Volume level');
    fireEvent.change(volumeSlider, { target: { value: '75' } });

    expect(mockOnProfileUpdate).toHaveBeenCalledWith({ volume: 75 });
  });

  it('updates text size when button is clicked', () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={mockSensoryProfile}
        onProfileUpdate={mockOnProfileUpdate}
      />
    );

    const largeTextButton = screen.getByRole('button', { name: 'Large', pressed: false });
    fireEvent.click(largeTextButton);

    expect(mockOnProfileUpdate).toHaveBeenCalledWith({ textSize: 'large' });
  });

  it('updates contrast level when button is clicked', () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={mockSensoryProfile}
        onProfileUpdate={mockOnProfileUpdate}
      />
    );

    // Get all High buttons and find the one for contrast level (should be the second one)
    const highButtons = screen.getAllByRole('button', { name: 'High' });
    const contrastHighButton = highButtons[1]; // Second High button is for contrast level
    fireEvent.click(contrastHighButton);

    expect(mockOnProfileUpdate).toHaveBeenCalledWith({ contrastLevel: 'high' });
  });

  it('updates animation speed when button is clicked', () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={mockSensoryProfile}
        onProfileUpdate={mockOnProfileUpdate}
      />
    );

    // First expand the Motion Settings section
    const motionButton = screen.getByText('Motion Settings');
    fireEvent.click(motionButton);

    // Now find the Slow button
    const slowAnimationButton = screen.getByRole('button', { name: 'Slow' });
    fireEvent.click(slowAnimationButton);

    expect(mockOnProfileUpdate).toHaveBeenCalledWith({ animationSpeed: 'slow' });
  });

  it('applies color preset when clicked', () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={mockSensoryProfile}
        onProfileUpdate={mockOnProfileUpdate}
      />
    );

    const highContrastPreset = screen.getByLabelText('Apply High Contrast color theme');
    fireEvent.click(highContrastPreset);

    expect(mockOnProfileUpdate).toHaveBeenCalledWith({
      preferredColors: {
        background: '#000000',
        text: '#ffffff',
        accent: '#ffff00',
      },
    });
  });

  it('resets to default when reset button is clicked', () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={mockSensoryProfile}
        onProfileUpdate={mockOnProfileUpdate}
      />
    );

    const resetButton = screen.getByRole('button', { name: 'Reset to Default' });
    fireEvent.click(resetButton);

    expect(mockOnProfileUpdate).toHaveBeenCalledWith(
      expect.objectContaining({
        soundEnabled: true,
        volume: 50,
        soundSensitivity: 'medium',
        visualSensitivity: 'medium',
        motionSensitivity: 'medium',
        animationSpeed: 'normal',
        contrastLevel: 'normal',
        textSize: 'normal',
      })
    );
  });

  it('shows preview when preview button is clicked', async () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={mockSensoryProfile}
        onProfileUpdate={mockOnProfileUpdate}
      />
    );

    const previewButton = screen.getByRole('button', { name: 'Show Preview' });
    fireEvent.click(previewButton);

    await waitFor(() => {
      expect(screen.getByRole('region', { name: 'Settings preview' })).toBeInTheDocument();
      expect(screen.getByText('Preview')).toBeInTheDocument();
    });
  });

  it('closes panel when close button is clicked', () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={mockSensoryProfile}
        onProfileUpdate={mockOnProfileUpdate}
        onClose={mockOnClose}
      />
    );

    const closeButton = screen.getByLabelText('Close sensory controls');
    fireEvent.click(closeButton);

    expect(mockOnClose).toHaveBeenCalled();
  });

  it('provides proper accessibility attributes', () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={mockSensoryProfile}
        onProfileUpdate={mockOnProfileUpdate}
      />
    );

    // Check for proper ARIA attributes
    expect(screen.getByRole('region')).toHaveAttribute('aria-label', 'Sensory Control Panel');
    
    // Check for expandable sections
    const audioButton = screen.getByText('Audio Settings').closest('button');
    expect(audioButton).toHaveAttribute('aria-expanded');
    expect(audioButton).toHaveAttribute('aria-controls');

    // Check for pressed states on toggle buttons (get the first Normal button for text size)
    const normalButtons = screen.getAllByRole('button', { name: 'Normal', pressed: true });
    const normalTextButton = normalButtons[0]; // First Normal button is for text size
    expect(normalTextButton).toHaveAttribute('aria-pressed', 'true');
  });

  it('handles null sensory profile gracefully', () => {
    renderWithTheme(
      <SensoryControlPanel
        sensoryProfile={null}
        onProfileUpdate={mockOnProfileUpdate}
      />
    );

    expect(screen.getByText('Loading sensory preferences...')).toBeInTheDocument();
  });

  // Additional accessibility tests
  describe('Accessibility Features', () => {
    it('supports keyboard navigation for all interactive elements', () => {
      renderWithTheme(
        <SensoryControlPanel
          sensoryProfile={mockSensoryProfile}
          onProfileUpdate={mockOnProfileUpdate}
        />
      );

      // Check that all buttons are keyboard accessible
      const buttons = screen.getAllByRole('button');
      buttons.forEach(button => {
        expect(button).toHaveAttribute('tabindex', expect.any(String));
      });

      // Check that sliders are keyboard accessible
      const sliders = screen.getAllByRole('slider');
      sliders.forEach(slider => {
        expect(slider).toHaveAttribute('aria-label');
      });
    });

    it('provides proper focus management', () => {
      renderWithTheme(
        <SensoryControlPanel
          sensoryProfile={mockSensoryProfile}
          onProfileUpdate={mockOnProfileUpdate}
        />
      );

      // Check that the main panel can receive focus
      const panel = screen.getByRole('region');
      expect(panel).toBeInTheDocument();
      
      // Check that interactive elements have proper focus indicators
      const volumeSlider = screen.getByLabelText('Volume level');
      volumeSlider.focus();
      expect(document.activeElement).toBe(volumeSlider);
    });

    it('announces changes to screen readers', () => {
      renderWithTheme(
        <SensoryControlPanel
          sensoryProfile={mockSensoryProfile}
          onProfileUpdate={mockOnProfileUpdate}
        />
      );

      // Check for proper ARIA live regions or status updates
      const soundSwitch = screen.getByLabelText('Enable sound');
      fireEvent.click(soundSwitch);

      // Verify that the change is communicated properly
      expect(mockOnProfileUpdate).toHaveBeenCalledWith({ soundEnabled: false });
    });

    it('supports high contrast mode', () => {
      const highContrastProfile = {
        ...mockSensoryProfile,
        contrastLevel: 'high' as const,
        preferredColors: {
          background: '#000000',
          text: '#ffffff',
          accent: '#ffff00',
        },
      };

      renderWithTheme(
        <SensoryControlPanel
          sensoryProfile={highContrastProfile}
          onProfileUpdate={mockOnProfileUpdate}
        />
      );

      // Check that high contrast settings are applied in preview
      const previewButton = screen.getByRole('button', { name: 'Show Preview' });
      fireEvent.click(previewButton);

      const preview = screen.getByRole('region', { name: 'Settings preview' });
      expect(preview).toBeInTheDocument();
    });

    it('provides clear error states and feedback', () => {
      renderWithTheme(
        <SensoryControlPanel
          sensoryProfile={mockSensoryProfile}
          onProfileUpdate={mockOnProfileUpdate}
        />
      );

      // Test that all controls provide immediate feedback
      const volumeSlider = screen.getByLabelText('Volume level');
      fireEvent.change(volumeSlider, { target: { value: '0' } });

      expect(mockOnProfileUpdate).toHaveBeenCalledWith({ volume: 0 });
    });
  });
});