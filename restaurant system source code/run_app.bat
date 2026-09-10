@echo off
title Campus SmartCanteen Management System
cls
echo ===================================================================
echo             CAMPUS SMARTCANTEEN MANAGEMENT SYSTEM
echo ===================================================================
echo.
echo  Launching Java Application via Maven...
echo.
cd /d "%~dp0"
call mvn exec:java

if %errorlevel% neq 0 (
    echo.
    echo ===================================================================
    echo  [NOTE] If it failed, please make sure MySQL is running in XAMPP!
    echo ===================================================================
    pause
)
