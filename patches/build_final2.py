import zipfile, os

T = os.path.join(os.environ['TEMP'], 'dt-patch')
BASE = os.path.join(T, 'android-cn4.jar')
DST = os.path.join(T, 'android-cn8.jar')
F = os.path.join(T, 'final')

repl = {
    'com/android/tools/property/ptable/ColumnFraction.class': os.path.join(F, 'ColumnFraction.class'),
    'com/android/tools/property/panel/impl/table/NameLocalizer.class': os.path.join(F, 'cls', 'com', 'android', 'tools', 'property', 'panel', 'impl', 'table', 'NameLocalizer.class'),
}
extra = {
    'com/android/tools/property/ptable/FractionBoost.class': os.path.join(F, 'cls', 'com', 'android', 'tools', 'property', 'ptable', 'FractionBoost.class'),
}

z = zipfile.ZipFile(BASE)
names = z.namelist()
with zipfile.ZipFile(DST, 'w', zipfile.ZIP_DEFLATED, allowZip64=True) as zo:
    for n in names:
        if n in extra:
            continue
        zo.writestr(n, open(repl[n], 'rb').read() if n in repl else z.read(n))
    for n, p in extra.items():
        zo.writestr(n, open(p, 'rb').read())
print(DST, os.path.getsize(DST))



