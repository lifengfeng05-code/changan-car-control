# -*- coding: utf-8 -*-
"""解码 libdkcore.so 中 DkCore.str(i) 的字符串表（16 字节循环 XOR）。"""
import struct
from elftools.elf.elffile import ELFFile

PATH = r"F:\UNIV\work\apk\lib\arm64-v8a\libdkcore.so"
f = open(PATH, 'rb')
elf = ELFFile(f)
data = open(PATH, 'rb').read()

# 建立 vaddr -> file offset 映射
segs = []
for seg in elf.iter_segments():
    if seg['p_type'] == 'PT_LOAD':
        segs.append((seg['p_vaddr'], seg['p_vaddr'] + seg['p_filesz'], seg['p_offset']))

def voff(vaddr):
    for start, end, off in segs:
        if start <= vaddr < end:
            return off + (vaddr - start)
    raise ValueError(hex(vaddr))

TABLE = 0x1AC8
STRBLOB = 0x1BA4
KEYADDR = 0x1640

key = data[voff(KEYADDR):voff(KEYADDR) + 16]
print("XOR key:", key.hex(), "| ascii:", key)

blob_off = voff(STRBLOB)
strings = []
for i in range(55):
    t = voff(TABLE + i * 4)
    off = struct.unpack_from('<H', data, t)[0]
    ln = data[t + 2]
    raw = data[blob_off + off: blob_off + off + ln]
    dec = bytes(b ^ key[j % 16] for j, b in enumerate(raw))
    try:
        s = dec.decode('utf-8')
    except UnicodeDecodeError:
        s = dec.decode('latin1')
    strings.append(s)
    print("str(%2d) len=%-3d %r" % (i, ln, s))

open(r"F:\UNIV\work\dkcore_strings.json", "w", encoding="utf-8").write(
    __import__('json').dumps({str(i): s for i, s in enumerate(strings)}, ensure_ascii=False, indent=1))
