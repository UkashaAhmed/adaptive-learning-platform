#!/usr/bin/env python3
"""
Performance monitoring script for Adaptive Learning Platform
Monitors real-time adaptation response times and behavioral event processing
"""

import asyncio
import aiohttp
import time
import json
import logging
from datetime import datetime, timedelta
from typing import Dict, List, Any
import argparse
import sys

# Configure logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

class PerformanceMonitor:
    def __init__(self, base_url: str = "http://localhost", check_interval: int = 30):
        self.base_url = base_url
        self.check_interval = check_interval
        self.services = {
            'api-gateway': f"{base_url}:8080",
            'user-management': f"{base_url}:8081", 
            'learning-content': f"{base_url}:8082",
            'progress-tracking': f"{base_url}:8083",
            'ai-services': f"{base_url}:8000",
            'frontend': f"{base_url}:3000",
            'prometheus': f"{base_url}:9090",
            'grafana': f"{base_url}:3001"
        }
        self.metrics_history = []
        self.alert_thresholds = {
            'response_time_ms': 200,  # Target: <200ms for behavioral adaptation
            'error_rate_percent': 5,  # Target: <5% error rate
            'cpu_usage_percent': 80,  # Target: <80% CPU usage
            'memory_usage_percent': 85,  # Target: <85% memory usage
            'behavioral_events_per_second': 100  # Target: handle 100 events/sec
        }
    
    async def check_service_health(self, session: aiohttp.ClientSession, service_name: str, url: str) -> Dict[str, Any]:
        """Check health of a single service"""
        start_time = time.time()
        
        try:
            health_endpoint = f"{url}/actuator/health" if service_name != 'ai-services' else f"{url}/health"
            if service_name == 'frontend':
                health_endpoint = f"{url}/health"
            elif service_name in ['prometheus', 'grafana']:
                health_endpoint = f"{url}/-/healthy" if service_name == 'prometheus' else f"{url}/api/health"
            
            async with session.get(health_endpoint, timeout=5) as response:
                response_time = (time.time() - start_time) * 1000  # Convert to ms
                
                if response.status == 200:
                    data = await response.json()
                    return {
                        'service': service_name,
                        'status': 'healthy',
                        'response_time_ms': response_time,
                        'details': data
                    }
                else:
                    return {
                        'service': service_name,
                        'status': 'unhealthy',
                        'response_time_ms': response_time,
                        'error': f"HTTP {response.status}"
                    }
                    
        except asyncio.TimeoutError:
            return {
                'service': service_name,
                'status': 'timeout',
                'response_time_ms': 5000,  # Timeout threshold
                'error': 'Request timeout'
            }
        except Exception as e:
            return {
                'service': service_name,
                'status': 'error',
                'response_time_ms': (time.time() - start_time) * 1000,
                'error': str(e)
            }
    
    async def get_prometheus_metrics(self, session: aiohttp.ClientSession) -> Dict[str, Any]:
        """Fetch key metrics from Prometheus"""
        try:
            metrics_queries = {
                'behavioral_events_rate': 'rate(behavioral_events_total[5m])',
                'adaptation_response_time_p95': 'histogram_quantile(0.95, rate(adaptation_response_time_bucket[5m]))',
                'ai_processing_time_p95': 'histogram_quantile(0.95, rate(ai_processing_seconds_bucket[5m]))',
                'service_up_count': 'sum(up)',
                'error_rate': 'rate(http_requests_total{status=~"5.."}[5m])'
            }
            
            metrics_results = {}
            
            for metric_name, query in metrics_queries.items():
                try:
                    url = f"{self.services['prometheus']}/api/v1/query"
                    params = {'query': query}
                    
                    async with session.get(url, params=params, timeout=10) as response:
                        if response.status == 200:
                            data = await response.json()
                            if data['status'] == 'success' and data['data']['result']:
                                # Get the first result value
                                value = float(data['data']['result'][0]['value'][1])
                                metrics_results[metric_name] = value
                            else:
                                metrics_results[metric_name] = 0
                        else:
                            metrics_results[metric_name] = None
                            
                except Exception as e:
                    logger.warning(f"Failed to fetch metric {metric_name}: {e}")
                    metrics_results[metric_name] = None
            
            return metrics_results
            
        except Exception as e:
            logger.error(f"Failed to fetch Prometheus metrics: {e}")
            return {}
    
    async def test_behavioral_adaptation_performance(self, session: aiohttp.ClientSession) -> Dict[str, Any]:
        """Test the critical behavioral adaptation response time"""
        try:
            # Simulate a behavioral event
            test_event = {
                "child_id": 999,
                "session_id": "performance-test",
                "interaction_type": "CLICK",
                "timestamp": datetime.now().isoformat(),
                "duration": 1.5,
                "accuracy": 0.8,
                "response_time": 0.5,
                "context": {"test": True},
                "learning_module_id": "test-module",
                "activity_id": "test-activity"
            }
            
            start_time = time.time()
            
            url = f"{self.services['ai-services']}/api/ai/analyze-behavior"
            async with session.post(url, json=test_event, timeout=10) as response:
                response_time = (time.time() - start_time) * 1000
                
                if response.status == 200:
                    data = await response.json()
                    return {
                        'test': 'behavioral_adaptation',
                        'status': 'success',
                        'response_time_ms': response_time,
                        'behavioral_state': data.get('behavioral_state'),
                        'confidence_score': data.get('confidence_score')
                    }
                else:
                    return {
                        'test': 'behavioral_adaptation',
                        'status': 'failed',
                        'response_time_ms': response_time,
                        'error': f"HTTP {response.status}"
                    }
                    
        except Exception as e:
            return {
                'test': 'behavioral_adaptation',
                'status': 'error',
                'response_time_ms': 10000,  # Max timeout
                'error': str(e)
            }
    
    def analyze_performance(self, health_results: List[Dict], metrics: Dict, adaptation_test: Dict) -> Dict[str, Any]:
        """Analyze performance and generate alerts"""
        analysis = {
            'timestamp': datetime.now().isoformat(),
            'overall_status': 'healthy',
            'alerts': [],
            'summary': {}
        }
        
        # Analyze service health
        unhealthy_services = [r for r in health_results if r['status'] != 'healthy']
        if unhealthy_services:
            analysis['overall_status'] = 'degraded'
            for service in unhealthy_services:
                analysis['alerts'].append({
                    'severity': 'high',
                    'service': service['service'],
                    'message': f"Service {service['service']} is {service['status']}: {service.get('error', 'Unknown error')}"
                })
        
        # Analyze response times
        slow_services = [r for r in health_results if r.get('response_time_ms', 0) > 1000]
        if slow_services:
            for service in slow_services:
                analysis['alerts'].append({
                    'severity': 'medium',
                    'service': service['service'],
                    'message': f"Service {service['service']} response time is {service['response_time_ms']:.1f}ms (>1000ms threshold)"
                })
        
        # Analyze behavioral adaptation performance (critical)
        if adaptation_test['status'] != 'success':
            analysis['overall_status'] = 'critical'
            analysis['alerts'].append({
                'severity': 'critical',
                'service': 'behavioral-adaptation',
                'message': f"Behavioral adaptation test failed: {adaptation_test.get('error', 'Unknown error')}"
            })
        elif adaptation_test.get('response_time_ms', 0) > self.alert_thresholds['response_time_ms']:
            analysis['alerts'].append({
                'severity': 'high',
                'service': 'behavioral-adaptation',
                'message': f"Behavioral adaptation response time is {adaptation_test['response_time_ms']:.1f}ms (>{self.alert_thresholds['response_time_ms']}ms threshold)"
            })
        
        # Analyze Prometheus metrics
        if metrics.get('behavioral_events_rate', 0) > self.alert_thresholds['behavioral_events_per_second']:
            analysis['alerts'].append({
                'severity': 'medium',
                'service': 'ai-services',
                'message': f"High behavioral event rate: {metrics['behavioral_events_rate']:.1f} events/sec"
            })
        
        if metrics.get('adaptation_response_time_p95', 0) > self.alert_thresholds['response_time_ms']:
            analysis['alerts'].append({
                'severity': 'high',
                'service': 'behavioral-adaptation',
                'message': f"95th percentile adaptation response time is {metrics['adaptation_response_time_p95']:.1f}ms"
            })
        
        # Generate summary
        analysis['summary'] = {
            'total_services': len(health_results),
            'healthy_services': len([r for r in health_results if r['status'] == 'healthy']),
            'avg_response_time_ms': sum(r.get('response_time_ms', 0) for r in health_results) / len(health_results),
            'behavioral_adaptation_response_ms': adaptation_test.get('response_time_ms', 0),
            'total_alerts': len(analysis['alerts']),
            'critical_alerts': len([a for a in analysis['alerts'] if a['severity'] == 'critical']),
            'behavioral_events_rate': metrics.get('behavioral_events_rate', 0)
        }
        
        return analysis
    
    async def run_monitoring_cycle(self):
        """Run a single monitoring cycle"""
        async with aiohttp.ClientSession() as session:
            logger.info("Starting monitoring cycle...")
            
            # Check service health
            health_tasks = [
                self.check_service_health(session, name, url) 
                for name, url in self.services.items()
            ]
            health_results = await asyncio.gather(*health_tasks, return_exceptions=True)
            
            # Filter out exceptions
            health_results = [r for r in health_results if isinstance(r, dict)]
            
            # Get Prometheus metrics
            metrics = await self.get_prometheus_metrics(session)
            
            # Test behavioral adaptation performance
            adaptation_test = await self.test_behavioral_adaptation_performance(session)
            
            # Analyze results
            analysis = self.analyze_performance(health_results, metrics, adaptation_test)
            
            # Store in history
            self.metrics_history.append(analysis)
            
            # Keep only last 100 entries
            if len(self.metrics_history) > 100:
                self.metrics_history = self.metrics_history[-100:]
            
            return analysis
    
    def print_analysis(self, analysis: Dict[str, Any]):
        """Print analysis results to console"""
        print(f"\n{'='*60}")
        print(f"Performance Monitor - {analysis['timestamp']}")
        print(f"{'='*60}")
        
        # Overall status
        status_color = {
            'healthy': '\033[92m',  # Green
            'degraded': '\033[93m',  # Yellow
            'critical': '\033[91m'   # Red
        }
        reset_color = '\033[0m'
        
        status = analysis['overall_status']
        print(f"Overall Status: {status_color.get(status, '')}{status.upper()}{reset_color}")
        
        # Summary
        summary = analysis['summary']
        print(f"\nSummary:")
        print(f"  Services: {summary['healthy_services']}/{summary['total_services']} healthy")
        print(f"  Avg Response Time: {summary['avg_response_time_ms']:.1f}ms")
        print(f"  Behavioral Adaptation: {summary['behavioral_adaptation_response_ms']:.1f}ms")
        print(f"  Behavioral Events Rate: {summary['behavioral_events_rate']:.2f}/sec")
        print(f"  Alerts: {summary['total_alerts']} ({summary['critical_alerts']} critical)")
        
        # Alerts
        if analysis['alerts']:
            print(f"\nAlerts:")
            for alert in analysis['alerts']:
                severity_color = {
                    'critical': '\033[91m',  # Red
                    'high': '\033[93m',      # Yellow
                    'medium': '\033[94m'     # Blue
                }
                color = severity_color.get(alert['severity'], '')
                print(f"  {color}[{alert['severity'].upper()}]{reset_color} {alert['service']}: {alert['message']}")
        else:
            print(f"\n{status_color['healthy']}No alerts - all systems operating normally{reset_color}")
    
    async def run_continuous_monitoring(self):
        """Run continuous monitoring"""
        logger.info(f"Starting continuous monitoring (interval: {self.check_interval}s)")
        
        while True:
            try:
                analysis = await self.run_monitoring_cycle()
                self.print_analysis(analysis)
                
                # Save to file for external monitoring tools
                with open('monitoring/performance-report.json', 'w') as f:
                    json.dump(analysis, f, indent=2)
                
                await asyncio.sleep(self.check_interval)
                
            except KeyboardInterrupt:
                logger.info("Monitoring stopped by user")
                break
            except Exception as e:
                logger.error(f"Error in monitoring cycle: {e}")
                await asyncio.sleep(self.check_interval)

async def main():
    parser = argparse.ArgumentParser(description='Adaptive Learning Platform Performance Monitor')
    parser.add_argument('--base-url', default='http://localhost', help='Base URL for services')
    parser.add_argument('--interval', type=int, default=30, help='Check interval in seconds')
    parser.add_argument('--once', action='store_true', help='Run once and exit')
    
    args = parser.parse_args()
    
    monitor = PerformanceMonitor(base_url=args.base_url, check_interval=args.interval)
    
    if args.once:
        analysis = await monitor.run_monitoring_cycle()
        monitor.print_analysis(analysis)
    else:
        await monitor.run_continuous_monitoring()

if __name__ == "__main__":
    asyncio.run(main())