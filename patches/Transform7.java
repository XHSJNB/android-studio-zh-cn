import org.jetbrains.org.objectweb.asm.ClassReader;
import org.jetbrains.org.objectweb.asm.ClassVisitor;
import org.jetbrains.org.objectweb.asm.ClassWriter;
import org.jetbrains.org.objectweb.asm.MethodVisitor;
import org.jetbrains.org.objectweb.asm.Opcodes;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** 在 ColumnFraction.getValue 的 freturn 前插入 FractionBoost.boost(...)。 */
public class Transform7 {
    public static void main(String[] args) throws Exception {
        String jar = args[0];
        String entry = args[1];
        String out = args[2];

        byte[] in;
        try (ZipFile zf = new ZipFile(jar)) {
            ZipEntry e = zf.getEntry(entry);
            try (InputStream is = zf.getInputStream(e)) {
                in = is.readAllBytes();
            }
        }

        ClassReader reader = new ClassReader(in);
        ClassWriter writer = new ClassWriter(reader, 0);
        final int[] hits = {0};
        ClassVisitor cv = new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc, String sig, String[] ex) {
                MethodVisitor mv = super.visitMethod(access, name, desc, sig, ex);
                if (!"getValue".equals(name)) {
                    return mv;
                }
                return new MethodVisitor(Opcodes.ASM9, mv) {
                    @Override
                    public void visitInsn(int opcode) {
                        if (opcode == Opcodes.FRETURN) {
                            hits[0]++;
                            super.visitMethodInsn(Opcodes.INVOKESTATIC,
                                    "com/android/tools/property/ptable/FractionBoost", "boost", "(F)F", false);
                        }
                        super.visitInsn(opcode);
                    }
                };
            }
        };
        reader.accept(cv, 0);
        File of = new File(out);
        if (of.getParentFile() != null) {
            of.getParentFile().mkdirs();
        }
        try (FileOutputStream fos = new FileOutputStream(of)) {
            fos.write(writer.toByteArray());
        }
        System.out.println("patch " + entry + ": " + hits[0]);
    }
}
