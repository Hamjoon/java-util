package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.CharBuffer;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toStringBuilder_Test {

    @Mock
    private Converter // Converter is not used by the method, a mock is sufficient.
    mockConverter;

    /* -----------------------------------------------------------
     *  Dummy Converter implementation used in a few test cases
     * ----------------------------------------------------------- */
//     private static final class DummyConverter extends Converter {

        @Override
        public String toString() {
            return "DummyConverter";
        }
    }

    /* -----------------------------------------------------------
     *  Helper objects used throughout the test suite
     * ----------------------------------------------------------- */
    private static final class SampleObject {

        private final String value;

        SampleObject(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "SampleObject:" + value;
        }
    }

    private static final class CustomObject {

        @Override
        public String toString() {
            return "custom";
        }
    }

    private static final class EmptyToStringObject {

        @Override
        public String toString() {
            return "";
        }
    }

    private static final class LargeStringObject {

        private final int length;

        LargeStringObject(int length) {
            this.length = length;
        }

        @Override
        public String toString() {
            // repeat 'x' length times
            return "x".repeat(length);
        }
    }

    private static final class BadToStringObject {

        @Override
        public String toString() {
            throw new RuntimeException("Bad toString");
        }
    }

    private static final class NullToStringObject {

        @Override
        public String toString() {
            return null;
        }
    }

    /* -----------------------------------------------------------
     *  Null Input Cases
     * ----------------------------------------------------------- */
    private static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of(null, null, null), Arguments.of(null, dummyConverter(), null));
    }

    /* -----------------------------------------------------------
     *  Non‑Null Input Cases
     * ----------------------------------------------------------- */
    private static Stream<Arguments> nonNullInputProvider() {
        return Stream.of(// Simple String
        Arguments.of("test", null, "test"), // Integer
        Arguments.of(123, null, "123"), // Custom object with overridden toString()
        Arguments.of(new CustomObject(), null, "custom"), // Existing StringBuilder – should produce a *new* instance
        Arguments.of(new StringBuilder("builder"), null, "builder"), // Converter instance as the source object (its toString() is used)
        Arguments.of(dummyConverter(), null, "DummyConverter"), // Converter instance with explicit converter argument
        Arguments.of(dummyConverter(), dummyConverter(), "DummyConverter"));
    }

    /* -----------------------------------------------------------
     *  Empty and Whitespace Cases
     * ----------------------------------------------------------- */
    private static Stream<Arguments> emptyAndWhitespaceProvider() {
        return Stream.of(Arguments.of("", null, ""), Arguments.of("   \t\n", null, "   \t\n"));
    }

    /* -----------------------------------------------------------
     *  Non‑String CharSequence Cases
     * ----------------------------------------------------------- */
    private static Stream<Arguments> charSequenceProvider() {
        return Stream.of(Arguments.of(new StringBuffer("buffer"), "buffer"), Arguments.of(CharBuffer.wrap("charbuf"), "charbuf"));
    }

    /* -----------------------------------------------------------
     *  Primitive Wrapper Cases
     * ----------------------------------------------------------- */
    private static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, "true"), Arguments.of(Double.valueOf(3.1415), "3.1415"));
    }

    /* -----------------------------------------------------------
     *  Null Return from toString Cases
     * ----------------------------------------------------------- */
    private static Stream<Arguments> nullToStringProvider() {
        return Stream.of(Arguments.of(new NullToStringObject(), null), Arguments.of(new NullToStringObject(), dummyConverter()));
    }

    /* -----------------------------------------------------------
     *  Factory for a mock Converter that returns a fixed toString()
     * ----------------------------------------------------------- */
    private static Converter dummyConverter() {
        Converter mock = mock(Converter.class);
        when(mock.toString()).thenReturn("DummyConverter");
        return mock;
    }

    @Test
    void toStringBuilder_returnsNullWhenInputIsNull() {
        // GIVEN
        Object input = null;
        // WHEN
        StringBuilder result = StringConversions.toStringBuilder(input, mockConverter);
        // THEN
        assertNull(result, "Expected null when the source object is null");
    }

    @Test
    void toStringBuilder_returnsStringBuilderWithObjectToString() {
        // GIVEN
        Object input = new SampleObject("test-value");
        // WHEN
        StringBuilder result = StringConversions.toStringBuilder(input, mockConverter);
        // THEN
        assertNotNull(result, "Resulting StringBuilder should not be null for non‑null input");
        assertEquals("SampleObject:test-value", result.toString(), "StringBuilder should contain the object's toString() value");
    }

    @Test
    void toStringBuilder_returnsStringBuilderForPlainString() {
        // GIVEN
        String input = "plain string";
        // WHEN
        StringBuilder result = StringConversions.toStringBuilder(input, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals("plain string", result.toString());
    }

    @ParameterizedTest(name = "[{index}] from={0} (class={0.getClass().getSimpleName()})")
    @MethodSource("nonNullInputProvider")
    void toStringBuilder_convertsVariousObjects(Object from, Converter converter, String expectedContent) {
        // WHEN
        StringBuilder result = StringConversions.toStringBuilder(from, converter);
        // THEN
        assertNotNull(result, "Result should never be null for non‑null input");
        assertEquals(expectedContent, result.toString(), "StringBuilder content must match the object's toString() value");
        // Special check for the StringBuilder source case – ensure independence
        if (from instanceof StringBuilder) {
            assertNotSame(from, result, "Result must be a different instance than the source StringBuilder");
        }
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\"")
    @MethodSource("emptyAndWhitespaceProvider")
    void toStringBuilder_preservesEmptyAndWhitespace(String from, Converter converter, String expected) {
        StringBuilder result = StringConversions.toStringBuilder(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.toString());
    }

    /* -----------------------------------------------------------
     *  Object with Empty toString
     * ----------------------------------------------------------- */
    @Test
    void toStringBuilder_objectWithEmptyToString_returnsEmptyStringBuilder() {
        StringBuilder result = StringConversions.toStringBuilder(new EmptyToStringObject(), mockConverter);
        assertNotNull(result);
        assertEquals("", result.toString());
    }

    /* -----------------------------------------------------------
     *  Large String Cases
     * ----------------------------------------------------------- */
    @Test
    void toStringBuilder_largeString_isFullyCopied() {
        int len = 2000;
        LargeStringObject large = new LargeStringObject(len);
        StringBuilder result = StringConversions.toStringBuilder(large, mockConverter);
        assertNotNull(result);
        assertEquals(len, result.length());
        assertTrue(result.toString().chars().allMatch(ch -> ch == 'x'), "All characters should be 'x'");
    }

    /* -----------------------------------------------------------
     *  Exception Propagation Cases
     * ----------------------------------------------------------- */
    @Test
    void toStringBuilder_propagatesExceptionFromToString() {
        BadToStringObject bad = new BadToStringObject();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toStringBuilder(bad, mockConverter));
        assertEquals("Bad toString", ex.getMessage());
    }

    /* -----------------------------------------------------------
     *  Converter Ignored With Side‑Effect Converter
     * ----------------------------------------------------------- */
    @Test
    void toStringBuilder_ignoresConverterSideEffects() {
        // Use a Mockito mock to verify that no interaction occurs.
        Converter sideEffectConverter = mock(Converter.class);
        StringBuilder result = StringConversions.toStringBuilder("converter-test", sideEffectConverter);
        assertNotNull(result);
        assertEquals("converter-test", result.toString());
        // The method must not call any method on the converter.
        verifyNoInteractions(sideEffectConverter);
    }

    /* -----------------------------------------------------------
     *  Identity Independence Cases (StringBuilder source)
     * ----------------------------------------------------------- */
    @Test
    void toStringBuilder_sourceStringBuilder_independenceCheck() {
        StringBuilder source = new StringBuilder("original");
        StringBuilder result = StringConversions.toStringBuilder(source, mockConverter);
        assertNotNull(result);
        assertEquals("original", result.toString());
        assertNotSame(source, result, "Result must be a different instance");
        // Mutate source after conversion – result must stay unchanged.
        source.append("-modified");
        assertEquals("original", result.toString(), "Modifying the source after conversion must not affect the result");
    }

    @ParameterizedTest(name = "[{index}] from={0.getClass().getSimpleName()}")
    @MethodSource("charSequenceProvider")
    void toStringBuilder_handlesOtherCharSequences(Object from, String expected) {
        StringBuilder result = StringConversions.toStringBuilder(from, mockConverter);
        assertNotNull(result);
        assertEquals(expected, result.toString());
    }

    @ParameterizedTest(name = "[{index}] from={0.getClass().getSimpleName()}")
    @MethodSource("primitiveWrapperProvider")
    void toStringBuilder_handlesPrimitiveWrappers(Object from, String expected) {
        StringBuilder result = StringConversions.toStringBuilder(from, mockConverter);
        assertNotNull(result);
        assertEquals(expected, result.toString());
    }

    @ParameterizedTest(name = "[{index}] from={0.getClass().getSimpleName()}, converter={1}")
    @MethodSource("nullToStringProvider")
    void toStringBuilder_nullReturnedFromToString_throwsNPE(Object from, Converter converter) {
        assertThrows(NullPointerException.class, () -> StringConversions.toStringBuilder(from, converter), "StringBuilder constructor should throw NPE when from.toString() returns null");
    }
}