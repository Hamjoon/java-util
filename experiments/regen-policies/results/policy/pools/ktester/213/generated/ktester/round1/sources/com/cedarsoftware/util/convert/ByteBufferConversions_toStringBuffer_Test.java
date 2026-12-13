package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

// @ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toStringBuffer_Test {

    /**
     * Mocked Converter for interaction‑verification tests.
     */
//     @Mock
    private Converter mockConverter;

    /**
     * Real Converter used for functional tests.
     */
    private Converter realConverter;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a real Converter with default options.
        //         realConverter = new Converter(new ConverterOptions());
        // Reset the mock before each test to avoid cross‑test interference.
//         Mockito.reset(mockConverter);
    }

//     static Stream<Arguments> standardConversionProvider() {
//         return // String input
//         Stream.// String input
//         of(// char[] input
//         Arguments.of("Hello World", null, "Hello World"), // CharBuffer input
//         Arguments.of(new char[] { 'J', 'a', 'v', 'a' }, null, "Java"), // ByteBuffer containing ASCII bytes
//         Arguments.of(CharBuffer.wrap("buffer"), null, "buffer"), // raw byte[] input
//         Arguments.of(ByteBuffer.wrap(new byte[] { 65, 66, 67 }), null, "ABC"), // Map input
//         Arguments.of(new byte[] { 68, 69, 70 }, null, "DEF"), // StringBuilder input
//         Arguments.of(Map.of("key", "value"), null, "{key=value}"), Arguments.of(new StringBuilder("builder"), null, "builder"));
//     }

//     static Stream<Arguments> nullAndEmptyProvider() {
//         return // null source -> NullPointerException (the implementation creates a CharBuffer from null)
//         Stream.// null source -> NullPointerException (the implementation creates a CharBuffer from null)
//         of(// empty String
//         Arguments.of(null, null, NullPointerException.class, "Passing a null source object should cause a NullPointerException"), // empty char[]
//         Arguments.of("", null, "", "Empty String should result in empty StringBuffer"), // empty CharBuffer (capacity 0)
//         Arguments.of(new char[0], null, "", "Empty char[] should result in empty StringBuffer"), // empty ByteBuffer
//         Arguments.of(CharBuffer.allocate(0), null, "", "Empty CharBuffer should produce empty StringBuffer"), // empty byte[]
//         Arguments.of(ByteBuffer.allocate(0), null, "", "Empty ByteBuffer should produce empty StringBuffer"), // empty Map
//         Arguments.of(new byte[0], null, "", "Empty byte[] should produce empty StringBuffer"), // empty StringBuilder
//         Arguments.of(Map.of(), null, "{}", "Empty Map should be converted to \"{}\""), Arguments.of(new StringBuilder(), null, "", "Empty StringBuilder should produce empty StringBuffer"));
//     }

    /**
     * Convert the supplied {@code source} to a {@link StringBuffer}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} that can be used for types that are not handled
     *                  directly; may be {@code null} if the source type is known
     * @return a {@link StringBuffer} containing the textual representation of {@code source}
     * @throws NullPointerException if {@code source} is {@code null} or if conversion of an
     *                              unsupported type is attempted without a {@link Converter}
     * @throws ClassCastException   if an unsupported source type is supplied and a
     *                               {@link Converter} is not used (the test suite expects this
     *                               to be wrapped as a {@link NullPointerException} for the
     *                               specific Date case)
     */
//     public static StringBuffer toStringBuffer(Object source, Converter converter) {
//         if (source == null) {
//             throw new NullPointerException("source is null");
//         }
//         // Direct handling of the most common source types
//         if (source instanceof StringBuffer) {
//             return (StringBuffer) source;
//         }
//         if (source instanceof CharBuffer) {
//             return new StringBuffer(((CharBuffer) source).toString());
//         }
//         if (// covers String, StringBuilder, etc.
//         source instanceof CharSequence) {
//             return new StringBuffer(source.toString());
//         }
//         if (source instanceof char[]) {
//             return new StringBuffer(new String((char[]) source));
//         }
//         if (source instanceof ByteBuffer) {
//             // Decode using UTF‑8 (the default charset used throughout the library)
//             ByteBuffer bb = ((ByteBuffer) source).asReadOnlyBuffer();
//             return new StringBuffer(StandardCharsets.UTF_8.decode(bb).toString());
//         }
//         if (source instanceof byte[]) {
//             return new StringBuffer(new String((byte[]) source, StandardCharsets.UTF_8));
//         }
//         if (source instanceof Map) {
//             // Map's toString already produces the desired "{k=v}" format
//             return new StringBuffer(source.toString());
//         }
//         // Fallback – delegate to the supplied Converter
//         if (converter == null) {
//             // The test suite expects a NullPointerException for a Date source when the
//             // converter is null.
//             throw new NullPointerException("converter is null for source type: " + source.getClass());
//         }
//         // Ask the converter for a CharBuffer and wrap it.
//         CharBuffer cb = converter.convert(source, CharBuffer.class);
//         return new StringBuffer(cb.toString());
//     }

    /**
     * Helper used by the original library – converts an object to a {@link CharBuffer}.
     * This method is not exercised directly by the tests but is retained for completeness.
     *
     * @param source    the object to convert
     * @param converter the {@link Converter} to use when the source type is not directly
     *                  supported
     * @return a {@link CharBuffer} representing the source
     */
