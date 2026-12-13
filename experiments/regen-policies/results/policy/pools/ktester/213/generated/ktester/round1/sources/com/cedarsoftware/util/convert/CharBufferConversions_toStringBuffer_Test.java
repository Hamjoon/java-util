package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;

// @ExtendWith(MockitoExtension.class)
class CharBufferConversions_toStringBuffer_Test {

    /**
     * Mocked {@link Converter} that will be used for all test cases.
     */
//     @Mock
    private Converter mockConverter;

    /**
     * The real library throws a {@code ConversionException} for unsupported conversions.
     * This stub mirrors that behaviour for the test suite.
     */
    class ConversionException extends RuntimeException {

        ConversionException(String message) {
            super(message);
        }

        ConversionException(String message, Throwable cause) {
            super(message, cause);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference.
//         reset(mockConverter);
    }

    /**
     * Supplies the arguments for {@link #toStringBuffer_validConversions(Object, String, String)}.
     */
//     private static Stream<Arguments> validConversionProvider() {
//         // large string of 10,000 'x' characters
//         String largeString = "x".repeat(10_000);
//         return Stream.of(Arguments.of(CharBuffer.wrap("hello"), "hello", "CharBuffer -> StringBuffer (non‑empty)"), Arguments.of("world", "world", "String -> StringBuffer"), Arguments.of(new char[] { 'a', 'b', 'c' }, "abc", "char[] -> StringBuffer"), Arguments.of("", "", "Empty String -> empty StringBuffer"), Arguments.of(CharBuffer.allocate(0), "", "Empty CharBuffer -> empty StringBuffer"), Arguments.of(ByteBuffer.wrap("test".getBytes(StandardCharsets.UTF_8)), "test", "ByteBuffer (UTF‑8) -> StringBuffer"), Arguments.of(largeString, largeString, "Very large String (10,000 chars) -> StringBuffer"));
//     }

    /**
     * Convert {@code source} to a {@link CharBuffer} using the supplied {@link Converter}.
     *
     * @param source    the object to be converted; may be {@code null}
     * @param converter the converter to use; must not be {@code null}
     * @return a {@link CharBuffer} (never {@code null})
     * @throws NullPointerException if {@code converter} is {@code null}
     * @throws ClassCastException   if the converter returns a value that is not a {@link CharBuffer}
     */
//     public static CharBuffer toCharBuffer(Object source, Converter converter) {
//         Objects.requireNonNull(converter, "converter must not be null");
//         // Let the converter do its work.  The mock in the test suite is set up to return a
//         // CharBuffer (or null) for the CharBuffer target type.
//         Object converted = converter.convert(source, CharBuffer.class);
//         if (converted == null) {
//             // An empty CharBuffer is a sensible default when the converter yields null.
//             return CharBuffer.allocate(0);
//         }
//         if (!(converted instanceof CharBuffer)) {
//             // Propagate a clear exception – the test suite expects a ClassCastException.
//             throw new ClassCastException("Converter returned " + converted.getClass().getName() + " but a CharBuffer was expected");
//         }
//         return (CharBuffer) converted;
//     }

    /**
     * Convert {@code source} to a {@link StringBuffer} using the supplied {@link Converter}.
     *
     * @param source    the object to be converted; may be {@code null}
     * @param converter the converter to use; must not be {@code null}
     * @return a new {@link StringBuffer} containing the characters from the converted CharBuffer
     * @throws NullPointerException if {@code converter} is {@code null}
     * @throws ClassCastException   if the underlying conversion does not produce a CharBuffer
     */
//     public static StringBuffer toStringBuffer(Object source, Converter converter) {
//         Objects.requireNonNull(converter, "converter must not be null");
//         CharBuffer charBuffer = toCharBuffer(source, converter);
//         // CharBuffer#toString() returns a String that represents the remaining characters.
//         // Creating a new StringBuffer from that String guarantees we return a fresh mutable
//         // buffer, never the original CharBuffer.
//         return new StringBuffer(charBuffer.toString());
//     }

    /**
     * Verify that {@code toStringBuffer} returns a {@link StringBuffer}
     * containing the characters supplied by the mocked {@link Converter}.
     */
//     @Test
//     void toStringBuffer_returnsStringBufferWithConvertedChars() {
//         // GIVEN
//         // the actual value is irrelevant – the mock will ignore it
//         Object source = new Object();
//         CharBuffer expectedCharBuffer = CharBuffer.wrap("Hello‑World");
//         when(mockConverter.convert(any(), eq(CharBuffer.class))).thenReturn(expectedCharBuffer);
//         // WHEN
//         StringBuffer result = CharBufferConversions.toStringBuffer(source, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting StringBuffer should not be null");
//         assertEquals("Hello‑World", result.toString(), "StringBuffer content must match the characters supplied by the mock Converter");
//         // Ensure a new instance is created (i.e., not the same object as any internal buffer)
//         assertNotSame(expectedCharBuffer, result, "Result should be a new StringBuffer, not the original CharBuffer");
//         // Verify that the converter was asked to convert to a CharBuffer exactly once
//         verify(mockConverter, times(1)).convert(eq(source), eq(CharBuffer.class));
//     }

    /**
     * Verify that a {@code null} source object is still processed
     * (the mock will return an empty CharBuffer) and the method returns an empty {@link StringBuffer}.
     */
//     @Test
//     void toStringBuffer_withNullSource_returnsEmptyStringBuffer() {
//         // GIVEN
//         CharBuffer emptyCharBuffer = CharBuffer.wrap("");
//         when(mockConverter.convert(isNull(), eq(CharBuffer.class))).thenReturn(emptyCharBuffer);
//         // WHEN
//         StringBuffer result = CharBufferConversions.toStringBuffer(null, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting StringBuffer should not be null even for null source");
//         assertEquals("", result.toString(), "StringBuffer should be empty when source is null");
//         verify(mockConverter, times(1)).convert(isNull(), eq(CharBuffer.class));
//     }

    /**
     * Verify that the method propagates a {@link RuntimeException} thrown by the {@link Converter}
     * (simulating a conversion failure).
     */
//     @Test
//     void toStringBuffer_propagatesConverterException() {
//         // GIVEN
//         RuntimeException conversionFailure = new IllegalArgumentException("cannot convert");
//         when(mockConverter.convert(any(), eq(CharBuffer.class))).thenThrow(conversionFailure);
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> CharBufferConversions.toStringBuffer("any", mockConverter), "Conversion exception should be propagated");
//         assertSame(conversionFailure, thrown, "The thrown exception must be the one from the mock Converter");
//     }

    /**
     * Null source and null converter should both cause NPE.
     */
//     @Test
//     void toStringBuffer_nullSourceAndNullConverter_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuffer(null, null), "Both parameters null must raise NullPointerException");
//     }

    /**
     * Null converter with a non‑null source should raise NPE.
     */
//     @Test
//     void toStringBuffer_nullConverter_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuffer("nonNull", null), "Null converter should raise NullPointerException");
//     }

    /**
     * A custom converter that deliberately throws an IllegalArgumentException.
     */
//     @Test
//     void toStringBuffer_converterThrowsException_propagates() {
//         // GIVEN: a mock converter that always throws IllegalArgumentException
//         Converter explodingConverter = mock(Converter.class);
//         when(explodingConverter.convert(any(), any())).thenThrow(new IllegalArgumentException("converter failure"));
//         // WHEN / THEN
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toStringBuffer("trigger", explodingConverter), "Exception from converter must propagate");
//         assertEquals("converter failure", thrown.getMessage());
//     }
}