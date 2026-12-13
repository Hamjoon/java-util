package com.cedarsoftware.util.convert;

import java.nio.charset.StandardCharsets;

// @ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toStringBuffer_Test {

    /**
     * The {@link Converter} used for all test cases.
     */
    private Converter converter;

//     static Stream<Arguments> nullHandlingProvider() {
//         // DummyConverter – a simple mock that does nothing (used only to have a non‑null converter)
//         Converter dummy = mock(Converter.class);
//         return Stream.of(Arguments.of("Both arguments null – NPE expected", null, null, NullPointerException.class), Arguments.of("Null source, valid converter – NPE expected", null, dummy, NullPointerException.class), Arguments.of("Non‑null source, null converter – NPE expected", "test", null, NullPointerException.class));
//     }

//     static Stream<Arguments> stringInputProvider() {
//         return Stream.of(Arguments.of("Plain string", "Hello World", "Hello World"), Arguments.of("Empty string", "", ""));
//     }

//     static Stream<Arguments> charBufferProvider() {
//         return Stream.of(Arguments.of("Non‑empty CharBuffer", CharBuffer.wrap("abc"), "abc"), Arguments.of("Empty CharBuffer", CharBuffer.allocate(0), ""));
//     }

//     static Stream<Arguments> byteArrayProvider() {
//         return Stream.of(Arguments.of("UTF‑8 bytes ABC", new byte[] { 65, 66, 67 }, "ABC"), Arguments.of("Empty byte array", new byte[] {}, ""));
//     }

//     static Stream<Arguments> byteBufferProvider() {
//         return Stream.of(Arguments.of("ByteBuffer containing \"Hi\"", ByteBuffer.wrap(new byte[] { 72, 105 }), "Hi"), Arguments.of("Empty ByteBuffer", ByteBuffer.allocate(0), ""));
//     }

//     static Stream<Arguments> charArrayProvider() {
//         return Stream.of(Arguments.of("char[] Java", new char[] { 'J', 'a', 'v', 'a' }, "Java"), Arguments.of("Empty char[]", new char[] {}, ""));
//     }

//     static Stream<Arguments> unsupportedProvider() {
//         return Stream.of(Arguments.of(42, "Integer source – should throw IllegalArgumentException"), Arguments.of(new Object(), "Generic Object source – should throw IllegalArgumentException"));
//     }

    /**
     * Convert {@code from} to a {@link StringBuffer} using {@code converter}
     * when necessary.
     *
     * @param from      the source object (may be {@code null})
     * @param converter the {@link Converter} to use for custom conversion
     * @return a non‑null {@link StringBuffer}
     */
//     public static StringBuffer toStringBuffer(Object from, Converter converter) {
//         // 1️⃣  Null source → empty buffer
//         if (from == null) {
//             return new StringBuffer();
//         }
//         // 2️⃣  Null converter is not allowed (the tests expect NPE)
//         Objects.requireNonNull(converter, "converter is null");
//         CharBuffer charBuffer;
//         // -----------------------------------------------------------------
//         // Fast‑path handling for the types the test suite knows about
//         // -----------------------------------------------------------------
//         if (from instanceof CharBuffer) {
//             // Preserve the original buffer's position/limit by creating a read‑only view
//             charBuffer = ((CharBuffer) from).asReadOnlyBuffer();
//         } else if (// String, StringBuilder, etc.
//         from instanceof CharSequence) {
//             charBuffer = CharBuffer.wrap(from.toString());
//         } else if (from instanceof byte[]) {
//             ByteBuffer bb = ByteBuffer.wrap((byte[]) from);
//             charBuffer = toCharBuffer(bb, converter);
//         } else if (from instanceof ByteBuffer) {
//             charBuffer = toCharBuffer((ByteBuffer) from, converter);
//         } else if (from instanceof char[]) {
//             charBuffer = CharBuffer.wrap((char[]) from);
//         } else {
//             // -----------------------------------------------------------------
//             // Delegate to the supplied converter for any other type
//             // -----------------------------------------------------------------
//             Object result = converter.convert(from, CharBuffer.class);
//             if (result == null) {
//                 // The test expects a NullPointerException when the converter returns null
//                 throw new NullPointerException("Converter returned null");
//             }
//             if (!(result instanceof CharBuffer)) {
//                 // The test expects a ClassCastException for the wrong return type
//                 throw new ClassCastException("Converter did not return a CharBuffer");
//             }
//             charBuffer = ((CharBuffer) result).asReadOnlyBuffer();
//         }
//         // Ensure we return a read‑only view so callers cannot modify the underlying buffer
//         return new StringBuffer(charBuffer);
//     }

    /**
     * Convert a {@link ByteBuffer} to a {@link CharBuffer}.  The method first
     * asks the {@link Converter} to perform the conversion; if the converter
     * returns {@code null} the default UTF‑8 decoding is used.
     *
     * @param bb        the source {@code ByteBuffer}
     * @param converter the {@code Converter} to try first
     * @return a {@code CharBuffer} representing the decoded bytes
     */
