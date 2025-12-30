import { useState, useEffect, useCallback, useRef } from 'react';

interface EyeTrackingData {
  x: number;
  y: number;
  timestamp: number;
  fixationDuration?: number;
  saccadeVelocity?: number;
}

interface GazePattern {
  fixationPoints: Array<{ x: number; y: number; duration: number }>;
  scanPath: Array<{ from: { x: number; y: number }; to: { x: number; y: number } }>;
  attentionHeatmap: Array<{ x: number; y: number; intensity: number }>;
  cognitiveLoad: number; // 0-1 scale
}

interface EyeTrackingConfig {
  enabled: boolean;
  calibrationRequired: boolean;
  samplingRate: number; // Hz
  fixationThreshold: number; // milliseconds
  saccadeThreshold: number; // pixels/second
}

interface VisualOptimization {
  recommendedLayout: 'grid' | 'linear' | 'centered' | 'scattered';
  optimalFontSize: number;
  suggestedColors: {
    background: string;
    text: string;
    highlight: string;
  };
  cognitiveLoadReduction: {
    reduceVisualClutter: boolean;
    increaseWhitespace: boolean;
    simplifyNavigation: boolean;
  };
}

/**
 * Custom hook for eye-tracking integration and visual optimization
 * **Feature: adaptive-learning-platform, Property 5: Eye-tracking Optimization**
 * **Validates: Requirements 2.5**
 */
