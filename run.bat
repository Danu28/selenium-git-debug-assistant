@echo off
setlocal enabledelayedexpansion

set JAR=target\selenium-git-debug-assistant-0.1.0-SNAPSHOT.jar
set REPO=C:\Users\dhanu\AppData\Local\Temp\opencode\swing-trading-assistant

echo ========================================
echo  SELENIUM GIT DEBUG ASSISTANT - TEST RUN
echo ========================================
echo  Repo: %REPO%
echo  Comparing: main ^<->^ test/intentional-failures
echo.
echo  1) BreakoutStrategyTest
echo  2) IndicatorServiceTest
echo  3) ReportPreviewTest
echo.

choice /c 123 /m "Select test to analyze (1/2/3): "
if errorlevel 3 set METHOD=com.swingtrading.report.ReportPreviewTest.previewNoResults
if errorlevel 2 set METHOD=com.swingtrading.indicator.IndicatorServiceTest.shouldCalculateIndicatorsWithSufficientData
if errorlevel 1 set METHOD=com.swingtrading.strategy.BreakoutStrategyTest.shouldQualifyStockMeetingAllRules

echo.
echo Running analysis for: !METHOD!
echo ========================================
java -jar "%JAR%" -r "%REPO%" -p main -f test/intentional-failures -m !METHOD!

if errorlevel 1 echo Exit code: %errorlevel%
echo.
pause
