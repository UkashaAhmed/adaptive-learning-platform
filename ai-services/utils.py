"""
Utility functions for the AI Behavioral Analysis Engine
"""

import json
import logging
import numpy as np
from datetime import datetime, timedelta
from typing import List, Dict, Any, Optional
from collections import defaultdict, deque

from models import InteractionEvent, InteractionType, Neurodivergence, BehavioralState

logger = logging.getLogger(__name__)

class FeatureExtractor:
    """Extract features from interaction events for ML models"""
    
    @staticmethod
    def extract_temporal_features(events: List[InteractionEvent]) -> Dict[str, float]:
        """Extract time-based features from interaction events"""
        if not events:
            return {
                'session_duration': 0.0,
                'interaction_frequency': 0.0,
                'avg_response_time': 1.0,
                'response_time_variance': 0.0,
                'time_between_interactions': 1.0
            }
        
        # Sort events by timestamp
        sorted_events = sorted(events, key=lambda x: x.timestamp)
        
        # Calculate session duration
        session_duration = (sorted_events[-1].timestamp - sorted_events[0].timestamp).total_seconds()
        
        # Calculate interaction frequency (interactions per minute)
        interaction_frequency = len(events) / max(session_duration / 60, 1)
        
        # Calculate response time statistics
        response_times = [e.response_time for e in events if e.response_time is not None]
        avg_response_time = np.mean(response_times) if response_times else 1.0
        response_time_variance = np.var(response_times) if len(response_times) > 1 else 0.0
        
        # Calculate time between interactions
        time_gaps = []
        for i in range(1, len(sorted_events)):
            gap = (sorted_events[i].timestamp - sorted_events[i-1].timestamp).total_seconds()
            time_gaps.append(gap)
        
        avg_time_between = np.mean(time_gaps) if time_gaps else 1.0
        
        return {
            'session_duration': session_duration,
            'interaction_frequency': interaction_frequency,
            'avg_response_time': avg_response_time,
            'response_time_variance': response_time_variance,
            'time_between_interactions': avg_time_between
        }
    
    @staticmethod
    def extract_accuracy_features(events: List[InteractionEvent]) -> Dict[str, float]:
        """Extract accuracy-based features"""
        if not events:
            return {
                'overall_accuracy': 0.5,
                'accuracy_trend': 0.0,
                'correct_streak': 0.0,
                'error_rate': 0.5,
                'accuracy_variance': 0.0
            }
        
        # Get accuracy values
        accuracies = [e.accuracy for e in events if e.accuracy is not None]
        
        if not accuracies:
            return {
                'overall_accuracy': 0.5,
                'accuracy_trend': 0.0,
                'correct_streak': 0.0,
                'error_rate': 0.5,
                'accuracy_variance': 0.0
            }
        
        overall_accuracy = np.mean(accuracies)
        accuracy_variance = np.var(accuracies) if len(accuracies) > 1 else 0.0
        
        # Calculate accuracy trend (slope of accuracy over time)
        if len(accuracies) > 1:
            x = np.arange(len(accuracies))
            accuracy_trend = np.polyfit(x, accuracies, 1)[0]
        else:
            accuracy_trend = 0.0
        
        # Calculate correct streak
        correct_answers = [e for e in events if e.interaction_type == InteractionType.CORRECT_ANSWER]
        incorrect_answers = [e for e in events if e.interaction_type == InteractionType.INCORRECT_ANSWER]
        
        total_answers = len(correct_answers) + len(incorrect_answers)
        error_rate = len(incorrect_answers) / max(total_answers, 1)
        
        # Find longest correct streak
        current_streak = 0
        max_streak = 0
        for event in sorted(events, key=lambda x: x.timestamp):
            if event.interaction_type == InteractionType.CORRECT_ANSWER:
                current_streak += 1
                max_streak = max(max_streak, current_streak)
            elif event.interaction_type == InteractionType.INCORRECT_ANSWER:
                current_streak = 0
        
        return {
            'overall_accuracy': overall_accuracy,
            'accuracy_trend': accuracy_trend,
            'correct_streak': max_streak,
            'error_rate': error_rate,
            'accuracy_variance': accuracy_variance
        }
    
    @staticmethod
    def extract_behavioral_features(events: List[InteractionEvent]) -> Dict[str, float]:
        """Extract behavioral pattern features"""
        if not events:
            return {
                'pause_frequency': 0.0,
                'rapid_tapping_count': 0.0,
                'distraction_count': 0.0,
                'frustration_indicators': 0.0,
                'engagement_indicators': 0.0
            }
        
        total_events = len(events)
        
        # Count different types of behavioral events
        pause_count = len([e for e in events if e.interaction_type == InteractionType.PAUSE])
        rapid_tapping_count = len([e for e in events if e.interaction_type == InteractionType.RAPID_TAPPING])
        distraction_count = len([e for e in events if e.interaction_type == InteractionType.DISTRACTION_DETECTED])
        frustration_count = len([e for e in events if e.interaction_type == InteractionType.FRUSTRATION_DETECTED])
        success_count = len([e for e in events if e.interaction_type == InteractionType.SUCCESS_CELEBRATION])
        
        return {
            'pause_frequency': pause_count / total_events,
            'rapid_tapping_count': rapid_tapping_count,
            'distraction_count': distraction_count,
            'frustration_indicators': frustration_count,
            'engagement_indicators': success_count
        }


