package com.sdprojectgh.chatgptnpm

object BuilderScript {
    const val SCRIPT = """#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
BASE="${'HOME/storage/shared/Download/NpmBuilder"
SOURCE="$BASE/project"
WORK="$HOME/NpmBuilder/project"
STATUS="$BASE/status.txt"
LOG="$BASE/build.log"

echo RUNNING > "$STATUS"
: > "$LOG"

if [ ! -f "$SOURCE/package.json" ]; then
  echo "package.json not found in project folder" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Preparing project in Termux private storage..." | tee -a "$LOG"
rm -rf "$WORK"
mkdir -p "$WORK"
cp -a "$SOURCE/." "$WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}HOME/storage/shared/Download/NpmBuilder"
SOURCE="${'BASE/project"
WORK="$HOME/NpmBuilder/project"
STATUS="$BASE/status.txt"
LOG="$BASE/build.log"

echo RUNNING > "$STATUS"
: > "$LOG"

if [ ! -f "$SOURCE/package.json" ]; then
  echo "package.json not found in project folder" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Preparing project in Termux private storage..." | tee -a "$LOG"
rm -rf "$WORK"
mkdir -p "$WORK"
cp -a "$SOURCE/." "$WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}BASE/project"
WORK="${'HOME/NpmBuilder/project"
STATUS="$BASE/status.txt"
LOG="$BASE/build.log"

echo RUNNING > "$STATUS"
: > "$LOG"

if [ ! -f "$SOURCE/package.json" ]; then
  echo "package.json not found in project folder" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Preparing project in Termux private storage..." | tee -a "$LOG"
rm -rf "$WORK"
mkdir -p "$WORK"
cp -a "$SOURCE/." "$WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}HOME/NpmBuilder/project"
STATUS="${'BASE/status.txt"
LOG="$BASE/build.log"

echo RUNNING > "$STATUS"
: > "$LOG"

if [ ! -f "$SOURCE/package.json" ]; then
  echo "package.json not found in project folder" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Preparing project in Termux private storage..." | tee -a "$LOG"
rm -rf "$WORK"
mkdir -p "$WORK"
cp -a "$SOURCE/." "$WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}BASE/status.txt"
LOG="${'BASE/build.log"

echo RUNNING > "$STATUS"
: > "$LOG"

if [ ! -f "$SOURCE/package.json" ]; then
  echo "package.json not found in project folder" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Preparing project in Termux private storage..." | tee -a "$LOG"
rm -rf "$WORK"
mkdir -p "$WORK"
cp -a "$SOURCE/." "$WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}BASE/build.log"

echo RUNNING > "${'STATUS"
: > "$LOG"

if [ ! -f "$SOURCE/package.json" ]; then
  echo "package.json not found in project folder" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Preparing project in Termux private storage..." | tee -a "$LOG"
rm -rf "$WORK"
mkdir -p "$WORK"
cp -a "$SOURCE/." "$WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}STATUS"
: > "${'LOG"

if [ ! -f "$SOURCE/package.json" ]; then
  echo "package.json not found in project folder" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Preparing project in Termux private storage..." | tee -a "$LOG"
rm -rf "$WORK"
mkdir -p "$WORK"
cp -a "$SOURCE/." "$WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}LOG"

if [ ! -f "${'SOURCE/package.json" ]; then
  echo "package.json not found in project folder" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Preparing project in Termux private storage..." | tee -a "$LOG"
rm -rf "$WORK"
mkdir -p "$WORK"
cp -a "$SOURCE/." "$WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}SOURCE/package.json" ]; then
  echo "package.json not found in project folder" | tee -a "${'LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Preparing project in Termux private storage..." | tee -a "$LOG"
rm -rf "$WORK"
mkdir -p "$WORK"
cp -a "$SOURCE/." "$WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}LOG"
  echo FAILED > "${'STATUS"
  exit 1
fi

echo "Preparing project in Termux private storage..." | tee -a "$LOG"
rm -rf "$WORK"
mkdir -p "$WORK"
cp -a "$SOURCE/." "$WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}STATUS"
  exit 1
fi

echo "Preparing project in Termux private storage..." | tee -a "${'LOG"
rm -rf "$WORK"
mkdir -p "$WORK"
cp -a "$SOURCE/." "$WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}LOG"
rm -rf "${'WORK"
mkdir -p "$WORK"
cp -a "$SOURCE/." "$WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}WORK"
mkdir -p "${'WORK"
cp -a "$SOURCE/." "$WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}WORK"
cp -a "${'SOURCE/." "$WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}SOURCE/." "${'WORK/"
cd "$WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}WORK/"
cd "${'WORK"

echo "Installing dependencies..." | tee -a "$LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}WORK"

echo "Installing dependencies..." | tee -a "${'LOG"
npm install 2>&1 | tee -a "$LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}LOG"
npm install 2>&1 | tee -a "${'LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "$LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}LOG"

# On Android/Termux, some esbuild CLI invocations can mis-handle the
# platform binary. For the common server.ts build pattern, use esbuild's
# JavaScript API instead of its native CLI executable.
node --input-type=module <<'NODE'
import fs from 'node:fs';
const file = 'package.json';
const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
const build = pkg.scripts?.build || '';
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `
import { build } from 'esbuild';
await build({
  entryPoints: ['server.ts'],
  bundle: true,
  platform: 'node',
  format: 'cjs',
  packages: 'external',
  sourcemap: true,
  outfile: 'dist/server.cjs'
});
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/esbuild server\.ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync(file, JSON.stringify(pkg, null, 2));
}
NODE

echo "Running npm run build..." | tee -a "${'LOG"
npm run build 2>&1 | tee -a "$LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}LOG"
npm run build 2>&1 | tee -a "${'LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "$LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}LOG"

if [ ! -d dist ]; then
  echo "Build completed but dist/ was not found" | tee -a "${'LOG"
  echo FAILED > "$STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}LOG"
  echo FAILED > "${'STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "$LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..." | tee -a "${'LOG"
rm -rf "$SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}LOG"
rm -rf "${'SOURCE/dist"
cp -a "$WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}SOURCE/dist"
cp -a "${'WORK/dist" "$SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}WORK/dist" "${'SOURCE/dist"

echo SUCCESS > "$STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}SOURCE/dist"

echo SUCCESS > "${'STATUS"
echo "Build completed successfully." >> "$LOG"
"""
}
}STATUS"
echo "Build completed successfully." >> "${'LOG"
"""
}
}LOG"
"""
}
