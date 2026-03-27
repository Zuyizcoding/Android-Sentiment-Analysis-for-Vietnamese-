@echo off
echo ============================================
echo  Vietnamese Sentiment Analysis - Flask API
echo ============================================
echo.
echo [1/2] Installing dependencies...
pip install -r requirements.txt
echo.
echo [2/2] Starting Flask server on http://0.0.0.0:5000 ...
echo       Android Emulator can reach it at: http://10.0.2.2:5000
echo.
python app.py
pause
