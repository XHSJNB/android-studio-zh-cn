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

/**
 * 参数: jar entry [methodName|*] helperMethod
 * 把该类（或指定方法）里的 getName()Ljava/lang/String; 调用替换成
 * NameLocalizer.<helperMethod>(...) 返回“中文（英文）”。
 */
public class Transform6 {
    private static final String HELPER = "com/android/tools/property/panel/impl/table/NameLocalizer";
    private static final String DESC = "()Ljava/lang/String;";

    public static void main(String[] args) throws Exception {
        String jar = args[0];
        String entry = args[1];
        String methodFilter = args.length > 2 ? args[2] : "*";
        String helper = args.length > 3 ? args[3] : "display";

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
                if (!"*".equals(methodFilter) && !"ALL".equals(methodFilter) && !methodFilter.equals(name)) {
                    return mv;
                }
                return new MethodVisitor(Opcodes.ASM9, mv) {
                    @Override
                    public void visitMethodInsn(int opcode, String owner, String mName, String mDesc, boolean itf) {
                        if ("getName".equals(mName) && DESC.equals(mDesc) && (owner.contains("PropertyItem") || owner.endsWith("/PTableItem"))) {
                            hits[0]++;
                            String hdesc = "displayP".equals(helper)
                                    ? "(Lcom/android/tools/property/panel/api/PropertyItem;)Ljava/lang/String;"
                                    : "(Lcom/android/tools/property/ptable/PTableItem;)Ljava/lang/String;";
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, HELPER, helper, hdesc, false);
                            return;
                        }
                        super.visitMethodInsn(opcode, owner, mName, mDesc, itf);
                    }
                };
            }
        };
        reader.accept(cv, 0);
        File of = new File(out(args)); if (of.getParentFile() != null) of.getParentFile().mkdirs();
        try (FileOutputStream fos = new FileOutputStream(out(args))) {
            fos.write(writer.toByteArray());
        }
        System.out.println("patch " + entry + " / " + methodFilter + ": " + hits[0]);
    }

    private static String out(String[] args) {
        return args[4];
    }
}


