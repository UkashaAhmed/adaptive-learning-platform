package com.adaptivelearning.progress.controller;

import com.adaptivelearning.progress.dto.BehavioralAnalysis;
import com.adaptivelearning.progress.dto.IEPReport;
import com.adaptivelearning.progress.dto.ProgressDashboard;
import com.adaptivelearning.progress.service.BehavioralAnalysisService;
import com.adaptivelearning.progress.service.ProgressService;
import com.adaptivelearning.progress.service.ReportGenerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * REST controller for progress tracking and dashboard data
 */
@RestController
@RequestMapping("/api/progress")
@CrossOrigin(origins = "*")
public class ProgressController {
    
    @Autowired
    private ProgressService progressService;
    
    @Autowired
    private BehavioralAnalysisService behavioralAnalysisService;
    
    @Autowired
    private ReportGenerationService reportGenerationService;
    
    /**
     * Get comprehensive progress dashboard for a child
     */
    @GetMapping("/children/{childId}/dashboard")
    public ResponseEntity<ProgressDashboard> getProgressDashboard(@PathVariable Long childId) {
        try {
            ProgressDashboard dashboard = progressService.generateProgressDashboard(childId);
            return ResponseEntity.ok(dashboard);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get behavioral analysis and patterns for a child
     */
    @GetMapping("/children/{childId}/behavioral-patterns")
    public ResponseEntity<BehavioralAnalysis> getBehavioralPatterns(
            @PathVariable Long childId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        try {
            // Default to last 30 days if dates not provided
            if (startDate == null) {
                startDate = LocalDateTime.now().minusDays(30);
            }
            if (endDate == null) {
                endDate = LocalDateTime.now();
            }
            
            BehavioralAnalysis analysis = behavioralAnalysisService.analyzeBehavioralPatterns(childId, startDate, endDate);
            return ResponseEntity.ok(analysis);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get progress data for a specific time period
     */
    @GetMapping("/children/{childId}/period")
    public ResponseEntity<Map<String, Object>> getProgressForPeriod(
            @PathVariable Long childId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        try {
            Map<String, Object> progress = progressService.generateProgressForPeriod(childId, startDate, endDate);
            return ResponseEntity.ok(progress);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Generate IEP-compatible report
     */
    @GetMapping("/children/{childId}/iep-report")
    public ResponseEntity<IEPReport> generateIEPReport(
            @PathVariable Long childId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        try {
            IEPReport report = reportGenerationService.generateIEPReport(childId, startDate, endDate);
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Generate curriculum-aligned assessment report
     */
    @GetMapping("/children/{childId}/curriculum-report")
    public ResponseEntity<Map<String, Object>> generateCurriculumReport(
            @PathVariable Long childId,
            @RequestParam String curriculumStandard,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        try {
            Map<String, Object> report = reportGenerationService.generateCurriculumAlignedReport(childId, curriculumStandard, startDate, endDate);
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get teacher dashboard with aggregated student data
     */
    @GetMapping("/teacher/dashboard")
    public ResponseEntity<Map<String, Object>> getTeacherDashboard(@RequestParam String teacherEmail) {
        try {
            Map<String, Object> dashboard = progressService.generateTeacherDashboard(teacherEmail);
            return ResponseEntity.ok(dashboard);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get attention patterns for a child
     */
    @GetMapping("/children/{childId}/attention-patterns")
    public ResponseEntity<?> getAttentionPatterns(
            @PathVariable Long childId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        try {
            // Default to last 30 days if dates not provided
            if (startDate == null) {
                startDate = LocalDateTime.now().minusDays(30);
            }
            if (endDate == null) {
                endDate = LocalDateTime.now();
            }
            
            var patterns = behavioralAnalysisService.detectAttentionPatterns(childId, startDate, endDate);
            return ResponseEntity.ok(patterns);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "progress-tracking-service",
            "timestamp", LocalDateTime.now().toString()
        ));
    }
}