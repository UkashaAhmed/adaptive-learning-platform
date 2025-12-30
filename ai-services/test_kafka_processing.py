"""
Unit tests for Kafka message processing
Tests Kafka message processing as specified in task 6.3
Requirements: 1.1, 1.2, 1.3, 2.2
"""

import pytest
import json
import asyncio
from datetime import datetime, timedelta
from unittest.mock import Mock, patch, AsyncMock, MagicMock
from typing import Dict, Any

from main import KafkaEventStreamer, InfluxDBMetricsWriter
from models import (
    InteractionEvent, InteractionType, BehavioralInsights, BehavioralState,
    Neurodivergence, ChildProfile
)


class TestKafkaEventStreamer:
    """Test Kafka event streaming functionality"""
    
    def setup_method(self):
        """Set up test fixtures"""
        self.kafka_streamer = KafkaEventStreamer()
        
        # Create test interaction event
        self.test_event = InteractionEvent(
            child_id=1,
            session_id="test-session-123",
            interaction_type=InteractionType.CLICK,
            timestamp=datetime.now(),
            duration=2.5,
            accuracy=0.8,
            response_time=1.2,
            context={'task_type': 'math', 'difficulty': 'medium'},
            learning_module_id='math-basics',
            activity_id='addition-1'
        )
    
    @pytest.mark.asyncio
    async def test_kafka_connect(self):
        """Test Kafka connection initialization"""
        with patch('main.KafkaProducer') as mock_producer:
            mock_producer.return_value = Mock()
            
            await self.kafka_streamer.connect()
            
            # Verify producer was created
            mock_producer.assert_called_once()
            assert self.kafka_streamer.connected == True
            assert self.kafka_streamer.producer is not None
    
    @pytest.mark.asyncio
    async def test_kafka_connect_failure(self):
        """Test Kafka connection failure handling"""
        with patch('main.KafkaProducer') as mock_producer:
            mock_producer.side_effect = Exception("Connection failed")
            
            await self.kafka_streamer.connect()
            
            # Should handle failure gracefully
            assert self.kafka_streamer.connected == False
    
    @pytest.mark.asyncio
    async def test_stream_behavioral_event_success(self):
        """Test successful behavioral event streaming"""
        # Mock Kafka producer
        mock_producer = Mock()
        mock_producer.send = Mock()
        
        self.kafka_streamer.producer = mock_producer
        self.kafka_streamer.connected = True
        
        await self.kafka_streamer.stream_behavioral_event(self.test_event)
        
        # Verify send was called
        mock_producer.send.assert_called_once()
        
        # Verify correct topic
        call_args = mock_producer.send.call_args
        assert call_args[0][0] == 'behavioral-events'
        
        # Verify event data structure
        event_data = call_args[1]['value']
        assert event_data['child_id'] == self.test_event.child_id
        assert event_data['session_id'] == self.test_event.session_id
        assert event_data['interaction_type'] == self.test_event.interaction_type.value
        assert 'timestamp' in event_data
        assert event_data['duration'] == self.test_event.duration
        assert event_data['accuracy'] == self.test_event.accuracy
        assert event_data['response_time'] == self.test_event.response_time
        assert event_data['context'] == self.test_event.context
        assert event_data['learning_module_id'] == self.test_event.learning_module_id
        assert event_data['activity_id'] == self.test_event.activity_id
    
    @pytest.mark.asyncio
    async def test_stream_behavioral_event_not_connected(self):
        """Test streaming when not connected"""
        self.kafka_streamer.connected = False
        self.kafka_streamer.producer = None
        
        with patch.object(self.kafka_streamer, 'connect', new_callable=AsyncMock) as mock_connect:
            mock_connect.return_value = None
            
            await self.kafka_streamer.stream_behavioral_event(self.test_event)
            
            # Should attempt to connect
            mock_connect.assert_called_once()
    
    @pytest.mark.asyncio
    async def test_stream_behavioral_event_failure(self):
        """Test handling of streaming failure"""
        mock_producer = Mock()
        mock_producer.send = Mock(side_effect=Exception("Send failed"))
        
        self.kafka_streamer.producer = mock_producer
        self.kafka_streamer.connected = True
        
        # Should not raise exception, just log error
        await self.kafka_streamer.stream_behavioral_event(self.test_event)
        
        # Verify send was attempted
        mock_producer.send.assert_called_once()
    
    @pytest.mark.asyncio
    async def test_event_serialization(self):
        """Test event data serialization for Kafka"""
        mock_producer = Mock()
        mock_producer.send = Mock()
        
        self.kafka_streamer.producer = mock_producer
        self.kafka_streamer.connected = True
        
        # Create event with various data types
        complex_event = InteractionEvent(
            child_id=123,
            session_id="session-abc-456",
            interaction_type=InteractionType.CORRECT_ANSWER,
            timestamp=datetime.now(),
            duration=5.75,
            accuracy=0.95,
            response_time=2.3,
            context={
                'task_type': 'reading',
                'difficulty': 'hard',
                'attempts': 2,
                'hints_used': True
            },
            learning_module_id='reading-comprehension',
            activity_id='story-analysis-3'
        )
        
        await self.kafka_streamer.stream_behavioral_event(complex_event)
        
        # Verify serialization handled all data types
        call_args = mock_producer.send.call_args
        event_data = call_args[1]['value']
        
        assert isinstance(event_data['child_id'], int)
        assert isinstance(event_data['session_id'], str)
        assert isinstance(event_data['interaction_type'], str)
        assert isinstance(event_data['timestamp'], str)  # ISO format
        assert isinstance(event_data['duration'], float)
        assert isinstance(event_data['accuracy'], float)
        assert isinstance(event_data['response_time'], float)
        assert isinstance(event_data['context'], dict)
        assert event_data['context']['attempts'] == 2
        assert event_data['context']['hints_used'] == True
    
    @pytest.mark.asyncio
    async def test_multiple_event_streaming(self):
        """Test streaming multiple events in sequence"""
        mock_producer = Mock()
        mock_producer.send = Mock()
        
        self.kafka_streamer.producer = mock_producer
        self.kafka_streamer.connected = True
        
        # Create multiple events
        events = []
        base_time = datetime.now()
        for i in range(5):
            event = InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CLICK,
                timestamp=base_time + timedelta(seconds=i*10),
                accuracy=0.7 + i*0.05
            )
            events.append(event)
        
        # Stream all events
        for event in events:
            await self.kafka_streamer.stream_behavioral_event(event)
        
        # Verify all events were sent
        assert mock_producer.send.call_count == 5


