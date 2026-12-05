@echo off
cd /d %~dp0
if exist out rmdir /s /q out
mkdir out
dir /s /b src\main\java\*.java > sources.txt
javac -d out @sources.txt
if "%1"=="" (java -cp out com.sd.AllDemos) else (java -cp out %1)