class NeurodivergenceAnalyzer:
    """Analyze behavioral patterns specific to different neurodivergences"""
    
    @staticmethod
    def analyze_adhd_patterns(events: List[InteractionEvent]) -> Dict[str, Any]:
        """Analyze ADHD-specific behavioral patterns"""
        patterns = {
            'hyperactivity_score': 0.0,
            'attention_fluctuation': 0.0,
            'impulsivity_indicators': 0.0,
            'hyperfocus_episodes': 0.0
        }
        
        if not events:
            return patterns
        
        # Hyperactivity indicators
        rapid_interactions = len([e for e in events if e.interaction_type == InteractionType.RAPID_TAPPING])
        patterns['hyperactivity_score'] = min(rapid_interactions / len(events), 1.0)
        
        # Attention fluctuation (variance in response times)
        response_times = [e.response_time for e in events if e.response_time is not None]
        if len(response_times) > 1:
            patterns['attention_fluctuation'] = np.std(response_times) / np.mean(response_times)
        
        # Impulsivity (quick responses with low accuracy)
        quick_responses = [e for e in events if e.response_time and e.response_time < 1.0]
        if quick_responses:
            quick_accuracy = np.mean([e.accuracy for e in quick_responses if e.accuracy is not None])
            patterns['impulsivity_indicators'] = 1.0 - quick_accuracy if quick_accuracy else 0.5
        
        # Hyperfocus episodes (sustained high engagement)
        engagement_periods = NeurodivergenceAnalyzer._find_engagement_periods(events)
        long_periods = [p for p in engagement_periods if p > 600]  # > 10 minutes
        patterns['hyperfocus_episodes'] = len(long_periods)
        
        return patterns
    
    @staticmethod
    def analyze_autism_patterns(events: List[InteractionEvent]) -> Dict[str, Any]:
        """Analyze Autism-specific behavioral patterns"""
        patterns = {
            'sensory_sensitivity_score': 0.0,
            'routine_preference': 0.0,
            'detail_focus': 0.0,
            'social_interaction_comfort': 0.0
        }
        
        if not events:
            return patterns
        
        # Sensory sensitivity indicators
        sensory_events = len([e for e in events if e.interaction_type == InteractionType.SENSORY_OVERLOAD])
        patterns['sensory_sensitivity_score'] = min(sensory_events / len(events), 1.0)
        
        # Routine preference (consistency in interaction patterns)
        interaction_types = [e.interaction_type.value for e in events]
        type_counts = defaultdict(int)
        for itype in interaction_types:
            type_counts[itype] += 1
        
        # Calculate entropy (lower entropy = more routine)
        total = len(interaction_types)
        entropy = -sum((count/total) * np.log2(count/total) for count in type_counts.values() if count > 0)
        max_entropy = np.log2(len(type_counts)) if type_counts else 1
        patterns['routine_preference'] = 1.0 - (entropy / max_entropy) if max_entropy > 0 else 0.0
        
        # Detail focus (accuracy on complex tasks)
        complex_tasks = [e for e in events if e.context.get('task_complexity', 'simple') == 'complex']
        if complex_tasks:
            detail_accuracy = np.mean([e.accuracy for e in complex_tasks if e.accuracy is not None])
            patterns['detail_focus'] = detail_accuracy if detail_accuracy else 0.5
        
        return patterns
    
    @staticmethod
    def analyze_dyslexia_patterns(events: List[InteractionEvent]) -> Dict[str, Any]:
        """Analyze Dyslexia-specific behavioral patterns"""
        patterns = {
            'reading_speed_score': 0.0,
            'text_processing_difficulty': 0.0,
            'visual_processing_preference': 0.0,
            'phonetic_processing_score': 0.0
        }
        
        if not events:
            return patterns
        
        # Reading speed (response time on text-based tasks)
        text_tasks = [e for e in events if e.context.get('task_type') == 'reading']
        if text_tasks:
            avg_reading_time = np.mean([e.response_time for e in text_tasks if e.response_time])
            # Normalize (higher time = lower score)
            patterns['reading_speed_score'] = max(0.0, 1.0 - (avg_reading_time / 10.0))
        
        # Text processing difficulty (accuracy on text vs visual tasks)
        visual_tasks = [e for e in events if e.context.get('task_type') == 'visual']
        if text_tasks and visual_tasks:
            text_accuracy = np.mean([e.accuracy for e in text_tasks if e.accuracy is not None])
            visual_accuracy = np.mean([e.accuracy for e in visual_tasks if e.accuracy is not None])
            patterns['text_processing_difficulty'] = max(0.0, visual_accuracy - text_accuracy)
            patterns['visual_processing_preference'] = visual_accuracy - text_accuracy
        
        return patterns
    
    @staticmethod
    def _find_engagement_periods(events: List[InteractionEvent]) -> List[float]:
        """Find periods of sustained engagement"""
        if not events:
            return []
        
        sorted_events = sorted(events, key=lambda x: x.timestamp)
        periods = []
        current_period_start = None
        
        for event in sorted_events:
            # Consider engagement indicators
            if event.interaction_type in [InteractionType.CORRECT_ANSWER, InteractionType.CLICK]:
                if current_period_start is None:
                    current_period_start = event.timestamp
            else:
                # End of engagement period
                if current_period_start is not None:
                    period_duration = (event.timestamp - current_period_start).total_seconds()
                    periods.append(period_duration)
                    current_period_start = None
        
        return periods


