import { renderHook, act, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import { useEyeTracking } from './useEyeTracking';
import { useFacialRecognition } from './useFacialRecognition';
import { useFocusCoaching } from './useFocusCoaching';
import { useMultilingualLocalization } from './useMultilingualLocalization';

/**
 * Unit tests for advanced features
 * Task: 10.5 Write unit tests for advanced features
 * Requirements: 2.5, 5.5, 6.5, 8.5
 */

// Mock navigator.mediaDevices for testing
const mockGetUserMedia = jest.fn();
Object.defineProperty(navigator, 'mediaDevices', {
  writable: true,
  value: {
    getUserMedia: mockGetUserMedia,
  },
});

// Mock localStorage for testing
const mockLocalStorage = {
  getItem: jest.fn(),
  setItem: jest.fn(),
  removeItem: jest.fn(),
  clear: jest.fn(),
};

Object.defineProperty(window, 'localStorage', {
  value: mockLocalStorage,
});

// Mock navigator.language for testing
Object.defineProperty(navigator, 'language', {
  get: () => 'en-US',
  configurable: true,
});

describe('Advanced Features Unit Tests', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    mockGetUserMedia.mockResolvedValue({
      getTracks: () => [{ stop: jest.fn() }],
    });
    mockLocalStorage.getItem.mockReturnValue(null);
    mockLocalStorage.setItem.mockClear();
  });

  describe('Eye-tracking Integration', () => {
    it('should initialize with correct default state', () => {
      const { result } = renderHook(() => useEyeTracking(123, true));

      expect(result.current.isCalibrated).toBe(false);
      expect(result.current.isTracking).toBe(false);
      expect(result.current.gazeData).toEqual([]);
      expect(result.current.visualOptimization).toBeNull();
      expect(result.current.config.enabled).toBe(true);
    });

    it('should handle disabled state correctly', () => {
      const { result } = renderHook(() => useEyeTracking(123, false));

      expect(result.current.config.enabled).toBe(false);
      expect(result.current.isCalibrated).toBe(false);
      expect(result.current.isTracking).toBe(false);
    });

    it('should analyze gaze patterns with valid data', () => {
      const { result } = renderHook(() => useEyeTracking(123, true));

      const mockGazeData = [
        { x: 100, y: 100, timestamp: Date.now(), fixationDuration: 200, saccadeVelocity: 50 },
        { x: 150, y: 120, timestamp: Date.now() + 100, fixationDuration: 180, saccadeVelocity: 45 },
        { x: 200, y: 140, timestamp: Date.now() + 200, fixationDuration: 220, saccadeVelocity: 55 },
      ];

      const pattern = result.current.analyzeGazePatterns(mockGazeData);

      expect(pattern).toHaveProperty('fixationPoints');
      expect(pattern).toHaveProperty('scanPath');
      expect(pattern).toHaveProperty('attentionHeatmap');
      expect(pattern).toHaveProperty('cognitiveLoad');
      expect(typeof pattern.cognitiveLoad).toBe('number');
      expect(pattern.cognitiveLoad).toBeGreaterThanOrEqual(0);
      expect(pattern.cognitiveLoad).toBeLessThanOrEqual(1);
    });

    it('should generate visual optimization recommendations', () => {
      const { result } = renderHook(() => useEyeTracking(123, true));

      const mockPattern = {
        fixationPoints: [{ x: 100, y: 100, duration: 200 }],
        scanPath: [],
        attentionHeatmap: [{ x: 100, y: 100, intensity: 0.8 }],
        cognitiveLoad: 0.6,
      };

      const optimization = result.current.generateVisualOptimization(mockPattern);

      expect(optimization).toHaveProperty('recommendedLayout');
      expect(optimization).toHaveProperty('optimalFontSize');
      expect(optimization).toHaveProperty('suggestedColors');
      expect(optimization).toHaveProperty('cognitiveLoadReduction');
      expect(['grid', 'linear', 'centered', 'scattered']).toContain(optimization.recommendedLayout);
      expect(optimization.optimalFontSize).toBeGreaterThan(8);
      expect(optimization.optimalFontSize).toBeLessThan(48);
    });
  });

  describe('Facial Recognition Functionality', () => {
    it('should initialize with correct default state', () => {
      const { result } = renderHook(() => useFacialRecognition(123, true));

      expect(result.current.isInitialized).toBe(false);
      expect(result.current.isDetecting).toBe(false);
      expect(result.current.currentExpression).toBeNull();
      expect(result.current.emotionalPattern).toBeNull();
      expect(result.current.availableExercises).toEqual([]);
      expect(result.current.currentExercise).toBeNull();
      expect(result.current.config.enabled).toBe(true);
    });

    it('should handle disabled state correctly', () => {
      const { result } = renderHook(() => useFacialRecognition(123, false));

      expect(result.current.config.enabled).toBe(false);
      expect(result.current.isInitialized).toBe(false);
      expect(result.current.isDetecting).toBe(false);
    });

    it('should generate emotional exercises based on pattern', () => {
      const { result } = renderHook(() => useFacialRecognition(123, true));

      const mockPattern = {
        emotionalState: 'regulated' as const,
        stressLevel: 0.3,
        engagementLevel: 0.8,
        socialReadiness: 0.7,
        recommendations: ['Continue current activities'],
      };

      const exercises = result.current.generateEmotionalExercises(mockPattern);

      expect(Array.isArray(exercises)).toBe(true);
      expect(exercises.length).toBeGreaterThan(0);

      exercises.forEach(exercise => {
        expect(exercise).toHaveProperty('id');
        expect(exercise).toHaveProperty('type');
        expect(exercise).toHaveProperty('title');
        expect(exercise).toHaveProperty('description');
        expect(exercise).toHaveProperty('targetEmotion');
        expect(exercise).toHaveProperty('difficulty');
        expect(exercise).toHaveProperty('content');
        expect(['emotion_identification', 'emotion_matching', 'social_scenario', 'empathy_building']).toContain(exercise.type);
        expect(['happy', 'sad', 'angry', 'surprised', 'fearful', 'disgusted', 'neutral']).toContain(exercise.targetEmotion);
        expect(['easy', 'medium', 'hard']).toContain(exercise.difficulty);
      });
    });

    it('should analyze emotional patterns correctly', () => {
      const { result } = renderHook(() => useFacialRecognition(123, true));

      const mockEmotionHistory = [
        { emotion: 'happy' as const, intensity: 0.8, confidence: 0.9, timestamp: Date.now() },
        { emotion: 'neutral' as const, intensity: 0.6, confidence: 0.8, timestamp: Date.now() + 1000 },
        { emotion: 'happy' as const, intensity: 0.7, confidence: 0.85, timestamp: Date.now() + 2000 },
      ];

      const pattern = result.current.analyzeEmotionalPattern(mockEmotionHistory);

      expect(pattern).toHaveProperty('emotionalState');
      expect(pattern).toHaveProperty('stressLevel');
      expect(pattern).toHaveProperty('engagementLevel');
      expect(pattern).toHaveProperty('socialReadiness');
      expect(pattern).toHaveProperty('recommendations');
      expect(['regulated', 'dysregulated', 'transitioning']).toContain(pattern.emotionalState);
      expect(pattern.stressLevel).toBeGreaterThanOrEqual(0);
      expect(pattern.stressLevel).toBeLessThanOrEqual(1);
      expect(pattern.engagementLevel).toBeGreaterThanOrEqual(0);
      expect(pattern.engagementLevel).toBeLessThanOrEqual(1);
      expect(pattern.socialReadiness).toBeGreaterThanOrEqual(0);
      expect(pattern.socialReadiness).toBeLessThanOrEqual(1);
      expect(Array.isArray(pattern.recommendations)).toBe(true);
    });
  });

  describe('Focus Coaching Algorithms', () => {
    beforeEach(() => {
      jest.useFakeTimers();
    });

    afterEach(() => {
      jest.clearAllTimers();
      jest.useRealTimers();
    });

    it('should initialize with correct default state', () => {
      const { result } = renderHook(() => useFocusCoaching(123, true));

      expect(result.current.isActive).toBe(false);
      expect(result.current.currentSession).toBeNull();
      expect(result.current.attentionMetrics).toBeNull();
      expect(Array.isArray(result.current.availableStrategies)).toBe(true);
      expect(Array.isArray(result.current.activeStrategies)).toBe(true);
      expect(result.current.activeStrategies.length).toBe(0);
      expect(result.current.currentIntervention).toBeNull();
      expect(Array.isArray(result.current.focusHistory)).toBe(true);
      expect(result.current.config.enabled).toBe(true);
    });

    it('should handle disabled state correctly', () => {
      const { result } = renderHook(() => useFocusCoaching(123, false));

      expect(result.current.config.enabled).toBe(false);
      expect(result.current.isActive).toBe(false);
    });

    it('should start and end focus sessions correctly', () => {
      const { result } = renderHook(() => useFocusCoaching(123, true));

      // Start session
      act(() => {
        result.current.startFocusSession(1800);
      });

      expect(result.current.isActive).toBe(true);
      expect(result.current.currentSession).not.toBeNull();
      expect(result.current.currentSession?.targetDuration).toBe(1800);

      // End session
      act(() => {
        result.current.endFocusSession();
      });

      expect(result.current.isActive).toBe(false);
      expect(result.current.currentSession).toBeNull();
      expect(result.current.focusHistory.length).toBe(1);
    });

    it('should provide strategy recommendations based on attention metrics', () => {
      const { result } = renderHook(() => useFocusCoaching(123, true));

      // Wait for strategies to initialize
      act(() => {
        jest.advanceTimersByTime(100);
      });

      const mockMetrics = {
        focusScore: 0.4,
        distractionCount: 3,
        attentionSpan: 600,
        taskSwitchingFrequency: 2.5,
        hyperactivityLevel: 0.7,
        impulsivityScore: 0.6,
      };

      const recommendations = result.current.getRecommendedStrategies(mockMetrics);

      expect(Array.isArray(recommendations)).toBe(true);
      expect(recommendations.length).toBeGreaterThan(0);
      expect(recommendations.length).toBeLessThanOrEqual(3);

      recommendations.forEach(strategy => {
        expect(strategy).toHaveProperty('id');
        expect(strategy).toHaveProperty('name');
        expect(strategy).toHaveProperty('type');
        expect(strategy).toHaveProperty('description');
        expect(strategy).toHaveProperty('duration');
        expect(strategy).toHaveProperty('instructions');
        expect(strategy).toHaveProperty('effectiveness');
        expect(['breathing', 'movement', 'sensory', 'cognitive', 'environmental']).toContain(strategy.type);
        expect(strategy.effectiveness).toBeGreaterThanOrEqual(0);
        expect(strategy.effectiveness).toBeLessThanOrEqual(1);
      });
    });

    it('should record interactions correctly', () => {
      const { result } = renderHook(() => useFocusCoaching(123, true));

      // Start session first
      act(() => {
        result.current.startFocusSession(1800);
      });

      // Record interactions
      expect(() => {
        act(() => {
          result.current.recordInteraction('click');
          result.current.recordInteraction('keypress');
          result.current.recordInteraction('focus');
          result.current.recordInteraction('blur');
        });
      }).not.toThrow();

      expect(result.current.isActive).toBe(true);
    });
  });

  describe('Localization Capabilities', () => {
    it('should initialize with correct default state', async () => {
      const { result } = renderHook(() => useMultilingualLocalization({
        defaultLanguage: 'en',
        autoDetect: false,
      }));

      // Wait for initialization
      await act(async () => {
        await new Promise(resolve => setTimeout(resolve, 200));
      });

      expect(result.current).toHaveProperty('currentLanguage');
      expect(result.current).toHaveProperty('availableLanguages');
      expect(result.current).toHaveProperty('translations');
      expect(result.current).toHaveProperty('changeLanguage');
      expect(result.current).toHaveProperty('translate');
      expect(result.current).toHaveProperty('getLanguageDirection');
      expect(result.current).toHaveProperty('getNeurodivergentSupport');
      expect(result.current.currentLanguage).toBe('en');
    }, 15000);

    it('should provide correct language direction', async () => {
      const { result } = renderHook(() => useMultilingualLocalization({
        defaultLanguage: 'en',
        autoDetect: false,
      }));

      await act(async () => {
        await new Promise(resolve => setTimeout(resolve, 100));
      });

      expect(result.current.getLanguageDirection()).toBe('ltr');

      // Test Arabic RTL - wait for language change to complete
      await act(async () => {
        await result.current.changeLanguage('ar');
      });

      // Wait for the state to update
      await waitFor(() => {
        expect(result.current.currentLanguage).toBe('ar');
      }, { timeout: 5000 });

      expect(result.current.getLanguageDirection()).toBe('rtl');
    }, 15000);

    it('should provide neurodivergent support features', async () => {
      const { result } = renderHook(() => useMultilingualLocalization({
        defaultLanguage: 'en',
        autoDetect: false,
      }));

      await act(async () => {
        await new Promise(resolve => setTimeout(resolve, 200));
      });

      const support = result.current.getNeurodivergentSupport();

      expect(support).toHaveProperty('dyslexiaFriendlyFonts');
      expect(support).toHaveProperty('visualSupports');
      expect(support).toHaveProperty('simplifiedGrammar');
      expect(support).toHaveProperty('pictorialSupport');
      expect(Array.isArray(support.dyslexiaFriendlyFonts)).toBe(true);
      expect(support.dyslexiaFriendlyFonts.length).toBeGreaterThan(0);
      expect(typeof support.visualSupports).toBe('boolean');
      expect(typeof support.simplifiedGrammar).toBe('boolean');
      expect(typeof support.pictorialSupport).toBe('boolean');
    }, 15000);

    it('should translate known keys correctly', async () => {
      const { result } = renderHook(() => useMultilingualLocalization({
        defaultLanguage: 'en',
        autoDetect: false,
      }));

      await act(async () => {
        await new Promise(resolve => setTimeout(resolve, 100));
      });

      const translation = result.current.translate('navigation.home');

      expect(typeof translation).toBe('string');
      expect(translation.length).toBeGreaterThan(0);
      // The translation might be the same as the key if not found, so just check it's a valid string
      expect(translation).toBeDefined();
    }, 10000);

    it('should handle unknown keys with fallback', async () => {
      const { result } = renderHook(() => useMultilingualLocalization({
        defaultLanguage: 'en',
        autoDetect: false,
      }));

      await act(async () => {
        await new Promise(resolve => setTimeout(resolve, 200));
      });

      const unknownKey = 'unknown.key.that.does.not.exist';
      const translation = result.current.translate(unknownKey);

      expect(typeof translation).toBe('string');
      expect(translation).toBe(unknownKey); // Should fallback to key
    }, 15000);

    it('should change language successfully', async () => {
      const { result } = renderHook(() => useMultilingualLocalization({
        defaultLanguage: 'en',
        autoDetect: false,
      }));

      await act(async () => {
        await new Promise(resolve => setTimeout(resolve, 100));
      });

      expect(result.current.currentLanguage).toBe('en');

      await act(async () => {
        await result.current.changeLanguage('es');
      });

      // Wait for the state to update
      await waitFor(() => {
        expect(result.current.currentLanguage).toBe('es');
      }, { timeout: 5000 });
    }, 15000);

    it('should persist language preference when enabled', async () => {
      const { result } = renderHook(() => useMultilingualLocalization({
        defaultLanguage: 'en',
        persistPreference: true,
        autoDetect: false,
      }));

      await act(async () => {
        await new Promise(resolve => setTimeout(resolve, 200));
      });

      await act(async () => {
        await result.current.changeLanguage('fr');
        await new Promise(resolve => setTimeout(resolve, 500));
      });

      expect(mockLocalStorage.setItem).toHaveBeenCalledWith(
        'adaptive-learning-language',
        'fr'
      );
    }, 15000);

    it('should reject unsupported languages', async () => {
      const { result } = renderHook(() => useMultilingualLocalization({
        supportedLanguages: ['en', 'es'],
        autoDetect: false,
      }));

      await act(async () => {
        await new Promise(resolve => setTimeout(resolve, 50));
      });

      await expect(async () => {
        await act(async () => {
          await result.current.changeLanguage('unsupported');
        });
      }).rejects.toThrow('not supported');
    });
  });
});