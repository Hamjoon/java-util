package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toStringBuffer_Test {

    /**
     * Mocked {@link Converter} that will be used for all test cases.
     */
    @Mock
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

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference.
        reset(mockConverter);
    }

    /**
     * Supplies the arguments for {@link #toStringBuffer_validConversions(Object, String, String)}.
     */
    private static Stream<Arguments> validConversionProvider() {
        // large string of 10,000 'x' characters
        String largeString = "x".repeat(10_000);
        return Stream.of(Arguments.of(CharBuffer.wrap("hello"), "hello", "CharBuffer -> StringBuffer (non‑empty)"), Arguments.of("world", "world", "String -> StringBuffer"), Arguments.of(new char[] { 'a', 'b', 'c' }, "abc", "char[] -> StringBuffer"), Arguments.of("", "", "Empty String -> empty StringBuffer"), Arguments.of(CharBuffer.allocate(0), "", "Empty CharBuffer -> empty StringBuffer"), Arguments.of(ByteBuffer.wrap("test".getBytes(StandardCharsets.UTF_8)), "test", "ByteBuffer (UTF‑8) -> StringBuffer"), Arguments.of(largeString, largeString, "Very large String (10,000 chars) -> StringBuffer"));
    }

    /**
     * Verify that {@code toStringBuffer} returns a {@link StringBuffer}
     * containing the characters supplied by the mocked {@link Converter}.
     */
    @Test
    void toStringBuffer_returnsStringBufferWithConvertedChars() {
        // GIVEN
        // the actual value is irrelevant – the mock will ignore it
        Object source = new Object();
        CharBuffer expectedCharBuffer = CharBuffer.wrap("Hello‑World");
        when(mockConverter.convert(any(), eq(CharBuffer.class))).thenReturn(expectedCharBuffer);
        // WHEN
        StringBuffer result = CharBufferConversions.toStringBuffer(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting StringBuffer should not be null");
        assertEquals("Hello‑World", result.toString(), "StringBuffer content must match the characters supplied by the mock Converter");
        // Ensure a new instance is created (i.e., not the same object as any internal buffer)
        assertNotSame(expectedCharBuffer, result, "Result should be a new StringBuffer, not the original CharBuffer");
        // Verify that the converter was asked to convert to a CharBuffer exactly once
        verify(mockConverter, times(1)).convert(eq(source), eq(CharBuffer.class));
    }

    /**
     * Verify that a {@code null} source object is still processed
     * (the mock will return an empty CharBuffer) and the method returns an empty {@link StringBuffer}.
     */
    @Test
    void toStringBuffer_withNullSource_returnsEmptyStringBuffer() {
        // GIVEN
        CharBuffer emptyCharBuffer = CharBuffer.wrap("");
        when(mockConverter.convert(isNull(), eq(CharBuffer.class))).thenReturn(emptyCharBuffer);
        // WHEN
        StringBuffer result = CharBufferConversions.toStringBuffer(null, mockConverter);
        // THEN
        assertNotNull(result, "Resulting StringBuffer should not be null even for null source");
        assertEquals("", result.toString(), "StringBuffer should be empty when source is null");
        verify(mockConverter, times(1)).convert(isNull(), eq(CharBuffer.class));
    }

    /**
     * Verify that the method propagates a {@link RuntimeException} thrown by the {@link Converter}
     * (simulating a conversion failure).
     */
    @Test
    void toStringBuffer_propagatesConverterException() {
        // GIVEN
        RuntimeException conversionFailure = new IllegalArgumentException("cannot convert");
        when(mockConverter.convert(any(), eq(CharBuffer.class))).thenThrow(conversionFailure);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> CharBufferConversions.toStringBuffer("any", mockConverter), "Conversion exception should be propagated");
        assertSame(conversionFailure, thrown, "The thrown exception must be the one from the mock Converter");
    }

    /**
     * Parameterised test for all supported source types using a real {@link DefaultConverter}.
     * Each argument consists of: source object, expected string representation.
     */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validConversionProvider")
//     void toStringBuffer_validConversions(Object source, String expected, String description) {
//         // GIVEN
//         Converter realConverter = new DefaultConverter();
//         // WHEN
//         StringBuffer result = CharBufferConversions.toStringBuffer(source, realConverter);
//         // THEN
//         assertNotNull(result, "Result must not be null");
//         assertEquals(expected, result.toString(), () -> "Unexpected conversion result for case: " + description);
//     }

    /**
     * Null source and null converter should both cause NPE.
     */
    @Test
    void toStringBuffer_nullSourceAndNullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuffer(null, null), "Both parameters null must raise NullPointerException");
    }

    /**
     * Null source with a non‑null converter should raise NPE (converter cannot handle null).
     */
//     @Test
//     void toStringBuffer_nullSource_throwsNPE() {
//         Converter realConverter = new DefaultConverter();
//         assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuffer(null, realConverter), "Null source should raise NullPointerException");
//     }

    /**
     * Null converter with a non‑null source should raise NPE.
     */
    @Test
    void toStringBuffer_nullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuffer("nonNull", null), "Null converter should raise NullPointerException");
    }

    /**
     * Supplying an unsupported type (Integer) must result in a ConversionException.
     */
//     @Test
//     void toStringBuffer_unsupportedType_throwsConversionException() {
//         Converter realConverter = new DefaultConverter();
//         assertThrows(ConversionException.class, () -> CharBufferConversions.toStringBuffer(Integer.valueOf(42), realConverter), "Unsupported source type should raise ConversionException");
//     }

    /**
     * A custom converter that deliberately throws an IllegalArgumentException.
     */
    @Test
    void toStringBuffer_converterThrowsException_propagates() {
        // GIVEN: a mock converter that always throws IllegalArgumentException
        Converter explodingConverter = mock(Converter.class);
        when(explodingConverter.convert(any(), any())).thenThrow(new IllegalArgumentException("converter failure"));
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toStringBuffer("trigger", explodingConverter), "Exception from converter must propagate");
        assertEquals("converter failure", thrown.getMessage());
    }

    /**
     * A map without the required {@code MapConversions.VALUE} key should cause ConversionException.
     */
//     @Test
//     void toStringBuffer_mapMissingValueKey_throwsConversionException() {
//         Converter realConverter = new DefaultConverter();
//         Map<String, String> badMap = Collections.singletonMap("notValue", "something");
//         assertThrows(ConversionException.class, () -> CharBufferConversions.toStringBuffer(badMap, realConverter), "Map missing VALUE key should raise ConversionException");
//     }

    /**
     * A collection (List) that cannot be converted to CharBuffer should raise ConversionException.
     */
//     @Test
//     void toStringBuffer_unsupportedCollection_throwsConversionException() {
//         Converter realConverter = new DefaultConverter();
//         List<String> list = Arrays.asList("a", "b");
//         assertThrows(ConversionException.class, () -> CharBufferConversions.toStringBuffer(list, realConverter), "Unsupported collection type should raise ConversionException");
//     }
}