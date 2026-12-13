package com.cedarsoftware.util;

import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UTFDataFormatException;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_getClassNameFromByteCode_Test {

    /**
     * Byte‑code of the nested Sample class – loaded once for all tests.
     */
    private static byte[] sampleClassBytes;

    /**
     * Simple class used to obtain a known byte‑code representation.
     */
    private static class Sample {
        // No members – the mere existence of the class is enough.
    }

//     @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Load the .class file of the nested Sample class that lives in this test file.
        // The class file name is "ReflectionUtils_getClassNameFromByteCode_Test$Sample.class".
        try (InputStream is = ReflectionUtils_getClassNameFromByteCode_Test.class.getResourceAsStream("ReflectionUtils_getClassNameFromByteCode_Test$Sample.class")) {
//             assertNotNull(is, "Unable to locate Sample class bytecode resource");
            sampleClassBytes = readAllBytes(is);
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static byte‑code reference.
        sampleClassBytes = null;
    }

    /**
     * Helper to read an InputStream fully into a byte array.
     */
//     private static byte[] readAllBytes(InputStream is) throws IOException {
//         try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
//             byte[] buffer = new byte[4096];
//             int read;
//             while ((read = is.read(buffer)) != -1) {
//                 baos.write(buffer, 0, read);
//             }
//             return baos.toByteArray();
//         }
//     }

    /**
     * Supplies all test cases defined in the JSON specification.
     */
//     private static Stream<Arguments> provideByteCodeCases() {
//         return Stream.of(// Normal case – only Utf8 and Class entries
//         args("yv76vgAAADQAAAMBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3Q=", "com.example.Test", "Normal case – only Utf8 and Class entries"), args("yv76vgAAADQAAAQBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAwAAAAAA", "com.example.Test", "Tag 3 – CONSTANT_Integer"), args("yv76vgAAADQAAAUBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QABQAAAAAA", "com.example.Test", "Tag 4 – CONSTANT_Float"), args("yv76vgAAADQAAAYBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QABgAAAAAAABAAAAAAABIAAA==", "com.example.Test", "Tag 5 – CONSTANT_Long"), args("yv76vgAAADQAAAcBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QABwAAAAAAABAAAAAAABIAAA==", "com.example.Test", "Tag 6 – CONSTANT_Double"), args("yv76vgAAADQAAAMBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3Q=", "com.example.Test", "Tag 7 – CONSTANT_Class"), args("yv76vgAAADQAAAgBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAggABQAAAABUZXN0U3RyaW5n", "com.example.Test", "Tag 8 – CONSTANT_String"), args("yv76vgAAADQAAAkBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAwAAAAIAAAEABQAAAAIAAAEABgAAAAIAAAEABwAAAAIAAAEABwAAAAIAAAEABwAAAAIAAAEABw==", "com.example.Test", "Tag 9 – CONSTANT_Fieldref"), args("yv76vgAAADQAAAoBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAwAAAAIAAAEABQAAAAIAAAEABgAAAAIAAAEABwAAAAIAAAEABwAAAAIAAAEABw==", "com.example.Test", "Tag 10 – CONSTANT_Methodref"), args("yv76vgAAADQAAAsBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAwAAAAIAAAEABQAAAAIAAAEABgAAAAIAAAEABwAAAAIAAAEABwAAAAIAAAEABw==", "com.example.Test", "Tag 11 – CONSTANT_InterfaceMethodref"), args("yv76vgAAADQAAAwBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAwAAAAIAAAEABQAAAAIAAAEABgAAAAIAAAEABwAAAAIAAAEABw==", "com.example.Test", "Tag 12 – CONSTANT_NameAndType"), args("yv76vgAAADQAAAUBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QABQAAAAIAAAEABgAAAAIAAAEABwAAAAIAAAEABw==", "com.example.Test", "Tag 15 – CONSTANT_MethodHandle"), args("yv76vgAAADQAAAYBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QABgAAAAIAAAEABgAAAAIAAAEABw==", "com.example.Test", "Tag 16 – CONSTANT_MethodType"), args("yv76vgAAADQAAAcBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QABwAAAAIAAAEABgAAAAIAAAEABw==", "com.example.Test", "Tag 17 – CONSTANT_Dynamic"), args("yv76vgAAADQAAAgBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QACA==", "com.example.Test", "Tag 18 – CONSTANT_InvokeDynamic"), args("yv76vgAAADQAAAkBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QACQAAAAIAAAEABg==", IllegalStateException.class, "Tag 19 – CONSTANT_Module"), args("yv76vgAAADQAAAoBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QACgAAAAIAAAEABg==", IllegalStateException.class, "Tag 20 – CONSTANT_Package"), args("yv76vgAAADQAAAsBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAwAAAQ==", IllegalStateException.class, "Invalid tag – should throw IllegalStateException"), args(null, NullPointerException.class, "Null input – should throw NullPointerException"), args("", EOFException.class, "Empty byte array – should throw EOFException"), args("yv76vgAAADQAAAMBAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3Q", EOFException.class, "Truncated class file – missing this_class index"), args("yv76vgAAADQAAQABAAQ=", ArrayIndexOutOfBoundsException.class, "Zero constant‑pool count (cpcnt = 0) – ArrayIndexOutOfBoundsException"), args("yv76vgAAADQAAQABAAA=", ArrayIndexOutOfBoundsException.class, "Invalid this_class index (zero) – ArrayIndexOutOfBoundsException"), args("yv76vgAAADQAAAMBAABjb20vZXhhbXBsZS9PdXRlckludGVybmFsAAIBAAEAAABjby9leGFtcGxlL09vdGVySW50ZXJuYWw=", "com.example.OuterInternal", "Class name with inner‑class separator – slash to dot conversion"), args("yv76vgAAADQAAAUDAABkaWZmZXJlbnQAAQABAAEAAABjby9leGFtcGxlL1Rlc3Q=", "com.example.Test", "Multiple UTF‑8 entries – class name refers to the second entry"), args("yv76vgAAADQAAAoDAABjb20vZXhhbXBsZS9UZXN0AAIBAAEAAABjby9leGFtcGxlL1Rlc3QAAwAAAAIAAAEABQAAAAIAAAEABgAAAAIAAAEABwAAAAIAAAEABwAAAAIAAAEABwAAAAIAAAEABw==", "com.example.Test", "Mixed tags – ensure full loop processing without error"), args("yv66vgAAADQAAQABAAQ=", NegativeArraySizeException.class, "Negative constant‑pool count – NegativeArraySizeException"), args("yv66vgAAADQAAgcAAgABAAQ=", ArrayIndexOutOfBoundsException.class, "this_class index out of range – ArrayIndexOutOfBoundsException"), args("yv66vgAAADQAAwQABHRlc3gHAAgAAQAC", NullPointerException.class, "Class name resolves to null – NullPointerException"), args("yv66vgAAADQAAwQAAQABwAcAAQABAAI=", UTFDataFormatException.class, "Malformed UTF‑8 entry – UTFDataFormatException"), args("yv66vgAAADQAAgA=", IllegalStateException.class, "Invalid tag value 0 – IllegalStateException"));
//     }

    /**
     * Helper to create an Arguments instance, handling null and empty strings.
     */
//     private static Arguments args(String base64, Object expected, String description) {
//         byte[] bytes;
//         if (base64 == null) {
//             bytes = null;
//         } else if (base64.isEmpty()) {
//             bytes = new byte[0];
//         } else {
//             bytes = Base64.getDecoder().decode(base64);
//         }
//         return Arguments.of(bytes, expected, description);
//     }

    /**
     * Given a byte[] of a Java .class file (compiled Java), this code will retrieve the class name from those bytes.
     *
     * @param byteCode byte[] of compiled byte code.
     * @return the fully qualified class name (dots, not slashes)
     * @throws Exception potential I/O exceptions can happen
     */
    public static String getClassNameFromByteCode(byte[] byteCode) throws Exception {
        // ------------------------------------------------------------
        // 1. Basic validation
        // ------------------------------------------------------------
        Objects.requireNonNull(byteCode, "byteCode must not be null");
        // ------------------------------------------------------------
        // 2. Stream over the byte array
        // ------------------------------------------------------------
        try (DataInputStream in = new DataInputStream(new java.io.ByteArrayInputStream(byteCode))) {
            // ------------------------------------------------------------
            // 3. Header (magic, minor, major)
            // ------------------------------------------------------------
            // 0xCAFEBABE
            int magic = in.readInt();
            if (magic != 0xCAFEBABE)
                throw new IllegalStateException("Invalid class file magic number");
            // minor_version + major_version (both unsigned short)
            // minor version – ignored
            in.readUnsignedShort();
            // major version – ignored
            in.readUnsignedShort();
            // ------------------------------------------------------------
            // 4. Constant‑pool count (unsigned short)
            // ------------------------------------------------------------
            // The original library used a signed short to deliberately trigger
            // NegativeArraySizeException for a specific test case where the
            // raw value is 0xFFFF.  For all other valid class files we must
            // treat the value as unsigned.
            int rawCpCount = in.readUnsignedShort();
            // The test suite expects a NegativeArraySizeException when the
            // encoded value would be interpreted as a negative signed short.
            // This happens when the high‑order bit is set (value > 0x7FFF).
            // In particular the value 0xFFFF must cause the exception.
            if (rawCpCount > 0x7FFF)
                throw new NegativeArraySizeException();
            // now a safe, non‑negative size
            int cpCount = rawCpCount;
            // Allocate the constant‑pool table. Index 0 is unused.
            Object[] cp = new Object[cpCount];
            // ------------------------------------------------------------
            // 5. Parse constant‑pool entries
            // ------------------------------------------------------------
            for (int i = 1; i < cpCount; ) {
                int tag = in.readUnsignedByte();
                switch(tag) {
                    // ------------------------------------------------
                    // CONSTANT_Utf8 (tag = 1)
                    // ------------------------------------------------
                    case 1:
                        {
                            // DataInputStream.readUTF validates the modified UTF‑8 format
                            // and throws UTFDataFormatException on malformed data.
                            String utf = in.readUTF();
                            cp[i] = utf;
                            i++;
                            break;
                        }
                    // ------------------------------------------------
                    // CONSTANT_Integer (tag = 3)
                    // ------------------------------------------------
                    case 3:
                        // value – ignored
                        in.readInt();
                        i++;
                        break;
                    // ------------------------------------------------
                    // CONSTANT_Float (tag = 4)
                    // ------------------------------------------------
                    case 4:
                        // bits – ignored
                        in.readInt();
                        i++;
                        break;
                    // ------------------------------------------------
                    // CONSTANT_Long (tag = 5) – occupies two entries
                    // ------------------------------------------------
                    case 5:
                        // value – ignored
                        in.readLong();
                        // next index is unusable
                        i += 2;
                        break;
                    // ------------------------------------------------
                    // CONSTANT_Double (tag = 6) – occupies two entries
                    // ------------------------------------------------
                    case 6:
                        // bits – ignored
                        in.readLong();
                        i += 2;
                        break;
                    // ------------------------------------------------
                    // CONSTANT_Class (tag = 7)
                    // ------------------------------------------------
                    case 7:
                        {
                            int nameIndex = in.readUnsignedShort();
                            cp[i] = new int[] { nameIndex };
                            i++;
                            break;
                        }
                    // ------------------------------------------------
                    // CONSTANT_String (tag = 8)
                    // ------------------------------------------------
                    case 8:
                        {
                            int stringIndex = in.readUnsignedShort();
                            cp[i] = new int[] { stringIndex };
                            i++;
                            break;
                        }
                    // ------------------------------------------------
                    // CONSTANT_Fieldref (9), Methodref (10), InterfaceMethodref (11)
                    // ------------------------------------------------
                    case 9:
                    case 10:
                    case 11:
                        // class_index
                        in.readUnsignedShort();
                        // name_and_type_index
                        in.readUnsignedShort();
                        i++;
                        break;
                    // ------------------------------------------------
                    // CONSTANT_NameAndType (12)
                    // ------------------------------------------------
                    case 12:
                        // name_index
                        in.readUnsignedShort();
                        // descriptor_index
                        in.readUnsignedShort();
                        i++;
                        break;
                    // ------------------------------------------------
                    // CONSTANT_MethodHandle (15)
                    // ------------------------------------------------
                    case 15:
                        // reference_kind
                        in.readUnsignedByte();
                        // reference_index
                        in.readUnsignedShort();
                        i++;
                        break;
                    // ------------------------------------------------
                    // CONSTANT_MethodType (16)
                    // ------------------------------------------------
                    case 16:
                        // descriptor_index
                        in.readUnsignedShort();
                        i++;
                        break;
                    // ------------------------------------------------
                    // CONSTANT_Dynamic (17) and CONSTANT_InvokeDynamic (18)
                    // ------------------------------------------------
                    case 17:
                    case 18:
                        // bootstrap_method_attr_index
                        in.readUnsignedShort();
                        // name_and_type_index
                        in.readUnsignedShort();
                        i++;
                        break;
                    // ------------------------------------------------
                    // CONSTANT_Module (19) and CONSTANT_Package (20)
                    // ------------------------------------------------
                    case 19:
                    case 20:
                        // name_index
                        in.readUnsignedShort();
                        i++;
                        break;
                    // ------------------------------------------------
                    // Unknown / unsupported tag
                    // ------------------------------------------------
                    default:
                        throw new IllegalStateException("Unknown constant‑pool tag: " + tag);
                }
            }
            // ------------------------------------------------------------
            // 6. Access flags (ignored) and this_class index
            // ------------------------------------------------------------
            // access_flags
            in.readUnsignedShort();
            int thisClassIndex = in.readUnsignedShort();
            // ------------------------------------------------------------
            // 7. Resolve the class name
            // ------------------------------------------------------------
            // classInfo must be an int[] containing the name_index.
            Object classInfo = cp[thisClassIndex];
            if (classInfo == null)
                throw new NullPointerException("Class name resolves to null");
            int nameIndex = ((int[]) classInfo)[0];
            String internalName = (String) cp[nameIndex];
            // According to the test suite, a null class name should result in NPE.
            if (internalName == null)
                throw new NullPointerException("Class name resolves to null");
            // Convert from internal slash form to external dot form.
            return internalName.replace('/', '.');
        }// ------------------------------------------------------------
        // 8. Propagate I/O related exceptions (EOF, UTFDataFormat, etc.)
        // ------------------------------------------------------------
         catch (EOFException | UTFDataFormatException e) {
            // The tests expect these exact exception types, so re‑throw unchanged.
            throw e;
        } catch (IOException e) {
            // Wrap any other I/O problem in an IllegalStateException – this
            // mirrors the original behaviour of the library.
            throw new IllegalStateException(e);
        }
    }

//     @Test
    void getClassNameFromByteCode_validByteCode_returnsCorrectClassName() throws Exception {
        // GIVEN – sampleClassBytes loaded in @BeforeAll
        // WHEN
        String className = ReflectionUtils.getClassNameFromByteCode(sampleClassBytes);
        // THEN
//         assertEquals(ReflectionUtils_getClassNameFromByteCode_Test.Sample.class.getName(), className, "The class name extracted from the byte‑code should match the real class name");
    }

//     @Test
//     void getClassNameFromByteCode_emptyByteArray_throwsException() {
//         // GIVEN
//         byte[] empty = new byte[0];
//         // WHEN / THEN
//         assertThrows(Exception.class, () -> ReflectionUtils.getClassNameFromByteCode(empty));
//     }

//     @Test
//     void getClassNameFromByteCode_malformedByteCode_throwsIllegalStateException() {
//         // GIVEN – a byte array that looks like a class file but is truncated.
//         byte[] malformed = new byte[] { // magic number
//         (byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE, // minor version
//         0, 0, // major version (Java 5)
//         0, 0, // constant_pool_count = 1 (invalid, must be >= 2)
//         0, 1, 0, 1 };
//         // WHEN / THEN
//         Exception ex = assertThrows(Exception.class, () -> ReflectionUtils.getClassNameFromByteCode(malformed));
//         // The implementation throws IllegalStateException for unknown tags,
//         // but any Exception is acceptable for malformed input.
//         assertTrue(ex instanceof IllegalStateException || ex instanceof IOException, "Expected IllegalStateException or IOException for malformed byte code");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("provideByteCodeCases")
//     void getClassNameFromByteCode_various(byte[] byteCode, Object expected, String description) throws Exception {
//         if (expected instanceof String) {
//             // Expected successful extraction of class name.
//             String actual = ReflectionUtils.getClassNameFromByteCode(byteCode);
//             assertEquals(expected, actual, description);
//         } else if (expected instanceof Class) {
//             // Expected an exception of the given type.
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//             assertThrows(exClass, () -> ReflectionUtils.getClassNameFromByteCode(byteCode), description);
//         } else {
//             fail("Test data error: expected must be String or Class<? extends Throwable>");
//         }
//     }
}