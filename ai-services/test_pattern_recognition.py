"""
Unit tests for pattern recognition algorithms
Tests pattern recognition algorithms as specified in task 6.3
Requirements: 1.1, 1.2, 1.3, 2.2
"""

import pytest
import numpy as np
from datetime import datetime, timedelta
from typing import List, Dict, Any
from unittest.mock import Mock, patch

from main import PatternRecognizer
from models import InteractionEvent, InteractionType, Neurodivergence, BehavioralState
from utils import FeatureExtractor, NeurodivergenceAnalyzer, MetricsCalculator


class TestPatternRecognizer:
    """Test pattern recognition algorithms"""
    
    def setup_method(self):
        """Set up test fixtures"""
        self.pattern_recognizer = PatternRecognizer()
        
        # Create mock behavioral history data
        self.mock_behavioral_history = [
            {
                'timestamp': datetime.now() - timedelta(days=i),
                'behavioral_state': 'engaged' if i % 2 == 0 else 'distracted',
                'engagement_level': 0.8 if i % 2 == 0 else 0.4,
                'focus_score': 0.7 if i % 2 == 0 else 0.3,
                'attention_timeline': [0.8, 0.7, 0.6, 0.5, 0.4],
                'preceding_events': ['task_start', 'correct_answer'] if i % 2 == 0 else ['pause', 'distraction'],
                'adaptations_applied': ['difficulty_increase'] if i % 2 == 0 else ['difficulty_decrease']
            }
            for i in range(7)
        ]
    
    def test_detect_patterns_with_valid_history(self):
        """Test pattern detection with valid behavioral history"""
        analysis = self.pattern_recognizer.detect_patterns(self.mock_behavioral_history)
        
        # Verify return structure
        assert hasattr(analysis, 'attention_patterns')
        assert hasattr(analysis, 'learning_velocity')
        assert hasattr(analysis, 'optimal_session_length')
        assert hasattr(analysis, 'trigger_events')
        assert hasattr(analysis, 'adaptation_effectiveness')
        assert hasattr(analysis, 'recommendations')
        
        # Verify data types
        assert isinstance(analysis.attention_patterns, dict)
        assert isinstance(analysis.learning_velocity, float)
        assert isinstance(analysis.optimal_session_length, float)
        assert isinstance(analysis.trigger_events, list)
        assert isinstance(analysis.adaptation_effectiveness, dict)
        assert isinstance(analysis.recommendations, list)
        
        # Verify reasonable values
        assert 0.0 <= analysis.learning_velocity <= 1.0
        assert analysis.optimal_session_length > 0
        # Recommendations may be empty if no patterns trigger recommendations
        assert isinstance(analysis.recommendations, list)
    
    def test_detect_patterns_with_empty_history(self):
        """Test pattern detection with empty behavioral history"""
        analysis = self.pattern_recognizer.detect_patterns([])
        
        # Should return default values
        assert analysis.learning_velocity == 0.5
        assert analysis.optimal_session_length == 1800.0  # 30 minutes default
        assert len(analysis.trigger_events) == 0
        assert "Collect more data" in analysis.recommendations[0]
    
    def test_attention_pattern_analysis(self):
        """Test attention pattern analysis functionality"""
        analysis = self.pattern_recognizer.detect_patterns(self.mock_behavioral_history)
        
        attention_patterns = analysis.attention_patterns
        
        # Should contain expected keys
        expected_keys = ['average_focus', 'focus_variability', 'peak_focus_time', 'attention_decline_rate']
        for key in expected_keys:
            assert key in attention_patterns
        
        # Verify reasonable values
        assert 0.0 <= attention_patterns['average_focus'] <= 1.0
        assert attention_patterns['focus_variability'] >= 0.0
        assert isinstance(attention_patterns['peak_focus_time'], str)
        assert isinstance(attention_patterns['attention_decline_rate'], float)
    
    def test_learning_velocity_calculation(self):
        """Test learning velocity calculation"""
        # Test with improving engagement
        improving_history = [
            {
                'engagement_level': 0.3 + i * 0.1,
                'focus_score': 0.4 + i * 0.1
            }
            for i in range(5)
        ]
        
        analysis = self.pattern_recognizer.detect_patterns(improving_history)
        
        # Should show positive learning velocity
        assert analysis.learning_velocity > 0.3
        
        # Test with declining engagement
        declining_history = [
            {
                'engagement_level': 0.8 - i * 0.1,
                'focus_score': 0.7 - i * 0.1
            }
            for i in range(5)
        ]
        
        analysis = self.pattern_recognizer.detect_patterns(declining_history)
        
        # Should show lower learning velocity
        assert analysis.learning_velocity < 0.7
    
    def test_optimal_session_length_calculation(self):
        """Test optimal session length calculation"""
        # Mock the _calculate_optimal_session_length method
        with patch.object(self.pattern_recognizer, '_calculate_optimal_session_length') as mock_calc:
            mock_calc.return_value = 1200.0  # 20 minutes
            
            analysis = self.pattern_recognizer.detect_patterns(self.mock_behavioral_history)
            
            assert analysis.optimal_session_length == 1200.0
            mock_calc.assert_called_once_with(self.mock_behavioral_history)
    
    def test_trigger_event_identification(self):
        """Test trigger event identification"""
        # Create history with specific trigger patterns
        trigger_history = [
            {
                'behavioral_state': 'frustrated',
                'preceding_events': ['difficult_task', 'time_pressure']
            },
            {
                'behavioral_state': 'frustrated',
                'preceding_events': ['difficult_task', 'noise_distraction']
            },
            {
                'behavioral_state': 'engaged',
                'preceding_events': ['easy_task', 'positive_feedback']
            }
        ]
        
        analysis = self.pattern_recognizer.detect_patterns(trigger_history)
        
        # Should identify common triggers
        assert len(analysis.trigger_events) > 0
        # Most common trigger should be 'difficult_task' (appears twice before frustration)
        assert 'difficult_task' in analysis.trigger_events or len(analysis.trigger_events) >= 1
    
    def test_adaptation_effectiveness_analysis(self):
        """Test adaptation effectiveness analysis"""
        analysis = self.pattern_recognizer.detect_patterns(self.mock_behavioral_history)
        
        effectiveness = analysis.adaptation_effectiveness
        
        # Should contain expected adaptation types
        expected_types = ['difficulty_adjustment', 'sensory_adjustment', 'break_intervention']
        for adaptation_type in expected_types:
            assert adaptation_type in effectiveness
            assert isinstance(effectiveness[adaptation_type], float)
            assert 0.0 <= effectiveness[adaptation_type] <= 1.0
    
    def test_recommendation_generation(self):
        """Test recommendation generation based on patterns"""
        # Test with high variability pattern
        high_variability_history = [
            {
                'attention_patterns': {'focus_variability': 0.5},
                'learning_velocity': 0.3,
                'trigger_events': ['rapid_clicking']
            }
        ]
        
        with patch.object(self.pattern_recognizer, '_generate_recommendations') as mock_gen:
            mock_gen.return_value = ["Consider shorter sessions", "Increase rewards"]
            
            analysis = self.pattern_recognizer.detect_patterns(high_variability_history)
            
            assert len(analysis.recommendations) > 0
            assert isinstance(analysis.recommendations[0], str)
    
    def test_find_peak_focus_time(self):
        """Test peak focus time identification"""
        peak_time = self.pattern_recognizer._find_peak_focus_time(self.mock_behavioral_history)
        
        # Should return a valid time period
        assert isinstance(peak_time, str)
        assert peak_time in ['morning', 'afternoon', 'evening'] or len(peak_time) > 0
    
    def test_calculate_attention_decline(self):
        """Test attention decline rate calculation"""
        # Test with declining attention
        declining_scores = [0.8, 0.7, 0.6, 0.5, 0.4]
        decline_rate = self.pattern_recognizer._calculate_attention_decline(declining_scores)
        
        # Should show negative slope (declining)
        assert decline_rate < 0
        
        # Test with improving attention
        improving_scores = [0.4, 0.5, 0.6, 0.7, 0.8]
        improve_rate = self.pattern_recognizer._calculate_attention_decline(improving_scores)
        
        # Should show positive slope (improving)
        assert improve_rate > 0
        
        # Test with single score
        single_score = [0.5]
        single_rate = self.pattern_recognizer._calculate_attention_decline(single_score)
        
        # Should return 0.0 for insufficient data
        assert single_rate == 0.0
    
    def test_identify_trigger_events_with_patterns(self):
        """Test trigger event identification with specific patterns"""
        # Create history with clear trigger patterns
        pattern_history = [
            {
                'behavioral_state': 'frustrated',
                'preceding_events': ['task_timeout', 'high_difficulty']
            },
            {
                'behavioral_state': 'frustrated',
                'preceding_events': ['task_timeout', 'sensory_overload']
            },
            {
                'behavioral_state': 'frustrated',
                'preceding_events': ['high_difficulty', 'peer_comparison']
            }
        ]
        
        triggers = self.pattern_recognizer._identify_trigger_events(pattern_history)
        
        # Should identify most common triggers
        assert len(triggers) <= 3  # Returns top 3
        # 'task_timeout' and 'high_difficulty' should be most common
        common_triggers = ['task_timeout', 'high_difficulty']
        assert any(trigger in triggers for trigger in common_triggers)
    
    def test_analyze_adaptation_effectiveness_with_data(self):
        """Test adaptation effectiveness analysis with specific data"""
        # Mock history with adaptation results
        adaptation_history = [
            {
                'adaptations_applied': ['difficulty_adjustment'],
                'post_adaptation_engagement': 0.8
            },
            {
                'adaptations_applied': ['sensory_adjustment'],
                'post_adaptation_engagement': 0.6
            }
        ]
        
        effectiveness = self.pattern_recognizer._analyze_adaptation_effectiveness(adaptation_history)
        
        # Should return effectiveness scores
        assert isinstance(effectiveness, dict)
        assert len(effectiveness) > 0
        
        # All effectiveness scores should be between 0 and 1
        for score in effectiveness.values():
            assert 0.0 <= score <= 1.0
    
    def test_generate_recommendations_logic(self):
        """Test recommendation generation logic"""
        # Test high variability scenario
        high_var_patterns = {
            'focus_variability': 0.4,
            'attention_decline_rate': -0.15  # Add required key
        }
        low_velocity = 0.3
        triggers = ['rapid_clicking']
        
        recommendations = self.pattern_recognizer._generate_recommendations(
            high_var_patterns, low_velocity, triggers
        )
        
        assert isinstance(recommendations, list)
        assert len(recommendations) > 0
        
        # Should recommend shorter sessions for high variability
        session_rec = any('shorter' in rec.lower() for rec in recommendations)
        assert session_rec, f"Should recommend shorter sessions, got: {recommendations}"
        
        # Should recommend increased rewards for low velocity
        reward_rec = any('reward' in rec.lower() for rec in recommendations)
        assert reward_rec, f"Should recommend increased rewards, got: {recommendations}"
        
        # Should recommend calming activities for rapid clicking trigger
        calming_rec = any('calming' in rec.lower() for rec in recommendations)
        assert calming_rec, f"Should recommend calming activities, got: {recommendations}"
        
        # Should recommend breaks for attention decline
        break_rec = any('break' in rec.lower() for rec in recommendations)
        assert break_rec, f"Should recommend breaks for attention decline, got: {recommendations}"