class DataValidator:
    """Validate and sanitize input data"""
    
    @staticmethod
    def validate_interaction_event(event: InteractionEvent) -> bool:
        """Validate an interaction event"""
        try:
            # Check required fields
            if not event.child_id or event.child_id <= 0:
                return False
            
            if not event.session_id:
                return False
            
            # Validate timestamp
            if event.timestamp > datetime.now() + timedelta(minutes=5):
                return False  # Future timestamp not allowed
            
            # Validate optional numeric fields
            if event.response_time is not None and (event.response_time < 0 or event.response_time > 300):
                return False  # Response time should be reasonable
            
            if event.accuracy is not None and (event.accuracy < 0 or event.accuracy > 1):
                return False  # Accuracy should be between 0 and 1
            
            if event.duration is not None and (event.duration < 0 or event.duration > 3600):
                return False  # Duration should be reasonable
            
            return True
            
        except Exception as e:
            logger.error(f"Error validating interaction event: {e}")
            return False
    
    @staticmethod
    def sanitize_context_data(context: Dict[str, Any]) -> Dict[str, Any]:
        """Sanitize context data to remove sensitive information"""
        sanitized = {}
        
        # Allow only specific context keys
        allowed_keys = {
            'task_type', 'task_complexity', 'module_id', 'activity_id',
            'difficulty_level', 'content_type', 'interaction_mode'
        }
        
        for key, value in context.items():
            if key in allowed_keys:
                # Sanitize string values
                if isinstance(value, str):
                    sanitized[key] = value[:100]  # Limit string length
                elif isinstance(value, (int, float, bool)):
                    sanitized[key] = value
        
        return sanitized


