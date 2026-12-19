package com.sdprojectgh.chatgptnpm
object BuilderScript {
 const val SCRIPT = """#!/data/data/com.termux/files/usr/bin/bash
set -u
BASE="$HOME/storage/shared/Download/NpmBuilder"
PROJECT="$BASE/project"
STATUS="$BASE/status.txt"
LOG="$BASE/build.log"
echo RUNNING > "$STATUS"
: > "$LOG"
cd "$PROJECT" || { echo "Cannot open project folder" >> "$LOG"; echo FAILED > "$STATUS"; exit 1; }
if [ ! -f package.json ]; then echo "package.json not found in project root" >> "$LOG"; echo FAILED > "$STATUS"; exit 1; fi
echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"
if [ ${PIPESTATUS[0]} -ne 0 ]; then echo FAILED > "$STATUS"; exit 1; fi
echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"
if [ ${PIPESTATUS[0]} -ne 0 ]; then echo FAILED > "$STATUS"; exit 1; fi
if [ ! -d dist ]; then echo "Build completed but dist/ was not found" | tee -a "$LOG"; echo FAILED > "$STATUS"; exit 1; fi
echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