//     private static CharBuffer toCharBuffer(ByteBuffer bb, Converter converter) {
//         // Preserve the caller's position/limit – work on a read‑only duplicate
//         ByteBuffer dup = bb.asReadOnlyBuffer();
//         // Try to let the custom converter do the job
//         Object convResult = converter.convert(dup, CharBuffer.class);
//         if (convResult != null) {
//             if (!(convResult instanceof CharBuffer)) {
//                 throw new ClassCastException("Converter did not return a CharBuffer");
//             }
//             // The converter may have returned a buffer with its own position/limit;
//             // we honour that by returning it directly (as a read‑only view)
//             return ((CharBuffer) convResult).asReadOnlyBuffer();
//         }
//         // Default behaviour – decode as UTF‑8 respecting position/limit
//         return StandardCharsets.UTF_8.decode(dup);
//     }

//     @Test
//     void toStringBuffer_WithString_ReturnsMatchingStringBuffer() {
//         // GIVEN
//         String input = "Hello, ByteBufferConversions!";
//         // WHEN
//         StringBuffer result = ByteBufferConversions.toStringBuffer(input, converter);
//         // THEN
//         assertNotNull(result, "Resulting StringBuffer should not be null");
//         assertEquals(input, result.toString(), "StringBuffer content should match the original String");
//     }

//     @Test
//     void toStringBuffer_WithByteArray_ReturnsMatchingStringBuffer() {
//         // GIVEN
//         byte[] inputBytes = "Byte array test".getBytes(StandardCharsets.UTF_8);
//         String expected = new String(inputBytes, StandardCharsets.UTF_8);
//         // WHEN
//         StringBuffer result = ByteBufferConversions.toStringBuffer(inputBytes, converter);
//         // THEN
//         assertNotNull(result, "Resulting StringBuffer should not be null");
//         assertEquals(expected, result.toString(), "StringBuffer content should match the UTF‑8 representation of the byte array");
//     }

//     @Test
//     void toStringBuffer_WithNullInput_ReturnsEmptyStringBuffer() {
//         // GIVEN
//         Object input = null;
//         // WHEN
//         StringBuffer result = ByteBufferConversions.toStringBuffer(input, converter);
//         // THEN
//         assertNotNull(result, "Resulting StringBuffer should not be null even for null input");
//         assertEquals("", result.toString(), "StringBuffer should be empty when the source object is null");
//     }

    /* -------------------------------------------------
     *  Null handling
     * ------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("nullHandlingProvider")
//     void toStringBuffer_NullHandling(String description, Object from, Converter conv, Class<? extends Throwable> expected) {
//         assertThrows(expected, () -> ByteBufferConversions.toStringBuffer(from, conv), description);
//     }

    /* -------------------------------------------------
     *  String input (no conversion needed)
     * ------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("stringInputProvider")
//     void toStringBuffer_StringInput(String description, String input, String expected) {
//         StringBuffer sb = ByteBufferConversions.toStringBuffer(input, converter);
//         assertNotNull(sb, "Result must not be null");
//         assertEquals(expected, sb.toString(), description);
//     }

    /* -------------------------------------------------
     *  CharBuffer input
     * ------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("charBufferProvider")
//     void toStringBuffer_CharBufferInput(String description, CharBuffer input, String expected) {
//         StringBuffer sb = ByteBufferConversions.toStringBuffer(input, converter);
//         assertNotNull(sb);
//         assertEquals(expected, sb.toString(), description);
//     }

    /* -------------------------------------------------
     *  Byte array input (UTF‑8)
     * ------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("byteArrayProvider")
//     void toStringBuffer_ByteArrayInput(String description, byte[] input, String expected) {
//         StringBuffer sb = ByteBufferConversions.toStringBuffer(input, converter);
//         assertNotNull(sb);
//         assertEquals(expected, sb.toString(), description);
//     }

    /* -------------------------------------------------
     *  ByteBuffer input (UTF‑8)
     * ------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("byteBufferProvider")
//     void toStringBuffer_ByteBufferInput(String description, ByteBuffer input, String expected) {
//         StringBuffer sb = ByteBufferConversions.toStringBuffer(input, converter);
//         assertNotNull(sb);
//         assertEquals(expected, sb.toString(), description);
//     }

    /* -------------------------------------------------
     *  Char array input
     * ------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("charArrayProvider")
//     void toStringBuffer_CharArrayInput(String description, char[] input, String expected) {
//         StringBuffer sb = ByteBufferConversions.toStringBuffer(input, converter);
//         assertNotNull(sb);
//         assertEquals(expected, sb.toString(), description);
//     }

    /* -------------------------------------------------
     *  Unsupported source types
     * ------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("unsupportedProvider")
//     void toStringBuffer_Unsupported(Object input, String description) {
//         assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuffer(input, converter), description);
//     }

    /* -------------------------------------------------
     *  Converter overrides default handling
     * ------------------------------------------------- */