class TestInfluxDBMetricsWriter:
    """Test InfluxDB metrics writing functionality"""
    
    def setup_method(self):
        """Set up test fixtures"""
        self.influxdb_writer = InfluxDBMetricsWriter()
        
        # Create test interaction event
        self.test_event = InteractionEvent(
            child_id=1,
            session_id="test-session-123",
            interaction_type=InteractionType.CORRECT_ANSWER,
            timestamp=datetime.now(),
            duration=3.0,
            accuracy=0.85,
            response_time=2.1,
            context={'task_type': 'math'}
        )
        
        # Create test behavioral insights
        self.test_insights = BehavioralInsights(
            behavioral_state=BehavioralState.ENGAGED,
            engagement_level=0.8,
            attention_span=300.0,
            frustration_indicators=[],
            focus_score=0.75,
            distraction_count=1,
            recommended_break=False,
            confidence_score=0.85,
            patterns_detected=['sustained_focus']
        )
    
    @pytest.mark.asyncio
    async def test_influxdb_connect(self):
        """Test InfluxDB connection initialization"""
        with patch('main.InfluxDBClient') as mock_client:
            mock_instance = Mock()
            mock_instance.write_api = Mock(return_value=Mock())
            mock_client.return_value = mock_instance
            
            await self.influxdb_writer.connect()
            
            # Verify client was created
            mock_client.assert_called_once()
            assert self.influxdb_writer.connected == True
            assert self.influxdb_writer.client is not None
            assert self.influxdb_writer.write_api is not None
    
    @pytest.mark.asyncio
    async def test_influxdb_connect_failure(self):
        """Test InfluxDB connection failure handling"""
        with patch('main.InfluxDBClient') as mock_client:
            mock_client.side_effect = Exception("Connection failed")
            
            await self.influxdb_writer.connect()
            
            # Should handle failure gracefully
            assert self.influxdb_writer.connected == False
    
    @pytest.mark.asyncio
    async def test_write_behavioral_metrics_success(self):
        """Test successful behavioral metrics writing"""
        # Mock InfluxDB write API
        mock_write_api = Mock()
        mock_write_api.write = Mock()
        
        self.influxdb_writer.write_api = mock_write_api
        self.influxdb_writer.connected = True
        
        await self.influxdb_writer.write_behavioral_metrics(self.test_event, self.test_insights)
        
        # Verify write was called
        mock_write_api.write.assert_called_once()
        
        # Verify correct bucket
        call_args = mock_write_api.write.call_args
        assert 'bucket' in call_args[1]
        
        # Verify points were written
        assert 'record' in call_args[1]
        points = call_args[1]['record']
        assert isinstance(points, list)
        assert len(points) == 2  # interaction_events and behavioral_insights points
    
    @pytest.mark.asyncio
    async def test_write_behavioral_metrics_not_connected(self):
        """Test writing when not connected"""
        self.influxdb_writer.connected = False
        self.influxdb_writer.write_api = None
        
        with patch.object(self.influxdb_writer, 'connect', new_callable=AsyncMock) as mock_connect:
            mock_connect.return_value = None
            
            await self.influxdb_writer.write_behavioral_metrics(self.test_event, self.test_insights)
            
            # Should attempt to connect
            mock_connect.assert_called_once()
    
    @pytest.mark.asyncio
    async def test_write_behavioral_metrics_failure(self):
        """Test handling of write failure"""
        mock_write_api = Mock()
        mock_write_api.write = Mock(side_effect=Exception("Write failed"))
        
        self.influxdb_writer.write_api = mock_write_api
        self.influxdb_writer.connected = True
        
        # Should not raise exception, just log error
        await self.influxdb_writer.write_behavioral_metrics(self.test_event, self.test_insights)
        
        # Verify write was attempted
        mock_write_api.write.assert_called_once()
    
    @pytest.mark.asyncio
    async def test_metrics_point_structure(self):
        """Test structure of metrics points"""
        mock_write_api = Mock()
        mock_write_api.write = Mock()
        
        self.influxdb_writer.write_api = mock_write_api
        self.influxdb_writer.connected = True
        
        await self.influxdb_writer.write_behavioral_metrics(self.test_event, self.test_insights)
        
        # Get the points that were written
        call_args = mock_write_api.write.call_args
        points = call_args[1]['record']
        
        # Verify we have both interaction and insights points
        assert len(points) == 2
        
        # Points should have proper structure (this is a basic check)
        # In reality, InfluxDB Point objects have specific structure
        assert points is not None
    
    @pytest.mark.asyncio
    async def test_multiple_metrics_writing(self):
        """Test writing multiple metrics in sequence"""
        mock_write_api = Mock()
        mock_write_api.write = Mock()
        
        self.influxdb_writer.write_api = mock_write_api
        self.influxdb_writer.connected = True
        
        # Create multiple event-insight pairs
        base_time = datetime.now()
        for i in range(3):
            event = InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CLICK,
                timestamp=base_time + timedelta(seconds=i*30),
                accuracy=0.7 + i*0.1,
                response_time=1.5 + i*0.2
            )
            
            insights = BehavioralInsights(
                behavioral_state=BehavioralState.ENGAGED,
                engagement_level=0.7 + i*0.1,
                attention_span=300.0,
                frustration_indicators=[],
                focus_score=0.7,
                distraction_count=0,
                recommended_break=False,
                confidence_score=0.8,
                patterns_detected=[]
            )
            
            await self.influxdb_writer.write_behavioral_metrics(event, insights)
        
        # Verify all metrics were written
        assert mock_write_api.write.call_count == 3


