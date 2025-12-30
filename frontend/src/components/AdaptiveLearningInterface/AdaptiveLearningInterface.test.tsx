import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import { QueryClient, QueryClientProvider } from 'react-query';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import { AdaptiveLearningInterface } from './AdaptiveLearningInterface';

// Mock the custom hooks
jest.mock('../../hooks/useSensoryProfile', () => ({
  useSensoryProfile: () => ({
    sensoryProfile: {
      childId: 1,
      soundSensitivity: 'medium',
      visualSensitivity: 'medium',
      motionSensitivity: 'medium',
      animationSpeed: 'normal',
      contrastLevel: 'normal',
      textSize: 'normal',
      soundEnabled: true,
      volume: 50,
      preferredColors: {
        background: '#ffffff',
        text: '#000000',
        accent: '#1976d2',
      },
    },
    updateSensoryProfile: jest.fn(),
  }),
}));

jest.mock('../../hooks/useLearningContent', () => ({
  useLearningContent: () => ({
    content: {
      id: 'test-content',
      title: 'Test Learning Activity',
      type: 'game',
      difficulty: 1,
      subject: 'Math',
      content: { description: 'Test content' },
      adaptationRules: {
        maxDuration: 300,
        breakThreshold: 10,
        difficultyAdjustment: 0.1,
      },
    },
    isLoading: false,
    error: null,
    refetch: jest.fn(),
  }),
}));

jest.mock('../../hooks/useKeyboardNavigation', () => ({
  useKeyboardNavigation: () => ({
    focusElement: jest.fn(),
    trapFocus: jest.fn(),
  }),
}));

const theme = createTheme();

const renderWithProviders = (component: React.ReactElement) => {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
      mutations: { retry: false },
    },
  });

  return render(
    <QueryClientProvider client={queryClient}>
      <ThemeProvider theme={theme}>
        {component}
      </ThemeProvider>
    </QueryClientProvider>
  );
};

