package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toClass_Test {

    private Converter converter;

    @Mock
    private Converter // used for the "converter null / options null / classloader null" cases
    mockConverter;

    @Mock
    private ConverterOptions // mock options returned by mockConverter
    mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // Using a fresh, default options object for each test.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        converter = null;
    }

    private static Stream<Arguments> successCases() {
        return Stream.of(// simple class name
        Arguments.of("Valid class name without surrounding whitespace", "java.lang.String", String.class), // leading/trailing whitespace should be trimmed
        Arguments.of("Class name with surrounding whitespace", "  java.util.List  ", java.util.List.class), // newline / tab characters are trimmed as well
        Arguments.of("Class name surrounded by newline and tab characters", "\n\tjava.math.BigDecimal \t\n", java.math.BigDecimal.class), // array descriptor for String[]
        Arguments.of("Array class descriptor for String[]", "[Ljava.lang.String;", String[].class));
    }

    private static Stream<Arguments> errorCases() {
        return Stream.of(// null from argument – NPE from the cast/trim
        Arguments.of("Null 'from' argument", null, NullPointerException.class), // non‑String from argument – ClassCastException from the cast
        Arguments.of("Non‑String 'from' argument (Integer)", 123, ClassCastException.class), // empty string after trim
        Arguments.of("Empty string after trim", "", IllegalArgumentException.class), // whitespace only string
        Arguments.of("String containing only whitespace characters", "   \t\n  ", IllegalArgumentException.class), // class name that does not exist
        Arguments.of("Non‑existent class name", "com.example.DoesNotExist", IllegalArgumentException.class), // primitive type name – not a reference class
        Arguments.of("Primitive type name 'int'", "int", IllegalArgumentException.class));
    }

    @Test
    void toClass_ValidClassName_ReturnsClass() {
        Object from = "java.lang.String";
        Class<?> result = StringConversions.toClass(from, converter);
        assertEquals(String.class, result);
    }

    @Test
    void toClass_ValidClassNameWithWhitespace_TrimmedAndReturned() {
        Object from = "  java.util.ArrayList  ";
        Class<?> result = StringConversions.toClass(from, converter);
        assertEquals(ArrayList.class, result);
    }

    @Test
    void toClass_InvalidClassName_ThrowsIllegalArgumentException() {
        Object from = "non.existent.ClassXYZ";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toClass(from, converter));
        assertTrue(ex.getMessage().contains("Cannot convert String"));
    }

    /* -------------------------------------------------------------
     *  Success cases – parameterized
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successCases")
    void toClass_Success(String description, Object from, Class<?> expected) {
        Class<?> result = StringConversions.toClass(from, converter);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Error cases – parameterized
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorCases")
    void toClass_Error(String description, Object from, Class<? extends Throwable> expectedException) {
        Throwable thrown = assertThrows(expectedException, () -> StringConversions.toClass(from, converter));
        // For IllegalArgumentException we also verify the message contains a hint.
        if (expectedException == IllegalArgumentException.class) {
            assertTrue(thrown.getMessage().contains("Cannot convert String"), "Message should mention conversion failure");
        }
    }

    /* -------------------------------------------------------------
     *  Converter‑related error cases – using Mockito
     * ------------------------------------------------------------- */
    @Test
    void toClass_ConverterIsNull_ThrowsNullPointerException() {
        Object from = "java.lang.String";
        assertThrows(NullPointerException.class, () -> StringConversions.toClass(from, null));
    }

    @Test
    void toClass_ConverterOptionsIsNull_ThrowsNullPointerException() {
        // mockConverter.getOptions() returns null
        when(mockConverter.getOptions()).thenReturn(null);
        Object from = "java.lang.Integer";
        assertThrows(NullPointerException.class, () -> StringConversions.toClass(from, mockConverter));
    }

    @Test
    void toClass_ConverterClassLoaderIsNull_ThrowsNullPointerException() {
        // mockOptions.getClassLoader() returns null
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getClassLoader()).thenReturn(null);
        Object from = "java.util.Date";
        assertThrows(NullPointerException.class, () -> StringConversions.toClass(from, mockConverter));
    }
}