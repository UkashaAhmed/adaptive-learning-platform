"""
Pydantic models for the AI Behavioral Analysis Engine
"""

from pydantic import BaseModel, Field
from typing import List, Dict, Any, Optional
from datetime import datetime
from enum import Enum

# Enums
class InteractionType(str, Enum):
    CLICK = "CLICK"
    PAUSE = "PAUSE"
    RAPID_TAPPING = "RAPID_TAPPING"
    CORRECT_ANSWER = "CORRECT_ANSWER"
    INCORRECT_ANSWER = "INCORRECT_ANSWER"
    TIMEOUT = "TIMEOUT"
    DISTRACTION_DETECTED = "DISTRACTION_DETECTED"
    FOCUS_SUSTAINED = "FOCUS_SUSTAINED"
    FRUSTRATION_DETECTED = "FRUSTRATION_DETECTED"
    SUCCESS_CELEBRATION = "SUCCESS_CELEBRATION"
    SENSORY_OVERLOAD = "SENSORY_OVERLOAD"
    TASK_COMPLETION = "TASK_COMPLETION"
    SESSION_START = "SESSION_START"
    SESSION_END = "SESSION_END"

class BehavioralState(str, Enum):
    ENGAGED = "engaged"
    DISTRACTED = "distracted"
    FRUSTRATED = "frustrated"
    OVERWHELMED = "overwhelmed"
    SUCCESSFUL = "successful"
    FOCUSED = "focused"
    CALM = "calm"

class Neurodivergence(str, Enum):
    ADHD = "ADHD"
    AUTISM = "AUTISM"
    DYSLEXIA = "DYSLEXIA"
    DYSCALCULIA = "DYSCALCULIA"
    DYSGRAPHIA = "DYSGRAPHIA"
    SENSORY_PROCESSING_DISORDER = "SENSORY_PROCESSING_DISORDER"
    EXECUTIVE_FUNCTION_DISORDER = "EXECUTIVE_FUNCTION_DISORDER"
    OTHER = "OTHER"

class SensitivityLevel(str, Enum):
    LOW = "LOW"
    NORMAL = "NORMAL"
    HIGH = "HIGH"

# Request/Response Models
class InteractionEvent(BaseModel):
    child_id: int
    session_id: str
    interaction_type: InteractionType
    timestamp: datetime
    duration: Optional[float] = None
    accuracy: Optional[float] = None
    response_time: Optional[float] = None
    context: Dict[str, Any] = Field(default_factory=dict)
    learning_module_id: Optional[str] = None
    activity_id: Optional[str] = None

class ChildProfile(BaseModel):
    id: int
    age: int
    neurodivergences: List[Neurodivergence]
    sensory_profile: Dict[str, Any]
    learning_preferences: Dict[str, Any] = Field(default_factory=dict)

class LearningState(BaseModel):
    current_difficulty: float
    time_on_task: float
    recent_accuracy: float
    interaction_frequency: float
    sensory_settings: Dict[str, Any]
    current_module: Optional[str] = None
    current_activity: Optional[str] = None

class BehavioralInsights(BaseModel):
    behavioral_state: BehavioralState
    engagement_level: float = Field(ge=0.0, le=1.0)
    attention_span: float
    frustration_indicators: List[str]
    focus_score: float = Field(ge=0.0, le=1.0)
    distraction_count: int
    recommended_break: bool
    confidence_score: float = Field(ge=0.0, le=1.0)
    patterns_detected: List[str] = Field(default_factory=list)

class AdaptationRecommendation(BaseModel):
    difficulty_adjustment: float = Field(ge=-1.0, le=1.0)
    sensory_adjustments: Dict[str, Any]
    content_type_preference: str
    break_recommendation: bool
    reward_frequency_multiplier: float = Field(ge=0.1, le=5.0)
    task_length_adjustment: float = Field(ge=0.1, le=2.0)
    confidence_score: float = Field(ge=0.0, le=1.0)
    reasoning: str

class PatternAnalysis(BaseModel):
    attention_patterns: Dict[str, Any]
    learning_velocity: float
    optimal_session_length: float
    trigger_events: List[str]
    adaptation_effectiveness: Dict[str, float]
    recommendations: List[str]

class InteractionClassification(BaseModel):
    classification: BehavioralState
    confidence: float
    features_used: List[str]
    anomaly_score: Optional[float] = None

class BehavioralMetric(BaseModel):
    """Model for InfluxDB behavioral metrics"""
    measurement: str
    tags: Dict[str, str]
    fields: Dict[str, float]
    timestamp: datetime

class KafkaEventMessage(BaseModel):
    """Model for Kafka event messages"""
    event_type: str
    child_id: int
    session_id: str
    timestamp: datetime
    payload: Dict[str, Any]