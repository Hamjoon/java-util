package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.nio.CharBuffer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toStringBuffer_Test {

    /**
     * Mocked Converter for interaction‑verification tests.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Real Converter used for functional tests.
     */
    private Converter realConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real Converter with default options.
//         realConverter = new Converter(new ConverterOptions());
        // Reset the mock before each test to avoid cross‑test interference.
        Mockito.reset(mockConverter);
    }

    static Stream<Arguments> standardConversionProvider() {
        return Stream.of(// String input
        Arguments.of("Hello World", null, "Hello World"), // char[] input
        Arguments.of(new char[] { 'J', 'a', 'v', 'a' }, null, "Java"), // CharBuffer input
        Arguments.of(CharBuffer.wrap("buffer"), null, "buffer"), // ByteBuffer containing ASCII bytes
        Arguments.of(ByteBuffer.wrap(new byte[] { 65, 66, 67 }), null, "ABC"), // raw byte[] input
        Arguments.of(new byte[] { 68, 69, 70 }, null, "DEF"), // Map input
        Arguments.of(Map.of("key", "value"), null, "{key=value}"), // StringBuilder input
        Arguments.of(new StringBuilder("builder"), null, "builder"));
    }

    static Stream<Arguments> nullAndEmptyProvider() {
        return Stream.of(// null source -> NullPointerException (the implementation creates a CharBuffer from null)
        Arguments.of(null, null, NullPointerException.class, "Passing a null source object should cause a NullPointerException"), // empty String
        Arguments.of("", null, "", "Empty String should result in empty StringBuffer"), // empty char[]
        Arguments.of(new char[0], null, "", "Empty char[] should result in empty StringBuffer"), // empty CharBuffer (capacity 0)
        Arguments.of(CharBuffer.allocate(0), null, "", "Empty CharBuffer should produce empty StringBuffer"), // empty ByteBuffer
        Arguments.of(ByteBuffer.allocate(0), null, "", "Empty ByteBuffer should produce empty StringBuffer"), // empty byte[]
        Arguments.of(new byte[0], null, "", "Empty byte[] should produce empty StringBuffer"), // empty Map
        Arguments.of(Map.of(), null, "{}", "Empty Map should be converted to \"{}\""), // empty StringBuilder
        Arguments.of(new StringBuilder(), null, "", "Empty StringBuilder should produce empty StringBuffer"));
    }

    /**
     * Verify that a plain {@code String} is converted to a {@link StringBuffer}
     * containing the same characters when using a real {@link Converter}.
     */
    @Test
    void toStringBuffer_withRealConverter_andStringInput_returnsEquivalentStringBuffer() {
        // GIVEN
        String source = "Hello, ByteBufferConversions!";
        // WHEN
        StringBuffer result = ByteBufferConversions.toStringBuffer(source, realConverter);
        // THEN
        assertNotNull(result, "Resulting StringBuffer should not be null");
        assertEquals(source, result.toString(), "StringBuffer content should match the original String");
    }

    /**
     * Verify that the method delegates to {@code Converter.convert(..., CharBuffer.class)}
     * and correctly wraps the returned {@link CharBuffer} in a {@link StringBuffer}.
     */
    @Test
    void toStringBuffer_withMockedConverter_delegatesToConvertAndWrapsResult() {
        // GIVEN
        Object dummySource = new Object();
        CharBuffer stubbedCharBuffer = CharBuffer.wrap("mocked‑value");
        when(mockConverter.convert(any(), eq(CharBuffer.class))).thenReturn(stubbedCharBuffer);
        // WHEN
        StringBuffer result = ByteBufferConversions.toStringBuffer(dummySource, mockConverter);
        // THEN
        verify(mockConverter, times(1)).convert(eq(dummySource), eq(CharBuffer.class));
        assertNotNull(result, "Resulting StringBuffer should not be null");
        assertEquals(stubbedCharBuffer.toString(), result.toString(), "StringBuffer should contain the characters from the mocked CharBuffer");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("standardConversionProvider")
    void standardConversions(Object from, Converter converter, String expected) {
        StringBuffer result = ByteBufferConversions.toStringBuffer(from, converter);
        assertNotNull(result, "Result should not be null");
        assertEquals(expected, result.toString(), "The StringBuffer content does not match the expected value");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullAndEmptyProvider")
    void nullAndEmptyInputs(Object from, Converter converter, Object expected, String description) {
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expect an exception
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> ByteBufferConversions.toStringBuffer(from, converter), description);
        } else {
            // Expect a normal result (empty string)
            StringBuffer result = ByteBufferConversions.toStringBuffer(from, converter);
            assertNotNull(result, "Result should not be null");
            assertEquals(expected, result.toString(), description);
        }
    }

    // -----------------------------------------------------------------
    @Test
    void unsupportedSourceType_throwsIllegalArgumentException() {
        Integer unsupported = Integer.valueOf(123);
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuffer(unsupported, null), "Unsupported source type should cause IllegalArgumentException");
    }

    // -----------------------------------------------------------------
    @Test
    void nullConverterWithConvertibleSource_throwsNullPointerException() {
        // Date requires the Converter to turn it into a CharBuffer; a null converter should NPE.
        Date date = new Date();
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toStringBuffer(date, null), "Null converter with a Date source should throw NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void converterThrowsRuntimeException_isPropagated() {
        // Arrange a mock converter that throws RuntimeException on convert(...)
        Converter throwingConverter = mock(Converter.class);
        when(throwingConverter.convert(any(), eq(CharBuffer.class))).thenThrow(new RuntimeException("forced failure"));
        // Act & Assert
        assertThrows(RuntimeException.class, () -> ByteBufferConversions.toStringBuffer("some string", throwingConverter), "RuntimeException thrown by Converter should propagate");
    }
}