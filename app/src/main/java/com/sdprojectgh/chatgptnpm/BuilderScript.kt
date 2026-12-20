package com.sdprojectgh.chatgptnpm

object BuilderScript {
    val SCRIPT = """#!/data/data/com.termux/files/usr/bin/bash
set -Eeuo pipefail
BASE="/storage/emulated/0/Download/NpmBuilder"
SOURCE="@@DOLLAR@@BASE/project"
WORK="@@DOLLAR@@HOME/NpmBuilder/project"
STATUS="@@DOLLAR@@BASE/status.txt"
LOG="@@DOLLAR@@BASE/build.log"

mkdir -p "@@DOLLAR@@(dirname "@@DOLLAR@@WORK")"
echo RUNNING > "@@DOLLAR@@STATUS"
: > "@@DOLLAR@@LOG"
trap 'code=@@DOLLAR@@?; echo FAILED > "@@DOLLAR@@STATUS"; echo "Build script failed (exit @@DOLLAR@@code) at line @@DOLLAR@@LINENO" >> "@@DOLLAR@@LOG"; exit "@@DOLLAR@@code"' ERR
exec >> "@@DOLLAR@@LOG" 2>&1

echo "=== NPM Builder ==="
echo "Node: @@DOLLAR@@(node --version)"
echo "npm: @@DOLLAR@@(npm --version)"
if [ ! -f "@@DOLLAR@@SOURCE/package.json" ]; then
  echo "ERROR: package.json not found: @@DOLLAR@@SOURCE"
  echo FAILED > "@@DOLLAR@@STATUS"
  exit 1
fi

echo "Preparing a clean project copy in Termux private storage..."
if [ -d "@@DOLLAR@@WORK" ]; then
  chmod -R u+rwX "@@DOLLAR@@WORK" 2>/dev/null || true
  rm -rf "@@DOLLAR@@WORK"
fi
mkdir -p "@@DOLLAR@@WORK"
# Do not copy node_modules from shared storage; native symlinks there can fail.
find "@@DOLLAR@@SOURCE" -mindepth 1 -maxdepth 1 ! -name node_modules -exec cp -a {} "@@DOLLAR@@WORK/" \;
cd "@@DOLLAR@@WORK"

echo "Checking package scripts and dependencies..."
node --input-type=module <<'NODE'
import fs from 'node:fs';
const pkg = JSON.parse(fs.readFileSync('package.json', 'utf8'));
if (!pkg.scripts?.build) throw new Error('package.json has no scripts.build command');
const deps = { ...(pkg.dependencies || {}), ...(pkg.devDependencies || {}) };
if (!deps.vite && !deps['@vitejs/cli']) console.log('NOTE: vite is not declared directly; build script may use another tool.');
const build = pkg.scripts.build;
if (build.includes('esbuild server.ts')) {
  fs.writeFileSync('.npm-builder-esbuild.mjs', `import { build } from 'esbuild';
await build({ entryPoints: ['server.ts'], bundle: true, platform: 'node', format: 'cjs', packages: 'external', sourcemap: true, outfile: 'dist/server.cjs' });
console.log('Server bundle built with esbuild JavaScript API.');
`);
  pkg.scripts.build = build.replace(/(^|&&\\s*)vite\\s+build/, '$1node ./node_modules/vite/bin/vite.js build').replace(/esbuild server[.]ts[^&|;]*/, 'node .npm-builder-esbuild.mjs');
  fs.writeFileSync('package.json', JSON.stringify(pkg, null, 2));
}
NODE

echo "Installing dependencies (including devDependencies)..."
npm install --include=dev --no-audit --no-fund

echo "Verifying local build tools..."
if [ -x node_modules/.bin/vite ]; then
  echo "Vite executable found."
elif node -e "require.resolve('vite/bin/vite.js')" >/dev/null 2>&1; then
  echo "Vite package found; restoring executable shim."
  mkdir -p node_modules/.bin
  printf '#!/data/data/com.termux/files/usr/bin/sh\nexec node ../vite/bin/vite.js "@@DOLLAR@@@"\n' > node_modules/.bin/vite
  chmod +x node_modules/.bin/vite
else
  echo "ERROR: Vite is not installed after npm install. Check package.json and npm install output."
  echo "Installed packages:"
  npm ls vite --depth=0 || true
  echo FAILED > "@@DOLLAR@@STATUS"
  exit 1
fi

echo "Running npm run build..."
PATH="@@DOLLAR@@WORK/node_modules/.bin:@@DOLLAR@@PATH" npm run build

if [ ! -d dist ] || [ -z "@@DOLLAR@@(find dist -type f -print -quit)" ]; then
  echo "ERROR: Build finished but dist/ is missing or empty."
  echo FAILED > "@@DOLLAR@@STATUS"
  exit 1
fi

echo "Copying dist back to shared storage..."
mkdir -p "@@DOLLAR@@SOURCE"
rm -rf "@@DOLLAR@@SOURCE/dist"
cp -a "@@DOLLAR@@WORK/dist" "@@DOLLAR@@SOURCE/dist"
echo SUCCESS > "@@DOLLAR@@STATUS"
echo "BUILD SUCCESS"
""".replace("@@DOLLAR@@", 36.toChar().toString())
}
