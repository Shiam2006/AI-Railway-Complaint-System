@echo off
:: Batch Script to enable http://railwaycomplaint:5500
net session >nul 2>&1
if %errorLevel% == 0 (
    echo 127.0.0.1 railwaycomplaint >> C:\Windows\System32\drivers\etc\hosts
    echo SUCCESS: Domain railwaycomplaint mapped to 127.0.0.1!
    echo You can now open http://railwaycomplaint:5500/index.html in your browser.
    pause
) else (
    echo Requesting Administrative Privileges...
    powershell -Command "Start-Process '%~f0' -Verb RunAs"
)
