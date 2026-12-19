package com.sdprojectgh.chatgptnpm

object BuilderScript {
    const val SCRIPT = """#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
BASE="${'HOME/storage/shared/Download/NpmBuilder"
SOURCE="@@DOLLAR@@BASE/project"
WORK="@@DOLLAR@@HOME/NpmBuilder/project"
STATUS="@@DOLLAR@@BASE/status.txt"
LOG="@@DOLLAR@@BASE/build.log"

echo RUNNING > "@@DOLLAR@@STATUS"
: > "@@DOLLAR@@LOG"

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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}HOME/storage/shared/Download/NpmBuilder"
SOURCE="${'BASE/project"
WORK="@@DOLLAR@@HOME/NpmBuilder/project"
STATUS="@@DOLLAR@@BASE/status.txt"
LOG="@@DOLLAR@@BASE/build.log"

echo RUNNING > "@@DOLLAR@@STATUS"
: > "@@DOLLAR@@LOG"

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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}BASE/project"
WORK="${'HOME/NpmBuilder/project"
STATUS="@@DOLLAR@@BASE/status.txt"
LOG="@@DOLLAR@@BASE/build.log"

echo RUNNING > "@@DOLLAR@@STATUS"
: > "@@DOLLAR@@LOG"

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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}HOME/NpmBuilder/project"
STATUS="${'BASE/status.txt"
LOG="@@DOLLAR@@BASE/build.log"

echo RUNNING > "@@DOLLAR@@STATUS"
: > "@@DOLLAR@@LOG"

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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}BASE/status.txt"
LOG="${'BASE/build.log"

echo RUNNING > "@@DOLLAR@@STATUS"
: > "@@DOLLAR@@LOG"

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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}BASE/build.log"

echo RUNNING > "${'STATUS"
: > "@@DOLLAR@@LOG"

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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}STATUS"
: > "${'LOG"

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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}LOG"

if [ ! -f "${'SOURCE/package.json" ]; then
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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}SOURCE/package.json" ]; then
  echo "package.json not found in project folder" | tee -a "${'LOG"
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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}LOG"
  echo FAILED > "${'STATUS"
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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}STATUS"
  exit 1
fi

echo "Preparing project in Termux private storage..." | tee -a "${'LOG"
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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}LOG"
rm -rf "${'WORK"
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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}WORK"
mkdir -p "${'WORK"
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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}WORK"
cp -a "${'SOURCE/." "@@DOLLAR@@WORK/"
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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}SOURCE/." "${'WORK/"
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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}WORK/"
cd "${'WORK"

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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}WORK"

echo "Installing dependencies..." | tee -a "${'LOG"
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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}LOG"
npm install 2>&1 | tee -a "${'LOG"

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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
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
"""
}}LOG"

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
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "${'LOG"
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
"""
}}LOG"
npm run build 2>&1 | tee -a "${'LOG"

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
"""
}}LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "${'LOG"
  echo FAILED > "@@DOLLAR@@STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "@@DOLLAR@@LOG"
rm -rf "@@DOLLAR@@SOURCE/dist"
cp -a "@@DOLLAR@@WORK/dist" "@@DOLLAR@@SOURCE/dist"

echo SUCCESS > "@@DOLLAR@@STATUS"
echo "Build completed successfully." >> "@@DOLLAR@@LOG"
"""
}}LOG"
  echo FAILED > "${'STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "@@DOLLAR@@LOG"
rm -rf "@@DOLLAR@@SOURCE/dist"
cp -a "@@DOLLAR@@WORK/dist" "@@DOLLAR@@SOURCE/dist"

echo SUCCESS > "@@DOLLAR@@STATUS"
echo "Build completed successfully." >> "@@DOLLAR@@LOG"
"""
}}STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "${'LOG"
rm -rf "@@DOLLAR@@SOURCE/dist"
cp -a "@@DOLLAR@@WORK/dist" "@@DOLLAR@@SOURCE/dist"

echo SUCCESS > "@@DOLLAR@@STATUS"
echo "Build completed successfully." >> "@@DOLLAR@@LOG"
"""
}}LOG"
rm -rf "${'SOURCE/dist"
cp -a "@@DOLLAR@@WORK/dist" "@@DOLLAR@@SOURCE/dist"

echo SUCCESS > "@@DOLLAR@@STATUS"
echo "Build completed successfully." >> "@@DOLLAR@@LOG"
"""
}}SOURCE/dist"
cp -a "${'WORK/dist" "@@DOLLAR@@SOURCE/dist"

echo SUCCESS > "@@DOLLAR@@STATUS"
echo "Build completed successfully." >> "@@DOLLAR@@LOG"
"""
}}WORK/dist" "${'SOURCE/dist"

echo SUCCESS > "@@DOLLAR@@STATUS"
echo "Build completed successfully." >> "@@DOLLAR@@LOG"
"""
}}SOURCE/dist"

echo SUCCESS > "${'STATUS"
echo "Build completed successfully." >> "@@DOLLAR@@LOG"
"""
}}STATUS"
echo "Build completed successfully." >> "${'LOG"
"""
}}LOG"
"""
}
