"""
Tests for the AI Behavioral Analysis Engine
"""

import pytest
import asyncio
from datetime import datetime, timedelta
from fastapi.testclient import TestClient
from unittest.mock import Mock, patch

from main import app
from models import (
    InteractionEvent, InteractionType, ChildProfile, LearningState,
    BehavioralState, Neurodivergence, BehavioralInsights, AdaptationRecommendation
)

client = TestClient(app)

class TestBehavioralAnalysisEngine:
    """Test the main API endpoints"""
    
    def test_health_check(self):
        """Test health check endpoint"""
        response = client.get("/health")
        assert response.status_code == 200
        data = response.json()
        assert "status" in data
        assert "timestamp" in data
    
    def test_root_endpoint(self):
        """Test root endpoint"""
        response = client.get("/")
        assert response.status_code == 200
        data = response.json()
        assert "message" in data
        assert "status" in data
        assert data["status"] == "running"
    
    def test_analyze_behavior_endpoint(self):
        """Test behavioral analysis endpoint"""
        interaction_data = {
            "child_id": 1,
            "session_id": "test-session-123",
            "interaction_type": "CLICK",
            "timestamp": datetime.now().isoformat(),
            "duration": 2.5,
            "accuracy": 0.8,
            "response_time": 1.2,
            "context": {"task_type": "math"},
            "learning_module_id": "math-basics",
            "activity_id": "addition-1"
        }
        
        response = client.post("/api/ai/analyze-behavior", json=interaction_data)
        assert response.status_code == 200
        
        data = response.json()
        assert "behavioral_state" in data
        assert "engagement_level" in data
        assert "attention_span" in data
        assert "confidence_score" in data
        
        # Validate response structure
        assert isinstance(data["engagement_level"], float)
        assert 0.0 <= data["engagement_level"] <= 1.0
        assert isinstance(data["attention_span"], float)
        assert isinstance(data["confidence_score"], float)
    
    def test_predict_adaptation_endpoint(self):
        """Test adaptation prediction endpoint"""
        request_data = {
            "child_profile": {
                "id": 1,
                "age": 8,
                "neurodivergences": ["ADHD"],
                "sensory_profile": {
                    "sound_sensitivity": "NORMAL",
                    "visual_sensitivity": "HIGH",
                    "volume_level": 30
                },
                "learning_preferences": {}
            },
            "current_state": {
                "current_difficulty": 0.6,
                "time_on_task": 300.0,
                "recent_accuracy": 0.75,
                "interaction_frequency": 2.5,
                "sensory_settings": {
                    "volume_level": 50,
                    "brightness_level": 60
                },
                "current_module": "math-basics"
            }
        }
        
        response = client.post("/api/ai/predict-adaptation", json=request_data)
        
        assert response.status_code == 200
        
        data = response.json()
        assert "difficulty_adjustment" in data
        assert "sensory_adjustments" in data
        assert "break_recommendation" in data
        assert "confidence_score" in data
        assert "reasoning" in data
        
        # Validate ranges
        assert -1.0 <= data["difficulty_adjustment"] <= 1.0
        assert isinstance(data["break_recommendation"], bool)
    
    def test_classify_interaction_endpoint(self):
        """Test interaction classification endpoint"""
        interaction_data = {
            "child_id": 1,
            "session_id": "test-session-123",
            "interaction_type": "CORRECT_ANSWER",
            "timestamp": datetime.now().isoformat(),
            "accuracy": 0.9,
            "response_time": 2.1
        }
        
        response = client.post("/api/ai/classify-interaction", json=interaction_data)
        assert response.status_code == 200
        
        data = response.json()
        assert "classification" in data
        assert "confidence" in data
        assert "features_used" in data
        
        # Validate classification is a valid behavioral state
        valid_states = [state.value for state in BehavioralState]
        assert data["classification"] in valid_states
    
    def test_detect_patterns_endpoint(self):
        """Test pattern detection endpoint"""
        response = client.post("/api/ai/detect-patterns?child_id=1&days_back=7")
        assert response.status_code == 200
        
        data = response.json()
        assert "attention_patterns" in data
        assert "learning_velocity" in data
        assert "optimal_session_length" in data
        assert "recommendations" in data
    
    def test_behavioral_summary_endpoint(self):
        """Test behavioral summary endpoint"""
        response = client.get("/api/ai/child/1/behavioral-summary")
        assert response.status_code == 200
        
        data = response.json()
        assert "child_id" in data
        assert data["child_id"] == 1


