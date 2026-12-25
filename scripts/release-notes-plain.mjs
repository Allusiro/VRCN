#!/usr/bin/env node
// Convert a release-notes Markdown document into the plain-text short-line body used by GitHub Releases.
// The in-app updater shows the raw release body; older clients cannot wrap long lines and display Markdown markers literally.
import fs from 'node:fs';
import { fileURLToPath } from 'node:url';

export const DEFAULT_MAX_CHARS = 20;

const FORBIDDEN_PATTERNS = [
  { pattern: /\*/, label: 'asterisk (*)' },
  { pattern: /#/, label: 'hash (#)' },
  { pattern: /`/, label: 'backtick (`)' },
  { pattern: /\[[^\]]*\]\([^)]*\)/, label: 'Markdown link' },
  { pattern: /^\s*[-+]\s+/m, label: 'Markdown bullet (-/+ at line start)' },
  { pattern: /\t/, label: 'tab character' },
];

function stripInlineMarkdown(text) {
  return text
    .replace(/!\[([^\]]*)\]\([^)]*\)/g, '$1')
    .replace(/\[([^\]]+)\]\([^)]*\)/g, '$1')
    .replace(/<([^>]+)>/g, '$1')
    .replace(/\*\*([^*]+)\*\*/g, '$1')
    .replace(/__([^_]+)__/g, '$1')
    .replace(/~~([^~]+)~~/g, '$1')
    .replace(/`([^`]+)`/g, '$1')
    .replace(/\*([^*]+)\*/g, '$1')
    .replace(/\s+/g, ' ')
    .trim();
}

function isAsciiWordChar(ch) {
  return /[A-Za-z0-9_.\/:-]/.test(ch);
}

function wrapLine(line, maxChars) {
  if ([...line].length <= maxChars) return [line];
  const chars = [...line];
  const lines = [];
  let start = 0;
  while (start < chars.length) {
    while (start < chars.length && chars[start] === ' ') start++;
    if (start >= chars.length) break;
    let end = Math.min(start + maxChars, chars.length);
    if (end < chars.length) {
      const window = chars.slice(start, end);
      const lastSpace = Math.max(window.lastIndexOf(' '), window.lastIndexOf('·'));
      const lastPunctuation = Math.max(...['，', '。', '；', '：', '、', '！', '？', ',', '.', ';', ':', '!', '?', ')', '）', '】', '」']
        .map(mark => window.lastIndexOf(mark)));
      if (lastSpace >= Math.floor(maxChars / 2)) {
        end = start + lastSpace + 1;
      } else if (lastPunctuation >= Math.floor(maxChars / 2)) {
        end = start + lastPunctuation + 1;
      } else if (isAsciiWordChar(chars[end - 1]) && isAsciiWordChar(chars[end])) {
        if (lastSpace >= Math.floor(maxChars / 2)) end = start + lastSpace;
      }
    }
    lines.push(chars.slice(start, end).join('').trimEnd());
    start = end;
  }
  return lines;
}

/** Convert Markdown release notes to plain text with each line at most maxChars code points. */
export function convertMarkdownToPlain(markdown, maxChars = DEFAULT_MAX_CHARS) {
  if (!Number.isInteger(maxChars) || maxChars < 8) throw new Error('maxChars must be an integer >= 8');
  const out = [];
  for (const rawLine of markdown.replace(/\r\n/g, '\n').split('\n')) {
    let line = rawLine.trim();
    if (!line) {
      if (out.length && out[out.length - 1] !== '') out.push('');
      continue;
    }
    if (/^(-{3,}|\*{3,}|_{3,})$/.test(line)) continue;
    if (/^\|?\s*:?-{2,}:?\s*(\|\s*:?-{2,}:?\s*)+\|?$/.test(line)) continue;
    if (line.startsWith('|') && line.endsWith('|')) {
      line = line.slice(1, -1).split('|').map(cell => stripInlineMarkdown(cell)).filter(Boolean).join(' · ');
    } else {
      line = line.replace(/^#{1,6}\s+/, '').replace(/^>\s?/, '');
      const bullet = /^[-+*]\s+(.*)$/.exec(line);
      if (bullet) line = `· ${bullet[1]}`;
      line = stripInlineMarkdown(line);
    }
    if (!line) continue;
    for (const wrapped of wrapLine(line, maxChars)) out.push(wrapped);
  }
  while (out.length && out[out.length - 1] === '') out.pop();
  return out.join('\n') + '\n';
}

/** Validate the final release body. Returns a list of human-readable problems (empty means valid). */
export function validatePlainReleaseBody(body, maxChars = DEFAULT_MAX_CHARS) {
  const errors = [];
  if (!body || !body.trim()) return ['release body is empty'];
  const normalized = body.replace(/\r\n/g, '\n');
  for (const { pattern, label } of FORBIDDEN_PATTERNS) {
    if (pattern.test(normalized)) errors.push(`contains forbidden ${label}`);
  }
  normalized.split('\n').forEach((line, index) => {
    if ([...line].length > maxChars) {
      errors.push(`line ${index + 1} has ${[...line].length} characters (max ${maxChars}): ${line}`);
    }
  });
  return errors;
}

function main(argv) {
  let input = null;
  let output = null;
  let check = null;
  let maxChars = DEFAULT_MAX_CHARS;
  for (let i = 0; i < argv.length; i++) {
    const arg = argv[i];
    if (arg === '--input') input = argv[++i];
    else if (arg === '--output') output = argv[++i];
    else if (arg === '--check') check = argv[++i];
    else if (arg === '--max') maxChars = Number(argv[++i]);
    else throw new Error(`Unknown argument: ${arg}`);
  }
  if (check) {
    const body = fs.readFileSync(check, 'utf8');
    const errors = validatePlainReleaseBody(body, maxChars);
    if (errors.length) {
      for (const error of errors) console.error(`INVALID: ${error}`);
      process.exitCode = 1;
      return;
    }
    const lines = body.replace(/\r\n/g, '\n').trimEnd().split('\n');
    const maxLine = Math.max(...lines.map(line => [...line].length));
    console.log(`OK: ${check} (${lines.length} lines, max ${maxLine} chars)`);
    return;
  }
  if (!input) throw new Error('Usage: --input <markdown> --output <plain> | --check <plain>');
  const plain = convertMarkdownToPlain(fs.readFileSync(input, 'utf8'), maxChars);
  const errors = validatePlainReleaseBody(plain, maxChars);
  if (errors.length) {
    for (const error of errors) console.error(`INVALID: ${error}`);
    process.exitCode = 1;
    return;
  }
  if (output) fs.writeFileSync(output, plain, 'utf8');
  else process.stdout.write(plain);
  const lines = plain.trimEnd().split('\n');
  const maxLine = Math.max(...lines.map(line => [...line].length));
  console.log(`OK: ${input} -> ${output ?? 'stdout'} (${lines.length} lines, max ${maxLine} chars)`);
}

if (process.argv[1] && fileURLToPath(import.meta.url) === process.argv[1]) {
  try {
    main(process.argv.slice(2));
  } catch (error) {
    console.error(error.message);
    process.exitCode = 1;
  }
}