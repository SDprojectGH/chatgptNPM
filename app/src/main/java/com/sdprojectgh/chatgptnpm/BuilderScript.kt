package com.sdprojectgh.chatgptnpm

object BuilderScript {
    val SCRIPT = """#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
BASE="/storage/emulated/0/Download/NpmBuilder"
SOURCE="@@DOLLAR@@BASE/project"
WORK="@@DOLLAR@@HOME/NpmBuilder/project"
STATUS="@@DOLLAR@@BASE/status.txt"
LOG="@@DOLLAR@@BASE/build.log"

echo RUNNING > "@@DOLLAR@@STATUS"
: > "@@DOLLAR@@LOG"
trap 'echo FAILED > "@@DOLLAR@@STATUS"; echo "Build script stopped at line @@DOLLAR@@LINENO" >> "@@DOLLAR@@LOG"' ERR
exec >> "@@DOLLAR@@LOG" 2>&1
if [ ! -f "@@DOLLAR@@SOURCE/package.json" ]; then
  echo "package.json not found in project folder" | tee -a "@@DOLLAR@@LOG"
  echo FAILED > "@@DOLLAR@@STATUS"
  exit 1
fi
echo "Preparing project in Termux private storage..." | tee -a "@@DOLLAR@@LOG"
rm -rf "@@DOLLAR@@WORK"
mkdir -p "@@DOLLAR@@WORK"
cp -a "@@DOLLAR@@SOURCE/." "@@DOLLAR@@WORK/"
cd "@@DOLLAR@@WORK"
echo "Installing dependencies..." | tee -a "@@DOLLAR@@LOG"
npm install 2>&1 | tee -a "@@DOLLAR@@LOG"
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `import { build } from 'esbuild';
await build({ entryPoints: ['server.ts'], bundle: true, platform: 'node', format: 'cjs', packages: 'external', sourcemap: true, outfile: 'dist/server.cjs' });
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server[.]ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE
echo "Running npm run build..." | tee -a "@@DOLLAR@@LOG"
npm run build 2>&1 | tee -a "@@DOLLAR@@LOG"
if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "@@DOLLAR@@LOG"
  echo FAILED > "@@DOLLAR@@STATUS"
  exit 1
fi
echo "Copying dist back to shared storage..." | tee -a "@@DOLLAR@@LOG"
rm -rf "@@DOLLAR@@SOURCE/dist"
cp -a "@@DOLLAR@@WORK/dist" "@@DOLLAR@@SOURCE/dist"
echo SUCCESS > "@@DOLLAR@@STATUS"
echo "Build completed successfully." >> "@@DOLLAR@@LOG"
""".replace("@@DOLLAR@@", 36.toChar().toString())
}
