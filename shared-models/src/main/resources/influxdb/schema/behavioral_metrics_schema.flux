// InfluxDB schema setup for behavioral metrics
// This file contains the schema definitions and retention policies for behavioral data

// Create database (if using InfluxDB 1.x)
// CREATE DATABASE adaptive_learning_behavioral_data

// Retention policies for different data granularities
// Raw data: 30 days for detailed analysis
// CREATE RETENTION POLICY "raw_data_30d" ON "adaptive_learning_behavioral_data" DURATION 30d REPLICATION 1 DEFAULT

// Aggregated data: 1 year for trend analysis
// CREATE RETENTION POLICY "aggregated_data_1y" ON "adaptive_learning_behavioral_data" DURATION 365d REPLICATION 1

// Summary data: 5 years for long-term insights
// CREATE RETENTION POLICY "summary_data_5y" ON "adaptive_learning_behavioral_data" DURATION 1825d REPLICATION 1

// Continuous queries for data aggregation (InfluxDB 1.x style)
// These would be converted to tasks in InfluxDB 2.x

// Aggregate interaction events by hour
/*
CREATE CONTINUOUS QUERY "cq_interaction_events_hourly" ON "adaptive_learning_behavioral_data"
BEGIN
  SELECT 
    mean("response_time_ms") AS "avg_response_time",
    mean("accuracy") AS "avg_accuracy",
    sum("click_count") AS "total_clicks",
    sum("error_count") AS "total_errors"
  INTO "aggregated_data_1y"."interaction_events_hourly"
  FROM "interaction_events"
  GROUP BY time(1h), "child_id", "session_id", "module_id"
END
*/

// Aggregate attention metrics by hour
/*
CREATE CONTINUOUS QUERY "cq_attention_metrics_hourly" ON "adaptive_learning_behavioral_data"
BEGIN
  SELECT 
    mean("focus_score") AS "avg_focus_score",
    sum("distraction_count") AS "total_distractions",
    mean("sustained_attention_duration_ms") AS "avg_sustained_attention"
  INTO "aggregated_data_1y"."attention_metrics_hourly"
  FROM "attention_metrics"
  GROUP BY time(1h), "child_id", "session_id"
END
*/

// Daily summary for long-term storage
/*
CREATE CONTINUOUS QUERY "cq_daily_summary" ON "adaptive_learning_behavioral_data"
BEGIN
  SELECT 
    mean("avg_response_time") AS "daily_avg_response_time",
    mean("avg_accuracy") AS "daily_avg_accuracy",
    sum("total_clicks") AS "daily_total_clicks",
    mean("avg_focus_score") AS "daily_avg_focus_score"
  INTO "summary_data_5y"."daily_summary"
  FROM "aggregated_data_1y"."interaction_events_hourly"
  GROUP BY time(1d), "child_id"
END
*/

// InfluxDB 2.x Task equivalents (Flux language)

// Task: Hourly aggregation of interaction events
/*
option task = {name: "hourly-interaction-aggregation", every: 1h}

from(bucket: "adaptive_learning_raw")
  |> range(start: -1h)
  |> filter(fn: (r) => r._measurement == "interaction_events")
  |> group(columns: ["child_id", "session_id", "module_id"])
  |> aggregateWindow(every: 1h, fn: mean, createEmpty: false)
  |> to(bucket: "adaptive_learning_aggregated")
*/

// Task: Daily summary aggregation
/*
option task = {name: "daily-summary-aggregation", every: 1d}

from(bucket: "adaptive_learning_aggregated")
  |> range(start: -1d)
  |> filter(fn: (r) => r._measurement == "interaction_events_hourly")
  |> group(columns: ["child_id"])
  |> aggregateWindow(every: 1d, fn: mean, createEmpty: false)
  |> to(bucket: "adaptive_learning_summary")
*/

// Example queries for behavioral analysis

// Query: Get attention patterns for a specific child
/*
from(bucket: "adaptive_learning_raw")
  |> range(start: -7d)
  |> filter(fn: (r) => r._measurement == "attention_metrics")
  |> filter(fn: (r) => r.child_id == "123")
  |> filter(fn: (r) => r._field == "focus_score")
  |> aggregateWindow(every: 1h, fn: mean, createEmpty: false)
*/

// Query: Identify sensory overload patterns
/*
from(bucket: "adaptive_learning_raw")
  |> range(start: -30d)
  |> filter(fn: (r) => r._measurement == "sensory_metrics")
  |> filter(fn: (r) => r._field == "sensory_overload_detected")
  |> filter(fn: (r) => r._value == true)
  |> group(columns: ["child_id", "neurodivergence"])
  |> count()
*/

// Query: Adaptation effectiveness analysis
/*
from(bucket: "adaptive_learning_raw")
  |> range(start: -7d)
  |> filter(fn: (r) => r._measurement == "adaptation_metrics")
  |> filter(fn: (r) => r._field == "adaptation_triggered")
  |> filter(fn: (r) => r._value == true)
  |> group(columns: ["child_id", "adaptation_type"])
  |> count()
*/