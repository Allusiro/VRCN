import assert from 'node:assert/strict';
import test from 'node:test';
import { convertMarkdownToPlain, validatePlainReleaseBody } from '../release-notes-plain.mjs';

test('strips Markdown markers and wraps to short plain-text lines', () => {
  const markdown = `# VRCN 2.0.4 更新说明

**语言**：[English](2.0.4.md) · [中文](2.0.4_ZH.md) · [日本語](2.0.4_JP.md)

## 修复

- 修复离线对账在登录首轮刷新时的竞态问题，确保上线后不会漏掉补记。
- 更新公告弹窗会自动换行，同时不再显示 Markdown 的星号符号。
`;
  const plain = convertMarkdownToPlain(markdown, 20);
  const errors = validatePlainReleaseBody(plain, 20);
  assert.deepEqual(errors, []);
  assert.equal(plain.includes('*'), false);
  assert.equal(plain.includes('#'), false);
  assert.equal(plain.includes('`'), false);
  assert.equal(plain.includes('[English](2.0.4.md)'), false);
  assert.ok(plain.includes('English'));
  assert.ok(plain.includes('中文'));
  assert.ok(plain.includes('日本語'));
  assert.ok(plain.includes('· 修复离线对账'));
  for (const line of plain.trimEnd().split('\n')) {
    assert.ok([...line].length <= 20, `line too long: ${line}`);
  }
});

test('rejects forbidden Markdown symbols and overlong lines', () => {
  assert.ok(validatePlainReleaseBody('**粗体**', 20).some(error => error.includes('asterisk')));
  assert.ok(validatePlainReleaseBody('# 标题', 20).some(error => error.includes('hash')));
  assert.ok(validatePlainReleaseBody('使用 `code`', 20).some(error => error.includes('backtick')));
  assert.ok(validatePlainReleaseBody('- 列表', 20).some(error => error.includes('bullet')));
  assert.ok(validatePlainReleaseBody('这一行超过了限定的最大字符数限制', 10).some(error => error.includes('characters')));
  assert.deepEqual(validatePlainReleaseBody('', 20), ['release body is empty']);
});

test('preserves numbered lists and avoids breaking ASCII words when possible', () => {
  const plain = convertMarkdownToPlain('1. 修复 VRCN 2.0.4 更新公告显示问题\n', 20);
  assert.deepEqual(validatePlainReleaseBody(plain, 20), []);
  assert.ok(plain.startsWith('1. 修复'));
  assert.ok(plain.includes('VRCN'));
});