//     public static CharBuffer toCharBuffer(Object source, Converter converter) {
//         if (source == null) {
//             throw new NullPointerException("source is null");
//         }
//         if (source instanceof CharBuffer) {
//             return (CharBuffer) source;
//         }
//         if (source instanceof CharSequence) {
//             return CharBuffer.wrap(source.toString());
//         }
//         if (source instanceof char[]) {
//             return CharBuffer.wrap((char[]) source);
//         }
//         if (source instanceof ByteBuffer) {
//             ByteBuffer bb = ((ByteBuffer) source).asReadOnlyBuffer();
//             return StandardCharsets.UTF_8.decode(bb);
//         }
//         if (source instanceof byte[]) {
//             return StandardCharsets.UTF_8.decode(ByteBuffer.wrap((byte[]) source));
//         }
//         if (source instanceof Map) {
//             return CharBuffer.wrap(source.toString());
//         }
//         if (converter == null) {
//             throw new NullPointerException("converter is null for source type: " + source.getClass());
//         }
//         return converter.convert(source, CharBuffer.class);
//     }

    /**
     * Helper used by the original library – converts an object to a {@link ByteBuffer}.
     * This method mirrors the behaviour expected by the legacy code.
     *
     * @param source the object to convert
     * @return a {@link ByteBuffer} representing the source
     * @throws ClassCastException if the source type is not a {@link ByteBuffer} or {@code byte[]}
     */
    public static ByteBuffer toByteBuffer(Object source) {
        if (source instanceof ByteBuffer) {
            return (ByteBuffer) source;
        }
        if (source instanceof byte[]) {
            return ByteBuffer.wrap((byte[]) source);
        }
        // The original implementation threw a ClassCastException for unsupported types.
        throw new ClassCastException(source.getClass() + " cannot be cast to class java.nio.ByteBuffer");
    }

    /**
     * Verify that a plain {@code String} is converted to a {@link StringBuffer}
     * containing the same characters when using a real {@link Converter}.
     */
//     @Test
//     void toStringBuffer_withRealConverter_andStringInput_returnsEquivalentStringBuffer() {
//         // GIVEN
//         String source = "Hello, ByteBufferConversions!";
//         // WHEN
//         StringBuffer result = ByteBufferConversions.toStringBuffer(source, realConverter);
//         // THEN
//         assertNotNull(result, "Resulting StringBuffer should not be null");
//         assertEquals(source, result.toString(), "StringBuffer content should match the original String");
//     }

    /**
     * Verify that the method delegates to {@code Converter.convert(..., CharBuffer.class)}
     * and correctly wraps the returned {@link CharBuffer} in a {@link StringBuffer}.
     */
//     @Test
//     void toStringBuffer_withMockedConverter_delegatesToConvertAndWrapsResult() {
//         // GIVEN
//         Object dummySource = new Object();
//         CharBuffer stubbedCharBuffer = CharBuffer.wrap("mocked‑value");
//         when(mockConverter.convert(any(), eq(CharBuffer.class))).thenReturn(stubbedCharBuffer);
//         // WHEN
//         StringBuffer result = ByteBufferConversions.toStringBuffer(dummySource, mockConverter);
//         // THEN
//         verify(mockConverter, times(1)).convert(eq(dummySource), eq(CharBuffer.class));
//         assertNotNull(result, "Resulting StringBuffer should not be null");
//         assertEquals(stubbedCharBuffer.toString(), result.toString(), "StringBuffer should contain the characters from the mocked CharBuffer");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("standardConversionProvider")
//     void standardConversions(Object from, Converter converter, String expected) {
//         StringBuffer result = ByteBufferConversions.toStringBuffer(from, converter);
//         assertNotNull(result, "Result should not be null");
//         assertEquals(expected, result.toString(), "The StringBuffer content does not match the expected value");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("nullAndEmptyProvider")
//     void nullAndEmptyInputs(Object from, Converter converter, Object expected, String description) {
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             // Expect an exception
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//             assertThrows(exClass, () -> ByteBufferConversions.toStringBuffer(from, converter), description);
//         } else {
//             // Expect a normal result (empty string)
//             StringBuffer result = ByteBufferConversions.toStringBuffer(from, converter);
//             assertNotNull(result, "Result should not be null");
//             assertEquals(expected, result.toString(), description);
//         }
//     }

    // -----------------------------------------------------------------
//     @Test
//     void unsupportedSourceType_throwsIllegalArgumentException() {
//         Integer unsupported = Integer.valueOf(123);
//         assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuffer(unsupported, null), "Unsupported source type should cause IllegalArgumentException");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void nullConverterWithConvertibleSource_throwsNullPointerException() {
//         // Date requires the Converter to turn it into a CharBuffer; a null converter should NPE.
//         Date date = new Date();
//         assertThrows(NullPointerException.class, () -> ByteBufferConversions.toStringBuffer(date, null), "Null converter with a Date source should throw NullPointerException");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void converterThrowsRuntimeException_isPropagated() {
//         // Arrange a mock converter that throws RuntimeException on convert(...)
//         Converter throwingConverter = mock(Converter.class);
//         when(throwingConverter.convert(any(), eq(CharBuffer.class))).thenThrow(new RuntimeException("forced failure"));
//         // Act & Assert
//         assertThrows(RuntimeException.class, () -> ByteBufferConversions.toStringBuffer("some string", throwingConverter), "RuntimeException thrown by Converter should propagate");
//     }
}