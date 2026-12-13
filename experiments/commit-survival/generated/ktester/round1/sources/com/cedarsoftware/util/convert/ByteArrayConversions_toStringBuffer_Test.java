package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toStringBuffer_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Simple POJO with a deterministic {@code toString()} implementation.
     */
    private static final class CustomObject {

        private final String value;

        CustomObject(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomObject: " + value;
        }
    }

    /**
     * Object whose {@code toString()} deliberately throws an exception.
     */
    private static final class ExplodingObject {

        @Override
        public String toString() {
            throw new RuntimeException("ExplodingObject.toString() failure");
        }
    }

    /**
     * Initialise a default {@link Converter} once for the whole test run.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class provides a no‑arg constructor that uses default options.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up globally.
        converter = null;
    }

    /**
     * Supplies the exhaustive set of test cases derived from the JSON description.
     *
     * @return a stream of arguments for {@link #toStringBuffer_various(Object, String, Object)}
     */
    static Stream<Arguments> provideToStringBufferCases() {
        return Stream.of(// 1. both source and converter null
        Arguments.of(null, null, "null"), // 2. plain String
        Arguments.of("Hello World", null, "Hello World"), // 3. byte[] -> "Hello"
        Arguments.of(new byte[] { 72, 101, 108, 108, 111 }, null, "Hello"), // 4. char[] -> "Java"
        Arguments.of(new char[] { 'J', 'a', 'v', 'a' }, null, "Java"), // 5. CharBuffer
        Arguments.of(CharBuffer.wrap("buffered"), null, "buffered"), // 6. StringBuilder
        Arguments.of(new StringBuilder("builder"), null, "builder"), // 7. CustomObject with no converter (fallback to toString)
        Arguments.of(new CustomObject("original"), null, "CustomObject: original"), // 8. CustomObject with a mock converter returning constant string
        Arguments.of(new CustomObject("original"), "customConverter", "converted-value"), // 9. StringBuffer source (should be re‑wrapped)
        Arguments.of(new StringBuffer("existing"), null, "existing"), // 10. null source with a converter that returns a non‑null string
        Arguments.of(null, "customConverterReturningConvertedNull", "converted-null"), // 11. non‑null source, converter returns null -> literal "null"
        Arguments.of(new CustomObject("test"), "customConverterReturningNull", "null"), // 12. converter throws IllegalArgumentException
        Arguments.of(new CustomObject("boom"), "exceptionThrowingConverter", IllegalArgumentException.class), // 13. Integer boxed primitive
        Arguments.of(Integer.valueOf(42), null, "42"), // 14. empty char[]
        Arguments.of(new char[] {}, null, ""), // 15. empty byte[]
        Arguments.of(new byte[] {}, null, ""), // 16. StringBuilder with a converter that overrides toString()
        Arguments.of(new StringBuilder("ignored"), "customConverterReturningConverted", "converted"), // 17. empty String
        Arguments.of("", null, ""), // 18. converter returns non‑String (Integer) -> ClassCastException
        Arguments.of(new CustomObject("test"), "converterReturningInteger", ClassCastException.class), // 19. source object's toString throws RuntimeException
        Arguments.of(new ExplodingObject(), null, RuntimeException.class), // 20. converter throws unchecked NullPointerException
        Arguments.of(new CustomObject("any"), "uncheckedExceptionThrowingConverter", NullPointerException.class));
    }

    /**
     * Verify that a simple {@code byte[]} is converted to a {@link StringBuffer}
     * containing the same characters as the {@code toString} helper.
     */
    @Test
    void toStringBuffer_convertsByteArrayCorrectly() {
        // GIVEN
        // "ABC" in ASCII/UTF‑8
        byte[] source = new byte[] { 65, 66, 67 };
        // WHEN
        StringBuffer actual = ByteArrayConversions.toStringBuffer(source, converter);
        String expectedString = ByteArrayConversions.toString(source, converter);
        StringBuffer expected = new StringBuffer(expectedString);
        // THEN
        assertNotNull(actual, "Resulting StringBuffer must not be null");
        assertEquals(expected.toString(), actual.toString(), "StringBuffer content should match the conversion performed by toString()");
    }

    /**
     * Verify that a {@link CharBuffer} is handled the same way.
     */
    @Test
    void toStringBuffer_convertsCharBufferCorrectly() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap(new char[] { 'x', 'y', 'z' });
        // WHEN
        StringBuffer actual = ByteArrayConversions.toStringBuffer(source, converter);
        String expectedString = ByteArrayConversions.toString(source, converter);
        StringBuffer expected = new StringBuffer(expectedString);
        // THEN
        assertEquals(expected.toString(), actual.toString(), "StringBuffer from CharBuffer should equal the helper toString result");
    }

    /**
     * Verify that a {@link ByteBuffer} is handled correctly.
     */
    @Test
    void toStringBuffer_convertsByteBufferCorrectly() {
        // GIVEN
        // "Hi"
        ByteBuffer source = ByteBuffer.wrap(new byte[] { 72, 105 });
        // WHEN
        StringBuffer actual = ByteArrayConversions.toStringBuffer(source, converter);
        String expectedString = ByteArrayConversions.toString(source, converter);
        StringBuffer expected = new StringBuffer(expectedString);
        // THEN
        assertEquals(expected.toString(), actual.toString(), "StringBuffer from ByteBuffer should equal the helper toString result");
    }

    /**
     * Verify that a {@code null} input yields a {@link StringBuffer}
     * containing the string representation of {@code null} (i.e. the literal "null").
     */
    @Test
    void toStringBuffer_handlesNullInput() {
        // GIVEN
        Object source = null;
        // WHEN
        StringBuffer actual = ByteArrayConversions.toStringBuffer(source, converter);
        String expectedString = ByteArrayConversions.toString(source, converter);
        StringBuffer expected = new StringBuffer(expectedString);
        // THEN
        assertNotNull(actual, "StringBuffer should never be null even when input is null");
        assertEquals(expected.toString(), actual.toString(), "StringBuffer from null input should match the helper toString result");
    }

    /**
     * Verify that an ordinary {@link String} is returned unchanged (wrapped in a StringBuffer).
     */
    @Test
    void toStringBuffer_withStringInput() {
        // GIVEN
        String source = "sample text";
        // WHEN
        StringBuffer actual = ByteArrayConversions.toStringBuffer(source, converter);
        String expectedString = ByteArrayConversions.toString(source, converter);
        StringBuffer expected = new StringBuffer(expectedString);
        // THEN
        assertEquals(expected.toString(), actual.toString(), "StringBuffer from a String should contain the same characters");
    }

    /**
     * Parameterised test that drives every scenario described in the supplied
     * JSON test cases.  The {@code converterId} argument determines whether a
     * mock {@link Converter} is required and, if so, how it should behave.
     *
     * @param source       the object passed as the {@code from} argument
     * @param converterId  identifier of the mock converter configuration (null = use default)
     * @param expected     either the expected resulting string or the expected exception class
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideToStringBufferCases")
    void toStringBuffer_various(Object source, String converterId, Object expected) {
        Converter conv = null;
        // Build a mock Converter when the test case requires a non‑null one.
        if (converterId != null) {
            conv = mock(Converter.class);
            // All stubbings use any() for the target type because the internal
            // implementation of ByteArrayConversions is not part of the contract.
            switch(converterId) {
                case "customConverter":
                    when(conv.convert(any(), any())).thenReturn("converted-value");
                    break;
                case "customConverterReturningConvertedNull":
                    when(conv.convert(any(), any())).thenReturn("converted-null");
                    break;
                case "customConverterReturningNull":
                    when(conv.convert(any(), any())).thenReturn(null);
                    break;
                case "exceptionThrowingConverter":
                    when(conv.convert(any(), any())).thenThrow(new IllegalArgumentException("bad"));
                    break;
                case "uncheckedExceptionThrowingConverter":
                    when(conv.convert(any(), any())).thenThrow(new NullPointerException("np"));
                    break;
                case "converterReturningInteger":
                    when(conv.convert(any(), any())).thenReturn(123);
                    break;
                case "customConverterReturningConverted":
                    when(conv.convert(any(), any())).thenReturn("converted");
                    break;
                default:
            }
        }
        // If the expectation is an exception class, verify that it propagates.
        if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> ByteArrayConversions.toStringBuffer(source, conv), "Expected exception " + exClass.getSimpleName());
        } else {
            // Normal string result – compare with the expected literal.
            String expectedString = (String) expected;
            StringBuffer actual = ByteArrayConversions.toStringBuffer(source, conv);
            assertNotNull(actual, "Resulting StringBuffer must never be null");
            assertEquals(expectedString, actual.toString(), "StringBuffer content does not match expected value");
        }
    }
}