package com.seleniumgitdebugassistant.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.seleniumgitdebugassistant.model.AnalysisResult;
import com.seleniumgitdebugassistant.model.ChangedMethod;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReportGeneratorTest {

    private ReportGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new ReportGenerator();
    }

    @Test
    void scoreIsZeroWhenNoChanges() {
        AnalysisResult result = AnalysisResult.noChanges("com.example.Test.method");

        int score = generator.calculateConfidence(result);

        assertEquals(0, score);
    }

    @Test
    void scoreIsNinetyWhenBreakingMethodChanged() {
        AnalysisResult result = new AnalysisResult("com.example.Test.method", true, "", "", List.of());

        int score = generator.calculateConfidence(result);

        assertEquals(90, score);
    }

    @Test
    void scoreIsSeventyWhenCallGraphMethodChanged() {
        ChangedMethod changed = new ChangedMethod(
                "com.example.Test", "helper", "src/Test.java", "old body", "new body");
        AnalysisResult result = new AnalysisResult("com.example.Test.method", false, "", "", List.of(changed));

        int score = generator.calculateConfidence(result);

        assertEquals(75, score);
    }

    @Test
    void scoreIsNinetyFiveWhenBothChanged() {
        ChangedMethod changed = new ChangedMethod(
                "com.example.Test", "helper", "src/Test.java", "old body", "new body");
        AnalysisResult result = new AnalysisResult("com.example.Test.method", true, "", "", List.of(changed));

        int score = generator.calculateConfidence(result);

        assertEquals(95, score);
    }

    @Test
    void reportContainsBreakingMethod() {
        AnalysisResult result = AnalysisResult.noChanges("com.example.Test.method");

        String report = generator.generateReport(result);

        assertTrue(report.contains("com.example.Test.method"));
        assertTrue(report.contains("SELENIUM GIT DEBUG ASSISTANT"));
    }

    @Test
    void reportContainsChangedMethods() {
        ChangedMethod changed = new ChangedMethod(
                "com.example.Test", "helper", "src/Test.java", "old body", "new body");
        AnalysisResult result = new AnalysisResult("com.example.Test.method", false, "", "", List.of(changed));

        String report = generator.generateReport(result);

        assertTrue(report.contains("[CHANGED]"));
        assertTrue(report.contains("com.example.Test.helper"));
        assertTrue(report.contains("src/Test.java"));
    }

    @Test
    void labelIsNoneForZeroScore() {
        assertEquals("NONE", generator.confidenceLabel(0));
    }

    @Test
    void labelIsVeryHighForNinetyScore() {
        assertEquals("VERY HIGH", generator.confidenceLabel(90));
    }
}
