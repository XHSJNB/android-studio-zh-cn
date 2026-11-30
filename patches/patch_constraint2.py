import os, struct, zipfile

SRC = r'C:\Program Files\Android\Android Studio\plugins\design-tools\lib\design-tools.jar'
DST = os.path.join(os.environ['TEMP'], 'dt-patch', 'design-tools-cn6.jar')
ENTRY = 'com/android/tools/idea/uibuilder/handlers/constraint/WidgetItemKt.class'

A = {'Start': '起始', 'End': '结束', 'Left': '左', 'Right': '右', 'Top': '顶部',
     'Bottom': '底部', 'Baseline': '基线', 'Center': '居中'}
B = {'StartOf': '起始端', 'EndOf': '结束端', 'LeftOf': '左端', 'RightOf': '右端',
     'TopOf': '顶部', 'BottomOf': '底部', 'BaselineOf': '基线', 'CenterOf': '居中'}


def map_str(s):
    if s == 'Vertical Bias':
        return '垂直偏移'
    if s == 'Horizontal Bias':
        return '水平偏移'
    for arrow in ('\u2192', '\u2794'):
        if arrow in s:
            a, b = s.split(arrow, 1)
            a, b = a.strip(), b.strip()
            if a in A and b in B:
                return A[a] + ' ' + arrow + ' ' + B[b]
    return None


def rewrite(data):
    cp_count = struct.unpack('>H', data[8:10])[0]
    out = bytearray(data[:10])
    pos = 10
    idx = 1
    changed = 0
    while idx < cp_count:
        tag = data[pos]
        if tag == 1:
            ln = struct.unpack('>H', data[pos + 1:pos + 3])[0]
            raw = data[pos + 3:pos + 3 + ln]
            try:
                text = raw.decode('utf-8')
            except Exception:
                text = None
            new = map_str(text) if text is not None else None
            if new is not None and new != text:
                raw2 = new.encode('utf-8')
                out.extend(bytes([1]) + struct.pack('>H', len(raw2)) + raw2)
                changed += 1
            else:
                out.extend(data[pos:pos + 3 + ln])
            pos += 3 + ln
        elif tag in (7, 8, 16, 19, 20):
            out.extend(data[pos:pos + 3]); pos += 3
        elif tag == 15:
            out.extend(data[pos:pos + 4]); pos += 4
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
            out.extend(data[pos:pos + 5]); pos += 5
        elif tag in (5, 6):
            out.extend(data[pos:pos + 9]); pos += 9
            idx += 2
            continue
        else:
            raise ValueError('bad tag %d at %d' % (tag, pos))
        idx += 1
    out.extend(data[pos:])
    return bytes(out), changed


z = zipfile.ZipFile(SRC)
data = z.read(ENTRY)
newdata, changed = rewrite(data)
print('changed', changed, 'size', len(newdata), 'orig', len(data))
with zipfile.ZipFile(DST, 'w', zipfile.ZIP_DEFLATED, allowZip64=True) as zo:
    for n in z.namelist():
        zo.writestr(n, newdata if n == ENTRY else z.read(n))
print(DST, os.path.getsize(DST))
