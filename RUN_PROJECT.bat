@echo off
title Campus SmartCanteen Management System
cls
echo ===================================================================
echo             CAMPUS SMARTCANTEEN MANAGEMENT SYSTEM
echo ===================================================================
echo.
echo  [1/2] Moving to project directory...
cd /d "%~dp0restaurant system source code"

echo  [2/2] Launching Java Application via Maven...
echo.
call mvn exec:java

if %errorlevel% neq 0 (
    echo.
    echo ===================================================================
    echo  [NOTE] If it failed, please make sure MySQL is running in XAMPP!
    echo ===================================================================
    pause
)
