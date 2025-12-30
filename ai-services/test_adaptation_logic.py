"""
Unit tests for adaptation recommendation logic
Tests adaptation recommendation logic as specified in task 6.3
Requirements: 1.1, 1.2, 1.3, 2.2
"""

import pytest
from datetime import datetime, timedelta
from typing import List, Dict, Any
from unittest.mock import Mock, patch

from main import AdaptationEngine, BehavioralAnalyzer
from models import (
    InteractionEvent, InteractionType, ChildProfile, LearningState,
    BehavioralState, Neurodivergence, BehavioralInsights, AdaptationRecommendation
)


class TestAdaptationEngine:
    """Test adaptation recommendation logic"""
    
    def setup_method(self):
        """Set up test fixtures"""
        self.adaptation_engine = AdaptationEngine()
        
        # Create standard test child profile
        self.child_profile = ChildProfile(
            id=1,
            age=8,
            neurodivergences=[Neurodivergence.ADHD],
            sensory_profile={
                'sound_sensitivity': 'NORMAL',
                'visual_sensitivity': 'HIGH',
                'volume_level': 50,
                'brightness_level': 60
            },
            learning_preferences={
                'content_type': 'interactive',
                'reward_frequency': 'medium'
            }
        )
        
        # Create standard learning state
        self.learning_state = LearningState(
            current_difficulty=0.6,
            time_on_task=300.0,
            recent_accuracy=0.7,
            interaction_frequency=2.0,
            sensory_settings={
                'volume_level': 50,
                'brightness_level': 60,
                'animation_speed': 'normal',
                'contrast_level': 'normal'
            },
            current_module='math-basics'
        )
    
    def test_predict_adaptation_frustrated_state(self):
        """Test adaptation for frustrated behavioral state"""
        frustrated_insights = BehavioralInsights(
            behavioral_state=BehavioralState.FRUSTRATED,
            engagement_level=0.3,
            attention_span=120.0,
            frustration_indicators=['High error rate', 'Increased response time'],
            focus_score=0.2,
            distraction_count=2,
            recommended_break=True,
            confidence_score=0.8,
            patterns_detected=['emotional_regulation_needed']
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            self.child_profile, self.learning_state, frustrated_insights
        )
        
        # Verify adaptation response for frustration
        assert recommendation.difficulty_adjustment < 0, "Should reduce difficulty when frustrated"
        assert recommendation.reward_frequency_multiplier > 1.0, "Should increase rewards when frustrated"
        assert recommendation.break_recommendation == True, "Should recommend break when frustrated"
        assert recommendation.task_length_adjustment < 1.0, "Should reduce task length when frustrated"
        
        # Verify sensory adjustments for calming
        sensory_adjustments = recommendation.sensory_adjustments
        assert len(sensory_adjustments) > 0, "Should provide sensory adjustments for frustration"
        
        # Check for calming adjustments
        if 'volume_level' in sensory_adjustments:
            assert sensory_adjustments['volume_level'] < self.learning_state.sensory_settings['volume_level']
        if 'brightness_level' in sensory_adjustments:
            assert sensory_adjustments['brightness_level'] < self.learning_state.sensory_settings['brightness_level']
        
        # Verify reasoning mentions emotional regulation
        reasoning_lower = recommendation.reasoning.lower()
        emotional_keywords = ['emotional', 'regulation', 'frustration', 'calming', 'support']
        assert any(keyword in reasoning_lower for keyword in emotional_keywords)
        
        # Verify confidence
        assert recommendation.confidence_score >= 0.4, "Should have reasonable confidence"
    
    def test_predict_adaptation_overwhelmed_state(self):
        """Test adaptation for overwhelmed behavioral state"""
        overwhelmed_insights = BehavioralInsights(
            behavioral_state=BehavioralState.OVERWHELMED,
            engagement_level=0.2,
            attention_span=60.0,
            frustration_indicators=['Sensory overload detected'],
            focus_score=0.1,
            distraction_count=4,
            recommended_break=True,
            confidence_score=0.9,
            patterns_detected=['sensory_sensitivity']
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            self.child_profile, self.learning_state, overwhelmed_insights
        )
        
        # Verify strong adaptation response for overwhelm
        assert recommendation.difficulty_adjustment <= -0.3, "Should significantly reduce difficulty when overwhelmed"
        assert recommendation.break_recommendation == True, "Should definitely recommend break when overwhelmed"
        assert recommendation.task_length_adjustment <= 0.7, "Should reduce task length when overwhelmed"
        
        # Verify major sensory reductions
        sensory_adjustments = recommendation.sensory_adjustments
        assert len(sensory_adjustments) > 0, "Should provide sensory adjustments for overwhelm"
        
        # Should have significant sensory reductions
        if 'volume_level' in sensory_adjustments:
            volume_reduction = self.learning_state.sensory_settings['volume_level'] - sensory_adjustments['volume_level']
            assert volume_reduction >= 20, "Should significantly reduce volume for overwhelm"
        
        # Verify reasoning mentions sensory overload
        reasoning_lower = recommendation.reasoning.lower()
        overload_keywords = ['overload', 'overwhelm', 'sensory', 'calming', 'stimulation']
        assert any(keyword in reasoning_lower for keyword in overload_keywords)
    
    def test_predict_adaptation_engaged_state(self):
        """Test adaptation for engaged behavioral state"""
        engaged_insights = BehavioralInsights(
            behavioral_state=BehavioralState.ENGAGED,
            engagement_level=0.9,
            attention_span=600.0,
            frustration_indicators=[],
            focus_score=0.8,
            distraction_count=0,
            recommended_break=False,
            confidence_score=0.8,
            patterns_detected=[]
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            self.child_profile, self.learning_state, engaged_insights
        )
        
        # Verify adaptation response for high engagement
        assert recommendation.difficulty_adjustment > 0, "Should increase difficulty when highly engaged"
        assert recommendation.break_recommendation == False, "Should not recommend break when engaged"
        
        # Verify reasoning mentions engagement
        reasoning_lower = recommendation.reasoning.lower()
        engagement_keywords = ['engagement', 'challenge', 'increasing']
        assert any(keyword in reasoning_lower for keyword in engagement_keywords)
    
    def test_predict_adaptation_distracted_state(self):
        """Test adaptation for distracted behavioral state"""
        distracted_insights = BehavioralInsights(
            behavioral_state=BehavioralState.DISTRACTED,
            engagement_level=0.4,
            attention_span=90.0,
            frustration_indicators=[],
            focus_score=0.3,
            distraction_count=3,
            recommended_break=False,
            confidence_score=0.6,
            patterns_detected=[]
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            self.child_profile, self.learning_state, distracted_insights
        )
        
        # Verify adaptation response for distraction
        # Should provide some form of adaptation to address distraction
        adaptation_provided = (
            len(recommendation.sensory_adjustments) > 0 or
            recommendation.reward_frequency_multiplier > 1.0 or
            recommendation.task_length_adjustment < 1.0 or
            'interactive' in recommendation.content_type_preference
        )
        assert adaptation_provided, "Should provide some adaptation for distraction"
        
        # Verify reasoning addresses distraction
        reasoning_lower = recommendation.reasoning.lower()
        distraction_keywords = ['distraction', 'focus', 'attention', 'interactive']
        assert any(keyword in reasoning_lower for keyword in distraction_keywords)
    
    def test_neurodivergence_specific_adaptations_adhd(self):
        """Test ADHD-specific adaptations"""
        adhd_profile = ChildProfile(
            id=1,
            age=8,
            neurodivergences=[Neurodivergence.ADHD],
            sensory_profile={'sound_sensitivity': 'NORMAL'}
        )
        
        distracted_insights = BehavioralInsights(
            behavioral_state=BehavioralState.DISTRACTED,
            engagement_level=0.4,
            attention_span=60.0,
            frustration_indicators=[],
            focus_score=0.3,
            distraction_count=2,
            recommended_break=False,
            confidence_score=0.7,
            patterns_detected=['ADHD hyperactivity pattern']
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            adhd_profile, self.learning_state, distracted_insights
        )
        
        # ADHD-specific adaptations
        assert recommendation.reward_frequency_multiplier >= 1.0, "Should increase rewards for ADHD"
        assert recommendation.task_length_adjustment <= 1.0, "Should maintain or reduce task length for ADHD"
        
        # Should prefer interactive content for ADHD
        assert 'interactive' in recommendation.content_type_preference or 'interactivity' in recommendation.reasoning.lower()
    
    def test_neurodivergence_specific_adaptations_autism(self):
        """Test Autism-specific adaptations"""
        autism_profile = ChildProfile(
            id=1,
            age=9,
            neurodivergences=[Neurodivergence.AUTISM],
            sensory_profile={
                'sound_sensitivity': 'HIGH',
                'visual_sensitivity': 'HIGH'
            }
        )
        
        overwhelmed_insights = BehavioralInsights(
            behavioral_state=BehavioralState.OVERWHELMED,
            engagement_level=0.2,
            attention_span=120.0,
            frustration_indicators=['Sensory overload detected'],
            focus_score=0.2,
            distraction_count=1,
            recommended_break=True,
            confidence_score=0.8,
            patterns_detected=['sensory_sensitivity', 'Autism sensory sensitivity']
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            autism_profile, self.learning_state, overwhelmed_insights
        )
        
        # Autism-specific adaptations
        assert recommendation.break_recommendation == True, "Should recommend break for autism overwhelm"
        
        # Should provide autism-supportive sensory adjustments
        sensory_adjustments = recommendation.sensory_adjustments
        autism_adjustments = [
            'contrast_level' in sensory_adjustments,
            'animation_speed' in sensory_adjustments,
            'sound_effects' in sensory_adjustments
        ]
        assert any(autism_adjustments), "Should provide autism-supportive sensory adjustments"
        
        # Should prefer visual content for autism
        assert recommendation.content_type_preference == 'visual' or 'visual' in recommendation.reasoning.lower()
    
    def test_neurodivergence_specific_adaptations_dyslexia(self):
        """Test Dyslexia-specific adaptations"""
        dyslexia_profile = ChildProfile(
            id=1,
            age=10,
            neurodivergences=[Neurodivergence.DYSLEXIA],
            sensory_profile={'visual_sensitivity': 'NORMAL'}
        )
        
        focused_insights = BehavioralInsights(
            behavioral_state=BehavioralState.FOCUSED,
            engagement_level=0.6,
            attention_span=240.0,
            frustration_indicators=[],
            focus_score=0.6,
            distraction_count=0,
            recommended_break=False,
            confidence_score=0.7,
            patterns_detected=[]
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            dyslexia_profile, self.learning_state, focused_insights
        )
        
        # Dyslexia-specific adaptations
        assert recommendation.content_type_preference == 'visual', "Should prefer visual content for dyslexia"
        
        # Should provide text-supportive sensory adjustments
        sensory_adjustments = recommendation.sensory_adjustments
        dyslexia_adjustments = [
            'font_size' in sensory_adjustments,
            'line_spacing' in sensory_adjustments,
            'background_color' in sensory_adjustments
        ]
        assert any(dyslexia_adjustments), "Should provide dyslexia-supportive text adjustments"
    
    def test_age_based_adaptations(self):
        """Test age-based adaptations"""
        # Test young child (age 6)
        young_child = ChildProfile(
            id=1,
            age=6,
            neurodivergences=[Neurodivergence.ADHD],
            sensory_profile={'sound_sensitivity': 'NORMAL'}
        )
        
        neutral_insights = BehavioralInsights(
            behavioral_state=BehavioralState.FOCUSED,
            engagement_level=0.6,
            attention_span=180.0,
            frustration_indicators=[],
            focus_score=0.6,
            distraction_count=1,
            recommended_break=False,
            confidence_score=0.7,
            patterns_detected=[]
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            young_child, self.learning_state, neutral_insights
        )
        
        # Young children should get more frequent rewards and shorter tasks
        assert recommendation.reward_frequency_multiplier > 1.0, "Should increase rewards for young children"
        assert recommendation.task_length_adjustment < 1.0, "Should reduce task length for young children"
        
        # Verify reasoning mentions age considerations
        reasoning_lower = recommendation.reasoning.lower()
        age_keywords = ['young', 'age', 'shorter', 'frequent']
        assert any(keyword in reasoning_lower for keyword in age_keywords)
    
    def test_attention_span_adaptations(self):
        """Test adaptations based on attention span"""
        short_attention_insights = BehavioralInsights(
            behavioral_state=BehavioralState.DISTRACTED,
            engagement_level=0.5,
            attention_span=90.0,  # Less than 2 minutes
            frustration_indicators=[],
            focus_score=0.4,
            distraction_count=2,
            recommended_break=False,
            confidence_score=0.6,
            patterns_detected=[]
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            self.child_profile, self.learning_state, short_attention_insights
        )
        
        # Short attention span should trigger specific adaptations
        assert recommendation.task_length_adjustment <= 0.6, "Should significantly reduce task length for short attention"
        assert recommendation.break_recommendation == True, "Should recommend break for short attention span"
        
        # Verify reasoning mentions attention span
        reasoning_lower = recommendation.reasoning.lower()
        attention_keywords = ['attention', 'span', 'micro', 'break']
        assert any(keyword in reasoning_lower for keyword in attention_keywords)
    
    def test_communication_challenge_adaptations(self):
        """Test adaptations for communication challenges"""
        communication_insights = BehavioralInsights(
            behavioral_state=BehavioralState.FRUSTRATED,
            engagement_level=0.3,
            attention_span=200.0,
            frustration_indicators=['Communication difficulties detected'],
            focus_score=0.4,
            distraction_count=1,
            recommended_break=True,
            confidence_score=0.7,
            patterns_detected=['communication_challenges']
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            self.child_profile, self.learning_state, communication_insights
        )
        
        # Communication challenges should trigger specific support
        assert recommendation.break_recommendation == True, "Should recommend break for communication challenges"
        assert recommendation.content_type_preference == 'visual', "Should prefer visual content for communication support"
        assert recommendation.reward_frequency_multiplier >= 1.0, "Should maintain or increase rewards for communication support"
        
        # Verify reasoning mentions communication support
        reasoning_lower = recommendation.reasoning.lower()
        comm_keywords = ['communication', 'visual', 'support', 'alternative']
        assert any(keyword in reasoning_lower for keyword in comm_keywords)
    
    def test_confidence_score_calculation(self):
        """Test confidence score calculation logic"""
        # High confidence scenario (clear sensory overload)
        high_confidence_insights = BehavioralInsights(
            behavioral_state=BehavioralState.OVERWHELMED,
            engagement_level=0.2,
            attention_span=60.0,
            frustration_indicators=['Sensory overload detected'],
            focus_score=0.1,
            distraction_count=3,
            recommended_break=True,
            confidence_score=0.9,  # High base confidence
            patterns_detected=['sensory_sensitivity']
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            self.child_profile, self.learning_state, high_confidence_insights
        )
        
        # Should have high confidence for clear sensory overload
        assert recommendation.confidence_score >= 0.7, "Should have high confidence for clear sensory overload"
        
        # Low confidence scenario (ambiguous state)
        low_confidence_insights = BehavioralInsights(
            behavioral_state=BehavioralState.FOCUSED,
            engagement_level=0.5,
            attention_span=300.0,
            frustration_indicators=[],
            focus_score=0.5,
            distraction_count=0,
            recommended_break=False,
            confidence_score=0.3,  # Low base confidence
            patterns_detected=[]
        )
        
        recommendation_low = self.adaptation_engine.predict_adaptation(
            self.child_profile, self.learning_state, low_confidence_insights
        )
        
        # Should have lower confidence for ambiguous state
        assert recommendation_low.confidence_score <= 0.7, "Should have lower confidence for ambiguous state"
    
    def test_sensory_adjustment_calculations(self):
        """Test sensory adjustment calculations"""
        # Test with high current settings
        high_sensory_state = LearningState(
            current_difficulty=0.6,
            time_on_task=300.0,
            recent_accuracy=0.7,
            interaction_frequency=2.0,
            sensory_settings={
                'volume_level': 80,  # High volume
                'brightness_level': 90,  # High brightness
                'animation_speed': 'fast',
                'contrast_level': 'high'
            }
        )
        
        overwhelmed_insights = BehavioralInsights(
            behavioral_state=BehavioralState.OVERWHELMED,
            engagement_level=0.2,
            attention_span=60.0,
            frustration_indicators=['Sensory overload'],
            focus_score=0.1,
            distraction_count=4,
            recommended_break=True,
            confidence_score=0.8,
            patterns_detected=['sensory_sensitivity']
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            self.child_profile, high_sensory_state, overwhelmed_insights
        )
        
        # Should provide meaningful sensory reductions
        sensory_adjustments = recommendation.sensory_adjustments
        
        if 'volume_level' in sensory_adjustments:
            volume_reduction = high_sensory_state.sensory_settings['volume_level'] - sensory_adjustments['volume_level']
            assert volume_reduction >= 15, "Should provide meaningful volume reduction"
            assert sensory_adjustments['volume_level'] >= 5, "Should not reduce volume below minimum"
        
        if 'brightness_level' in sensory_adjustments:
            brightness_reduction = high_sensory_state.sensory_settings['brightness_level'] - sensory_adjustments['brightness_level']
            assert brightness_reduction >= 15, "Should provide meaningful brightness reduction"
            assert sensory_adjustments['brightness_level'] >= 10, "Should not reduce brightness below minimum"
    
    def test_reasoning_generation(self):
        """Test reasoning generation for recommendations"""
        frustrated_insights = BehavioralInsights(
            behavioral_state=BehavioralState.FRUSTRATED,
            engagement_level=0.3,
            attention_span=120.0,
            frustration_indicators=['High error rate'],
            focus_score=0.2,
            distraction_count=2,
            recommended_break=True,
            confidence_score=0.8,
            patterns_detected=['emotional_regulation_needed']
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            self.child_profile, self.learning_state, frustrated_insights
        )
        
        # Reasoning should be non-empty and descriptive
        assert len(recommendation.reasoning) > 0, "Should provide reasoning for recommendations"
        assert isinstance(recommendation.reasoning, str), "Reasoning should be a string"
        
        # Should mention key concepts
        reasoning_lower = recommendation.reasoning.lower()
        key_concepts = ['emotional', 'regulation', 'frustration', 'calming', 'support', 'break']
        concepts_mentioned = sum(1 for concept in key_concepts if concept in reasoning_lower)
        assert concepts_mentioned >= 2, "Should mention multiple relevant concepts in reasoning"
    
    def test_adaptation_history_tracking(self):
        """Test adaptation history tracking"""
        # Verify adaptation engine tracks history
        assert hasattr(self.adaptation_engine, 'adaptation_history')
        assert isinstance(self.adaptation_engine.adaptation_history, dict)
        
        # Make a recommendation to test history tracking
        neutral_insights = BehavioralInsights(
            behavioral_state=BehavioralState.FOCUSED,
            engagement_level=0.6,
            attention_span=300.0,
            frustration_indicators=[],
            focus_score=0.6,
            distraction_count=0,
            recommended_break=False,
            confidence_score=0.7,
            patterns_detected=[]
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            self.child_profile, self.learning_state, neutral_insights
        )
        
        # Verify recommendation structure
        assert type(recommendation).__name__ == 'AdaptationRecommendation'
        assert hasattr(recommendation, 'difficulty_adjustment')
        assert hasattr(recommendation, 'sensory_adjustments')
        assert hasattr(recommendation, 'content_type_preference')
        assert hasattr(recommendation, 'break_recommendation')
        assert hasattr(recommendation, 'reward_frequency_multiplier')
        assert hasattr(recommendation, 'task_length_adjustment')
        assert hasattr(recommendation, 'confidence_score')
        assert hasattr(recommendation, 'reasoning')