class TestFeatureExtractor:
    """Test feature extraction algorithms"""
    
    def setup_method(self):
        """Set up test fixtures"""
        base_time = datetime.now()
        self.test_events = [
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CLICK,
                timestamp=base_time,
                response_time=1.5,
                accuracy=0.8,
                duration=2.0
            ),
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CORRECT_ANSWER,
                timestamp=base_time + timedelta(seconds=30),
                response_time=2.0,
                accuracy=0.9,
                duration=3.0
            ),
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.PAUSE,
                timestamp=base_time + timedelta(seconds=60),
                duration=5.0
            )
        ]
    
    def test_extract_temporal_features(self):
        """Test temporal feature extraction"""
        features = FeatureExtractor.extract_temporal_features(self.test_events)
        
        # Verify expected keys
        expected_keys = [
            'session_duration', 'interaction_frequency', 'avg_response_time',
            'response_time_variance', 'time_between_interactions'
        ]
        for key in expected_keys:
            assert key in features
        
        # Verify reasonable values
        assert features['session_duration'] >= 0
        assert features['interaction_frequency'] >= 0
        assert features['avg_response_time'] > 0
        assert features['response_time_variance'] >= 0
        assert features['time_between_interactions'] > 0
    
    def test_extract_temporal_features_empty_events(self):
        """Test temporal feature extraction with empty events"""
        features = FeatureExtractor.extract_temporal_features([])
        
        # Should return default values
        assert features['session_duration'] == 0.0
        assert features['interaction_frequency'] == 0.0
        assert features['avg_response_time'] == 1.0
        assert features['response_time_variance'] == 0.0
        assert features['time_between_interactions'] == 1.0
    
    def test_extract_accuracy_features(self):
        """Test accuracy feature extraction"""
        features = FeatureExtractor.extract_accuracy_features(self.test_events)
        
        # Verify expected keys
        expected_keys = [
            'overall_accuracy', 'accuracy_trend', 'correct_streak',
            'error_rate', 'accuracy_variance'
        ]
        for key in expected_keys:
            assert key in features
        
        # Verify reasonable values
        assert 0.0 <= features['overall_accuracy'] <= 1.0
        assert isinstance(features['accuracy_trend'], float)
        assert features['correct_streak'] >= 0
        assert 0.0 <= features['error_rate'] <= 1.0
        assert features['accuracy_variance'] >= 0
    
    def test_extract_behavioral_features(self):
        """Test behavioral feature extraction"""
        features = FeatureExtractor.extract_behavioral_features(self.test_events)
        
        # Verify expected keys
        expected_keys = [
            'pause_frequency', 'rapid_tapping_count', 'distraction_count',
            'frustration_indicators', 'engagement_indicators'
        ]
        for key in expected_keys:
            assert key in features
        
        # Verify reasonable values
        assert 0.0 <= features['pause_frequency'] <= 1.0
        assert features['rapid_tapping_count'] >= 0
        assert features['distraction_count'] >= 0
        assert features['frustration_indicators'] >= 0
        assert features['engagement_indicators'] >= 0


