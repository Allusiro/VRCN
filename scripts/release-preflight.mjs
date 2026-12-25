#!/usr/bin/env node
// Local release preflight: version consistency, release notes and plain-text GitHub body validation.
import fs from 'node:fs';
import path from 'node:path';
import crypto from 'node:crypto';
import { execFileSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';
import { convertMarkdownToPlain, validatePlainReleaseBody, DEFAULT_MAX_CHARS } from './release-notes-plain.mjs';

export function runPreflight(root, version, { maxChars = DEFAULT_MAX_CHARS, apk = null } = {}) {
  const errors = [];
  if (!/^\d+\.\d+\.\d+$/.test(version)) errors.push(`invalid version format: ${version}`);

  const catalogPath = path.join(root, 'gradle', 'libs.versions.toml');
  const catalog = fs.readFileSync(catalogPath, 'utf8');
  const catalogVersion = /^app-version\s*=\s*"([^"]+)"/m.exec(catalog)?.[1];
  const catalogCode = /^app-code\s*=\s*"([^"]+)"/m.exec(catalog)?.[1];
  if (catalogVersion !== version) errors.push(`libs.versions.toml app-version=${catalogVersion}, expected ${version}`);
  if (!/^\d+$/.test(catalogCode ?? '') || Number(catalogCode) < 1) errors.push(`libs.versions.toml app-code is invalid: ${catalogCode}`);

  const appConstPath = path.join(root, 'composeApp', 'src', 'commonMain', 'kotlin', 'core', 'shared', 'AppConst.kt');
  const appConst = fs.readFileSync(appConstPath, 'utf8');
  const runtimeVersion = /const val APP_VERSION\s*=\s*"([^"]+)"/.exec(appConst)?.[1];
  if (runtimeVersion !== version) errors.push(`AppConst.APP_VERSION=${runtimeVersion}, expected ${version}`);

  const noteFiles = [`${version}.md`, `${version}_ZH.md`, `${version}_JP.md`];
  for (const name of noteFiles) {
    const file = path.join(root, 'docs', 'releases', name);
    if (!fs.existsSync(file) || !fs.readFileSync(file, 'utf8').trim()) errors.push(`missing or empty docs/releases/${name}`);
  }

  let plainBody = null;
  const zhPath = path.join(root, 'docs', 'releases', `${version}_ZH.md`);
  if (fs.existsSync(zhPath)) {
    plainBody = convertMarkdownToPlain(fs.readFileSync(zhPath, 'utf8'), maxChars);
    errors.push(...validatePlainReleaseBody(plainBody, maxChars).map(error => `2.0.x_ZH plain body: ${error}`));
  }

  let apkInfo = null;
  if (apk) {
    if (!fs.existsSync(apk) || fs.statSync(apk).size === 0) {
      errors.push(`APK missing or empty: ${apk}`);
    } else {
      const bytes = fs.readFileSync(apk);
      apkInfo = { path: apk, size: bytes.length, sha256: crypto.createHash('sha256').update(bytes).digest('hex') };
    }
  }

  const git = (args) => {
    try {
      return execFileSync('git', args, { cwd: root, encoding: 'utf8', stdio: ['ignore', 'pipe', 'ignore'] }).trim();
    } catch {
      return null;
    }
  };

  return {
    version,
    versionCode: catalogCode,
    sha: git(['rev-parse', 'HEAD']),
    dirty: Boolean(git(['status', '--porcelain'])),
    tag: git(['tag', '--points-at', 'HEAD']),
    plainBody,
    apkInfo,
    errors,
  };
}

function main(argv) {
  const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
  let version = null;
  let maxChars = DEFAULT_MAX_CHARS;
  let apk = null;
  let bodyOut = null;
  for (let i = 0; i < argv.length; i++) {
    const arg = argv[i];
    if (arg === '--version') version = argv[++i];
    else if (arg === '--max') maxChars = Number(argv[++i]);
    else if (arg === '--apk') apk = path.resolve(argv[++i]);
    else if (arg === '--body-out') bodyOut = path.resolve(argv[++i]);
    else throw new Error(`Unknown argument: ${arg}`);
  }
  if (!version) {
    const catalog = fs.readFileSync(path.join(root, 'gradle', 'libs.versions.toml'), 'utf8');
    version = /^app-version\s*=\s*"([^"]+)"/m.exec(catalog)?.[1];
  }
  const result = runPreflight(root, version, { maxChars, apk });
  if (bodyOut && result.plainBody) {
    fs.writeFileSync(bodyOut, result.plainBody, 'utf8');
    console.log(`PLAIN_BODY_WRITTEN: ${bodyOut}`);
  }
  console.log(`VERSION: ${result.version} (code ${result.versionCode})`);
  console.log(`GIT: ${result.sha ?? 'unknown'} dirty=${result.dirty} tag=${result.tag ?? '-'}`);
  if (result.plainBody) {
    const lines = result.plainBody.trimEnd().split('\n');
    const maxLine = Math.max(...lines.map(line => [...line].length));
    console.log(`PLAIN_BODY: ${lines.length} lines, max ${maxLine} chars, stars=${result.plainBody.includes('*')}, hashes=${result.plainBody.includes('#')}`);
  }
  if (result.apkInfo) console.log(`APK: ${result.apkInfo.size} bytes sha256=${result.apkInfo.sha256}`);
  if (result.errors.length) {
    for (const error of result.errors) console.error(`PREFLIGHT FAIL: ${error}`);
    process.exitCode = 1;
  } else {
    console.log('PREFLIGHT OK');
  }
}

if (process.argv[1] && import.meta.url.endsWith(path.basename(process.argv[1]))) {
  try {
    main(process.argv.slice(2));
  } catch (error) {
    console.error(error.message);
    process.exitCode = 1;
  }
}