export const useEyeTracking = (childId: number, enabled: boolean = false) => {
  const [isCalibrated, setIsCalibrated] = useState(false);
  const [isTracking, setIsTracking] = useState(false);
  const [gazeData, setGazeData] = useState<EyeTrackingData[]>([]);
  const [currentGaze, setCurrentGaze] = useState<EyeTrackingData | null>(null);
  const [gazePattern, setGazePattern] = useState<GazePattern | null>(null);
  const [visualOptimization, setVisualOptimization] = useState<VisualOptimization | null>(null);
  const [error, setError] = useState<string | null>(null);
  
  const trackingIntervalRef = useRef<NodeJS.Timeout | null>(null);
  const gazeHistoryRef = useRef<EyeTrackingData[]>([]);
  const lastFixationRef = useRef<{ x: number; y: number; startTime: number } | null>(null);

  const config: EyeTrackingConfig = {
    enabled,
    calibrationRequired: true,
    samplingRate: 60, // 60 Hz
    fixationThreshold: 100, // 100ms
    saccadeThreshold: 30, // 30 pixels/second
  };

  // Initialize eye-tracking (mock implementation for demonstration)
  const initializeEyeTracking = useCallback(async () => {
    if (!config.enabled) return false;

    try {
      // In a real implementation, this would initialize WebGazer.js or similar
      // For now, we'll simulate the initialization
      console.log('Initializing eye-tracking for child:', childId);
      
      // Check if eye-tracking is supported
      if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
        throw new Error('Eye-tracking requires camera access');
      }

      // Request camera permission
      const stream = await navigator.mediaDevices.getUserMedia({ video: true });
      stream.getTracks().forEach(track => track.stop()); // Stop immediately after permission check

      setError(null);
      return true;
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to initialize eye-tracking';
      setError(errorMessage);
      console.error('Eye-tracking initialization failed:', errorMessage);
      return false;
    }
  }, [childId, config.enabled]);

  // Calibrate eye-tracking
  const calibrate = useCallback(async (): Promise<boolean> => {
    if (!config.enabled) return false;

    try {
      console.log('Starting eye-tracking calibration...');
      
      // Simulate calibration process
      // In a real implementation, this would show calibration points and collect gaze data
      await new Promise(resolve => setTimeout(resolve, 3000)); // 3 second calibration
      
      setIsCalibrated(true);
      setError(null);
      console.log('Eye-tracking calibration completed');
      return true;
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Calibration failed';
      setError(errorMessage);
      console.error('Eye-tracking calibration failed:', errorMessage);
      return false;
    }
  }, [config.enabled]);

  // Start eye-tracking
  const startTracking = useCallback(() => {
    if (!config.enabled || !isCalibrated || isTracking) return;

    console.log('Starting eye-tracking...');
    setIsTracking(true);
    
    // Simulate eye-tracking data collection
    trackingIntervalRef.current = setInterval(() => {
      // Generate mock gaze data (in real implementation, this would come from eye-tracker)
      const mockGazeData: EyeTrackingData = {
        x: Math.random() * window.innerWidth,
        y: Math.random() * window.innerHeight,
        timestamp: Date.now(),
        fixationDuration: Math.random() * 500 + 100, // 100-600ms
        saccadeVelocity: Math.random() * 100 + 20, // 20-120 pixels/second
      };

      setCurrentGaze(mockGazeData);
      
      // Add to history
      gazeHistoryRef.current.push(mockGazeData);
      if (gazeHistoryRef.current.length > 1000) {
        gazeHistoryRef.current = gazeHistoryRef.current.slice(-1000); // Keep last 1000 points
      }
      
      setGazeData([...gazeHistoryRef.current]);
    }, 1000 / config.samplingRate);
  }, [config.enabled, config.samplingRate, isCalibrated, isTracking]);

  // Stop eye-tracking
  const stopTracking = useCallback(() => {
    if (!isTracking) return;

    console.log('Stopping eye-tracking...');
    setIsTracking(false);
    
    if (trackingIntervalRef.current) {
      clearInterval(trackingIntervalRef.current);
      trackingIntervalRef.current = null;
    }
  }, [isTracking]);

  // Analyze gaze patterns
  const analyzeGazePatterns = useCallback((gazeData: EyeTrackingData[]): GazePattern => {
    if (gazeData.length < 10) {
      return {
        fixationPoints: [],
        scanPath: [],
        attentionHeatmap: [],
        cognitiveLoad: 0.5,
      };
    }

    // Detect fixation points
    const fixationPoints: Array<{ x: number; y: number; duration: number }> = [];
    let currentFixation: { x: number; y: number; startTime: number; points: EyeTrackingData[] } | null = null;

    gazeData.forEach((point, index) => {
      if (currentFixation) {
        const distance = Math.sqrt(
          Math.pow(point.x - currentFixation.x, 2) + Math.pow(point.y - currentFixation.y, 2)
        );
        
        if (distance < 50) { // Within 50 pixels = same fixation
          currentFixation.points.push(point);
        } else {
          // End current fixation
          const duration = point.timestamp - currentFixation.startTime;
          if (duration >= config.fixationThreshold) {
            fixationPoints.push({
              x: currentFixation.x,
              y: currentFixation.y,
              duration,
            });
          }
          
          // Start new fixation
          currentFixation = {
            x: point.x,
            y: point.y,
            startTime: point.timestamp,
            points: [point],
          };
        }
      } else {
        // Start first fixation
        currentFixation = {
          x: point.x,
          y: point.y,
          startTime: point.timestamp,
          points: [point],
        };
      }
    });

    // Generate scan path
    const scanPath = fixationPoints.slice(0, -1).map((fixation, index) => ({
      from: { x: fixation.x, y: fixation.y },
      to: { x: fixationPoints[index + 1].x, y: fixationPoints[index + 1].y },
    }));

    // Generate attention heatmap
    const heatmapGrid = 20; // 20x20 grid
    const cellWidth = window.innerWidth / heatmapGrid;
    const cellHeight = window.innerHeight / heatmapGrid;
    const attentionHeatmap: Array<{ x: number; y: number; intensity: number }> = [];

    for (let i = 0; i < heatmapGrid; i++) {
      for (let j = 0; j < heatmapGrid; j++) {
        const cellX = i * cellWidth + cellWidth / 2;
        const cellY = j * cellHeight + cellHeight / 2;
        
        // Count fixations in this cell
        const fixationsInCell = fixationPoints.filter(fixation => 
          fixation.x >= i * cellWidth && fixation.x < (i + 1) * cellWidth &&
          fixation.y >= j * cellHeight && fixation.y < (j + 1) * cellHeight
        );
        
        const totalDuration = fixationsInCell.reduce((sum, fixation) => sum + fixation.duration, 0);
        const intensity = Math.min(totalDuration / 5000, 1); // Normalize to 0-1
        
        if (intensity > 0) {
          attentionHeatmap.push({ x: cellX, y: cellY, intensity });
        }
      }
    }

    // Calculate cognitive load based on gaze patterns
    // Handle edge cases where we have insufficient data for calculation
    if (fixationPoints.length === 0 || scanPath.length === 0) {
      return {
        fixationPoints,
        scanPath,
        attentionHeatmap,
        cognitiveLoad: 0.5, // Default cognitive load for insufficient data
      };
    }

    const avgFixationDuration = fixationPoints.reduce((sum, f) => sum + f.duration, 0) / fixationPoints.length;
    const saccadeCount = scanPath.length;
    const avgSaccadeLength = scanPath.reduce((sum, s) => {
      const length = Math.sqrt(Math.pow(s.to.x - s.from.x, 2) + Math.pow(s.to.y - s.from.y, 2));
      return sum + length;
    }, 0) / saccadeCount;

    // Higher cognitive load = shorter fixations, more saccades, longer saccades
    let cognitiveLoad = (1 - avgFixationDuration / 1000) * 0.4 + // Shorter fixations = higher load
                       (saccadeCount / gazeData.length) * 0.3 + // More saccades = higher load
                       (avgSaccadeLength / 200) * 0.3; // Longer saccades = higher load

    // Ensure cognitive load is a valid number and within bounds
    if (isNaN(cognitiveLoad) || !isFinite(cognitiveLoad)) {
      cognitiveLoad = 0.5; // Default fallback
    } else {
      // Clamp to valid range [0, 1]
      cognitiveLoad = Math.max(0, Math.min(1, cognitiveLoad));
    }

    return {
      fixationPoints,
      scanPath,
      attentionHeatmap,
      cognitiveLoad,
    };
  }, [config.fixationThreshold]);

  // Generate visual optimization recommendations
  const generateVisualOptimization = useCallback((pattern: GazePattern): VisualOptimization => {
    const { fixationPoints, cognitiveLoad, attentionHeatmap } = pattern;

    // Analyze reading patterns
    const leftToRightReading = fixationPoints.some((point, index) => {
      if (index === 0) return false;
      const prevPoint = fixationPoints[index - 1];
      return point.x > prevPoint.x && Math.abs(point.y - prevPoint.y) < 50;
    });

    const topToBottomReading = fixationPoints.some((point, index) => {
      if (index === 0) return false;
      const prevPoint = fixationPoints[index - 1];
      return point.y > prevPoint.y && Math.abs(point.x - prevPoint.x) < 50;
    });

    // Determine optimal layout
    let recommendedLayout: VisualOptimization['recommendedLayout'] = 'centered';
    if (leftToRightReading && topToBottomReading) {
      recommendedLayout = 'grid';
    } else if (leftToRightReading) {
      recommendedLayout = 'linear';
    } else if (attentionHeatmap.length > 0) {
      const centerAttention = attentionHeatmap.filter(point => 
        point.x > window.innerWidth * 0.3 && point.x < window.innerWidth * 0.7 &&
        point.y > window.innerHeight * 0.3 && point.y < window.innerHeight * 0.7
      );
      recommendedLayout = centerAttention.length > attentionHeatmap.length * 0.6 ? 'centered' : 'scattered';
    }

    // Calculate optimal font size based on fixation patterns
    const avgFixationDuration = fixationPoints.reduce((sum, f) => sum + f.duration, 0) / fixationPoints.length;
    const baseFontSize = 16;
    const optimalFontSize = avgFixationDuration < 200 ? baseFontSize + 4 : // Short fixations = increase font size
                           avgFixationDuration > 500 ? baseFontSize - 2 : // Long fixations = decrease font size
                           baseFontSize;

    // Color recommendations based on cognitive load
    const suggestedColors = cognitiveLoad > 0.7 ? {
      background: '#f8f9fa', // Light, calming background
      text: '#2c3e50', // High contrast, easy to read
      highlight: '#3498db', // Calm blue for highlights
    } : cognitiveLoad > 0.4 ? {
      background: '#ffffff',
      text: '#333333',
      highlight: '#007bff',
    } : {
      background: '#fefefe',
      text: '#444444',
      highlight: '#28a745',
    };

    // Cognitive load reduction recommendations
    const cognitiveLoadReduction = {
      reduceVisualClutter: cognitiveLoad > 0.6,
      increaseWhitespace: cognitiveLoad > 0.5,
      simplifyNavigation: cognitiveLoad > 0.7,
    };

    return {
      recommendedLayout,
      optimalFontSize,
      suggestedColors,
      cognitiveLoadReduction,
    };
  }, []);

  // Analyze patterns and generate optimizations
  useEffect(() => {
    if (gazeData.length > 50) { // Analyze when we have enough data
      const pattern = analyzeGazePatterns(gazeData);
      setGazePattern(pattern);
      
      const optimization = generateVisualOptimization(pattern);
      setVisualOptimization(optimization);
    }
  }, [gazeData, analyzeGazePatterns, generateVisualOptimization]);

  // Cleanup on unmount
  useEffect(() => {
    return () => {
      if (trackingIntervalRef.current) {
        clearInterval(trackingIntervalRef.current);
      }
    };
  }, []);

  return {
    // State
    isCalibrated,
    isTracking,
    currentGaze,
    gazeData,
    gazePattern,
    visualOptimization,
    error,
    config,
    
    // Actions
    initializeEyeTracking,
    calibrate,
    startTracking,
    stopTracking,
    
    // Utilities
    analyzeGazePatterns,
    generateVisualOptimization,
  };
};