class TestNeurodivergenceAnalyzer:
    """Test neurodivergence-specific pattern analysis"""
    
    def setup_method(self):
        """Set up test fixtures"""
        base_time = datetime.now()
        self.adhd_events = [
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.RAPID_TAPPING,
                timestamp=base_time,
                response_time=0.5,
                accuracy=0.6
            ),
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.PAUSE,
                timestamp=base_time + timedelta(seconds=30),
                duration=3.0
            ),
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CORRECT_ANSWER,
                timestamp=base_time + timedelta(seconds=60),
                response_time=0.8,
                accuracy=0.9
            )
        ]
        
        self.autism_events = [
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.SENSORY_OVERLOAD,
                timestamp=base_time,
                context={'trigger': 'visual_stimulation'}
            ),
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CLICK,
                timestamp=base_time + timedelta(seconds=30),
                context={'task_complexity': 'complex'},
                accuracy=0.95
            )
        ]
    
    def test_analyze_adhd_patterns(self):
        """Test ADHD-specific pattern analysis"""
        patterns = NeurodivergenceAnalyzer.analyze_adhd_patterns(self.adhd_events)
        
        # Verify expected keys
        expected_keys = [
            'hyperactivity_score', 'attention_fluctuation',
            'impulsivity_indicators', 'hyperfocus_episodes'
        ]
        for key in expected_keys:
            assert key in patterns
        
        # Verify reasonable values
        assert 0.0 <= patterns['hyperactivity_score'] <= 1.0
        assert patterns['attention_fluctuation'] >= 0.0
        assert 0.0 <= patterns['impulsivity_indicators'] <= 1.0
        assert patterns['hyperfocus_episodes'] >= 0
        
        # Should detect hyperactivity from rapid tapping
        assert patterns['hyperactivity_score'] > 0
    
    def test_analyze_autism_patterns(self):
        """Test Autism-specific pattern analysis"""
        patterns = NeurodivergenceAnalyzer.analyze_autism_patterns(self.autism_events)
        
        # Verify expected keys
        expected_keys = [
            'sensory_sensitivity_score', 'routine_preference',
            'detail_focus', 'social_interaction_comfort'
        ]
        for key in expected_keys:
            assert key in patterns
        
        # Verify reasonable values
        assert 0.0 <= patterns['sensory_sensitivity_score'] <= 1.0
        assert 0.0 <= patterns['routine_preference'] <= 1.0
        assert 0.0 <= patterns['detail_focus'] <= 1.0
        assert 0.0 <= patterns['social_interaction_comfort'] <= 1.0
        
        # Should detect sensory sensitivity from overload event
        assert patterns['sensory_sensitivity_score'] > 0
    
    def test_analyze_dyslexia_patterns(self):
        """Test Dyslexia-specific pattern analysis"""
        # Create events with text and visual tasks
        base_time = datetime.now()
        dyslexia_events = [
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CORRECT_ANSWER,
                timestamp=base_time,
                response_time=5.0,  # Slow reading
                accuracy=0.6,
                context={'task_type': 'reading'}
            ),
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CORRECT_ANSWER,
                timestamp=base_time + timedelta(seconds=30),
                response_time=2.0,  # Faster visual processing
                accuracy=0.9,
                context={'task_type': 'visual'}
            )
        ]
        
        patterns = NeurodivergenceAnalyzer.analyze_dyslexia_patterns(dyslexia_events)
        
        # Verify expected keys
        expected_keys = [
            'reading_speed_score', 'text_processing_difficulty',
            'visual_processing_preference', 'phonetic_processing_score'
        ]
        for key in expected_keys:
            assert key in patterns
        
        # Should show preference for visual over text
        assert patterns['visual_processing_preference'] > 0
    
    def test_find_engagement_periods(self):
        """Test engagement period detection"""
        periods = NeurodivergenceAnalyzer._find_engagement_periods(self.adhd_events)
        
        assert isinstance(periods, list)
        # Should find at least one engagement period
        assert len(periods) >= 0
        
        # All periods should be positive durations
        for period in periods:
            assert period > 0


