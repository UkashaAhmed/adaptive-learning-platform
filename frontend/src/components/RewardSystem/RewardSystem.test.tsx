import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import { RewardSystem } from './RewardSystem';

const theme = createTheme();

const TestWrapper: React.FC<{ children: React.ReactNode }> = ({ children }) => (
  <ThemeProvider theme={theme}>{children}</ThemeProvider>
);

describe('RewardSystem Unit Tests', () => {
  const mockOnClose = jest.fn();

  const mockChildProfile = {
    neurodivergences: ['ADHD'],
    preferences: {
      rewardStyle: 'visual' as const,
      animationSpeed: 'normal' as const,
    },
  };

  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('renders reward when show is true', () => {
    render(
      <TestWrapper>
        <RewardSystem
          show={true}
          message="Great job!"
          onClose={mockOnClose}
          rewardType="completion"
          childProfile={mockChildProfile}
        />
      </TestWrapper>
    );

    expect(screen.getByText('Great job!')).toBeInTheDocument();
  });

  test('does not render when show is false', () => {
    render(
      <TestWrapper>
        <RewardSystem
          show={false}
          message="Great job!"
          onClose={mockOnClose}
          rewardType="completion"
          childProfile={mockChildProfile}
        />
      </TestWrapper>
    );

    expect(screen.queryByText('Great job!')).not.toBeInTheDocument();
  });

  test('calls onClose when close button is clicked', async () => {
    render(
      <TestWrapper>
        <RewardSystem
          show={true}
          message="Great job!"
          onClose={mockOnClose}
          rewardType="completion"
          childProfile={mockChildProfile}
        />
      </TestWrapper>
    );

    const closeButton = screen.getByLabelText(/close|continue/i);
    fireEvent.click(closeButton);

    expect(mockOnClose).toHaveBeenCalled();
  });

  test('displays different reward types correctly', () => {
    const rewardTypes: Array<'focus' | 'accuracy' | 'completion' | 'effort' | 'milestone'> = [
      'completion', 'accuracy', 'effort', 'milestone'
    ];

    rewardTypes.forEach(rewardType => {
      const { unmount } = render(
        <TestWrapper>
          <RewardSystem
            show={true}
            message="Great job!"
            onClose={mockOnClose}
            rewardType={rewardType}
            childProfile={mockChildProfile}
          />
        </TestWrapper>
      );

      expect(screen.getByText('Great job!')).toBeInTheDocument();
      unmount();
    });
  });

  test('adapts to ADHD-specific preferences', () => {
    render(
      <TestWrapper>
        <RewardSystem
          show={true}
          message="Amazing focus!"
          onClose={mockOnClose}
          rewardType="completion"
          childProfile={mockChildProfile}
        />
      </TestWrapper>
    );

    // Should display ADHD-optimized reward
    expect(screen.getByText('Amazing focus!')).toBeInTheDocument();
  });

  test('provides accessibility features', () => {
    const { container } = render(
      <TestWrapper>
        <RewardSystem
          show={true}
          message="Great job!"
          onClose={mockOnClose}
          rewardType="completion"
          childProfile={mockChildProfile}
        />
      </TestWrapper>
    );

    // Check for ARIA attributes
    const rewardElement = container.querySelector('[role="dialog"], [role="alert"]');
    expect(rewardElement).toBeInTheDocument();
  });

  test('auto-closes after timeout when specified', async () => {
    render(
      <TestWrapper>
        <RewardSystem
          show={true}
          message="Great job!"
          onClose={mockOnClose}
          rewardType="completion"
          childProfile={mockChildProfile}
        />
      </TestWrapper>
    );

    await waitFor(() => {
      expect(mockOnClose).toHaveBeenCalled();
    }, { timeout: 5000 });
  });

  test('handles different neurodivergence profiles', () => {
    const profiles = [
      { neurodivergences: ['ADHD'] },
      { neurodivergences: ['Autism'] },
      { neurodivergences: ['ADHD', 'Autism'] },
      { neurodivergences: [] },
    ];

    profiles.forEach(profile => {
      const { unmount } = render(
        <TestWrapper>
          <RewardSystem
            show={true}
            message="Great job!"
            onClose={mockOnClose}
            rewardType="completion"
            childProfile={profile}
          />
        </TestWrapper>
      );

      expect(screen.getByText('Great job!')).toBeInTheDocument();
      unmount();
    });
  });

  test('displays custom reward messages', () => {
    const customMessages = [
      "🌟 Amazing focus! You're doing great!",
      "🎉 Fantastic work! Your brain is super strong!",
      "⭐ Incredible! You solved that like a champion!",
    ];

    customMessages.forEach(message => {
      const { unmount } = render(
        <TestWrapper>
          <RewardSystem
            show={true}
            message={message}
            onClose={mockOnClose}
            rewardType="completion"
            childProfile={mockChildProfile}
          />
        </TestWrapper>
      );

      expect(screen.getByText(message)).toBeInTheDocument();
      unmount();
    });
  });
});