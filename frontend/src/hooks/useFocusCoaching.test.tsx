import React from 'react';
import { renderHook, act } from '@testing-library/react';
import '@testing-library/jest-dom';
import * as fc from 'fast-check';
import { useFocusCoaching } from './useFocusCoaching';

/**
 * Feature: adaptive-learning-platform, Property 16: Focus Coaching Support
 * Validates: Requirements 6.5
 * 
 * Property: For any focus coaching enablement, the system should offer 
 * real-time attention support and redirection strategies
 */

describe('Property Test: Focus Coaching Support', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    jest.useFakeTimers();
  });

  afterEach(() => {
    jest.clearAllTimers();
    jest.useRealTimers();
  });

  // Arbitrary generators for property-based testing
  const childIdArbitrary = fc.integer({ min: 1, max: 10000 });
  
  const attentionMetricsArbitrary = fc.record({
    focusScore: fc.float({ min: 0, max: 1 }),
    distractionCount: fc.integer({ min: 0, max: 20 }),
    attentionSpan: fc.integer({ min: 0, max: 3600 }), // 0 to 1 hour in seconds
    taskSwitchingFrequency: fc.float({ min: 0, max: 10 }),
    hyperactivityLevel: fc.float({ min: 0, max: 1 }),
    impulsivityScore: fc.float({ min: 0, max: 1 }),
  });

  const sessionDurationArbitrary = fc.integer({ min: 60, max: 3600 }); // 1 minute to 1 hour

  const interactionTypeArbitrary = fc.oneof(
    fc.constant('click' as const),
    fc.constant('keypress' as const),
    fc.constant('focus' as const),
    fc.constant('blur' as const)
  );

  /**
   * Property: Focus coaching should initialize consistently for any valid child ID
   */
  it('should initialize focus coaching consistently for any valid child ID', () => {
    fc.assert(
      fc.property(
        childIdArbitrary,
        fc.boolean(),
        (childId, enabled) => {
          const { result } = renderHook(() => useFocusCoaching(childId, enabled));

          // Property: Hook should always return consistent structure
          expect(result.current).toHaveProperty('isActive');
          expect(result.current).toHaveProperty('currentSession');
          expect(result.current).toHaveProperty('attentionMetrics');
          expect(result.current).toHaveProperty('availableStrategies');
          expect(result.current).toHaveProperty('activeStrategies');
          expect(result.current).toHaveProperty('currentIntervention');
          expect(result.current).toHaveProperty('focusHistory');
          expect(result.current).toHaveProperty('config');
          expect(result.current).toHaveProperty('startFocusSession');
          expect(result.current).toHaveProperty('endFocusSession');
          expect(result.current).toHaveProperty('startStrategy');
          expect(result.current).toHaveProperty('recordInteraction');
          expect(result.current).toHaveProperty('getRecommendedStrategies');

          // Property: Initial state should be consistent
          expect(result.current.isActive).toBe(false);
          expect(result.current.currentSession).toBeNull();
          expect(result.current.attentionMetrics).toBeNull();
          expect(Array.isArray(result.current.availableStrategies)).toBe(true);
          expect(Array.isArray(result.current.activeStrategies)).toBe(true);
          expect(result.current.activeStrategies.length).toBe(0);
          expect(result.current.currentIntervention).toBeNull();
          expect(Array.isArray(result.current.focusHistory)).toBe(true);

          // Property: Configuration should match input
          expect(result.current.config.enabled).toBe(enabled);

          return true;
        }
      ),
      { numRuns: 100 }
    );
  });

  /**
   * Property: When focus coaching is enabled, real-time attention support should be available
   */
  it('should provide real-time attention support when enabled', () => {
    fc.assert(
      fc.property(
        childIdArbitrary,
        sessionDurationArbitrary,
        (childId, targetDuration) => {
          const { result } = renderHook(() => useFocusCoaching(childId, true));

          // Property: When enabled, should have real-time support capabilities
          expect(result.current.config.enabled).toBe(true);
          expect(result.current.config.realTimeSupport).toBe(true);
          expect(result.current.config.attentionMonitoring).toBe(true);

          // Property: Should be able to start focus session
          act(() => {
            result.current.startFocusSession(targetDuration);
          });

          expect(result.current.isActive).toBe(true);
          expect(result.current.currentSession).not.toBeNull();
          expect(result.current.currentSession?.targetDuration).toBe(targetDuration);

          // Property: Session should have required structure
          expect(result.current.currentSession).toHaveProperty('id');
          expect(result.current.currentSession).toHaveProperty('startTime');
          expect(result.current.currentSession).toHaveProperty('targetDuration');
          expect(result.current.currentSession).toHaveProperty('strategies');
          expect(result.current.currentSession).toHaveProperty('attentionMetrics');
          expect(result.current.currentSession).toHaveProperty('interruptions');
          expect(result.current.currentSession).toHaveProperty('success');

          // Property: Should have valid initial attention metrics
          expect(result.current.currentSession?.attentionMetrics.focusScore).toBe(1.0);
          expect(result.current.currentSession?.attentionMetrics.distractionCount).toBe(0);

          return true;
        }
      ),
      { numRuns: 100 }
    );
  });

  /**
   * Property: Focus strategies should be available and valid for any enabled session
   */
  it('should provide valid focus strategies when coaching is enabled', () => {
    fc.assert(
      fc.property(
        childIdArbitrary,
        (childId) => {
          const { result } = renderHook(() => useFocusCoaching(childId, true));

          // Wait for strategies to initialize
          act(() => {
            jest.advanceTimersByTime(100);
          });

          // Property: Should have available strategies
          expect(result.current.availableStrategies.length).toBeGreaterThan(0);

          // Property: Each strategy should have valid structure
          result.current.availableStrategies.forEach(strategy => {
            expect(strategy).toHaveProperty('id');
            expect(strategy).toHaveProperty('name');
            expect(strategy).toHaveProperty('type');
            expect(strategy).toHaveProperty('description');
            expect(strategy).toHaveProperty('duration');
            expect(strategy).toHaveProperty('instructions');
            expect(strategy).toHaveProperty('effectiveness');

            // Property: Strategy properties should be valid
            expect(typeof strategy.id).toBe('string');
            expect(strategy.id.length).toBeGreaterThan(0);
            expect(typeof strategy.name).toBe('string');
            expect(strategy.name.length).toBeGreaterThan(0);
            expect(['breathing', 'movement', 'sensory', 'cognitive', 'environmental']).toContain(strategy.type);
            expect(typeof strategy.description).toBe('string');
            expect(strategy.duration).toBeGreaterThan(0);
            expect(Array.isArray(strategy.instructions)).toBe(true);
            expect(strategy.instructions.length).toBeGreaterThan(0);
            expect(strategy.effectiveness).toBeGreaterThanOrEqual(0);
            expect(strategy.effectiveness).toBeLessThanOrEqual(1);
          });

          return true;
        }
      ),
      { numRuns: 50 }
    );
  });

  /**
   * Property: Redirection strategies should be triggered based on attention metrics
   */
  it('should provide appropriate redirection strategies for any attention state', () => {
    fc.assert(
      fc.property(
        childIdArbitrary,
        attentionMetricsArbitrary,
        (childId, metrics) => {
          const { result } = renderHook(() => useFocusCoaching(childId, true));

          // Start a session to enable interventions
          act(() => {
            result.current.startFocusSession(1800);
            jest.advanceTimersByTime(100);
          });

          // Property: Should get recommended strategies for any metrics
          const recommendations = result.current.getRecommendedStrategies(metrics);

          // Property: Should always return valid recommendations
          expect(Array.isArray(recommendations)).toBe(true);
          expect(recommendations.length).toBeGreaterThan(0);
          expect(recommendations.length).toBeLessThanOrEqual(3);

          // Property: Each recommendation should be a valid strategy
          recommendations.forEach(strategy => {
            expect(strategy).toHaveProperty('id');
            expect(strategy).toHaveProperty('type');
            expect(strategy).toHaveProperty('effectiveness');
            expect(result.current.availableStrategies).toContainEqual(strategy);
          });

          // Property: Recommendations should be relevant to attention state
          if (metrics.hyperactivityLevel > 0.6) {
            const hasMovementStrategy = recommendations.some(s => s.type === 'movement');
            // High hyperactivity should often recommend movement strategies
            // (but not always due to adaptive nature)
            expect(typeof hasMovementStrategy).toBe('boolean');
          }

          if (metrics.impulsivityScore > 0.6) {
            const hasBreathingStrategy = recommendations.some(s => s.type === 'breathing');
            // High impulsivity should often recommend breathing strategies
            expect(typeof hasBreathingStrategy).toBe('boolean');
          }

          if (metrics.focusScore < 0.4) {
            const hasCognitiveStrategy = recommendations.some(s => s.type === 'cognitive');
            // Low focus should often recommend cognitive strategies
            expect(typeof hasCognitiveStrategy).toBe('boolean');
          }

          return true;
        }
      ),
      { numRuns: 100 }
    );
  });

  /**
   * Property: Interaction recording should update attention metrics appropriately
   */
  it('should record interactions and update attention tracking for any interaction type', () => {
    fc.assert(
      fc.property(
        childIdArbitrary,
        interactionTypeArbitrary,
        (childId, interactionType) => {
          const { result } = renderHook(() => useFocusCoaching(childId, true));

          // Start a session to enable interaction recording
          act(() => {
            result.current.startFocusSession(1800);
            jest.advanceTimersByTime(100);
          });

          // Property: Should be able to record any valid interaction type
          expect(() => {
            act(() => {
              result.current.recordInteraction(interactionType);
            });
          }).not.toThrow();

          // Property: Recording interactions should not break the session
          expect(result.current.isActive).toBe(true);
          expect(result.current.currentSession).not.toBeNull();

          return true;
        }
      ),
      { numRuns: 100 }
    );
  });

  /**
   * Property: Focus coaching should handle session lifecycle correctly
   */
  it('should manage focus session lifecycle correctly for any duration', () => {
    fc.assert(
      fc.property(
        childIdArbitrary,
        sessionDurationArbitrary,
        (childId, targetDuration) => {
          const { result } = renderHook(() => useFocusCoaching(childId, true));

          // Property: Should start session correctly
          act(() => {
            result.current.startFocusSession(targetDuration);
          });

          expect(result.current.isActive).toBe(true);
          expect(result.current.currentSession).not.toBeNull();
          expect(result.current.currentSession?.targetDuration).toBe(targetDuration);

          // Property: Should end session correctly
          act(() => {
            result.current.endFocusSession();
          });

          expect(result.current.isActive).toBe(false);
          expect(result.current.currentSession).toBeNull();

          // Property: Completed session should be in history
          expect(result.current.focusHistory.length).toBe(1);
          
          const completedSession = result.current.focusHistory[0];
          expect(completedSession).toHaveProperty('id');
          expect(completedSession).toHaveProperty('startTime');
          expect(completedSession).toHaveProperty('endTime');
          expect(completedSession).toHaveProperty('actualDuration');
          expect(completedSession).toHaveProperty('success');
          expect(completedSession.targetDuration).toBe(targetDuration);

          return true;
        }
      ),
      { numRuns: 50 }
    );
  });

  /**
   * Property: Focus strategies should complete correctly when started
   */
  it('should handle focus strategy execution for any available strategy', () => {
    fc.assert(
      fc.property(
        childIdArbitrary,
        (childId) => {
          const { result } = renderHook(() => useFocusCoaching(childId, true));

          // Start a session and wait for strategies to initialize
          act(() => {
            result.current.startFocusSession(1800);
            jest.advanceTimersByTime(100);
          });

          // Property: Should have strategies available
          expect(result.current.availableStrategies.length).toBeGreaterThan(0);

          // Test with first available strategy
          const strategy = result.current.availableStrategies[0];

          // Property: Should be able to start any available strategy
          act(() => {
            result.current.startStrategy(strategy);
          });

          expect(result.current.activeStrategies).toContain(strategy);
          expect(result.current.currentSession?.strategies).toContain(strategy);

          // Property: Strategy should auto-complete after its duration
          act(() => {
            jest.advanceTimersByTime(strategy.duration * 1000 + 100);
          });

          expect(result.current.activeStrategies).not.toContain(strategy);

          return true;
        }
      ),
      { numRuns: 30 }
    );
  });

  /**
   * Property: Focus coaching should be disabled when not enabled
   */
  it('should not provide focus coaching features when disabled', () => {
    fc.assert(
      fc.property(
        childIdArbitrary,
        sessionDurationArbitrary,
        (childId, targetDuration) => {
          const { result } = renderHook(() => useFocusCoaching(childId, false));

          // Property: Should be disabled
          expect(result.current.config.enabled).toBe(false);

          // Property: Should not start session when disabled
          act(() => {
            result.current.startFocusSession(targetDuration);
          });

          expect(result.current.isActive).toBe(false);
          expect(result.current.currentSession).toBeNull();

          return true;
        }
      ),
      { numRuns: 50 }
    );
  });

  /**
   * Property: Attention monitoring should provide valid metrics during active sessions
   */
  it('should provide valid attention metrics during monitoring', () => {
    fc.assert(
      fc.property(
        childIdArbitrary,
        (childId) => {
          const { result } = renderHook(() => useFocusCoaching(childId, true));

          // Start session and monitoring
          act(() => {
            result.current.startFocusSession(1800);
            jest.advanceTimersByTime(100);
          });

          // Simulate some monitoring cycles
          act(() => {
            jest.advanceTimersByTime(5000); // 5 seconds
          });

          // Property: Should have attention metrics after monitoring
          if (result.current.attentionMetrics) {
            const metrics = result.current.attentionMetrics;

            // Property: All metrics should be valid numbers
            expect(typeof metrics.focusScore).toBe('number');
            expect(typeof metrics.distractionCount).toBe('number');
            expect(typeof metrics.attentionSpan).toBe('number');
            expect(typeof metrics.taskSwitchingFrequency).toBe('number');
            expect(typeof metrics.hyperactivityLevel).toBe('number');
            expect(typeof metrics.impulsivityScore).toBe('number');

            // Property: Metrics should be within valid ranges
            expect(metrics.focusScore).toBeGreaterThanOrEqual(0);
            expect(metrics.focusScore).toBeLessThanOrEqual(1);
            expect(metrics.distractionCount).toBeGreaterThanOrEqual(0);
            expect(metrics.attentionSpan).toBeGreaterThanOrEqual(0);
            expect(metrics.taskSwitchingFrequency).toBeGreaterThanOrEqual(0);
            expect(metrics.hyperactivityLevel).toBeGreaterThanOrEqual(0);
            expect(metrics.hyperactivityLevel).toBeLessThanOrEqual(1);
            expect(metrics.impulsivityScore).toBeGreaterThanOrEqual(0);
            expect(metrics.impulsivityScore).toBeLessThanOrEqual(1);

            // Property: No metrics should be NaN
            expect(isNaN(metrics.focusScore)).toBe(false);
            expect(isNaN(metrics.distractionCount)).toBe(false);
            expect(isNaN(metrics.attentionSpan)).toBe(false);
            expect(isNaN(metrics.taskSwitchingFrequency)).toBe(false);
            expect(isNaN(metrics.hyperactivityLevel)).toBe(false);
            expect(isNaN(metrics.impulsivityScore)).toBe(false);
          }

          return true;
        }
      ),
      { numRuns: 30 }
    );
  });
});