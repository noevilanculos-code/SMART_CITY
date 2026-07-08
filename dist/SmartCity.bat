@echo off
setlocal
cd /d "%~dp0"
java --module-path "lib" --add-modules javafx.controls,javafx.fxml,javafx.graphics -jar smartcity.jar
if errorlevel 1 pause
