package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toCharBuffer_Test {

    /**
     * Converter used for all test cases.
     */
    private static Converter converter;

    /**
     * Default converter – used when the test case does not supply a custom one.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Converter with default options – no overrides are needed for these tests.
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
//         defaultConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
        defaultConverter = null;
    }

    /* --------------------------------------------------------------
     *  Helper methods for creating mock converters
     * -------------------------------------------------------------- */
    private static Converter mockPrefixConverter(String prefix) {
        Converter mock = mock(Converter.class);
        // The library’s toString(...) eventually asks the converter to convert a CharSequence to a String.
        // We therefore stub any conversion that returns a String.
        when(mock.convert(any(), eq(String.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return prefix + (arg == null ? "null" : arg.toString());
        });
        return mock;
    }

    private static Converter mockUpperCaseConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(String.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg == null ? null : arg.toString().toUpperCase(Locale.ROOT);
        });
        return mock;
    }

    private static Converter mockPrefixSuffixConverter(String prefix, String suffix) {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(String.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return prefix + (arg == null ? "null" : arg.toString()) + suffix;
        });
        return mock;
    }

    private static Converter mockNullReturningConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(String.class))).thenReturn(null);
        return mock;
    }

    private static Converter mockThrowingConverter(RuntimeException ex) {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(String.class))).thenThrow(ex);
        return mock;
    }

    /* --------------------------------------------------------------
     *  Parameter source factories – one per logical group
     * -------------------------------------------------------------- */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// null / null → "null"
        Arguments.of(null, null, "null"), // plain String
        Arguments.of("Hello World", null, "Hello World"), // byte array ASCII
        Arguments.of("byte array".getBytes(StandardCharsets.UTF_8), null, "byte array"), // unsupported int[] → Object.toString()
        Arguments.of(new int[] { 1, 2, 3 }, null, "[I@" + Integer.toHexString(System.identityHashCode(new int[] { 1, 2, 3 })).toUpperCase()), // custom converter that prepends "converted:"
        Arguments.of("custom", mockPrefixConverter("converted:"), "converted:custom"), // byte array with non‑printable bytes + prefixing converter
        Arguments.of(new byte[] { (byte) -1, (byte) -2 }, mockPrefixConverter("converted:"), "converted:\uFFFD\uFFFD"));
    }

    private static Stream<Arguments> charSequenceProvider() {
        return Stream.of(Arguments.of(new StringBuilder("builder"), null, "builder"), Arguments.of(new StringBuffer("buffer"), null, "buffer"), Arguments.of(CharBuffer.wrap("charbuf"), null, "charbuf"));
    }

    private static Stream<Arguments> emptyInputProvider() {
        return Stream.of(Arguments.of("", null, ""), Arguments.of(new byte[] {}, null, ""), Arguments.of(new StringBuilder(), null, ""));
    }

    private static Stream<Arguments> unicodeByteArrayProvider() {
        return Stream.of(Arguments.of(new byte[] { (byte) 0xC3, (byte) 0xA9 }, null, "é"), Arguments.of(new byte[] { (byte) 0xF0, (byte) 0x9F, (byte) 0x98, (byte) 0x81 }, null, "😁"));
    }

    private static Stream<Arguments> customConverterTransformProvider() {
        return Stream.of(// upper‑case converter
        Arguments.of("caseTest", mockUpperCaseConverter(), "CASETEST"), // prefix‑suffix converter
        Arguments.of(new byte[] { 65, 66 }, mockPrefixSuffixConverter("<", ">"), "<AB>"));
    }

    private static Stream<Arguments> nullReturningConverterProvider() {
        return Stream.of(Arguments.of("nullResult", mockNullReturningConverter(), NullPointerException.class));
    }

    private static Stream<Arguments> nonStringObjectProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(12345), null, "12345"), Arguments.of(Arrays.asList(1, 2, 3), null, "[1, 2, 3]"), Arguments.of(new Object() {

            @Override
            public String toString() {
                return "customObj";
            }
        }, null, "customObj"));
    }

    private static Stream<Arguments> largeDataProvider() {
        StringBuilder sb = new StringBuilder(10000);
        for (int i = 0; i < 10000; i++) sb.append('x');
        String hundredThousandX = sb.toString();
        byte[] fiveThousandZeros = new byte[5000];
        String fiveThousandNulls = new String(fiveThousandZeros, StandardCharsets.UTF_8);
        return Stream.of(Arguments.of(hundredThousandX, null, hundredThousandX), Arguments.of(fiveThousandZeros, null, fiveThousandNulls));
    }

    private static Stream<Arguments> exceptionScenariosProvider() {
        // Object whose toString throws RuntimeException
        Object badObject = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("toString failure");
            }
        };
        // Converter that throws IllegalArgumentException
        Converter throwingConverter = mockThrowingConverter(new IllegalArgumentException("converter failure"));
        // Object whose toString returns null
        Object nullStringObject = new Object() {

            @Override
            public String toString() {
                return null;
            }
        };
        return Stream.of(Arguments.of(badObject, null, RuntimeException.class), Arguments.of("any", throwingConverter, IllegalArgumentException.class), Arguments.of(nullStringObject, null, NullPointerException.class));
    }

    @Test
    void toCharBuffer_WithStringInput_ReturnsWrappedCharBuffer() {
        // GIVEN
        String input = "hello world";
        // WHEN
        CharBuffer result = ByteArrayConversions.toCharBuffer(input, converter);
        // THEN
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals(input, result.toString(), "CharBuffer should wrap the exact string representation of the input");
    }

    @Test
    void toCharBuffer_WithByteArrayInput_ReturnsWrappedCharBuffer() {
        // GIVEN
        byte[] input = "byte array".getBytes(StandardCharsets.UTF_8);
        String expected = new String(input, StandardCharsets.UTF_8);
        // WHEN
        CharBuffer result = ByteArrayConversions.toCharBuffer(input, converter);
        // THEN
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals(expected, result.toString(), "CharBuffer should contain the string representation of the byte array");
    }

    @Test
    void toCharBuffer_WithCharArrayInput_ReturnsWrappedCharBuffer() {
        // GIVEN
        char[] input = new char[] { 'a', 'b', 'c', '1', '2', '3' };
        String expected = new String(input);
        // WHEN
        CharBuffer result = ByteArrayConversions.toCharBuffer(input, converter);
        // THEN
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals(expected, result.toString(), "CharBuffer should contain the string representation of the char array");
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("basicFunctionalityProvider")
    void toCharBuffer_BasicFunctionality(Object from, Converter converter, String expected) {
        // Arrange
        Converter used = (converter == null) ? defaultConverter : converter;
        // Act
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, used);
        // Assert
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.toString(), () -> "Unexpected CharBuffer content for input: " + Objects.toString(from));
    }

    @ParameterizedTest(name = "[{index}] CharSequence={0}")
    @MethodSource("charSequenceProvider")
    void toCharBuffer_CharSequenceInputs(Object from, Converter converter, String expected) {
        Converter used = (converter == null) ? defaultConverter : converter;
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, used);
        assertNotNull(result);
        assertEquals(expected, result.toString());
    }

    @ParameterizedTest(name = "[{index}] empty input={0}")
    @MethodSource("emptyInputProvider")
    void toCharBuffer_EmptyInputs(Object from, Converter converter, String expected) {
        Converter used = (converter == null) ? defaultConverter : converter;
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, used);
        assertNotNull(result);
        assertEquals(expected, result.toString());
        assertEquals(0, result.remaining(), "Remaining length of an empty CharBuffer must be 0");
    }

    @ParameterizedTest(name = "[{index}] Unicode bytes={0}")
    @MethodSource("unicodeByteArrayProvider")
    void toCharBuffer_UnicodeByteArrays(Object from, Converter converter, String expected) {
        Converter used = (converter == null) ? defaultConverter : converter;
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, used);
        assertNotNull(result);
        assertEquals(expected, result.toString());
    }

    @ParameterizedTest(name = "[{index}] custom converter={1}")
    @MethodSource("customConverterTransformProvider")
    void toCharBuffer_CustomConverterTransformations(Object from, Converter converter, String expected) {
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.toString());
    }

    @ParameterizedTest(name = "[{index}] null‑returning converter")
    @MethodSource("nullReturningConverterProvider")
    void toCharBuffer_NullReturningConverter(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ByteArrayConversions.toCharBuffer(from, converter), "Expected CharBuffer.wrap(null) to throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] non‑String object={0}")
    @MethodSource("nonStringObjectProvider")
    void toCharBuffer_NonStringObjects(Object from, Converter converter, String expected) {
        Converter used = (converter == null) ? defaultConverter : converter;
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, used);
        assertNotNull(result);
        assertEquals(expected, result.toString());
    }

    @ParameterizedTest(name = "[{index}] large data")
    @MethodSource("largeDataProvider")
    void toCharBuffer_LargeDataVolumes(Object from, Converter converter, String expected) {
        Converter used = (converter == null) ? defaultConverter : converter;
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, used);
        assertNotNull(result);
        assertEquals(expected.length(), result.length(), "CharBuffer length should match the expected string length");
        assertEquals(expected, result.toString(), "Content of the large CharBuffer does not match the expected value");
    }

    @ParameterizedTest(name = "[{index}] exception scenario")
    @MethodSource("exceptionScenariosProvider")
    void toCharBuffer_ExceptionScenarios(Object from, Converter converter, Class<? extends Throwable> expected) {
        Converter used = (converter == null) ? defaultConverter : converter;
        assertThrows(expected, () -> ByteArrayConversions.toCharBuffer(from, used), "Expected exception was not thrown");
    }
}