class CacheManager:
    """Manage caching operations"""
    
    @staticmethod
    def generate_cache_key(prefix: str, *args) -> str:
        """Generate a cache key from prefix and arguments"""
        key_parts = [prefix] + [str(arg) for arg in args]
        return ":".join(key_parts)
    
    @staticmethod
    def serialize_for_cache(data: Any) -> str:
        """Serialize data for caching"""
        try:
            return json.dumps(data, default=str)
        except Exception as e:
            logger.error(f"Error serializing data for cache: {e}")
            return "{}"
    
    @staticmethod
    def deserialize_from_cache(data: str) -> Any:
        """Deserialize data from cache"""
        try:
            return json.loads(data)
        except Exception as e:
            logger.error(f"Error deserializing data from cache: {e}")
            return None


class MetricsCalculator:
    """Calculate various behavioral and learning metrics"""
    
    @staticmethod
    def calculate_engagement_score(events: List[InteractionEvent]) -> float:
        """Calculate overall engagement score"""
        if not events:
            return 0.5
        
        # Factors that indicate engagement
        total_events = len(events)
        positive_events = len([e for e in events if e.interaction_type in [
            InteractionType.CORRECT_ANSWER, InteractionType.SUCCESS_CELEBRATION, InteractionType.CLICK
        ]])
        
        negative_events = len([e for e in events if e.interaction_type in [
            InteractionType.PAUSE, InteractionType.DISTRACTION_DETECTED, InteractionType.FRUSTRATION_DETECTED
        ]])
        
        # Calculate base engagement
        base_engagement = positive_events / total_events
        
        # Adjust for negative indicators
        negative_adjustment = negative_events / total_events
        
        # Calculate accuracy factor
        accuracies = [e.accuracy for e in events if e.accuracy is not None]
        accuracy_factor = np.mean(accuracies) if accuracies else 0.5
        
        # Combine factors
        engagement_score = (base_engagement * 0.5 + accuracy_factor * 0.3 - negative_adjustment * 0.2)
        
        return max(0.0, min(1.0, engagement_score))
    
    @staticmethod
    def calculate_attention_score(events: List[InteractionEvent]) -> float:
        """Calculate attention/focus score"""
        if not events:
            return 0.5
        
        # Look for attention indicators
        focus_events = len([e for e in events if e.interaction_type == InteractionType.FOCUS_SUSTAINED])
        distraction_events = len([e for e in events if e.interaction_type == InteractionType.DISTRACTION_DETECTED])
        pause_events = len([e for e in events if e.interaction_type == InteractionType.PAUSE])
        
        total_events = len(events)
        
        # Calculate attention score
        attention_score = (focus_events - distraction_events - pause_events * 0.5) / total_events
        
        # Normalize to 0-1 range
        return max(0.0, min(1.0, attention_score + 0.5))
    
    @staticmethod
    def calculate_learning_velocity(events: List[InteractionEvent]) -> float:
        """Calculate learning velocity (improvement over time)"""
        if len(events) < 2:
            return 0.5
        
        # Sort events by timestamp
        sorted_events = sorted(events, key=lambda x: x.timestamp)
        
        # Get accuracy values over time
        accuracies = []
        timestamps = []
        
        for event in sorted_events:
            if event.accuracy is not None:
                accuracies.append(event.accuracy)
                timestamps.append(event.timestamp)
        
        if len(accuracies) < 2:
            return 0.5
        
        # Calculate trend (slope of accuracy over time)
        x = np.arange(len(accuracies))
        slope = np.polyfit(x, accuracies, 1)[0]
        
        # Normalize slope to 0-1 range (positive slope = faster learning)
        velocity = max(0.0, min(1.0, slope + 0.5))
        
        return velocity