class TestKafkaInfluxDBIntegration:
    """Test integration between Kafka streaming and InfluxDB writing"""
    
    @pytest.mark.asyncio
    async def test_event_processing_pipeline(self):
        """Test complete event processing pipeline"""
        # Create test event and insights
        test_event = InteractionEvent(
            child_id=1,
            session_id="test-session",
            interaction_type=InteractionType.CORRECT_ANSWER,
            timestamp=datetime.now(),
            accuracy=0.9,
            response_time=1.5
        )
        
        test_insights = BehavioralInsights(
            behavioral_state=BehavioralState.ENGAGED,
            engagement_level=0.85,
            attention_span=400.0,
            frustration_indicators=[],
            focus_score=0.8,
            distraction_count=0,
            recommended_break=False,
            confidence_score=0.9,
            patterns_detected=[]
        )
        
        # Mock both Kafka and InfluxDB
        kafka_streamer = KafkaEventStreamer()
        influxdb_writer = InfluxDBMetricsWriter()
        
        mock_kafka_producer = Mock()
        mock_kafka_producer.send = Mock()
        kafka_streamer.producer = mock_kafka_producer
        kafka_streamer.connected = True
        
        mock_influx_write_api = Mock()
        mock_influx_write_api.write = Mock()
        influxdb_writer.write_api = mock_influx_write_api
        influxdb_writer.connected = True
        
        # Process event through both systems
        await kafka_streamer.stream_behavioral_event(test_event)
        await influxdb_writer.write_behavioral_metrics(test_event, test_insights)
        
        # Verify both systems processed the event
        mock_kafka_producer.send.assert_called_once()
        mock_influx_write_api.write.assert_called_once()
    
    @pytest.mark.asyncio
    async def test_concurrent_event_processing(self):
        """Test concurrent processing of multiple events"""
        # Create multiple events
        events = []
        insights_list = []
        base_time = datetime.now()
        
        for i in range(5):
            event = InteractionEvent(
                child_id=1,
                session_id="test-session",
                interaction_type=InteractionType.CLICK,
                timestamp=base_time + timedelta(seconds=i*10),
                accuracy=0.7 + i*0.05
            )
            events.append(event)
            
            insights = BehavioralInsights(
                behavioral_state=BehavioralState.ENGAGED,
                engagement_level=0.7 + i*0.05,
                attention_span=300.0,
                frustration_indicators=[],
                focus_score=0.7,
                distraction_count=0,
                recommended_break=False,
                confidence_score=0.8,
                patterns_detected=[]
            )
            insights_list.append(insights)
        
        # Mock systems
        kafka_streamer = KafkaEventStreamer()
        influxdb_writer = InfluxDBMetricsWriter()
        
        mock_kafka_producer = Mock()
        mock_kafka_producer.send = Mock()
        kafka_streamer.producer = mock_kafka_producer
        kafka_streamer.connected = True
        
        mock_influx_write_api = Mock()
        mock_influx_write_api.write = Mock()
        influxdb_writer.write_api = mock_influx_write_api
        influxdb_writer.connected = True
        
        # Process all events concurrently
        kafka_tasks = [kafka_streamer.stream_behavioral_event(event) for event in events]
        influx_tasks = [influxdb_writer.write_behavioral_metrics(event, insights) 
                       for event, insights in zip(events, insights_list)]
        
        await asyncio.gather(*kafka_tasks, *influx_tasks)
        
        # Verify all events were processed
        assert mock_kafka_producer.send.call_count == 5
        assert mock_influx_write_api.write.call_count == 5
    
    @pytest.mark.asyncio
    async def test_error_isolation(self):
        """Test that errors in one system don't affect the other"""
        test_event = InteractionEvent(
            child_id=1,
            session_id="test-session",
            interaction_type=InteractionType.CLICK,
            timestamp=datetime.now(),
            accuracy=0.8
        )
        
        test_insights = BehavioralInsights(
            behavioral_state=BehavioralState.ENGAGED,
            engagement_level=0.8,
            attention_span=300.0,
            frustration_indicators=[],
            focus_score=0.7,
            distraction_count=0,
            recommended_break=False,
            confidence_score=0.8,
            patterns_detected=[]
        )
        
        # Mock Kafka to fail
        kafka_streamer = KafkaEventStreamer()
        mock_kafka_producer = Mock()
        mock_kafka_producer.send = Mock(side_effect=Exception("Kafka failed"))
        kafka_streamer.producer = mock_kafka_producer
        kafka_streamer.connected = True
        
        # Mock InfluxDB to succeed
        influxdb_writer = InfluxDBMetricsWriter()
        mock_influx_write_api = Mock()
        mock_influx_write_api.write = Mock()
        influxdb_writer.write_api = mock_influx_write_api
        influxdb_writer.connected = True
        
        # Process event - Kafka should fail but InfluxDB should succeed
        await kafka_streamer.stream_behavioral_event(test_event)
        await influxdb_writer.write_behavioral_metrics(test_event, test_insights)
        
        # Verify Kafka attempted and failed
        mock_kafka_producer.send.assert_called_once()
        
        # Verify InfluxDB still succeeded
        mock_influx_write_api.write.assert_called_once()


if __name__ == "__main__":
    pytest.main([__file__, "-v"])