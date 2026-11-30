import struct


def parse_cp(data):
    pos = 10
    cp_count = struct.unpack(">H", data[8:10])[0]
    entries = []
    idx = 1
    while idx < cp_count:
        tag = data[pos]
        start = pos
        if tag == 1:
            ln = struct.unpack(">H", data[pos + 1:pos + 3])[0]
            pos += 3 + ln
            entries.append((1, start, pos))
        elif tag in (7, 8, 16, 19, 20):
            pos += 3
            entries.append((tag, start, pos))
        elif tag == 15:
            pos += 4
            entries.append((tag, start, pos))
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
            pos += 5
            entries.append((tag, start, pos))
        elif tag in (5, 6):
            pos += 9
            entries.append((tag, start, pos))
            idx += 2
            continue
        else:
            raise ValueError("bad tag %d at %d" % (tag, pos))
        idx += 1
    return entries, pos


def strings(data):
    entries, cp = parse_cp(data)
    out = []
    for tag, s, en in entries:
        if tag == 1:
            try:
                out.append(data[s + 3:en].decode("utf-8"))
            except Exception:
                pass
    return out