class TestBehavioralAnalyzer:
    """Test the BehavioralAnalyzer class"""
    
    def setup_method(self):
        """Set up test fixtures"""
        from main import BehavioralAnalyzer
        self.analyzer = BehavioralAnalyzer()
        
        # Create test child profile
        self.child_profile = ChildProfile(
            id=1,
            age=8,
            neurodivergences=[Neurodivergence.ADHD],
            sensory_profile={
                "sound_sensitivity": "NORMAL",
                "visual_sensitivity": "HIGH"
            }
        )
        
        # Create test interaction events
        base_time = datetime.now()
        self.test_events = [
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CLICK,
                timestamp=base_time,
                response_time=1.5,
                accuracy=0.8
            ),
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CORRECT_ANSWER,
                timestamp=base_time + timedelta(seconds=30),
                response_time=2.0,
                accuracy=0.9
            ),
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.PAUSE,
                timestamp=base_time + timedelta(seconds=60),
                duration=5.0
            )
        ]
    
    def test_feature_extraction(self):
        """Test feature extraction from interaction events"""
        features = self.analyzer.extract_features(self.test_events)
        
        assert features.shape == (1, 5)  # Should return 5 features
        assert all(0 <= f <= 1 for f in features[0])  # All features should be normalized
    
    def test_behavioral_analysis(self):
        """Test behavioral analysis"""
        insights = self.analyzer.analyze_behavior(self.test_events, self.child_profile)
        
        assert hasattr(insights, 'behavioral_state')
        assert hasattr(insights, 'engagement_level')
        assert hasattr(insights, 'attention_span')
        assert hasattr(insights, 'confidence_score')
        assert 0.0 <= insights.engagement_level <= 1.0
        assert 0.0 <= insights.focus_score <= 1.0
        assert 0.0 <= insights.confidence_score <= 1.0
        assert isinstance(insights.attention_span, float)
        assert isinstance(insights.distraction_count, int)
    
    def test_attention_span_calculation(self):
        """Test attention span calculation"""
        attention_span = self.analyzer._calculate_attention_span(self.test_events)
        
        assert isinstance(attention_span, float)
        assert attention_span > 0
    
    def test_empty_events_handling(self):
        """Test handling of empty event list"""
        insights = self.analyzer.analyze_behavior([], self.child_profile)
        
        assert hasattr(insights, 'behavioral_state')
        assert hasattr(insights, 'engagement_level')
        assert insights.engagement_level >= 0.0
        assert insights.attention_span > 0


class TestAdaptationEngine:
    """Test the AdaptationEngine class"""
    
    def setup_method(self):
        """Set up test fixtures"""
        from main import AdaptationEngine
        self.engine = AdaptationEngine()
        
        self.child_profile = ChildProfile(
            id=1,
            age=8,
            neurodivergences=[Neurodivergence.ADHD, Neurodivergence.AUTISM],
            sensory_profile={
                "sound_sensitivity": "HIGH",
                "visual_sensitivity": "NORMAL"
            }
        )
        
        self.learning_state = LearningState(
            current_difficulty=0.6,
            time_on_task=300.0,
            recent_accuracy=0.7,
            interaction_frequency=2.0,
            sensory_settings={
                "volume_level": 50,
                "brightness_level": 60
            }
        )
        
        self.behavioral_insights = BehavioralInsights(
            behavioral_state=BehavioralState.FRUSTRATED,
            engagement_level=0.4,
            attention_span=120.0,
            frustration_indicators=["High error rate"],
            focus_score=0.3,
            distraction_count=3,
            recommended_break=True,
            confidence_score=0.8,
            patterns_detected=["ADHD hyperactivity pattern"]
        )
    
    def test_adaptation_prediction(self):
        """Test adaptation prediction"""
        recommendation = self.engine.predict_adaptation(
            self.child_profile, self.learning_state, self.behavioral_insights
        )
        
        assert hasattr(recommendation, 'difficulty_adjustment')
        assert hasattr(recommendation, 'reward_frequency_multiplier')
        assert hasattr(recommendation, 'reasoning')
        assert -1.0 <= recommendation.difficulty_adjustment <= 1.0
        assert 0.1 <= recommendation.reward_frequency_multiplier <= 5.0
        assert 0.1 <= recommendation.task_length_adjustment <= 2.0
        assert 0.0 <= recommendation.confidence_score <= 1.0
        assert isinstance(recommendation.reasoning, str)
        assert len(recommendation.reasoning) > 0
    
    def test_frustrated_state_adaptation(self):
        """Test adaptation for frustrated state"""
        recommendation = self.engine.predict_adaptation(
            self.child_profile, self.learning_state, self.behavioral_insights
        )
        
        # Should reduce difficulty when frustrated
        assert recommendation.difficulty_adjustment < 0
        # Should increase rewards when frustrated
        assert recommendation.reward_frequency_multiplier > 1.0
        # Should recommend break when frustrated
        assert recommendation.break_recommendation == True
    
    def test_neurodivergence_specific_adaptations(self):
        """Test neurodivergence-specific adaptations"""
        # Test ADHD adaptations
        adhd_profile = ChildProfile(
            id=1, age=8, neurodivergences=[Neurodivergence.ADHD],
            sensory_profile={}
        )
        
        distracted_insights = BehavioralInsights(
            behavioral_state=BehavioralState.DISTRACTED,
            engagement_level=0.5, attention_span=60.0,
            frustration_indicators=[], focus_score=0.4,
            distraction_count=2, recommended_break=False,
            confidence_score=0.7, patterns_detected=[]
        )
        
        recommendation = self.engine.predict_adaptation(
            adhd_profile, self.learning_state, distracted_insights
        )
        
        # Should increase interactivity for ADHD distraction
        assert "interactive" in recommendation.content_type_preference or "interactivity" in recommendation.reasoning


