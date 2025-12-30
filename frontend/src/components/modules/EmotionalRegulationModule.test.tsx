import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import fc from 'fast-check';
import { EmotionalRegulationModule } from './EmotionalRegulationModule';

const theme = createTheme();

const TestWrapper: React.FC<{ children: React.ReactNode }> = ({ children }) => (
  <ThemeProvider theme={theme}>{children}</ThemeProvider>
);

// Property 14: Executive Function Tool Provision
// Validates: Requirements 6.1, 6.2, 6.3
describe('Property Test: Executive Function Tool Provision', () => {
  const mockOnComplete = jest.fn();
  const mockOnInteraction = jest.fn();

  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('Property: Executive function tools are provided for emotional regulation across all exercise types', () => {
    fc.assert(
      fc.property(
        fc.record({
          difficulty: fc.constantFrom('VERY_EASY', 'EASY', 'NORMAL', 'HARD'),
          exerciseType: fc.constantFrom('breathing', 'emotion_identification', 'coping_strategy', 'mindfulness', 'self_regulation'),
          childId: fc.integer({ min: 1, max: 1000 }),
        }),
        ({ difficulty, exerciseType, childId }) => {
          const activity = {
            id: `emotion-${difficulty}-${exerciseType}`,
            title: 'Emotional Regulation Practice',
            difficulty,
            content: { preferredExerciseType: exerciseType },
            estimatedDurationMinutes: 10,
          };

          const { container } = render(
            <TestWrapper>
              <EmotionalRegulationModule
                activity={activity}
                childId={childId}
                onComplete={mockOnComplete}
                onInteraction={mockOnInteraction}
                isPaused={false}
              />
            </TestWrapper>
          );

          // Property: Executive function tools must be present
          expect(container.querySelector('[role="status"]')).toBeInTheDocument();
          expect(screen.getByText('Emotional Regulation Practice')).toBeInTheDocument();
          
          // Property: Progress tracking for executive function development
          const progressElement = screen.getByRole('progressbar');
          expect(progressElement).toBeInTheDocument();
          
          // Property: Clear instructions for executive function skills
          expect(screen.getByText(/Instructions/)).toBeInTheDocument();
          
          // Property: Interactive elements for skill practice
          const interactiveElements = container.querySelectorAll('button, [role="slider"]');
          expect(interactiveElements.length).toBeGreaterThan(0);
          
          // Property: Accessibility support for executive function challenges
          expect(container.querySelector('[aria-live="polite"]')).toBeInTheDocument();
        }
      ),
      { numRuns: 25 }
    );
  });

  test('Property: Breathing exercises provide executive function support', () => {
    fc.assert(
      fc.property(
        fc.record({
          difficulty: fc.constantFrom('VERY_EASY', 'EASY', 'NORMAL'),
        }),
        ({ difficulty }) => {
          const activity = {
            id: `breathing-${difficulty}`,
            title: 'Calm Breathing',
            difficulty,
            content: {},
            estimatedDurationMinutes: 5,
          };

          render(
            <TestWrapper>
              <EmotionalRegulationModule
                activity={activity}
                childId={1}
                onComplete={mockOnComplete}
                onInteraction={mockOnInteraction}
                isPaused={false}
              />
            </TestWrapper>
          );

          // Property: Visual cues for executive function support
          const breathingCircle = screen.getByText(/START|INHALE|EXHALE|HOLD|PAUSE/);
          expect(breathingCircle).toBeInTheDocument();
          
          // Property: Clear progress indicators
          expect(screen.getByText(/Breaths completed:/)).toBeInTheDocument();
          
          // Property: Structured guidance for attention regulation
          expect(screen.getByText(/Click the circle to start|Breathe In|Breathe Out|Hold|Pause/)).toBeInTheDocument();
        }
      ),
      { numRuns: 15 }
    );
  });

  test('Property: Emotion identification supports executive function development', () => {
    fc.assert(
      fc.property(
        fc.record({
          selectedEmotion: fc.constantFrom('happy', 'sad', 'angry', 'worried', 'excited', 'calm'),
          intensity: fc.integer({ min: 1, max: 10 }),
        }),
        ({ selectedEmotion, intensity }) => {
          const activity = {
            id: 'emotion-identification',
            title: 'How Are You Feeling?',
            difficulty: 'EASY',
            content: {},
            estimatedDurationMinutes: 8,
          };

          render(
            <TestWrapper>
              <EmotionalRegulationModule
                activity={activity}
                childId={1}
                onComplete={mockOnComplete}
                onInteraction={mockOnInteraction}
                isPaused={false}
              />
            </TestWrapper>
          );

          // Property: Self-awareness tools for executive function
          expect(screen.getByText(/How are you feeling right now?/)).toBeInTheDocument();
          
          // Property: Visual emotion representations
          const emotionCards = screen.getAllByText(/😊|😢|😠|😰|🤩|😌/);
          expect(emotionCards.length).toBeGreaterThan(0);
          
          // Property: Intensity measurement for self-regulation
          const intensitySlider = screen.getByText(/How strong is this feeling?/);
          expect(intensitySlider).toBeInTheDocument();
        }
      ),
      { numRuns: 12 }
    );
  });

  test('Property: Coping strategies provide executive function tools', () => {
    fc.assert(
      fc.property(
        fc.constantFrom('breathing', 'counting', 'movement', 'visualization', 'talking'),
        (strategyType) => {
          const activity = {
            id: 'coping-strategies',
            title: 'Feeling Better Strategies',
            difficulty: 'NORMAL',
            content: {},
            estimatedDurationMinutes: 12,
          };

          render(
            <TestWrapper>
              <EmotionalRegulationModule
                activity={activity}
                childId={1}
                onComplete={mockOnComplete}
                onInteraction={mockOnInteraction}
                isPaused={false}
              />
            </TestWrapper>
          );

          // Property: Multiple coping strategies available
          expect(screen.getByText(/Choose a strategy to help you feel better/)).toBeInTheDocument();
          
          // Property: Clear strategy descriptions for executive function support
          const strategyButtons = screen.getAllByRole('button').filter(btn => 
            btn.textContent && btn.textContent.includes('Deep Breathing') ||
            btn.textContent && btn.textContent.includes('Count to 10') ||
            btn.textContent && btn.textContent.includes('Move Your Body') ||
            btn.textContent && btn.textContent.includes('Happy Place') ||
            btn.textContent && btn.textContent.includes('Talk to Someone')
          );
          expect(strategyButtons.length).toBeGreaterThanOrEqual(5);
          
          // Property: Progress tracking for strategy practice
          // This would be visible after selecting a strategy
          expect(screen.getByText(/🫁|🔢|🏃|🌈|💬/)).toBeInTheDocument();
        }
      ),
      { numRuns: 10 }
    );
  });
});