#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
合并后的静态校验（本机没有 JDK/Android SDK，无法真正编译，所以做符号级校验）。

检查项：
  1. ApiEndpoints.<Group>.<CONST> 引用是否都存在
  2. CarApiClient.<fun> 引用是否都有定义
  3. 每个 .kt 文件括号是否配平（粗筛查语法错）
  4. ControlCommand 枚举里每个 cmdType 都能被 ControlCommands.resolve 解析
  5. 未定义的 API_* 常量（原项目这里就是编译不过的原因）

    python tools/verify_merge.py
"""
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
SRC = os.path.join(ROOT, 'app', 'src', 'main', 'java', 'com', 'changancar', 'control')

errors = []
warnings = []


def read(p):
    return open(p, encoding='utf-8').read()


def kt_files():
    for dp, _, fs in os.walk(SRC):
        for f in fs:
            if f.endswith('.kt'):
                yield os.path.join(dp, f)


def strip_comments(t):
    """去掉注释但保留字符串内容（URL 里的 // 不能当注释）"""
    out = []
    i, n = 0, len(t)
    state = None  # None | 'line' | 'block' | 'str' | 'raw' | 'chr'
    while i < n:
        c = t[i]
        nxt = t[i + 1] if i + 1 < n else ''
        if state is None:
            if c == '/' and nxt == '/':
                state = 'line'
                i += 2
                continue
            if c == '/' and nxt == '*':
                state = 'block'
                i += 2
                continue
            if t.startswith('"""', i):
                state = 'raw'
                out.append('""""')
                i += 3
                continue
            if c == '"':
                state = 'str'
            elif c == "'":
                state = 'chr'
            out.append(c)
            i += 1
            continue
        if state == 'line':
            if c == '\n':
                state = None
                out.append(c)
            i += 1
            continue
        if state == 'block':
            if c == '*' and nxt == '/':
                state = None
                i += 2
                continue
            i += 1
            continue
        if state == 'raw':
            if t.startswith('"""', i):
                state = None
                i += 3
                continue
            out.append(c)
            i += 1
            continue
        # 普通字符串 / 字符字面量
        if c == '\\':
            out.append(t[i:i + 2])
            i += 2
            continue
        if (state == 'str' and c == '"') or (state == 'chr' and c == "'"):
            state = None
        out.append(c)
        i += 1
    return ''.join(out)


def check_endpoints():
    ep_path = os.path.join(SRC, 'api', 'ApiEndpoints.kt')
    ep = read(ep_path)
    # 收集 object → const 名
    groups = {}
    cur = None
    for line in ep.splitlines():
        m = re.match(r'\s*object (\w+)\s*\{', line)
        if m:
            cur = m.group(1)
            groups.setdefault(cur, set())
            continue
        m = re.match(r'\s*const val (\w+)\s*=', line)
        if m and cur:
            groups[cur].add(m.group(1))

    ref_re = re.compile(r'ApiEndpoints\.(\w+)\.(\w+)')
    used = 0
    for p in kt_files():
        for line_no, line in enumerate(read(p).splitlines(), 1):
            for g, c in ref_re.findall(line):
                used += 1
                if g in ('ALL', 'METHODS'):
                    continue
                if g not in groups:
                    errors.append('%s:%d ApiEndpoints.%s 无此分组' % (os.path.basename(p), line_no, g))
                elif c not in groups[g]:
                    errors.append('%s:%d ApiEndpoints.%s.%s 未定义' % (os.path.basename(p), line_no, g, c))
    print('  ApiEndpoints 引用 %d 处，分组 %d 个，常量 %d 条'
          % (used, len(groups), sum(len(v) for v in groups.values())))


def check_client_fns():
    client = read(os.path.join(SRC, 'api', 'CarApiClient.kt'))
    defined = set(re.findall(r'(?:suspend\s+)?fun\s+(\w+)', client)) | \
              set(re.findall(r'val\s+(\w+)\s*:', client)) | \
              set(re.findall(r'var\s+(\w+)\s*:', client))
    ref_re = re.compile(r'CarApiClient\.(\w+)')
    for p in kt_files():
        if p.endswith('CarApiClient.kt'):
            continue
        for line_no, line in enumerate(read(p).splitlines(), 1):
            for name in ref_re.findall(line):
                if name not in defined:
                    errors.append('%s:%d CarApiClient.%s 未定义'
                                  % (os.path.basename(p), line_no, name))
    print('  CarApiClient 公开成员 %d 个' % len(defined))


def check_braces():
    for p in kt_files():
        t = strip_comments(read(p))
        for ch_open, ch_close, label in (('{', '}', '花括号'), ('(', ')', '圆括号')):
            a, b = t.count(ch_open), t.count(ch_close)
            if a != b:
                errors.append('%s %s不配平: %d vs %d' % (os.path.basename(p), label, a, b))
    print('  括号配平检查完成（%d 个文件）' % len(list(kt_files())))


def check_commands():
    models = read(os.path.join(SRC, 'model', 'Models.kt'))
    cmds = re.findall(r'\n\s*([A-Z_]+)\("([^"]+)",\s*"([^"]*)"\)', models)
    ctrl = read(os.path.join(SRC, 'api', 'ControlCommands.kt'))
    legacy = set(re.findall(r'"([0-9A-Fa-f]{4}|OpenAir|CloseAir)"', ctrl))
    missing = []
    for name, cmd_type, label in cmds:
        if cmd_type in legacy:
            continue
        # 直接是 cmd 名（OpenAir/CloseAir）也算
        if '"%s"' % cmd_type in ctrl:
            continue
        missing.append('%s(%s)' % (name, cmd_type))
    if missing:
        errors.append('ControlCommands 缺少映射: ' + ', '.join(missing))
    print('  ControlCommand 枚举 %d 条，ControlCommands 覆盖检查完成' % len(cmds))


def check_legacy_consts():
    """原项目编译失败的根因：引用了未定义的 API_* 常量"""
    for p in kt_files():
        t = read(p)
        used = set(re.findall(r'\b(API_[A-Z_]+)\b', t))
        defined = set(re.findall(r'(?:const\s+val|val|var)\s+(API_[A-Z_]+)\b', t))
        for u in sorted(used - defined):
            errors.append('%s 引用未定义常量 %s' % (os.path.basename(p), u))
    print('  API_* 常量引用检查完成')


def main():
    print('== 静态校验 ==')
    check_endpoints()
    check_client_fns()
    check_braces()
    check_commands()
    check_legacy_consts()

    if warnings:
        print('\n-- 警告 --')
        for w in warnings:
            print('  !', w)
    if errors:
        print('\n-- 失败 %d 项 --' % len(errors))
        for e in errors:
            print('  x', e)
        sys.exit(1)
    print('\n通过：无未定义符号、括号配平、指令映射完整')


if __name__ == '__main__':
    main()
