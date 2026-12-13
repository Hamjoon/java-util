package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toStringBuilder_Test {

    /**
     * Shared Converter instance – the method under test does not use it,
     *  but it must be supplied to match the signature.
     */
    private static Converter converter;

    /**
     * Simple POJO that overrides {@code toString()} so we can verify that the
     * method under test forwards the call correctly.
     */
    private static final class DummyObject {

        private final String value;

        DummyObject(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    /**
     * Custom object whose {@code toString()} returns the constant "custom".
     */
    private static final class CustomObject {

        @Override
        public String toString() {
            return "custom";
        }
    }

    /**
     * Object whose {@code toString()} returns {@code null}.
     */
    private static final class NullToStringObject {

        @Override
        public String toString() {
            return null;
        }
    }

    /**
     * Object whose {@code toString()} throws a {@link RuntimeException}.
     */
    private static final class CustomToStringThrows {

        @Override
        public String toString() {
            throw new RuntimeException("intentional runtime exception");
        }
    }

    /**
     * Object whose {@code toString()} throws an {@link AssertionError}.
     */
    private static final class ToStringThrowsError {

        @Override
        public String toString() {
            throw new AssertionError("assertion failure");
        }
    }

    /**
     * Object that returns a very large string (2 000 characters) from {@code toString()}.
     */
    private static final class LargeStringObject {

        @Override
        public String toString() {
            return "a".repeat(2000);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance. Using the default
        // (no‑arg) options provides the same behaviour as the original no‑arg
        // constructor in earlier versions of the library.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps GC in large test suites.
        converter = null;
    }

    private static Stream<Arguments> nullSourceProvider() {
        return Stream.of(// both null
        arguments(null, null), // non‑null dummy converter
        arguments(null, converter));
    }

    private static Stream<Arguments> typicalInputsProvider() {
        return Stream.of(arguments("hello", "hello"), arguments(123, "123"), arguments(new CustomObject(), "custom"), arguments("", ""));
    }

    private static Stream<Arguments> nonNullConverterProvider() {
        return Stream.of(arguments("world", "world"), arguments(new StringBuilder("sb"), "sb"), arguments(new StringBuffer("buf"), "buf"), arguments(CharBuffer.wrap("charbuf"), "charbuf"), arguments(Boolean.TRUE, "true"));
    }

    private static Stream<Arguments> unicodeAndLargeProvider() {
        String emoji = "😀 Unicode test 🧪";
        // 2 000 characters
        String large = "a".repeat(2000);
        return Stream.of(arguments(emoji, emoji), arguments(new LargeStringObject(), large));
    }

    @Test
    void toStringBuilder_NullInput_ReturnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        StringBuilder result = StringConversions.toStringBuilder(source, converter);
        // THEN
        assertNull(result, "Expected null when the source object is null");
    }

    @Test
    void toStringBuilder_NonNullInput_ReturnsStringBuilderWithCorrectContent() {
        // GIVEN
        Object source = new DummyObject("expected content");
        // WHEN
        StringBuilder result = StringConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result, "Result should not be null for non‑null input");
        assertEquals("expected content", result.toString(), "StringBuilder content must match the source object's toString()");
    }

    /**
     * --------------------------------------------------------------------
     *  Group: StringConversions.toStringBuilder (null source, various converters)
     * ---------------------------------------------------------------------
     */
    @ParameterizedTest(name = "[{index}] source=null, converter={1}")
    @MethodSource("nullSourceProvider")
    void toStringBuilder_NullSource_VariousConverters(Object source, Converter conv) {
        // WHEN
        StringBuilder result = StringConversions.toStringBuilder(source, conv);
        // THEN
        assertNull(result, "Method must return null when source is null irrespective of converter");
    }

    /**
     * --------------------------------------------------------------------
     *  Group: Typical non‑null inputs (String, Integer, custom object, empty string)
     * ---------------------------------------------------------------------
     */
    @ParameterizedTest(name = "[{index}] source={0}")
    @MethodSource("typicalInputsProvider")
    void toStringBuilder_TypicalInputs(Object source, String expected) {
        // WHEN
        StringBuilder result = StringConversions.toStringBuilder(source, null);
        // THEN
        assertNotNull(result, "Result must not be null for non‑null source");
        assertEquals(expected, result.toString(), "StringBuilder content should match expected value");
    }

    /**
     * --------------------------------------------------------------------
     *  Group: Non‑null converter (method should ignore the converter)
     * ---------------------------------------------------------------------
     */
    @ParameterizedTest(name = "[{index}] source={0}")
    @MethodSource("nonNullConverterProvider")
    void toStringBuilder_WithNonNullConverter(Object source, String expected) {
        // WHEN
        StringBuilder result = StringConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.toString());
    }

    /**
     * --------------------------------------------------------------------
     *  Group: Unicode & large strings
     * ---------------------------------------------------------------------
     */
    @ParameterizedTest(name = "[{index}] source={0}")
    @MethodSource("unicodeAndLargeProvider")
    void toStringBuilder_UnicodeAndLargeStrings(Object source, String expected) {
        // WHEN
        StringBuilder result = StringConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.toString());
    }

    /**
     * --------------------------------------------------------------------
     *  Group: Exception propagation – toString() returns null (NPE)
     * ---------------------------------------------------------------------
     */
    @Test
    void toStringBuilder_ToStringReturnsNull_ThrowsNPE() {
        // GIVEN
        Object source = new NullToStringObject();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toStringBuilder(source, null), "Expected NullPointerException when source.toString() returns null");
    }

    /**
     * --------------------------------------------------------------------
     *  Group: Exception propagation – toString() throws RuntimeException
     * ---------------------------------------------------------------------
     */
    @Test
    void toStringBuilder_ToStringThrowsRuntimeException_Propagates() {
        // GIVEN
        Object source = new CustomToStringThrows();
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> StringConversions.toStringBuilder(source, null), "RuntimeException from source.toString() must propagate");
    }

    /**
     * --------------------------------------------------------------------
     *  Group: Exception propagation – toString() throws AssertionError (Error)
     * ---------------------------------------------------------------------
     */
    @Test
    void toStringBuilder_ToStringThrowsError_Propagates() {
        // GIVEN
        Object source = new ToStringThrowsError();
        // WHEN / THEN
        AssertionError error = assertThrows(AssertionError.class, () -> StringConversions.toStringBuilder(source, null), "Error from source.toString() must propagate unchanged");
        assertEquals("assertion failure", error.getMessage());
    }
}