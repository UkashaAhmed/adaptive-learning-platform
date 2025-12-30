"""
Property-based test for sensory overload response
**Feature: adaptive-learning-platform, Property 4: Sensory Overload Response**
**Validates: Requirements 2.2**
"""

import pytest
from hypothesis import given, strategies as st, assume, settings
from datetime import datetime, timedelta
from typing import List, Dict, Any

from models import (
    InteractionEvent, InteractionType, ChildProfile, LearningState,
    BehavioralState, Neurodivergence, BehavioralInsights, AdaptationRecommendation
)
from main import BehavioralAnalyzer, AdaptationEngine


class TestSensoryOverloadResponse:
    """Property-based test for sensory overload response"""
    
    def setup_method(self):
        """Set up test fixtures"""
        self.behavioral_analyzer = BehavioralAnalyzer()
        self.adaptation_engine = AdaptationEngine()
    
    @given(
        child_age=st.integers(min_value=5, max_value=14),
        neurodivergences=st.lists(
            st.sampled_from(list(Neurodivergence)), 
            min_size=1, max_size=3, unique=True
        ),
        sensory_sensitivity_level=st.sampled_from(['LOW', 'NORMAL', 'HIGH']),
        current_volume=st.integers(min_value=10, max_value=100),
        current_brightness=st.integers(min_value=10, max_value=100),
        overload_event_count=st.integers(min_value=1, max_value=5)
    )
    @settings(max_examples=100)
    def test_sensory_overload_triggers_automatic_reduction(
        self, 
        child_age: int,
        neurodivergences: List[Neurodivergence],
        sensory_sensitivity_level: str,
        current_volume: int,
        current_brightness: int,
        overload_event_count: int
    ):
        """
        Property: For any detected sensory overload indicators, the system should 
        automatically reduce stimulation levels and offer calming activities
        **Validates: Requirements 2.2**
        """
        # Create child profile with sensory sensitivities
        child_profile = ChildProfile(
            id=1,
            age=child_age,
            neurodivergences=neurodivergences,
            sensory_profile={
                'sound_sensitivity': sensory_sensitivity_level,
                'visual_sensitivity': sensory_sensitivity_level,
                'motion_sensitivity': sensory_sensitivity_level,
                'volume_level': current_volume,
                'brightness_level': current_brightness
            }
        )
        
        # Create learning state with current sensory settings
        learning_state = LearningState(
            current_difficulty=0.5,
            time_on_task=300.0,
            recent_accuracy=0.6,
            interaction_frequency=2.0,
            sensory_settings={
                'volume_level': current_volume,
                'brightness_level': current_brightness,
                'animation_speed': 'normal',
                'contrast_level': 'normal'
            }
        )
        
        # Create interaction events that indicate sensory overload
        base_time = datetime.now()
        sensory_overload_events = []
        
        for i in range(overload_event_count):
            sensory_overload_events.append(
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.SENSORY_OVERLOAD,
                    timestamp=base_time + timedelta(seconds=i * 30),
                    duration=None,
                    accuracy=None,
                    response_time=None,
                    context={'trigger': 'high_stimulation'}
                )
            )
        
        # Add some additional behavioral indicators that suggest overwhelm
        additional_events = [
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.FRUSTRATION_DETECTED,
                timestamp=base_time + timedelta(seconds=60),
                context={'intensity': 'high'}
            ),
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.PAUSE,
                timestamp=base_time + timedelta(seconds=90),
                duration=10.0,  # Long pause indicating overwhelm
                context={'reason': 'overwhelm'}
            )
        ]
        
        all_events = sensory_overload_events + additional_events
        
        # Analyze behavior to detect sensory overload
        behavioral_insights = self.behavioral_analyzer.analyze_behavior(all_events, child_profile)
        
        # Get adaptation recommendation
        adaptation_recommendation = self.adaptation_engine.predict_adaptation(
            child_profile, learning_state, behavioral_insights
        )
        
        # PROPERTY VERIFICATION: System should automatically reduce stimulation levels
        
        # 1. Should recommend a break when sensory overload is detected
        assert adaptation_recommendation.break_recommendation == True, \
            f"System should recommend break for sensory overload, but got: {adaptation_recommendation.break_recommendation}"
        
        # 2. Should reduce sensory stimulation levels
        sensory_adjustments = adaptation_recommendation.sensory_adjustments
        assert len(sensory_adjustments) > 0, \
            f"System should provide sensory adjustments for overload, but got empty adjustments"
        
        # 3. Volume should be reduced if present in adjustments
        if 'volume_level' in sensory_adjustments:
            new_volume = sensory_adjustments['volume_level']
            assert new_volume < current_volume, \
                f"Volume should be reduced from {current_volume} but got {new_volume}"
        
        # 4. Brightness should be reduced if present in adjustments
        if 'brightness_level' in sensory_adjustments:
            new_brightness = sensory_adjustments['brightness_level']
            assert new_brightness < current_brightness, \
                f"Brightness should be reduced from {current_brightness} but got {new_brightness}"
        
        # 5. Animation speed should be slowed down for calming effect
        if 'animation_speed' in sensory_adjustments:
            assert sensory_adjustments['animation_speed'] in ['slow', 'minimal'], \
                f"Animation speed should be slowed for calming, but got: {sensory_adjustments['animation_speed']}"
        
        # 6. Should offer calming activities (indicated by break recommendation and sensory reduction)
        calming_indicators = [
            adaptation_recommendation.break_recommendation,
            len(sensory_adjustments) > 0,
            adaptation_recommendation.task_length_adjustment < 1.0  # Shorter tasks
        ]
        
        assert any(calming_indicators), \
            f"System should offer calming activities through breaks, sensory reduction, or shorter tasks"
        
        # 7. Behavioral state should be recognized as overwhelmed or similar
        assert behavioral_insights.behavioral_state in [
            BehavioralState.OVERWHELMED, 
            BehavioralState.FRUSTRATED,
            BehavioralState.DISTRACTED
        ], f"System should recognize problematic behavioral state, but got: {behavioral_insights.behavioral_state}"
        
        # 8. Reasoning should mention sensory overload or overwhelm
        reasoning_lower = adaptation_recommendation.reasoning.lower()
        sensory_keywords = ['sensory', 'overload', 'overwhelm', 'stimulation', 'calming']
        assert any(keyword in reasoning_lower for keyword in sensory_keywords), \
            f"Reasoning should mention sensory concerns, but got: {adaptation_recommendation.reasoning}"
    
    @given(
        neurodivergence=st.sampled_from([Neurodivergence.AUTISM, Neurodivergence.SENSORY_PROCESSING_DISORDER]),
        sensitivity_level=st.sampled_from(['HIGH']),
        overload_intensity=st.integers(min_value=1, max_value=3)
    )
    @settings(max_examples=50)
    def test_high_sensitivity_children_get_stronger_response(
        self,
        neurodivergence: Neurodivergence,
        sensitivity_level: str,
        overload_intensity: int
    ):
        """
        Property: Children with high sensory sensitivity should get stronger 
        sensory reduction responses when overload is detected
        **Validates: Requirements 2.2**
        """
        # Create highly sensitive child profile
        sensitive_child = ChildProfile(
            id=1,
            age=8,
            neurodivergences=[neurodivergence],
            sensory_profile={
                'sound_sensitivity': sensitivity_level,
                'visual_sensitivity': sensitivity_level,
                'motion_sensitivity': sensitivity_level,
                'volume_level': 80,
                'brightness_level': 80
            }
        )
        
        # Create learning state with high stimulation
        high_stimulation_state = LearningState(
            current_difficulty=0.7,
            time_on_task=600.0,
            recent_accuracy=0.4,  # Low accuracy due to overwhelm
            interaction_frequency=1.0,  # Low interaction due to overwhelm
            sensory_settings={
                'volume_level': 80,
                'brightness_level': 80,
                'animation_speed': 'fast',
                'contrast_level': 'high'
            }
        )
        
        # Create multiple sensory overload events
        base_time = datetime.now()
        overload_events = []
        
        for i in range(overload_intensity):
            overload_events.append(
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.SENSORY_OVERLOAD,
                    timestamp=base_time + timedelta(seconds=i * 20),
                    context={'intensity': 'high', 'trigger': 'multiple_stimuli'}
                )
            )
        
        # Analyze behavior
        behavioral_insights = self.behavioral_analyzer.analyze_behavior(overload_events, sensitive_child)
        
        # Get adaptation recommendation
        adaptation_recommendation = self.adaptation_engine.predict_adaptation(
            sensitive_child, high_stimulation_state, behavioral_insights
        )
        
        # PROPERTY VERIFICATION: High sensitivity should trigger stronger responses
        
        # 1. Should definitely recommend a break
        assert adaptation_recommendation.break_recommendation == True, \
            "High sensitivity children should always get break recommendation for sensory overload"
        
        # 2. Should have significant sensory adjustments
        sensory_adjustments = adaptation_recommendation.sensory_adjustments
        assert len(sensory_adjustments) >= 2, \
            f"High sensitivity should trigger multiple sensory adjustments, got {len(sensory_adjustments)}"
        
        # 3. Task length should be significantly reduced
        assert adaptation_recommendation.task_length_adjustment <= 0.7, \
            f"High sensitivity should significantly reduce task length, got {adaptation_recommendation.task_length_adjustment}"
        
        # 4. Should have high confidence in the recommendation
        assert adaptation_recommendation.confidence_score >= 0.6, \
            f"System should be confident about sensory overload response, got {adaptation_recommendation.confidence_score}"
    
    @given(
        baseline_volume=st.integers(min_value=30, max_value=90),
        baseline_brightness=st.integers(min_value=30, max_value=90),
        num_overload_events=st.integers(min_value=2, max_value=4)
    )
    @settings(max_examples=75)
    def test_stimulation_reduction_is_proportional(
        self,
        baseline_volume: int,
        baseline_brightness: int,
        num_overload_events: int
    ):
        """
        Property: The amount of stimulation reduction should be proportional 
        to the severity of sensory overload detected
        **Validates: Requirements 2.2**
        """
        # Create child profile
        child_profile = ChildProfile(
            id=1,
            age=9,
            neurodivergences=[Neurodivergence.AUTISM],
            sensory_profile={
                'sound_sensitivity': 'HIGH',
                'visual_sensitivity': 'HIGH',
                'volume_level': baseline_volume,
                'brightness_level': baseline_brightness
            }
        )
        
        # Create learning state
        learning_state = LearningState(
            current_difficulty=0.6,
            time_on_task=400.0,
            recent_accuracy=0.5,
            interaction_frequency=1.5,
            sensory_settings={
                'volume_level': baseline_volume,
                'brightness_level': baseline_brightness
            }
        )
        
        # Create sensory overload events
        base_time = datetime.now()
        overload_events = []
        
        for i in range(num_overload_events):
            overload_events.append(
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.SENSORY_OVERLOAD,
                    timestamp=base_time + timedelta(seconds=i * 15),
                    context={'severity': 'high' if i >= num_overload_events // 2 else 'medium'}
                )
            )
        
        # Analyze and get recommendations
        behavioral_insights = self.behavioral_analyzer.analyze_behavior(overload_events, child_profile)
        adaptation_recommendation = self.adaptation_engine.predict_adaptation(
            child_profile, learning_state, behavioral_insights
        )
        
        # PROPERTY VERIFICATION: Reduction should be meaningful and proportional
        
        # 1. Should recommend break for multiple overload events
        assert adaptation_recommendation.break_recommendation == True, \
            "Multiple sensory overload events should trigger break recommendation"
        
        # 2. Sensory adjustments should be present
        sensory_adjustments = adaptation_recommendation.sensory_adjustments
        assert len(sensory_adjustments) > 0, \
            "Sensory overload should trigger sensory adjustments"
        
        # 3. If volume is adjusted, reduction should be meaningful (at least 15% reduction)
        if 'volume_level' in sensory_adjustments:
            volume_reduction = baseline_volume - sensory_adjustments['volume_level']
            min_reduction = baseline_volume * 0.15  # At least 15% reduction
            assert volume_reduction >= min_reduction, \
                f"Volume reduction should be at least {min_reduction}, but got {volume_reduction}"
        
        # 4. If brightness is adjusted, reduction should be meaningful
        if 'brightness_level' in sensory_adjustments:
            brightness_reduction = baseline_brightness - sensory_adjustments['brightness_level']
            min_reduction = baseline_brightness * 0.15  # At least 15% reduction
            assert brightness_reduction >= min_reduction, \
                f"Brightness reduction should be at least {min_reduction}, but got {brightness_reduction}"
        
        # 5. More overload events should lead to stronger response
        # This is indicated by either more adjustments or stronger individual adjustments
        expected_strength_indicators = num_overload_events // 2  # Rough proportionality
        actual_strength_indicators = 0
        
        if adaptation_recommendation.break_recommendation:
            actual_strength_indicators += 1
        if adaptation_recommendation.task_length_adjustment < 0.8:
            actual_strength_indicators += 1
        if len(sensory_adjustments) >= 2:
            actual_strength_indicators += 1
        
        assert actual_strength_indicators >= min(expected_strength_indicators, 2), \
            f"Response strength should be proportional to overload severity. Expected at least {expected_strength_indicators} indicators, got {actual_strength_indicators}"


if __name__ == "__main__":
    pytest.main([__file__, "-v"])