import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import fc from 'fast-check';
import { SocialSkillsModule } from './SocialSkillsModule';

const theme = createTheme();

const TestWrapper: React.FC<{ children: React.ReactNode }> = ({ children }) => (
  <ThemeProvider theme={theme}>{children}</ThemeProvider>
);

// Property 11: Social Learning Module Completeness
// Validates: Requirements 5.1, 5.3
describe('Property Test: Social Learning Module Completeness', () => {
  const mockOnComplete = jest.fn();
  const mockOnInteraction = jest.fn();

  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('Property: Social learning modules provide complete learning experiences for all difficulty levels', () => {
    fc.assert(
      fc.property(
        fc.record({
          difficulty: fc.constantFrom('VERY_EASY', 'EASY', 'NORMAL', 'HARD', 'VERY_HARD'),
          childId: fc.integer({ min: 1, max: 1000 }),
          sensoryProfile: fc.record({
            textSize: fc.constantFrom('small', 'medium', 'large'),
            soundLevel: fc.float({ min: 0, max: 1 }),
            visualComplexity: fc.constantFrom('low', 'medium', 'high'),
          }),
        }),
        ({ difficulty, childId, sensoryProfile }) => {
          const activity = {
            id: `social-${difficulty}-test`,
            title: 'Social Skills Practice',
            difficulty,
            content: {},
            estimatedDurationMinutes: 15,
          };

          const { container } = render(
            <TestWrapper>
              <SocialSkillsModule
                activity={activity}
                childId={childId}
                sensoryProfile={sensoryProfile}
                onComplete={mockOnComplete}
                onInteraction={mockOnInteraction}
                isPaused={false}
              />
            </TestWrapper>
          );

          // Property: Module must render with proper structure
          expect(container.querySelector('[role="status"]')).toBeInTheDocument();
          expect(screen.getByText('Social Skills Practice')).toBeInTheDocument();
          
          // Property: Progress tracking must be present
          const progressElement = screen.getByRole('progressbar');
          expect(progressElement).toBeInTheDocument();
          expect(progressElement).toHaveAttribute('aria-valuenow');
          
          // Property: Scenario content must be appropriate for difficulty
          const scenarioTitle = container.querySelector('h3');
          expect(scenarioTitle).toBeInTheDocument();
          
          // Property: Response options must be available
          const responseButtons = container.querySelectorAll('button[type="button"]');
          expect(responseButtons.length).toBeGreaterThanOrEqual(3); // At least 3 response options
          
          // Property: Accessibility features must be present
          expect(container.querySelector('[aria-live="polite"]')).toBeInTheDocument();
          
          // Property: Sensory adaptations must be applied
          if (sensoryProfile.textSize === 'large') {
            const titleElement = scenarioTitle;
            const computedStyle = window.getComputedStyle(titleElement!);
            // Font size should be adapted for large text preference
            expect(parseFloat(computedStyle.fontSize)).toBeGreaterThan(20);
          }
        }
      ),
      { numRuns: 20 }
    );
  });

  test('Property: Social scenarios provide appropriate learning objectives for each difficulty', () => {
    fc.assert(
      fc.property(
        fc.constantFrom('VERY_EASY', 'EASY', 'NORMAL'),
        (difficulty) => {
          const activity = {
            id: `social-${difficulty}-objectives`,
            title: 'Social Skills Practice',
            difficulty,
            content: {},
            estimatedDurationMinutes: 15,
          };

          render(
            <TestWrapper>
              <SocialSkillsModule
                activity={activity}
                childId={1}
                onComplete={mockOnComplete}
                onInteraction={mockOnInteraction}
                isPaused={false}
              />
            </TestWrapper>
          );

          // Property: Learning objectives must be clearly stated
          expect(screen.getAllByText(/Learning Goal:/)[0]).toBeInTheDocument();
          
          // Property: Difficulty-appropriate scenarios
          const scenarioContent = screen.getByText(/Setting|What's Happening/);
          expect(scenarioContent).toBeInTheDocument();
          
          // Property: Response feedback must be educational
          const responseButtons = screen.getAllByRole('button').filter(btn => 
            btn.textContent && btn.textContent.length > 10
          );
          expect(responseButtons.length).toBeGreaterThanOrEqual(3);
          
          // Property: Hint system must be available
          const hintButton = screen.getByText(/Hint/);
          expect(hintButton).toBeInTheDocument();
        }
      ),
      { numRuns: 15 }
    );
  });

  test('Property: Social skills tracking and progress measurement', () => {
    fc.assert(
      fc.property(
        fc.record({
          responses: fc.array(fc.constantFrom('appropriate', 'inappropriate', 'neutral'), { minLength: 1, maxLength: 6 }),
        }),
        ({ responses }) => {
          const activity = {
            id: 'social-tracking-test',
            title: 'Social Skills Practice',
            difficulty: 'EASY',
            content: {},
            estimatedDurationMinutes: 15,
          };

          render(
            <TestWrapper>
              <SocialSkillsModule
                activity={activity}
                childId={1}
                onComplete={mockOnComplete}
                onInteraction={mockOnInteraction}
                isPaused={false}
              />
            </TestWrapper>
          );

          // Property: Points system must be visible
          expect(screen.getAllByText(/Points:/)[0]).toBeInTheDocument();
          
          // Property: Skills learned counter must be present
          expect(screen.getByText(/Skills Learned:/)).toBeInTheDocument();
          
          // Property: Progress must be measurable
          const progressBar = screen.getByRole('progressbar');
          const progressValue = progressBar.getAttribute('aria-valuenow');
          expect(progressValue).not.toBeNull();
          expect(Number(progressValue)).toBeGreaterThanOrEqual(0);
          expect(Number(progressValue)).toBeLessThanOrEqual(100);
        }
      ),
      { numRuns: 10 }
    );
  });
});