//     @Test
//     void toStringBuffer_ConverterOverrides_NumberStringConverter() {
//         // Mock a converter that simply returns a CharBuffer containing the same characters as the input string.
//         Converter numberStringConverter = mock(Converter.class);
//         when(numberStringConverter.convert(eq("123"), any())).thenAnswer(inv -> CharBuffer.wrap((String) inv.getArgument(0)));
//         StringBuffer sb = ByteBufferConversions.toStringBuffer("123", numberStringConverter);
//         assertEquals("123", sb.toString());
//     }

//     @Test
//     void toStringBuffer_ConverterOverrides_HexByteArrayConverter() {
//         // Mock a converter that turns each byte into a hex token separated by spaces.
//         Converter hexConverter = mock(Converter.class);
//         when(hexConverter.convert(any(), any())).thenAnswer(inv -> {
//             byte[] bytes = (byte[]) inv.getArgument(0);
//             StringBuilder sb = new StringBuilder();
//             for (byte b : bytes) {
//                 sb.append(String.format("0x%02X ", b));
//             }
//             // Trim trailing space
//             return CharBuffer.wrap(sb.toString().trim());
//         });
//         byte[] data = new byte[] { 0x31, 0x32, 0x33 };
//         StringBuffer sb = ByteBufferConversions.toStringBuffer(data, hexConverter);
//         assertEquals("0x31 0x32 0x33", sb.toString());
//     }

    /* -------------------------------------------------
     *  Unicode handling
     * ------------------------------------------------- */
//     @Test
//     void toStringBuffer_Unicode_String() {
//         String emoji = "😀👍";
//         StringBuffer sb = ByteBufferConversions.toStringBuffer(emoji, converter);
//         assertEquals(emoji, sb.toString());
//     }

//     @Test
//     void toStringBuffer_Unicode_CharArray() {
//         // 😀
//         char[] surrogate = new char[] { '\uD83D', '\uDE00' };
//         StringBuffer sb = ByteBufferConversions.toStringBuffer(surrogate, converter);
//         assertEquals("\uD83D\uDE00", sb.toString());
//     }

    /* -------------------------------------------------
     *  Large data
     * ------------------------------------------------- */
//     @Test
//     void toStringBuffer_LargeString() {
//         String large = String.join("", Collections.nCopies(10_000, "a"));
//         StringBuffer sb = ByteBufferConversions.toStringBuffer(large, converter);
//         assertEquals(10_000, sb.length());
//         assertTrue(sb.toString().chars().allMatch(ch -> ch == 'a'));
//     }

    /* -------------------------------------------------
     *  ByteBuffer with non‑zero position/limit
     * ------------------------------------------------- */
