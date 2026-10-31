#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
从接口清单生成 Kotlin 常量 + 资源清单。

    python tools/gen_kotlin_endpoints.py tools/api_inventory.json

产物：
    app/src/main/java/com/changancar/control/api/ApiEndpoints.kt
    app/src/main/assets/api_catalog.json

命名规则：按业务域分组（object User / object Control ...），常量名取路径尾部的 UPPER_SNAKE，
同一分组内重名自动加 _2/_3 后缀。带 query 的路径在生成时裁掉 query，单独保留原串注释。
"""
import json
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)

# 业务域中文名（用于文档/调试页展示）
DOMAIN_LABEL = {
    'user': '账号', 'v2': 'v2 接口', 'v3': 'v3 接口', 'v5': 'v5 接口',
    'car': '车辆', 'control': '车控', 'car-report': '车况报告', 'cardata': '车辆数据',
    'device': '设备', 'ota': 'OTA', 'shop': '商城', 'mall': '商城', 'file': '文件/媒体',
    'order': '订单', 'script': '场景脚本', 'trajectory': '轨迹', 'sms': '短信',
    'security': '安全', 'resource': '静态资源', 'protocol': '协议', 'fence': '电子围栏',
    'air-conditional': '空调', 'information': '消息', 'intelligence': '智能',
    'huservice': '售后服务', 'carcheck': '车检', 'real-name-auth': '实名认证',
    'oauth2login': '登录', 'bluetooth': '蓝牙钥匙', 'rear-bluetooth': '后装蓝牙',
    'commend': '推荐', 'store-lottery': '门店抽奖', 'smart-trip': '智能出行',
    'alarm': '告警', 'config': '配置', 'index': '首页', 'AI': 'AI 助手',
    'app-apigw': '网关', 'api': '旧版接口', 'appserver': '旧版 appserver',
    'driverCenter': '驾驶中心', 'openService': '开放服务', 'wiki': '知识库',
}


def sanitize(path):
    """路径 → UPPER_SNAKE"""
    p = path.split('?')[0]
    tail = [s for s in p.split('/') if s]
    if not tail:
        return 'ROOT'
    name = re.sub(r'[^A-Za-z0-9]+', '_', tail[-1]).strip('_').upper()
    if not name or not re.match(r'^[A-Z]', name):
        name = 'P_' + name
    return name


def group_of(path):
    p = path.split('?')[0].strip('/')
    seg = [s for s in p.split('/') if s]
    # 去掉 app2 / appserver 这类前缀，再跳过 api、v2、v3 这类层级词，落到真正的业务域
    skip = {'api', 'app', '1.0', 'v1', 'v2', 'v3', 'v4', 'v5', 'v6'}
    for s in seg:
        if s in ('app2', 'appserver', 'appauth', 'app-apigw', 'app-third'):
            continue
        if s.lower() in skip:
            continue
        return s
    return seg[-1] if seg else 'misc'


def kotlin_obj_name(g):
    parts = re.split(r'[^A-Za-z0-9]+', g)
    name = ''.join(x[:1].upper() + x[1:] for x in parts if x)
    if not name or not name[0].isalpha():
        name = 'D' + name
    if name.lower() in ('object', 'class', 'interface', 'val', 'fun', 'in', 'is', 'as', 'if'):
        name += 'Api'
    return name


def main(src):
    data = json.load(open(src, encoding='utf-8'))
    # 只保留真正的后端接口：uni-app 页面路由（/pages/...、/cloud-disk/...）和本地路径不算
    ALLOWED = ('/app2/', '/appserver/', '/appauth/', '/app-apigw/', '/app-third/',
               '/openService/', '/driverCenter/', '/cac/', '/oauth/', '/oauth/api/',
               '/mt/', '/ota/', '/open/', '/wiki/', '/dg/', '/appService/', '/api/',
               '/app/')
    groups = {}
    for path in sorted(data):
        if not path.startswith(ALLOWED):
            continue
        meta = data[path]
        methods = [m for m in meta.get('methods', []) if m in ('GET', 'POST', 'PUT', 'DELETE')]
        g = group_of(path)
        groups.setdefault(g, []).append({
            'path': path.split('?')[0],
            'raw': path,
            'method': methods[0] if methods else 'POST',
            'name': sanitize(path),
            'modules': meta.get('modules', [])[:2],
        })

    lines = []
    lines.append('package com.changancar.control.api')
    lines.append('')
    lines.append('/**')
    lines.append(' * 接口路径常量 —— 自动生成，勿手改。')
    lines.append(' *')
    lines.append(' * 来源：官方 APK 全部 JS 业务代码里 `url:"..."` 调用点扫描（34 个微应用 + 主包 dist）。')
    lines.append(' * 重新生成：python tools/gen_kotlin_endpoints.py tools/api_inventory.json')
    lines.append(' *')
    lines.append(' * 用法：CarApiClient 里直接 EnvConfig.url(ApiEndpoints.Control.EXECUTE)')
    lines.append(' */')
    lines.append('object ApiEndpoints {')
    lines.append('')
    lines.append('    /** path → HTTP 方法（默认 POST，与原 oldAxios 一致） */')
    lines.append('    val METHODS: Map<String, String> = mapOf(')
    all_entries = []
    for g in sorted(groups):
        for e in groups[g]:
            all_entries.append(e)
            lines.append('        "%s" to "%s",' % (e['path'], e['method']))
    lines.append('    )')
    lines.append('')
    lines.append('    /** 全部接口（调试页用） */')
    lines.append('    val ALL: List<Pair<String, String>> = listOf(')
    for e in all_entries:
        lines.append('        "%s" to "%s",' % (e['path'], e['method']))
    lines.append('    )')
    lines.append('')

    used_paths = {}
    for g in sorted(groups):
        obj = kotlin_obj_name(g)
        label = DOMAIN_LABEL.get(g, g)
        lines.append('    /** %s（%d 条） */' % (label, len(groups[g])))
        lines.append('    object %s {' % obj)
        seen = {}
        for e in groups[g]:
            name = e['name']
            seen[name] = seen.get(name, 0) + 1
            if seen[name] > 1:
                name = '%s_%d' % (name, seen[name])
            if e['raw'] != e['path']:
                lines.append('        /** %s %s（原始串含 query） */' % (e['method'], e['raw']))
            else:
                src_mod = e['modules'][0] if e['modules'] else ''
                lines.append('        /** %s %s%s */' % (e['method'], e['path'],
                                                         (' · ' + src_mod) if src_mod else ''))
            lines.append('        const val %s = "%s"' % (name, e['path']))
        lines.append('    }')
        lines.append('')

    lines.append('}')
    out_kt = os.path.join(ROOT, 'app', 'src', 'main', 'java', 'com', 'changancar', 'control', 'api', 'ApiEndpoints.kt')
    os.makedirs(os.path.dirname(out_kt), exist_ok=True)
    open(out_kt, 'w', encoding='utf-8', newline='\n').write('\n'.join(lines) + '\n')

    # 资产清单：给调试页/排障用
    catalog = [{'path': e['path'], 'method': e['method'], 'group': g, 'modules': e['modules']}
               for g in sorted(groups) for e in groups[g]]
    out_json = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'api_catalog.json')
    os.makedirs(os.path.dirname(out_json), exist_ok=True)
    json.dump(catalog, open(out_json, 'w', encoding='utf-8'), ensure_ascii=False, indent=1)

    print('kotlin: %s  (%d endpoints, %d groups)' % (out_kt, len(all_entries), len(groups)))
    print('assets: %s' % out_json)


if __name__ == '__main__':
    main(sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, 'api_inventory.json'))