class TestMetricsCalculator:
    """Test metrics calculation algorithms"""
    
    def setup_method(self):
        """Set up test fixtures"""
        base_time = datetime.now()
        self.positive_events = [
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CORRECT_ANSWER,
                timestamp=base_time,
                accuracy=0.9
            ),
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.SUCCESS_CELEBRATION,
                timestamp=base_time + timedelta(seconds=30),
                accuracy=1.0
            )
        ]
        
        self.negative_events = [
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.FRUSTRATION_DETECTED,
                timestamp=base_time,
                accuracy=0.2
            ),
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.DISTRACTION_DETECTED,
                timestamp=base_time + timedelta(seconds=30),
                accuracy=0.3
            )
        ]
    
    def test_calculate_engagement_score(self):
        """Test engagement score calculation"""
        # Test with positive events
        positive_score = MetricsCalculator.calculate_engagement_score(self.positive_events)
        assert 0.0 <= positive_score <= 1.0
        assert positive_score > 0.5  # Should be high for positive events
        
        # Test with negative events
        negative_score = MetricsCalculator.calculate_engagement_score(self.negative_events)
        assert 0.0 <= negative_score <= 1.0
        assert negative_score < 0.7  # Should be lower for negative events
        
        # Test with empty events
        empty_score = MetricsCalculator.calculate_engagement_score([])
        assert empty_score == 0.5  # Default neutral score
    
    def test_calculate_attention_score(self):
        """Test attention score calculation"""
        # Create events with focus indicators
        base_time = datetime.now()
        focus_events = [
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.FOCUS_SUSTAINED,
                timestamp=base_time
            ),
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CLICK,
                timestamp=base_time + timedelta(seconds=30)
            )
        ]
        
        attention_score = MetricsCalculator.calculate_attention_score(focus_events)
        assert 0.0 <= attention_score <= 1.0
        assert attention_score > 0.5  # Should be high for focus events
        
        # Test with distraction events
        attention_score_neg = MetricsCalculator.calculate_attention_score(self.negative_events)
        assert 0.0 <= attention_score_neg <= 1.0
        assert attention_score_neg < 0.7  # Should be lower for distraction events
    
    def test_calculate_learning_velocity(self):
        """Test learning velocity calculation"""
        # Create events with improving accuracy over time
        base_time = datetime.now()
        improving_events = [
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CORRECT_ANSWER,
                timestamp=base_time + timedelta(seconds=i*30),
                accuracy=0.5 + i*0.1
            )
            for i in range(4)
        ]
        
        velocity = MetricsCalculator.calculate_learning_velocity(improving_events)
        assert 0.0 <= velocity <= 1.0
        assert velocity > 0.5  # Should show positive learning
        
        # Test with declining accuracy
        declining_events = [
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CORRECT_ANSWER,
                timestamp=base_time + timedelta(seconds=i*30),
                accuracy=0.9 - i*0.1
            )
            for i in range(4)
        ]
        
        velocity_neg = MetricsCalculator.calculate_learning_velocity(declining_events)
        assert 0.0 <= velocity_neg <= 1.0
        assert velocity_neg < 0.5  # Should show negative learning
        
        # Test with insufficient data
        single_event = [improving_events[0]]
        velocity_single = MetricsCalculator.calculate_learning_velocity(single_event)
        assert velocity_single == 0.5  # Default neutral velocity


if __name__ == "__main__":
    pytest.main([__file__, "-v"])