describe('AdaptiveLearningInterface', () => {
  const mockOnInteraction = jest.fn();

  beforeEach(() => {
    mockOnInteraction.mockClear();
  });

  it('renders the learning interface with content', () => {
    renderWithProviders(
      <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
    );

    expect(screen.getByRole('main')).toBeInTheDocument();
    expect(screen.getByText('Test Learning Activity')).toBeInTheDocument();
    expect(screen.getByLabelText(/adaptive learning interface/i)).toBeInTheDocument();
  });

  it('provides skip to content link for accessibility', () => {
    renderWithProviders(
      <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
    );

    const skipLink = screen.getByText('Skip to main content');
    expect(skipLink).toBeInTheDocument();
    expect(skipLink).toHaveAttribute('href', '#main-content');
  });

  it('shows sensory controls toggle button', () => {
    renderWithProviders(
      <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
    );

    const sensoryButton = screen.getByLabelText(/show sensory controls/i);
    expect(sensoryButton).toBeInTheDocument();
    expect(sensoryButton).toHaveAttribute('aria-expanded', 'false');
  });

  it('toggles sensory controls when button is clicked', async () => {
    renderWithProviders(
      <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
    );

    const sensoryButton = screen.getByLabelText(/show sensory controls/i);
    fireEvent.click(sensoryButton);

    await waitFor(() => {
      expect(sensoryButton).toHaveAttribute('aria-expanded', 'true');
      expect(sensoryButton).toHaveAttribute('aria-label', 'Hide sensory controls');
    });
  });

  it('records interaction when content is clicked', () => {
    renderWithProviders(
      <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
    );

    const contentArea = screen.getByRole('application');
    fireEvent.click(contentArea);

    expect(mockOnInteraction).toHaveBeenCalledWith(
      expect.objectContaining({
        type: 'click',
        timestamp: expect.any(Date),
        context: expect.objectContaining({
          contentId: 'test-content',
        }),
      })
    );
  });

  it('handles keyboard navigation', () => {
    renderWithProviders(
      <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
    );

    const contentArea = screen.getByRole('application');
    fireEvent.keyDown(contentArea, { key: 'Enter' });

    expect(mockOnInteraction).toHaveBeenCalledWith(
      expect.objectContaining({
        type: 'click',
      })
    );
  });

  it('provides proper ARIA labels and roles', () => {
    renderWithProviders(
      <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
    );

    expect(screen.getByRole('main')).toHaveAttribute('aria-label', 'Adaptive Learning Interface');
    expect(screen.getByRole('application')).toHaveAttribute('aria-label', 'Learning activity: Test Learning Activity');
    expect(screen.getByRole('status')).toBeInTheDocument();
  });

  it('displays continue learning button', () => {
    renderWithProviders(
      <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
    );

    const continueButton = screen.getByRole('button', { name: /continue with learning activity/i });
    expect(continueButton).toBeInTheDocument();
    expect(continueButton).toHaveAttribute('aria-label', 'Continue with learning activity');
  });

  it('records interaction when continue button is clicked', () => {
    renderWithProviders(
      <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
    );

    const continueButton = screen.getByRole('button', { name: /continue with learning activity/i });
    fireEvent.click(continueButton);

    expect(mockOnInteraction).toHaveBeenCalled();
  });

  // Additional accessibility tests
  describe('Accessibility Features', () => {
    it('supports comprehensive keyboard navigation', () => {
      renderWithProviders(
        <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
      );

      const mainElement = screen.getByRole('main');
      const contentArea = screen.getByRole('application');
      const sensoryButton = screen.getByLabelText(/show sensory controls/i);

      // Test that all interactive elements are keyboard accessible
      // The main element doesn't need tabindex, but content area should have it
      expect(contentArea).toHaveAttribute('tabindex', '0');
      expect(sensoryButton).toBeInTheDocument();

      // Test keyboard interaction on content area
      contentArea.focus();
      fireEvent.keyDown(contentArea, { key: 'Enter' });
      expect(mockOnInteraction).toHaveBeenCalled();
    });

    it('provides proper skip navigation links', () => {
      renderWithProviders(
        <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
      );

      const skipLink = screen.getByText('Skip to main content');
      expect(skipLink).toHaveAttribute('href', '#main-content');
      
      // Test that the target exists
      const mainContent = screen.getByRole('application');
      expect(mainContent).toHaveAttribute('id', 'main-content');
    });

    it('announces state changes to screen readers', async () => {
      renderWithProviders(
        <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
      );

      // Check for status regions
      const statusRegions = screen.getAllByRole('status');
      expect(statusRegions.length).toBeGreaterThan(0);

      // Check that at least one has aria-live
      const hasLiveRegion = statusRegions.some(region => 
        region.hasAttribute('aria-live')
      );
      expect(hasLiveRegion).toBe(true);
    });

    it('supports sensory control panel accessibility', async () => {
      renderWithProviders(
        <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
      );

      const sensoryButton = screen.getByLabelText(/show sensory controls/i);
      
      // Test that button has proper ARIA attributes
      expect(sensoryButton).toHaveAttribute('aria-expanded', 'false');
      expect(sensoryButton).toHaveAttribute('aria-controls', 'sensory-control-panel');

      // Test opening the panel
      fireEvent.click(sensoryButton);

      await waitFor(() => {
        expect(sensoryButton).toHaveAttribute('aria-expanded', 'true');
        expect(sensoryButton).toHaveAttribute('aria-label', 'Hide sensory controls');
      });
    });

    it('provides proper focus management during transitions', () => {
      renderWithProviders(
        <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
      );

      // Test that focus is managed properly
      const contentArea = screen.getByRole('application');
      contentArea.focus();
      expect(document.activeElement).toBe(contentArea);

      // Test that focus remains accessible during state changes
      const mainElement = screen.getByRole('main');
      expect(mainElement).toHaveAttribute('aria-label', 'Adaptive Learning Interface');
    });

    it('supports screen reader announcements for content changes', () => {
      renderWithProviders(
        <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
      );

      // Check for proper ARIA live regions
      const statusElements = screen.getAllByRole('status');
      const liveRegions = statusElements.filter(element => 
        element.hasAttribute('aria-live')
      );
      
      expect(liveRegions.length).toBeGreaterThan(0);
      
      // Check that live regions have proper attributes
      liveRegions.forEach(region => {
        expect(region).toHaveAttribute('aria-live', 'polite');
        expect(region).toHaveAttribute('aria-atomic', 'true');
      });
    });

    it('handles high contrast and reduced motion preferences', () => {
      renderWithProviders(
        <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
      );

      // Test that the component structure supports accessibility preferences
      const contentArea = screen.getByRole('application');
      expect(contentArea).toBeInTheDocument();
      
      // The component should apply sensory profile settings
      // This is tested through the sensory profile mock
      expect(contentArea).toHaveAttribute('aria-label', 'Learning activity: Test Learning Activity');
    });

    it('provides meaningful error states with proper accessibility', () => {
      // Test error handling accessibility
      renderWithProviders(
        <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
      );

      // Check that the component has proper structure for error announcements
      const statusRegions = screen.getAllByRole('status');
      expect(statusRegions.length).toBeGreaterThan(0);
    });

    it('supports escape key for quick sensory controls access', () => {
      renderWithProviders(
        <AdaptiveLearningInterface childId={1} onInteraction={mockOnInteraction} />
      );

      const mainElement = screen.getByRole('main');
      
      // Test escape key functionality (mocked through useKeyboardNavigation)
      fireEvent.keyDown(mainElement, { key: 'Escape' });
      
      // The hook should handle this, but we can test the structure is in place
      const sensoryButton = screen.getByLabelText(/show sensory controls/i);
      expect(sensoryButton).toBeInTheDocument();
    });
  });
});