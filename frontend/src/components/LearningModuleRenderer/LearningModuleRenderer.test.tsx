import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import { LearningModuleRenderer } from './LearningModuleRenderer';

const theme = createTheme();

const TestWrapper: React.FC<{ children: React.ReactNode }> = ({ children }) => (
  <ThemeProvider theme={theme}>{children}</ThemeProvider>
);

describe('LearningModuleRenderer Unit Tests', () => {
  const mockOnActivityComplete = jest.fn();
  const mockOnModuleComplete = jest.fn();
  const mockOnInteraction = jest.fn();

  const mockModule = {
    id: 'test-module-1',
    title: 'Test Learning Module',
    subject: 'MATH' as const,
    difficulty: 'NORMAL' as const,
    activities: [
      {
        id: 'activity-1',
        title: 'Addition Practice',
        activityType: 'math_game',
        difficulty: 'NORMAL',
        content: { problems: [] },
        instructions: {},
        estimatedDurationMinutes: 10,
      },
      {
        id: 'activity-2',
        title: 'Subtraction Practice',
        activityType: 'math_game',
        difficulty: 'NORMAL',
        content: { problems: [] },
        instructions: {},
        estimatedDurationMinutes: 10,
      },
    ],
    adaptationRules: {
      maxDuration: 30,
      breakThreshold: 15,
      difficultyAdjustment: 0.1,
      rewardFrequency: 3,
    },
  };

  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('renders module with correct title and progress', () => {
    render(
      <TestWrapper>
        <LearningModuleRenderer
          module={mockModule}
          childId={1}
          onActivityComplete={mockOnActivityComplete}
          onModuleComplete={mockOnModuleComplete}
          onInteraction={mockOnInteraction}
        />
      </TestWrapper>
    );

    expect(screen.getByText('Test Learning Module')).toBeInTheDocument();
    expect(screen.getByText(/Progress: 0 of 2 activities/)).toBeInTheDocument();
    expect(screen.getByRole('progressbar')).toBeInTheDocument();
  });

  test('displays current activity content', () => {
    render(
      <TestWrapper>
        <LearningModuleRenderer
          module={mockModule}
          childId={1}
          onActivityComplete={mockOnActivityComplete}
          onModuleComplete={mockOnModuleComplete}
          onInteraction={mockOnInteraction}
        />
      </TestWrapper>
    );

    // Should show math game placeholder
    expect(screen.getByText(/Math Game/)).toBeInTheDocument();
  });

  test('tracks interaction events on activity start', async () => {
    render(
      <TestWrapper>
        <LearningModuleRenderer
          module={mockModule}
          childId={1}
          onActivityComplete={mockOnActivityComplete}
          onModuleComplete={mockOnModuleComplete}
          onInteraction={mockOnInteraction}
        />
      </TestWrapper>
    );

    await waitFor(() => {
      expect(mockOnInteraction).toHaveBeenCalledWith(
        expect.objectContaining({
          type: 'start_activity',
          activityId: 'activity-1',
        })
      );
    });
  });

  test('handles pause and resume functionality', () => {
    render(
      <TestWrapper>
        <LearningModuleRenderer
          module={mockModule}
          childId={1}
          onActivityComplete={mockOnActivityComplete}
          onModuleComplete={mockOnModuleComplete}
          onInteraction={mockOnInteraction}
        />
      </TestWrapper>
    );

    const pauseButton = screen.getByLabelText('Pause activity');
    fireEvent.click(pauseButton);

    expect(screen.getByText('Activity Paused')).toBeInTheDocument();
    expect(screen.getByText(/Take a break!/)).toBeInTheDocument();

    const resumeButton = screen.getByText('Resume Learning');
    fireEvent.click(resumeButton);

    expect(screen.queryByText('Activity Paused')).not.toBeInTheDocument();
  });

  test('completes activity and moves to next', async () => {
    render(
      <TestWrapper>
        <LearningModuleRenderer
          module={mockModule}
          childId={1}
          onActivityComplete={mockOnActivityComplete}
          onModuleComplete={mockOnModuleComplete}
          onInteraction={mockOnInteraction}
        />
      </TestWrapper>
    );

    const completeButton = screen.getByText('Complete Activity');
    fireEvent.click(completeButton);

    await waitFor(() => {
      expect(mockOnActivityComplete).toHaveBeenCalledWith(
        'activity-1',
        expect.objectContaining({
          accuracy: expect.any(Number),
          responseTime: expect.any(Number),
          attentionLevel: expect.any(Number),
          frustrationLevel: expect.any(Number),
          completionTime: expect.any(Number),
          hintsUsed: expect.any(Number),
        })
      );
    });
  });

  test('completes module after all activities', async () => {
    render(
      <TestWrapper>
        <LearningModuleRenderer
          module={mockModule}
          childId={1}
          onActivityComplete={mockOnActivityComplete}
          onModuleComplete={mockOnModuleComplete}
          onInteraction={mockOnInteraction}
        />
      </TestWrapper>
    );

    // Complete first activity
    const completeButton1 = screen.getByText('Complete Activity');
    fireEvent.click(completeButton1);

    await waitFor(() => {
      expect(mockOnActivityComplete).toHaveBeenCalledTimes(1);
    });

    // Wait for next activity to load
    await waitFor(() => {
      expect(screen.getByText(/Math Game/)).toBeInTheDocument();
    }, { timeout: 5000 });

    // Complete second activity
    const completeButton2 = screen.getByText('Complete Activity');
    fireEvent.click(completeButton2);

    await waitFor(() => {
      expect(mockOnModuleComplete).toHaveBeenCalledWith(
        'test-module-1',
        expect.objectContaining({
          overallAccuracy: expect.any(Number),
          totalTime: expect.any(Number),
          activitiesCompleted: expect.any(Number),
          averageAttention: expect.any(Number),
          rewardsEarned: expect.any(Number),
        })
      );
    }, { timeout: 5000 });
  });

  test('renders different subject types correctly', () => {
    const subjects: Array<'MATH' | 'READING' | 'MEMORY' | 'REASONING' | 'SOCIAL_SKILLS' | 'EMOTIONAL_REGULATION'> = [
      'MATH', 'READING', 'MEMORY', 'REASONING', 'SOCIAL_SKILLS', 'EMOTIONAL_REGULATION'
    ];

    subjects.forEach(subject => {
      const moduleWithSubject = { ...mockModule, subject };
      const { unmount } = render(
        <TestWrapper>
          <LearningModuleRenderer
            module={moduleWithSubject}
            childId={1}
            onActivityComplete={mockOnActivityComplete}
            onModuleComplete={mockOnModuleComplete}
            onInteraction={mockOnInteraction}
          />
        </TestWrapper>
      );

      // Each subject should render its specific component
      expect(screen.getByText(/Game|Skills|Regulation/)).toBeInTheDocument();
      unmount();
    });
  });

  test('applies sensory profile adaptations', () => {
    const sensoryProfile = {
      soundLevel: 0.5,
      visualComplexity: 'low',
      motionIntensity: 0.3,
    };

    render(
      <TestWrapper>
        <LearningModuleRenderer
          module={mockModule}
          childId={1}
          sensoryProfile={sensoryProfile}
          onActivityComplete={mockOnActivityComplete}
          onModuleComplete={mockOnModuleComplete}
          onInteraction={mockOnInteraction}
        />
      </TestWrapper>
    );

    // Module should render with sensory adaptations
    expect(screen.getByText('Test Learning Module')).toBeInTheDocument();
  });

  test('provides accessibility features', () => {
    const { container } = render(
      <TestWrapper>
        <LearningModuleRenderer
          module={mockModule}
          childId={1}
          onActivityComplete={mockOnActivityComplete}
          onModuleComplete={mockOnModuleComplete}
          onInteraction={mockOnInteraction}
        />
      </TestWrapper>
    );

    // Check for ARIA live region
    const liveRegion = container.querySelector('[aria-live="polite"]');
    expect(liveRegion).toBeInTheDocument();

    // Check for keyboard navigation support
    const pauseButton = screen.getByLabelText('Pause activity');
    expect(pauseButton).toBeInTheDocument();
  });

  test('tracks progress correctly', async () => {
    render(
      <TestWrapper>
        <LearningModuleRenderer
          module={mockModule}
          childId={1}
          onActivityComplete={mockOnActivityComplete}
          onModuleComplete={mockOnModuleComplete}
          onInteraction={mockOnInteraction}
        />
      </TestWrapper>
    );

    // Initial progress
    expect(screen.getByText(/Progress: 0 of 2 activities/)).toBeInTheDocument();
    const progressBar = screen.getByRole('progressbar');
    expect(progressBar).toHaveAttribute('aria-valuenow', '0');

    // Complete first activity
    const completeButton = screen.getByText('Complete Activity');
    fireEvent.click(completeButton);

    await waitFor(() => {
      expect(mockOnActivityComplete).toHaveBeenCalled();
    });
  });
});