class TestPatternRecognizer:
    """Test the PatternRecognizer class"""
    
    def setup_method(self):
        """Set up test fixtures"""
        from main import PatternRecognizer
        self.recognizer = PatternRecognizer()
        
        # Create mock behavioral history
        self.behavioral_history = [
            {
                'timestamp': datetime.now() - timedelta(days=i),
                'behavioral_state': 'engaged' if i % 2 == 0 else 'distracted',
                'engagement_level': 0.8 if i % 2 == 0 else 0.4,
                'focus_score': 0.7 if i % 2 == 0 else 0.3,
                'attention_timeline': [0.8, 0.7, 0.6, 0.5, 0.4],
                'preceding_events': ['task_start', 'correct_answer'],
                'adaptations_applied': ['difficulty_increase']
            }
            for i in range(7)
        ]
    
    def test_pattern_detection(self):
        """Test pattern detection"""
        analysis = self.recognizer.detect_patterns(self.behavioral_history)
        
        assert hasattr(analysis, 'attention_patterns')
        assert hasattr(analysis, 'learning_velocity')
        assert hasattr(analysis, 'optimal_session_length')
        assert hasattr(analysis, 'trigger_events')
        assert hasattr(analysis, 'recommendations')
        
        assert isinstance(analysis.learning_velocity, float)
        assert isinstance(analysis.optimal_session_length, float)
        assert isinstance(analysis.recommendations, list)
    
    def test_empty_history_handling(self):
        """Test handling of empty behavioral history"""
        analysis = self.recognizer.detect_patterns([])
        
        assert analysis.learning_velocity == 0.5
        assert analysis.optimal_session_length == 1800.0
        assert "Collect more data" in analysis.recommendations[0]


class TestUtilities:
    """Test utility functions"""
    
    def test_feature_extractor(self):
        """Test feature extraction utilities"""
        from utils import FeatureExtractor
        
        # Create test events
        base_time = datetime.now()
        events = [
            InteractionEvent(
                child_id=1, session_id="test",
                interaction_type=InteractionType.CLICK,
                timestamp=base_time, response_time=1.5, accuracy=0.8
            ),
            InteractionEvent(
                child_id=1, session_id="test",
                interaction_type=InteractionType.CORRECT_ANSWER,
                timestamp=base_time + timedelta(seconds=30),
                response_time=2.0, accuracy=0.9
            )
        ]
        
        # Test temporal features
        temporal_features = FeatureExtractor.extract_temporal_features(events)
        assert 'session_duration' in temporal_features
        assert 'interaction_frequency' in temporal_features
        assert 'avg_response_time' in temporal_features
        
        # Test accuracy features
        accuracy_features = FeatureExtractor.extract_accuracy_features(events)
        assert 'overall_accuracy' in accuracy_features
        assert 'accuracy_trend' in accuracy_features
        assert 'error_rate' in accuracy_features
        
        # Test behavioral features
        behavioral_features = FeatureExtractor.extract_behavioral_features(events)
        assert 'pause_frequency' in behavioral_features
        assert 'distraction_count' in behavioral_features
    
    def test_data_validator(self):
        """Test data validation utilities"""
        from utils import DataValidator
        
        # Valid event
        valid_event = InteractionEvent(
            child_id=1, session_id="test",
            interaction_type=InteractionType.CLICK,
            timestamp=datetime.now(),
            response_time=1.5, accuracy=0.8
        )
        
        assert DataValidator.validate_interaction_event(valid_event) == True
        
        # Invalid event (negative child_id)
        invalid_event = InteractionEvent(
            child_id=-1, session_id="test",
            interaction_type=InteractionType.CLICK,
            timestamp=datetime.now()
        )
        
        assert DataValidator.validate_interaction_event(invalid_event) == False
    
    def test_metrics_calculator(self):
        """Test metrics calculation utilities"""
        from utils import MetricsCalculator
        
        # Create test events
        events = [
            InteractionEvent(
                child_id=1, session_id="test",
                interaction_type=InteractionType.CORRECT_ANSWER,
                timestamp=datetime.now(), accuracy=0.9
            ),
            InteractionEvent(
                child_id=1, session_id="test",
                interaction_type=InteractionType.CLICK,
                timestamp=datetime.now(), accuracy=0.8
            )
        ]
        
        engagement_score = MetricsCalculator.calculate_engagement_score(events)
        assert 0.0 <= engagement_score <= 1.0
        
        attention_score = MetricsCalculator.calculate_attention_score(events)
        assert 0.0 <= attention_score <= 1.0
        
        learning_velocity = MetricsCalculator.calculate_learning_velocity(events)
        assert 0.0 <= learning_velocity <= 1.0


if __name__ == "__main__":
    pytest.main([__file__])