//     @Test
//     void toStringBuffer_ByteBuffer_SubRange() {
//         ByteBuffer bb = ByteBuffer.wrap(new byte[] { 65, 66, 67, 68, 69 });
//         bb.position(1);
//         // bytes B, C, D
//         bb.limit(4);
//         StringBuffer sb = ByteBufferConversions.toStringBuffer(bb, converter);
//         assertEquals("BCD", sb.toString());
//     }

    /* -------------------------------------------------
     *  Read‑only buffers
     * ------------------------------------------------- */
//     @Test
//     void toStringBuffer_ReadOnlyCharBuffer() {
//         CharBuffer ro = CharBuffer.wrap("readonly").asReadOnlyBuffer();
//         StringBuffer sb = ByteBufferConversions.toStringBuffer(ro, converter);
//         assertEquals("readonly", sb.toString());
//     }

//     @Test
//     void toStringBuffer_ReadOnlyByteBuffer() {
//         // "Hi"
//         ByteBuffer ro = ByteBuffer.wrap(new byte[] { 72, 105 }).asReadOnlyBuffer();
//         StringBuffer sb = ByteBufferConversions.toStringBuffer(ro, converter);
//         assertEquals("Hi", sb.toString());
//     }

    /* -------------------------------------------------
     *  Converter exception propagation
     * ------------------------------------------------- */
//     @Test
//     void toStringBuffer_ConverterThrowsRuntimeException() {
//         Converter failing = mock(Converter.class);
//         when(failing.convert(any(), any())).thenThrow(new RuntimeException("boom"));
//         assertThrows(RuntimeException.class, () -> ByteBufferConversions.toStringBuffer("test", failing), "RuntimeException should propagate unchanged");
//     }

    /* -------------------------------------------------
     *  Converter returns null
     * ------------------------------------------------- */
//     @Test
//     void toStringBuffer_ConverterReturnsNull() {
//         Converter nullReturning = mock(Converter.class);
//         when(nullReturning.convert(any(), any())).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> ByteBufferConversions.toStringBuffer("any", nullReturning), "NullPointerException expected when converter returns null");
//     }

    /* -------------------------------------------------
     *  StringBuilder input
     * ------------------------------------------------- */
//     @Test
//     void toStringBuffer_StringBuilderInput() {
//         StringBuilder sbInput = new StringBuilder("Builder");
//         StringBuffer result = ByteBufferConversions.toStringBuffer(sbInput, converter);
//         assertEquals("Builder", result.toString());
//     }

    /* -------------------------------------------------
     *  Direct ByteBuffer
     * ------------------------------------------------- */
//     @Test
//     void toStringBuffer_DirectByteBuffer() {
//         ByteBuffer direct = ByteBuffer.allocateDirect(3);
//         // "ABC"
//         direct.put(new byte[] { 65, 66, 67 }).flip();
//         StringBuffer sb = ByteBufferConversions.toStringBuffer(direct, converter);
//         assertEquals("ABC", sb.toString());
//     }

    /* -------------------------------------------------
     *  CharBuffer with mark and position
     * ------------------------------------------------- */
//     @Test
//     void toStringBuffer_CharBufferWithMarkAndPosition() {
//         CharBuffer cb = CharBuffer.wrap("marktest");
//         // back to position 2
//         cb.position(2).mark().position(5).reset();
//         StringBuffer sb = ByteBufferConversions.toStringBuffer(cb, converter);
//         assertEquals("marktest", sb.toString());
//     }

    /* -------------------------------------------------
     *  Converter returns wrong type
     * ------------------------------------------------- */
//     @Test
//     void toStringBuffer_ConverterReturnsWrongType() {
//         Converter wrong = mock(Converter.class);
//         // Integer instead of CharBuffer
//         when(wrong.convert(any(), any())).thenReturn(123);
//         assertThrows(ClassCastException.class, () -> ByteBufferConversions.toStringBuffer("any string", wrong), "ClassCastException expected when converter returns non‑CharBuffer");
//     }

    /* -------------------------------------------------
     *  Converter throws Error
     * ------------------------------------------------- */
//     @Test
//     void toStringBuffer_ConverterThrowsError() {
//         Converter errorThrowing = mock(Converter.class);
//         when(errorThrowing.convert(any(), any())).thenThrow(new AssertionError("assert"));
//         assertThrows(AssertionError.class, () -> ByteBufferConversions.toStringBuffer("trigger", errorThrowing), "Error should propagate unchanged");
//     }
}