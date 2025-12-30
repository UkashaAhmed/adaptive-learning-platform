"""
Configuration settings for the AI Behavioral Analysis Engine
"""

import os
from typing import List

class Settings:
    """Application settings"""
    
    # API Configuration
    API_TITLE = "Adaptive Learning AI Services"
    API_DESCRIPTION = "AI-powered behavioral analysis and adaptation services for neurodivergent children"
    API_VERSION = "1.0.0"
    
    # Server Configuration
    HOST = os.getenv("HOST", "0.0.0.0")
    PORT = int(os.getenv("PORT", 8000))
    
    # CORS Configuration
    CORS_ORIGINS: List[str] = [
        "http://localhost:3000",
        "http://localhost:8080",
        "http://localhost:8081"
    ]
    
    # Redis Configuration (disabled for H2 development)
    REDIS_ENABLED = os.getenv("REDIS_ENABLED", "false").lower() == "true"
    REDIS_URL = os.getenv("REDIS_URL", "redis://localhost:6379")
    REDIS_DECODE_RESPONSES = True
    REDIS_SOCKET_CONNECT_TIMEOUT = 5
    REDIS_SOCKET_TIMEOUT = 5
    
    # Kafka Configuration (disabled for H2 development)
    KAFKA_ENABLED = os.getenv("KAFKA_ENABLED", "false").lower() == "true"
    KAFKA_BOOTSTRAP_SERVERS = os.getenv("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092")
    KAFKA_BEHAVIORAL_EVENTS_TOPIC = "behavioral-events"
    KAFKA_ADAPTATION_EVENTS_TOPIC = "adaptation-events"
    KAFKA_PATTERN_EVENTS_TOPIC = "pattern-events"
    
    # InfluxDB Configuration (disabled for H2 development)
    INFLUXDB_ENABLED = os.getenv("INFLUXDB_ENABLED", "false").lower() == "true"
    INFLUXDB_URL = os.getenv("INFLUXDB_URL", "http://localhost:8086")
    INFLUXDB_TOKEN = os.getenv("INFLUXDB_TOKEN", "")
    INFLUXDB_ORG = os.getenv("INFLUXDB_ORG", "adaptive-learning")
    INFLUXDB_BUCKET = os.getenv("INFLUXDB_BUCKET", "behavioral-metrics")
    
    # In-memory storage for development
    USE_IN_MEMORY_STORAGE = os.getenv("USE_IN_MEMORY_STORAGE", "true").lower() == "true"
    
    # ML Model Configuration
    MODEL_CACHE_DIR = os.getenv("MODEL_CACHE_DIR", "./models")
    MODEL_RETRAIN_INTERVAL_HOURS = int(os.getenv("MODEL_RETRAIN_INTERVAL_HOURS", 24))
    
    # Behavioral Analysis Configuration
    ATTENTION_SPAN_THRESHOLD_SECONDS = 60  # Minimum attention span before concern
    ENGAGEMENT_THRESHOLD = 0.6  # Minimum engagement level
    FRUSTRATION_THRESHOLD = 0.7  # Threshold for frustration detection
    
    # Cache Configuration
    BEHAVIORAL_INSIGHTS_CACHE_TTL = 300  # 5 minutes
    ADAPTATION_RECOMMENDATION_CACHE_TTL = 180  # 3 minutes
    CHILD_PROFILE_CACHE_TTL = 3600  # 1 hour
    INTERACTION_HISTORY_CACHE_TTL = 1800  # 30 minutes
    
    # Pattern Analysis Configuration
    PATTERN_ANALYSIS_LOOKBACK_DAYS = 7
    MINIMUM_INTERACTIONS_FOR_PATTERN = 10
    
    # Logging Configuration
    LOG_LEVEL = os.getenv("LOG_LEVEL", "INFO")
    LOG_FORMAT = "%(asctime)s - %(name)s - %(levelname)s - %(message)s"
    
    # Feature Engineering Configuration
    FEATURE_WINDOW_SIZE = 20  # Number of recent interactions to consider
    ANOMALY_DETECTION_CONTAMINATION = 0.1  # Expected proportion of anomalies
    
    # Neurodivergence-specific Configuration
    ADHD_ATTENTION_MULTIPLIER = 0.8  # Adjust attention expectations for ADHD
    AUTISM_SENSORY_SENSITIVITY_THRESHOLD = 0.3
    DYSLEXIA_READING_SPEED_ADJUSTMENT = 0.7
    
    # Safety and Privacy Configuration
    MAX_CACHE_SIZE_MB = 100  # Maximum cache size in MB
    DATA_RETENTION_DAYS = 30  # How long to keep behavioral data
    ANONYMIZATION_ENABLED = True
    
    @classmethod
    def get_kafka_config(cls) -> dict:
        """Get Kafka configuration dictionary"""
        return {
            'bootstrap_servers': [cls.KAFKA_BOOTSTRAP_SERVERS],
            'value_serializer': lambda x: x,  # Will be set in implementation
            'key_serializer': lambda x: x.encode('utf-8') if x else None,
            'acks': 'all',
            'retries': 3,
            'max_in_flight_requests_per_connection': 1
        }
    
    @classmethod
    def get_redis_config(cls) -> dict:
        """Get Redis configuration dictionary"""
        return {
            'url': cls.REDIS_URL,
            'decode_responses': cls.REDIS_DECODE_RESPONSES,
            'socket_connect_timeout': cls.REDIS_SOCKET_CONNECT_TIMEOUT,
            'socket_timeout': cls.REDIS_SOCKET_TIMEOUT,
            'retry_on_timeout': True,
            'health_check_interval': 30
        }
    
    @classmethod
    def get_influxdb_config(cls) -> dict:
        """Get InfluxDB configuration dictionary"""
        return {
            'url': cls.INFLUXDB_URL,
            'token': cls.INFLUXDB_TOKEN,
            'org': cls.INFLUXDB_ORG,
            'timeout': 10000,
            'verify_ssl': False  # For development
        }

# Create global settings instance
settings = Settings()