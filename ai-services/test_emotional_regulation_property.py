"""
Property-based test for emotional regulation support
**Feature: adaptive-learning-platform, Property 12: Emotional Regulation Support**
**Validates: Requirements 5.2, 5.4**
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


class TestEmotionalRegulationSupport:
    """Property-based test for emotional regulation support"""
    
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
        emotional_regulation_need_type=st.sampled_from([
            'frustration_detected', 'overwhelmed_state', 'communication_challenge', 
            'anxiety_indicators', 'emotional_outburst'
        ]),
        intensity_level=st.sampled_from(['low', 'medium', 'high']),
        session_duration=st.integers(min_value=60, max_value=1800)  # 1 minute to 30 minutes
    )
    @settings(max_examples=100)
    def test_emotional_regulation_tools_offered_when_needed(
        self, 
        child_age: int,
        neurodivergences: List[Neurodivergence],
        emotional_regulation_need_type: str,
        intensity_level: str,
        session_duration: int
    ):
        """
        Property: For any emotional regulation need or communication challenge, 
        the system should offer appropriate tools including breathing exercises, 
        calming activities, and alternative communication methods
        **Validates: Requirements 5.2, 5.4**
        """
        # Create child profile
        child_profile = ChildProfile(
            id=1,
            age=child_age,
            neurodivergences=neurodivergences,
            sensory_profile={
                'sound_sensitivity': 'NORMAL',
                'visual_sensitivity': 'NORMAL',
                'motion_sensitivity': 'NORMAL',
                'volume_level': 50,
                'brightness_level': 50
            },
            learning_preferences={
                'communication_style': 'mixed',
                'support_level': intensity_level
            }
        )
        
        # Create learning state
        learning_state = LearningState(
            current_difficulty=0.6,
            time_on_task=float(session_duration),
            recent_accuracy=0.4 if intensity_level == 'high' else 0.6,  # Lower accuracy when struggling
            interaction_frequency=1.0 if intensity_level == 'high' else 2.0,
            sensory_settings={
                'volume_level': 50,
                'brightness_level': 50,
                'animation_speed': 'normal',
                'contrast_level': 'normal'
            },
            current_module='social_skills' if emotional_regulation_need_type == 'communication_challenge' else 'math'
        )
        
        # Create interaction events that indicate emotional regulation needs
        base_time = datetime.now()
        emotional_events = []
        
        # Create events based on the type of emotional regulation need
        if emotional_regulation_need_type == 'frustration_detected':
            emotional_events.extend([
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.FRUSTRATION_DETECTED,
                    timestamp=base_time,
                    context={'intensity': intensity_level, 'trigger': 'repeated_failures'}
                ),
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.INCORRECT_ANSWER,
                    timestamp=base_time + timedelta(seconds=10),
                    accuracy=0.0,
                    response_time=8.0,  # Slow response indicating struggle
                    context={'attempt_number': 3}
                ),
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.RAPID_TAPPING,
                    timestamp=base_time + timedelta(seconds=20),
                    context={'pattern': 'agitated', 'duration': 5.0}
                )
            ])
        
        elif emotional_regulation_need_type == 'overwhelmed_state':
            emotional_events.extend([
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.SENSORY_OVERLOAD,
                    timestamp=base_time,
                    context={'intensity': intensity_level, 'triggers': ['visual', 'auditory']}
                ),
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.PAUSE,
                    timestamp=base_time + timedelta(seconds=15),
                    duration=15.0,  # Long pause indicating overwhelm
                    context={'reason': 'overwhelm_response'}
                )
            ])
        
        elif emotional_regulation_need_type == 'communication_challenge':
            emotional_events.extend([
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.TIMEOUT,
                    timestamp=base_time,
                    context={'reason': 'communication_difficulty', 'attempts': 2}
                ),
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.INCORRECT_ANSWER,
                    timestamp=base_time + timedelta(seconds=30),
                    accuracy=0.2,
                    context={'communication_barrier': True, 'support_needed': True}
                )
            ])
        
        elif emotional_regulation_need_type == 'anxiety_indicators':
            emotional_events.extend([
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.PAUSE,
                    timestamp=base_time,
                    duration=10.0,
                    context={'reason': 'hesitation', 'anxiety_level': intensity_level}
                ),
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.RAPID_TAPPING,
                    timestamp=base_time + timedelta(seconds=20),
                    context={'pattern': 'nervous', 'frequency': 'high'}
                )
            ])
        
        elif emotional_regulation_need_type == 'emotional_outburst':
            emotional_events.extend([
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.FRUSTRATION_DETECTED,
                    timestamp=base_time,
                    context={'intensity': 'high', 'type': 'outburst'}
                ),
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.RAPID_TAPPING,
                    timestamp=base_time + timedelta(seconds=5),
                    context={'pattern': 'aggressive', 'intensity': intensity_level}
                )
            ])
        
        # Analyze behavior to detect emotional regulation needs
        behavioral_insights = self.behavioral_analyzer.analyze_behavior(emotional_events, child_profile)
        
        # Get adaptation recommendation
        adaptation_recommendation = self.adaptation_engine.predict_adaptation(
            child_profile, learning_state, behavioral_insights
        )
        
        # PROPERTY VERIFICATION: System should offer appropriate emotional regulation tools
        
        # 1. Should recommend a break for emotional regulation (calming activity)
        assert adaptation_recommendation.break_recommendation == True, \
            f"System should recommend break for emotional regulation need '{emotional_regulation_need_type}', but got: {adaptation_recommendation.break_recommendation}"
        
        # 2. Should provide sensory adjustments as calming activities
        sensory_adjustments = adaptation_recommendation.sensory_adjustments
        if emotional_regulation_need_type in ['overwhelmed_state', 'sensory_overload', 'anxiety_indicators']:
            assert len(sensory_adjustments) > 0, \
                f"System should provide sensory adjustments for {emotional_regulation_need_type}, but got empty adjustments"
        
        # 3. Should reduce task difficulty to prevent further frustration
        if emotional_regulation_need_type in ['frustration_detected', 'emotional_outburst']:
            assert adaptation_recommendation.difficulty_adjustment < 0, \
                f"System should reduce difficulty for {emotional_regulation_need_type}, but got: {adaptation_recommendation.difficulty_adjustment}"
        
        # 4. Should increase reward frequency for emotional support
        if emotional_regulation_need_type in ['frustration_detected', 'anxiety_indicators', 'emotional_outburst']:
            assert adaptation_recommendation.reward_frequency_multiplier > 1.0, \
                f"System should increase rewards for emotional support in {emotional_regulation_need_type}, but got: {adaptation_recommendation.reward_frequency_multiplier}"
        
        # 5. Should reduce task length to prevent overwhelm
        assert adaptation_recommendation.task_length_adjustment <= 1.0, \
            f"System should maintain or reduce task length for emotional regulation, but got: {adaptation_recommendation.task_length_adjustment}"
        
        # 6. Should recognize problematic behavioral state requiring intervention
        problematic_states = [
            BehavioralState.FRUSTRATED, 
            BehavioralState.OVERWHELMED,
            BehavioralState.DISTRACTED
        ]
        assert behavioral_insights.behavioral_state in problematic_states, \
            f"System should recognize problematic behavioral state for {emotional_regulation_need_type}, but got: {behavioral_insights.behavioral_state}"
        
        # 7. Should provide reasoning that mentions emotional regulation concepts
        reasoning_lower = adaptation_recommendation.reasoning.lower()
        emotional_keywords = [
            'frustration', 'overwhelm', 'calming', 'emotional', 'regulation', 
            'support', 'break', 'reduce', 'anxiety', 'stress'
        ]
        assert any(keyword in reasoning_lower for keyword in emotional_keywords), \
            f"Reasoning should mention emotional regulation concepts for {emotional_regulation_need_type}, but got: {adaptation_recommendation.reasoning}"
        
        # 8. Should have reasonable confidence in emotional regulation recommendations
        assert adaptation_recommendation.confidence_score >= 0.4, \
            f"System should have reasonable confidence in emotional regulation recommendations, got: {adaptation_recommendation.confidence_score}"
    
    @given(
        autism_child=st.just(True),  # Focus on autism for communication challenges
        communication_difficulty_type=st.sampled_from([
            'verbal_expression', 'social_interaction', 'instruction_comprehension', 'emotional_expression'
        ]),
        support_level_needed=st.sampled_from(['minimal', 'moderate', 'intensive'])
    )
    @settings(max_examples=50)
    def test_communication_challenges_get_alternative_methods(
        self,
        autism_child: bool,
        communication_difficulty_type: str,
        support_level_needed: str
    ):
        """
        Property: When communication challenges arise, the system should offer 
        alternative communication methods including visual supports and structured prompts
        **Validates: Requirements 5.4**
        """
        # Create child profile with autism (common communication challenges)
        child_profile = ChildProfile(
            id=1,
            age=9,
            neurodivergences=[Neurodivergence.AUTISM],
            sensory_profile={
                'sound_sensitivity': 'HIGH',
                'visual_sensitivity': 'NORMAL',
                'motion_sensitivity': 'HIGH'
            },
            learning_preferences={
                'communication_style': 'visual',
                'support_level': support_level_needed,
                'preferred_prompts': 'structured'
            }
        )
        
        # Create learning state in social skills module (where communication is key)
        learning_state = LearningState(
            current_difficulty=0.5,
            time_on_task=300.0,
            recent_accuracy=0.3,  # Low accuracy indicating communication struggles
            interaction_frequency=0.8,  # Low interaction due to communication barriers
            sensory_settings={
                'volume_level': 30,  # Lower volume for autism
                'brightness_level': 60,
                'animation_speed': 'slow'
            },
            current_module='social_skills',
            current_activity='communication_practice'
        )
        
        # Create interaction events indicating communication challenges
        base_time = datetime.now()
        communication_events = []
        
        if communication_difficulty_type == 'verbal_expression':
            communication_events.extend([
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.TIMEOUT,
                    timestamp=base_time,
                    context={'reason': 'verbal_expression_difficulty', 'attempts': 3}
                ),
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.PAUSE,
                    timestamp=base_time + timedelta(seconds=20),
                    duration=12.0,
                    context={'reason': 'processing_verbal_request'}
                )
            ])
        
        elif communication_difficulty_type == 'social_interaction':
            communication_events.extend([
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.INCORRECT_ANSWER,
                    timestamp=base_time,
                    accuracy=0.2,
                    context={'social_cue_missed': True, 'interaction_type': 'peer_communication'}
                ),
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.FRUSTRATION_DETECTED,
                    timestamp=base_time + timedelta(seconds=15),
                    context={'trigger': 'social_misunderstanding'}
                )
            ])
        
        elif communication_difficulty_type == 'instruction_comprehension':
            communication_events.extend([
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.TIMEOUT,
                    timestamp=base_time,
                    context={'reason': 'instruction_unclear', 'complexity': 'high'}
                ),
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.INCORRECT_ANSWER,
                    timestamp=base_time + timedelta(seconds=25),
                    accuracy=0.1,
                    context={'instruction_followed': False}
                )
            ])
        
        elif communication_difficulty_type == 'emotional_expression':
            communication_events.extend([
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.FRUSTRATION_DETECTED,
                    timestamp=base_time,
                    context={'emotional_expression_difficulty': True, 'intensity': 'medium'}
                ),
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.PAUSE,
                    timestamp=base_time + timedelta(seconds=10),
                    duration=8.0,
                    context={'reason': 'emotional_processing'}
                )
            ])
        
        # Analyze behavior
        behavioral_insights = self.behavioral_analyzer.analyze_behavior(communication_events, child_profile)
        
        # Get adaptation recommendation
        adaptation_recommendation = self.adaptation_engine.predict_adaptation(
            child_profile, learning_state, behavioral_insights
        )
        
        # PROPERTY VERIFICATION: System should offer alternative communication methods
        
        # 1. Should recommend break to allow for communication support
        assert adaptation_recommendation.break_recommendation == True, \
            f"System should recommend break for communication challenges, but got: {adaptation_recommendation.break_recommendation}"
        
        # 2. Should adjust content type to support communication needs
        communication_friendly_types = ['visual', 'interactive', 'structured']
        assert adaptation_recommendation.content_type_preference in communication_friendly_types, \
            f"System should prefer communication-friendly content types, but got: {adaptation_recommendation.content_type_preference}"
        
        # 3. Should provide sensory adjustments that support communication (autism-specific)
        sensory_adjustments = adaptation_recommendation.sensory_adjustments
        if Neurodivergence.AUTISM in child_profile.neurodivergences:
            # Should have some sensory considerations for autism
            autism_supportive_adjustments = [
                'contrast_level' in sensory_adjustments,
                'animation_speed' in sensory_adjustments,
                'sound_effects' in sensory_adjustments,
                len(sensory_adjustments) > 0
            ]
            assert any(autism_supportive_adjustments), \
                f"System should provide autism-supportive sensory adjustments for communication challenges"
        
        # 4. Should reduce task complexity to focus on communication support
        assert adaptation_recommendation.difficulty_adjustment <= 0.0, \
            f"System should maintain or reduce difficulty for communication challenges, but got: {adaptation_recommendation.difficulty_adjustment}"
        
        # 5. Should increase reward frequency to encourage communication attempts
        assert adaptation_recommendation.reward_frequency_multiplier >= 1.0, \
            f"System should maintain or increase rewards for communication support, but got: {adaptation_recommendation.reward_frequency_multiplier}"
        
        # 6. Should recognize behavioral state that indicates communication struggles
        communication_struggle_states = [
            BehavioralState.FRUSTRATED,
            BehavioralState.OVERWHELMED,
            BehavioralState.DISTRACTED
        ]
        assert behavioral_insights.behavioral_state in communication_struggle_states, \
            f"System should recognize communication struggle state, but got: {behavioral_insights.behavioral_state}"
        
        # 7. Should provide reasoning that acknowledges communication challenges
        reasoning_lower = adaptation_recommendation.reasoning.lower()
        communication_keywords = [
            'communication', 'autism', 'support', 'visual', 'structured', 
            'alternative', 'expression', 'interaction', 'social'
        ]
        assert any(keyword in reasoning_lower for keyword in communication_keywords), \
            f"Reasoning should mention communication support concepts, but got: {adaptation_recommendation.reasoning}"
    
    @given(
        regulation_strategy_type=st.sampled_from([
            'breathing_exercise', 'calming_activity', 'coping_strategy', 'mindfulness'
        ]),
        child_age=st.integers(min_value=5, max_value=14),
        stress_level=st.sampled_from(['low', 'medium', 'high'])
    )
    @settings(max_examples=75)
    def test_breathing_exercises_and_calming_activities_recommended(
        self,
        regulation_strategy_type: str,
        child_age: int,
        stress_level: str
    ):
        """
        Property: When emotional regulation is needed, the system should offer 
        breathing exercises, calming activities, and coping strategy reminders
        **Validates: Requirements 5.2**
        """
        # Create child profile
        child_profile = ChildProfile(
            id=1,
            age=child_age,
            neurodivergences=[Neurodivergence.ADHD, Neurodivergence.AUTISM],  # Common emotional regulation needs
            sensory_profile={
                'sound_sensitivity': 'HIGH' if stress_level == 'high' else 'NORMAL',
                'visual_sensitivity': 'HIGH' if stress_level == 'high' else 'NORMAL',
                'motion_sensitivity': 'NORMAL'
            },
            learning_preferences={
                'regulation_strategies': [regulation_strategy_type],
                'stress_tolerance': stress_level
            }
        )
        
        # Create learning state indicating need for regulation
        learning_state = LearningState(
            current_difficulty=0.7 if stress_level == 'high' else 0.5,
            time_on_task=600.0,  # Longer session that might cause stress
            recent_accuracy=0.3 if stress_level == 'high' else 0.5,
            interaction_frequency=0.5 if stress_level == 'high' else 1.5,
            sensory_settings={
                'volume_level': 40,
                'brightness_level': 50,
                'animation_speed': 'normal'
            }
        )
        
        # Create events that indicate need for emotional regulation
        base_time = datetime.now()
        regulation_events = []
        
        # Create stress/frustration events that would trigger regulation needs
        regulation_events.extend([
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.FRUSTRATION_DETECTED,
                timestamp=base_time,
                context={'intensity': stress_level, 'regulation_needed': True}
            ),
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.INCORRECT_ANSWER,
                timestamp=base_time + timedelta(seconds=10),
                accuracy=0.0,
                response_time=10.0,  # Slow response indicating struggle
                context={'emotional_state': 'frustrated'}
            ),
            InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.PAUSE,
                timestamp=base_time + timedelta(seconds=20),
                duration=8.0,
                context={'reason': 'emotional_overwhelm'}
            )
        ])
        
        # Add specific events based on regulation strategy type
        if regulation_strategy_type == 'breathing_exercise':
            regulation_events.append(
                InteractionEvent(
                    child_id=1,
                    session_id="test-session",
                    interaction_type=InteractionType.RAPID_TAPPING,
                    timestamp=base_time + timedelta(seconds=30),
                    context={'pattern': 'anxious', 'breathing_irregular': True}
                )
            )
        
        # Analyze behavior
        behavioral_insights = self.behavioral_analyzer.analyze_behavior(regulation_events, child_profile)
        
        # Get adaptation recommendation
        adaptation_recommendation = self.adaptation_engine.predict_adaptation(
            child_profile, learning_state, behavioral_insights
        )
        
        # PROPERTY VERIFICATION: System should offer breathing exercises and calming activities
        
        # 1. Should recommend break as a calming activity
        assert adaptation_recommendation.break_recommendation == True, \
            f"System should recommend break as calming activity for emotional regulation, but got: {adaptation_recommendation.break_recommendation}"
        
        # 2. Should reduce sensory stimulation as calming activity
        sensory_adjustments = adaptation_recommendation.sensory_adjustments
        calming_adjustments = [
            'volume_level' in sensory_adjustments and sensory_adjustments['volume_level'] < learning_state.sensory_settings.get('volume_level', 50),
            'brightness_level' in sensory_adjustments and sensory_adjustments['brightness_level'] < learning_state.sensory_settings.get('brightness_level', 50),
            'animation_speed' in sensory_adjustments and sensory_adjustments['animation_speed'] in ['slow', 'minimal'],
            'contrast_level' in sensory_adjustments and sensory_adjustments['contrast_level'] == 'low'
        ]
        
        if stress_level in ['medium', 'high']:
            assert any(calming_adjustments), \
                f"System should provide calming sensory adjustments for {stress_level} stress level"
        
        # 3. Should reduce task length to allow for regulation activities
        assert adaptation_recommendation.task_length_adjustment < 1.0, \
            f"System should reduce task length to allow for regulation activities, but got: {adaptation_recommendation.task_length_adjustment}"
        
        # 4. Should reduce difficulty to prevent further stress (coping strategy)
        if stress_level == 'high':
            assert adaptation_recommendation.difficulty_adjustment < 0, \
                f"System should reduce difficulty as coping strategy for high stress, but got: {adaptation_recommendation.difficulty_adjustment}"
        
        # 5. Should increase reward frequency as positive coping strategy
        assert adaptation_recommendation.reward_frequency_multiplier > 1.0, \
            f"System should increase rewards as positive coping strategy, but got: {adaptation_recommendation.reward_frequency_multiplier}"
        
        # 6. Should recognize need for emotional regulation in behavioral state
        regulation_needed_states = [
            BehavioralState.FRUSTRATED,
            BehavioralState.OVERWHELMED,
            BehavioralState.DISTRACTED
        ]
        assert behavioral_insights.behavioral_state in regulation_needed_states, \
            f"System should recognize emotional regulation need in behavioral state, but got: {behavioral_insights.behavioral_state}"
        
        # 7. Should provide reasoning that mentions regulation strategies
        reasoning_lower = adaptation_recommendation.reasoning.lower()
        regulation_keywords = [
            'calming', 'regulation', 'breathing', 'coping', 'strategy', 
            'emotional', 'support', 'break', 'reduce', 'stress'
        ]
        assert any(keyword in reasoning_lower for keyword in regulation_keywords), \
            f"Reasoning should mention emotional regulation strategies, but got: {adaptation_recommendation.reasoning}"
        
        # 8. Should have confidence in regulation recommendations
        assert adaptation_recommendation.confidence_score >= 0.5, \
            f"System should have confidence in emotional regulation recommendations, got: {adaptation_recommendation.confidence_score}"


if __name__ == "__main__":
    pytest.main([__file__, "-v"])