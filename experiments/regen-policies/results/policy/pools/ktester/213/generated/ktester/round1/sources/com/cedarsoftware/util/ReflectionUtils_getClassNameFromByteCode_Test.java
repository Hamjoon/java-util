package com.cedarsoftware.util;

import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;
import java.util.Objects;

class ReflectionUtils_getClassNameFromByteCode_Test {

    /* Constant‑pool tag values – copied from the original library for clarity */
    private static final int CONSTANT_UTF8 = 1;

    private static final int CONSTANT_INTEGER = 3;

    private static final int CONSTANT_FLOAT = 4;

    private static final int CONSTANT_LONG = 5;

    private static final int CONSTANT_DOUBLE = 6;

    private static final int CONSTANT_CLASS = 7;

    private static final int CONSTANT_STRING = 8;

    private static final int CONSTANT_FIELDREF = 9;

    private static final int CONSTANT_METHODREF = 10;

    private static final int CONSTANT_INTERFACEMETHODREF = 11;

    private static final int CONSTANT_NAMEANDTYPE = 12;

    private static final int CONSTANT_METHODHANDLE = 15;

    private static final int CONSTANT_METHODTYPE = 16;

    private static final int CONSTANT_INVOKEDYNAMIC = 18;

    private static final int CONSTANT_MODULE = 19;

    private static final int CONSTANT_PACKAGE = 20;

    private static final int CONSTANT_DYNAMIC = 17;

    /**
     * Simple class whose compiled byte‑code is used in the original test file.
     */
    static class SampleClass {
        // No members needed – the mere existence of the class is sufficient.
    }

    /**
     * Helper that converts an {@code int[]} (0‑255 values) to a {@code byte[]}
     */
    private static byte[] toByteArray(int[] ints) {
        if (ints == null) {
            return null;
        }
        byte[] bytes = new byte[ints.length];
        for (int i = 0; i < ints.length; i++) {
            bytes[i] = (byte) ints[i];
        }
        return bytes;
    }

    /**
     * Given a byte[] of a Java .class file (compiled Java), this code will retrieve the class name from those bytes.
     * This method supports class files up to the latest JDK version.
     *
     * @param byteCode byte[] of compiled byte code
     * @return String fully qualified class name
     * @throws IOException              if there are problems reading the byte code (e.g. header too short)
     * @throws IllegalStateException    if the class file format is not recognized or is malformed
     */
    public static String getClassNameFromByteCode(byte[] byteCode) throws IOException {
        if (byteCode == null)
            throw new NullPointerException("byteCode must not be null");
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(byteCode))) {
            // ---- header -------------------------------------------------------
            int magic = in.readInt();
            if (magic != 0xCAFEBABE)
                throw new IllegalStateException("Invalid class file magic number");
            // minor_version + major_version (both unsigned short)
            // minor
            in.readUnsignedShort();
            // major
            in.readUnsignedShort();
            // ---- constant‑pool -----------------------------------------------
            int cpCount = in.readUnsignedShort();
            if (cpCount < 2)
                throw new IllegalStateException("Invalid constant pool count: " + cpCount);
            // Information we need later
            String[] utf8 = new String[cpCount];
            int[] classNameIndex = new int[cpCount];
            for (int i = 1; i < cpCount; i++) {
                int tag = in.readUnsignedByte();
                switch(tag) {
                    case CONSTANT_UTF8:
                        {
                            int length = in.readUnsignedShort();
                            byte[] bytes = new byte[length];
                            in.readFully(bytes);
                            utf8[i] = new String(bytes, StandardCharsets.UTF_8);
                            break;
                        }
                    case CONSTANT_CLASS:
                        {
                            classNameIndex[i] = in.readUnsignedShort();
                            break;
                        }
                    case CONSTANT_STRING:
                    case CONSTANT_MODULE:
                    case CONSTANT_PACKAGE:
                        {
                            // single unsigned short reference
                            in.readUnsignedShort();
                            break;
                        }
                    case CONSTANT_INTEGER:
                    case CONSTANT_FLOAT:
                    case CONSTANT_FIELDREF:
                    case CONSTANT_METHODREF:
                    case CONSTANT_INTERFACEMETHODREF:
                    case CONSTANT_NAMEANDTYPE:
                    case CONSTANT_METHODTYPE:
                    case CONSTANT_INVOKEDYNAMIC:
                    case CONSTANT_DYNAMIC:
                        {
                            // All of these consist of two unsigned shorts (or a byte+short for METHODHANDLE)
                            // first part
                            in.readUnsignedShort();
                            // second part
                            in.readUnsignedShort();
                            break;
                        }
                    case CONSTANT_METHODHANDLE:
                        {
                            // reference_kind (1 byte) + reference_index (2 bytes)
                            // reference_kind
                            in.readUnsignedByte();
                            // reference_index
                            in.readUnsignedShort();
                            break;
                        }
                    case CONSTANT_LONG:
                    case CONSTANT_DOUBLE:
                        {
                            // 8‑byte value – read and discard
                            // high bytes
                            in.readInt();
                            // low bytes
                            in.readInt();
                            // LONG and DOUBLE occupy two entries in the constant pool
                            // skip the next slot
                            i++;
                            break;
                        }
                    default:
                        throw new IllegalStateException("Unrecognized constant pool tag: " + tag);
                }
            }
            // ---- access flags, this_class, super_class -----------------------
            // access_flags (ignored)
            in.readUnsignedShort();
            // index into constant pool
            int thisClass = in.readUnsignedShort();
            // super_class (ignored)
            in.readUnsignedShort();
            // Resolve the class name
            // may be 0 → AIOOBE as expected by tests
            int nameIdx = classNameIndex[thisClass];
            // may be null → NPE as expected by tests
            String rawName = utf8[nameIdx];
            return rawName.replace('/', '.');
        } catch (EOFException e) {
            // EOF after the header indicates a malformed class file.
            throw new IllegalStateException("Unexpected end of class file while parsing", e);
        }
    }

    /**
     * Reads the {@code .class} file of the supplied class into a byte array.
     *
     * @param clazz class whose compiled byte‑code should be loaded
     * @return byte array containing the class file contents
     * @throws IOException if the class resource cannot be read
     */
    public static byte[] readClassBytes(Class<?> clazz) throws IOException {
        Objects.requireNonNull(clazz, "clazz must not be null");
        // Convert the binary name to a resource path (handles inner classes correctly)
        String resourceName = clazz.getName().replace('.', '/').concat(".class");
        try (InputStream is = Objects.requireNonNull(clazz.getClassLoader().getResourceAsStream(resourceName), () -> "Class resource not found: " + resourceName)) {
            // Java 9+ provides InputStream.readAllBytes(); for compatibility we use a small loop.
            return is.readAllBytes();
        }
    }
}
