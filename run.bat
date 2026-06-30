@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

:: ============================================
::  SELENIUM GIT DEBUG ASSISTANT - TEAM TOOL
:: ============================================

title Selenium Git Debug Assistant

set WORKSPACE=%USERPROFILE%\.selenium-debug-workspace

:: --- Find or build JAR ---
set JAR=
for %%f in (target\selenium-git-debug-assistant-*.jar) do set JAR=%%f
if "!JAR!"=="" (
    echo [BUILD] JAR not found. Building project...
    call mvn package -DskipTests -q
    if errorlevel 1 (
        echo [ERROR] Build failed. Make sure Maven and JDK 17 are installed.
        pause
        exit /b 1
    )
    for %%f in (target\selenium-git-debug-assistant-*.jar) do set JAR=%%f
    echo [BUILD] Done.
)
echo.

:: --- Welcome ---
cls
echo ============================================================
echo   SELENIUM GIT DEBUG ASSISTANT
echo   Traces test failures to suspicious code changes
echo ============================================================
echo.

:: --- Step 1: Repo ---
echo STEP 1: Repository
echo --------------------------
echo Enter a Git repo URL to clone, or a local folder path.
echo.
set REPO=
set /p REPO="Repo URL or path: "
if "!REPO!"=="" (
    echo [ERROR] Repo is required.
    pause
    exit /b 1
)

:: Detect if URL or local path
echo !REPO! | find "://" >nul
if !errorlevel! equ 0 (
    :: It's a URL - clone to workspace
    set REPO_URL=!REPO!
    for /f "tokens=*" %%a in ('echo !REPO_URL!') do set "REPO_NAME=%%~nxa"
    if "!REPO_NAME!"=="" set REPO_NAME=repo
    set REPO_NAME=!REPO_NAME:.git=!
    set LOCAL_PATH=!WORKSPACE!\!REPO_NAME!

    if exist "!LOCAL_PATH!" (
        echo [INFO] Already cloned. Pulling latest...
        cd /d "!LOCAL_PATH!"
        :: Stash local changes
        git stash push -m "selenium-debug-stash" 2>nul
        git pull --ff-only 2>nul
        echo [INFO] Pull complete.
        cd /d "%~dp0"
    ) else (
        echo [INFO] Cloning into !LOCAL_PATH! ...
        if not exist "!WORKSPACE!" mkdir "!WORKSPACE!"
        git clone --quiet "!REPO_URL!" "!LOCAL_PATH!"
        if errorlevel 1 (
            echo [ERROR] Clone failed. Check URL and network.
            pause
            exit /b 1
        )
        echo [INFO] Clone complete.
    )
    set REPO=!LOCAL_PATH!
) else (
    :: It's a local path - validate
    if not exist "!REPO!\.git" (
        echo [ERROR] Not a Git repository: !REPO!
        pause
        exit /b 1
    )
    echo [INFO] Using local repo: !REPO!
)
echo.

:: --- Step 2: Branches ---
echo STEP 2: Branches
echo --------------------------
set /p PASSING="Passing branch [main]: "
if "!PASSING!"=="" set PASSING=main
set /p FAILING="Failing branch: "
if "!FAILING!"=="" (
    echo [ERROR] Failing branch is required.
    pause
    exit /b 1
)
echo.

:: --- Step 3: Method ---
echo STEP 3: Breaking Test Method
echo --------------------------
echo Example: com.example.LoginTest.testLogin
echo.
set METHOD=
set /p METHOD="Fully qualified method name: "
if "!METHOD!"=="" (
    echo [ERROR] Method is required.
    pause
    exit /b 1
)
echo.

:: --- Confirm ---
cls
echo ============================================================
echo   RUNNING ANALYSIS
echo ============================================================
echo  Repo : !REPO!
echo  From : !PASSING!
echo  To   : !FAILING!
echo  Test : !METHOD!
echo ============================================================
echo.

:: --- Run ---
java -jar "%JAR%" -r "!REPO!" -p "!PASSING!" -f "!FAILING!" -m "!METHOD!"
set EXIT_CODE=!errorlevel!

echo.
if !EXIT_CODE! equ 0 (
    echo [RESULT] Changes found. Review the report above.
) else if !EXIT_CODE! equ 1 (
    echo [RESULT] No changes detected. Check if the method name is correct.
) else (
    echo [RESULT] Error encountered. See details above.
)
echo.
pause
