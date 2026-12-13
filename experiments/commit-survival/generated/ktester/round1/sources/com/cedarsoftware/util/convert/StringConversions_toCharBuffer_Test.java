package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.nio.CharBuffer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toCharBuffer_Test {

    /**
     * Shared mock Converter – created once for the whole test suite.
     */
    @Mock
    Converter mockConverter;

    /**
     * Stub implementation of {@link Converter} – does nothing.
     */
//     private static final class DummyConverter extends Converter {
        // No additional behaviour required for the tests.
    }

    /**
     * Simple dummy object with a custom {@code toString()} implementation.
     */
    private static final class Dummy {

        @Override
        public String toString() {
            return "DummyObject";
        }
    }

    /**
     * Object whose {@code toString()} throws a {@link RuntimeException}.
     */
    private static final class BadToString {

        @Override
        public String toString() {
            throw new RuntimeException("Bad toString");
        }
    }

    /**
     * Object whose {@code toString()} returns {@code null}.
     */
    private static final class NullString {

        @Override
        public String toString() {
            return null;
        }
    }

    /**
     * A {@link CharSequence} implementation whose {@code toString()} throws
     * {@link IllegalStateException}. This simulates a broken {@code CharSequence}
     * implementation.
     */
    private static final class SelfReferencingCharBuffer implements CharSequence {

        @Override
        public int length() {
            return 0;
        }

        @Override
        public char charAt(int index) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String toString() {
            throw new IllegalStateException("Broken toString");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid interference.
        Mockito.reset(mockConverter);
    }

    /**
     * Provides a stream of normal inputs together with the expected CharBuffer
     * content.  The {@code Converter} argument is always {@code null} or the
     * mock – the implementation ignores it.
     */
    private static Stream<Arguments> normalInputsProvider() {
        return Stream.of(// empty string
        arguments("", ""), // regular string
        arguments("Hello, World!", "Hello, World!"), // integer
        arguments(12345, "12345"), // Date (epoch)
        arguments(new Date(0L), new Date(0L).toString()), // custom object with overridden toString()
        arguments(new Dummy(), "DummyObject"), // BigDecimal
        arguments(new BigDecimal("123.456"), "123.456"), // UUID
        arguments(UUID.fromString("123e4567-e89b-12d3-a456-426655440000"), "123e4567-e89b-12d3-a456-426655440000"), // control characters string
        arguments("\u0000\u0001\u007F", "\u0000\u0001\u007F"), // string with leading/trailing spaces
        arguments("   leading and trailing spaces   ", "   leading and trailing spaces   "), // Boolean true
        arguments(true, "true"), // primitive char (autoboxed)
        arguments('A', "A"), // StringBuilder
        arguments(new StringBuilder("Builder"), "Builder"), // StringBuffer
        arguments(new StringBuffer("Buffer"), "Buffer"), // CharBuffer source
        arguments(CharBuffer.wrap("CharBuf"), "CharBuf"), // Locale.US
        arguments(Locale.US, Locale.US.toString()), // AtomicInteger
        arguments(new AtomicInteger(42), "42"));
    }

    private static Stream<Arguments> exceptionalInputsProvider() {
        return Stream.of(// primitive int array – expected IllegalArgumentException
        arguments(new int[] { 1, 2, 3 }, IllegalArgumentException.class), // BadToString – toString throws RuntimeException
        arguments(new BadToString(), RuntimeException.class), // NullString – toString returns null -> CharBuffer.wrap(null) throws NPE
        arguments(new NullString(), NullPointerException.class), // SelfReferencingCharBuffer – toString throws IllegalStateException
        arguments(new SelfReferencingCharBuffer(), IllegalStateException.class));
    }

    @Test
    void toCharBuffer_givenString_returnsCharBufferWithSameContent() {
        // GIVEN
        String input = "Hello, World!";
        // WHEN
        CharBuffer result = StringConversions.toCharBuffer(input, mockConverter);
        // THEN
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals(input, result.toString(), "CharBuffer should contain the exact string representation of the input");
    }

    @Test
    void toCharBuffer_givenInteger_returnsCharBufferWithNumberAsString() {
        // GIVEN
        Integer input = 42;
        // WHEN
        CharBuffer result = StringConversions.toCharBuffer(input, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals("42", result.toString(), "CharBuffer should contain the string representation of the integer value");
    }

    @Test
    void toCharBuffer_givenNull_returnsCharBufferContainingLiteralNull() {
        // GIVEN
        Object input = null;
        // WHEN
        CharBuffer result = StringConversions.toCharBuffer(input, mockConverter);
        // THEN
        assertNotNull(result);
        // The current implementation of asString(null) returns the literal "null".
        // If the implementation changes, this assertion will highlight the behavioural shift.
        assertEquals("null", result.toString(), "CharBuffer should contain the literal string \"null\" when input is null");
    }

    @ParameterizedTest(name = "toCharBuffer({0}) → \"{1}\"")
    @MethodSource("normalInputsProvider")
    void toCharBuffer_variousInputs_returnsExpectedCharBuffer(Object input, String expected) {
        // WHEN
        CharBuffer result = StringConversions.toCharBuffer(input, mockConverter);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(expected, result.toString(), () -> "Unexpected CharBuffer content for input: " + Objects.toString(input));
    }

    /**
     * Verifies that a non‑null {@link Converter} implementation is ignored.
     */
    @Test
    void toCharBuffer_withNonNullConverter_ignoresConverter() {
        // GIVEN
        String input = "test";
        // Use the same mock instance – it is non‑null and satisfies the test's purpose.
        Converter nonNullConverter = mockConverter;
        // WHEN
        CharBuffer result = StringConversions.toCharBuffer(input, nonNullConverter);
        // THEN
        assertNotNull(result);
        assertEquals("test", result.toString(), "Result must be identical to the case with a null converter");
    }

    @ParameterizedTest(name = "toCharBuffer({0}) throws {1}")
    @MethodSource("exceptionalInputsProvider")
    void toCharBuffer_exceptionalInputs_propagatesException(Object input, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> StringConversions.toCharBuffer(input, mockConverter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + input);
    }
}