class TestAdaptationValidation:
    """Test adaptation recommendation validation"""
    
    def setup_method(self):
        """Set up test fixtures"""
        self.adaptation_engine = AdaptationEngine()
        
        self.child_profile = ChildProfile(
            id=1,
            age=8,
            neurodivergences=[Neurodivergence.ADHD],
            sensory_profile={'sound_sensitivity': 'NORMAL'}
        )
        
        self.learning_state = LearningState(
            current_difficulty=0.6,
            time_on_task=300.0,
            recent_accuracy=0.7,
            interaction_frequency=2.0,
            sensory_settings={'volume_level': 50, 'brightness_level': 60}
        )
    
    def test_difficulty_adjustment_bounds(self):
        """Test difficulty adjustment stays within bounds"""
        # Test various behavioral states
        states_to_test = [
            BehavioralState.FRUSTRATED,
            BehavioralState.OVERWHELMED,
            BehavioralState.ENGAGED,
            BehavioralState.DISTRACTED,
            BehavioralState.FOCUSED
        ]
        
        for state in states_to_test:
            insights = BehavioralInsights(
                behavioral_state=state,
                engagement_level=0.5,
                attention_span=200.0,
                frustration_indicators=[],
                focus_score=0.5,
                distraction_count=1,
                recommended_break=False,
                confidence_score=0.6,
                patterns_detected=[]
            )
            
            recommendation = self.adaptation_engine.predict_adaptation(
                self.child_profile, self.learning_state, insights
            )
            
            # Difficulty adjustment should be within valid bounds
            assert -1.0 <= recommendation.difficulty_adjustment <= 1.0, \
                f"Difficulty adjustment out of bounds for state {state}: {recommendation.difficulty_adjustment}"
    
    def test_reward_frequency_bounds(self):
        """Test reward frequency multiplier stays within bounds"""
        insights = BehavioralInsights(
            behavioral_state=BehavioralState.FRUSTRATED,
            engagement_level=0.3,
            attention_span=120.0,
            frustration_indicators=['High error rate'],
            focus_score=0.2,
            distraction_count=2,
            recommended_break=True,
            confidence_score=0.8,
            patterns_detected=[]
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            self.child_profile, self.learning_state, insights
        )
        
        # Reward frequency should be within valid bounds
        assert 0.1 <= recommendation.reward_frequency_multiplier <= 5.0, \
            f"Reward frequency out of bounds: {recommendation.reward_frequency_multiplier}"
    
    def test_task_length_adjustment_bounds(self):
        """Test task length adjustment stays within bounds"""
        insights = BehavioralInsights(
            behavioral_state=BehavioralState.OVERWHELMED,
            engagement_level=0.2,
            attention_span=60.0,
            frustration_indicators=['Sensory overload'],
            focus_score=0.1,
            distraction_count=4,
            recommended_break=True,
            confidence_score=0.9,
            patterns_detected=[]
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            self.child_profile, self.learning_state, insights
        )
        
        # Task length adjustment should be within valid bounds
        assert 0.1 <= recommendation.task_length_adjustment <= 2.0, \
            f"Task length adjustment out of bounds: {recommendation.task_length_adjustment}"
    
    def test_confidence_score_bounds(self):
        """Test confidence score stays within bounds"""
        insights = BehavioralInsights(
            behavioral_state=BehavioralState.FOCUSED,
            engagement_level=0.7,
            attention_span=400.0,
            frustration_indicators=[],
            focus_score=0.8,
            distraction_count=0,
            recommended_break=False,
            confidence_score=0.9,
            patterns_detected=[]
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            self.child_profile, self.learning_state, insights
        )
        
        # Confidence score should be within valid bounds
        assert 0.0 <= recommendation.confidence_score <= 1.0, \
            f"Confidence score out of bounds: {recommendation.confidence_score}"
    
    def test_sensory_adjustments_validity(self):
        """Test sensory adjustments are valid"""
        insights = BehavioralInsights(
            behavioral_state=BehavioralState.OVERWHELMED,
            engagement_level=0.2,
            attention_span=60.0,
            frustration_indicators=['Sensory overload'],
            focus_score=0.1,
            distraction_count=4,
            recommended_break=True,
            confidence_score=0.9,
            patterns_detected=['sensory_sensitivity']
        )
        
        recommendation = self.adaptation_engine.predict_adaptation(
            self.child_profile, self.learning_state, insights
        )
        
        # Sensory adjustments should be a dictionary
        assert isinstance(recommendation.sensory_adjustments, dict)
        
        # If volume adjustments are present, they should be reasonable
        if 'volume_level' in recommendation.sensory_adjustments:
            volume = recommendation.sensory_adjustments['volume_level']
            assert 0 <= volume <= 100, f"Volume level out of range: {volume}"
        
        # If brightness adjustments are present, they should be reasonable
        if 'brightness_level' in recommendation.sensory_adjustments:
            brightness = recommendation.sensory_adjustments['brightness_level']
            assert 0 <= brightness <= 100, f"Brightness level out of range: {brightness}"


if __name__ == "__main__":
    pytest.main([__file__, "-v"])