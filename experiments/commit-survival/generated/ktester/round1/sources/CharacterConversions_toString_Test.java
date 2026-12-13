package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.DayOfWeek;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toString_Test {

    /**
     * Mocked Converter – the method under test does not use it, but we provide it to satisfy the signature.
     */
    private Converter mockConverter;

    /**
     * Simple POJO used to verify that the object's own toString() is honoured.
     */
    private static final class Dummy {

        @Override
        public String toString() {
            return "DummyObject";
        }
    }

    /**
     * Object whose toString() returns a custom string.
     */
    private static final class CustomToString {

        private final String value;

        CustomToString(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    /**
     * Object whose toString() deliberately returns {@code null}.
     */
    private static final class NullToString {

        @Override
        public String toString() {
            return null;
        }
    }

    /**
     * Object whose toString() throws a supplied runtime exception.
     */
    private static final class ThrowingToString {

        private final RuntimeException exception;

        ThrowingToString(RuntimeException exception) {
            this.exception = exception;
        }

        @Override
        public String toString() {
            throw exception;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
        mockConverter = mock(Converter.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the mock was not interacted with – the toString method should be pure.
        verifyNoInteractions(mockConverter);
    }

    private static Stream<Arguments> normalCases() {
        return Stream.of(// Basic behaviour
        Arguments.of(null, "null", "null input should yield the literal \"null\""), Arguments.of("hello world", "hello world", "plain String is returned unchanged"), Arguments.of(12345, "12345", "Integer is converted to its textual representation"), Arguments.of(3.14159, "3.14159", "Double is converted to its textual representation"), Arguments.of(true, "true", "Boolean is converted to its textual representation"), Arguments.of(new CustomToString("CustomObject"), "CustomObject", "Object with overridden toString() returns the custom string"), Arguments.of(new StringBuilder("builder content"), "builder content", "StringBuilder's toString() is used"), Arguments.of(new BigInteger("9876543210123456789"), "9876543210123456789", "BigInteger is converted to its decimal string representation"), Arguments.of(new BigDecimal("12345.6789"), "12345.6789", "BigDecimal is converted to its plain string representation"), Arguments.of(new AtomicInteger(42), "42", "AtomicInteger's toString() returns its current int value as a string"), // Additional cases
        Arguments.of("", "", "Empty String should be returned unchanged"), Arguments.of(new StringBuilder(), "", "Empty StringBuilder should produce an empty string"), Arguments.of(1234567890123L, "1234567890123", "Long value is converted to its decimal string"), Arguments.of((short) 123, "123", "Short value is converted to its decimal string"), Arguments.of((byte) 7, "7", "Byte value is converted to its decimal string"), Arguments.of(2.718, "2.718", "Double literal is rendered as its textual representation"), Arguments.of(2.718f, "2.718", "Float literal is rendered as its textual representation"), Arguments.of('X', "X", "Character is converted to a one‑character string"), Arguments.of(DayOfWeek.MONDAY, "MONDAY", "Enum constant is converted using its name"), Arguments.of(new NullToString(), "null", "Object whose toString() returns null yields the literal \"null\""), // Non‑null converter should be ignored
        Arguments.of("test with converter", "test with converter", "A non‑null converter argument is ignored; method still returns source object's string"));
    }

    @Test
    void toString_withNull_returnsStringLiteralNull() {
        // GIVEN
        Object input = null;
        // WHEN
        String result = CharacterConversions.toString(input, mockConverter);
        // THEN
        assertEquals("null", result);
    }

    @Test
    void toString_withString_returnsSameString() {
        // GIVEN
        String input = "hello world";
        // WHEN
        String result = CharacterConversions.toString(input, mockConverter);
        // THEN
        assertEquals("hello world", result);
    }

    @Test
    void toString_withInteger_returnsIntegerAsString() {
        // GIVEN
        Integer input = 42;
        // WHEN
        String result = CharacterConversions.toString(input, mockConverter);
        // THEN
        assertEquals("42", result);
    }

    @Test
    void toString_withCustomObject_usesItsToString() {
        // GIVEN
        Dummy input = new Dummy();
        // WHEN
        String result = CharacterConversions.toString(input, mockConverter);
        // THEN
        assertEquals("DummyObject", result);
    }

    @Test
    void toString_withCharArray_returnsArrayIdentityString() {
        // GIVEN
        char[] input = new char[] { 'a', 'b', 'c' };
        // WHEN
        String result = CharacterConversions.toString(input, mockConverter);
        // THEN
        // The default array toString yields something like "[C@<hash>"
        // We only assert that the result starts with the expected prefix.
        assertTrue(result.startsWith("[C@"));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCases")
    void toString_normalCases(Object input, String expected, String description) {
        // WHEN
        String result = CharacterConversions.toString(input, mockConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    @Test
    void toString_throwsNullPointerException() {
        ThrowingToString source = new ThrowingToString(new NullPointerException("NPE from toString"));
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> CharacterConversions.toString(source, mockConverter));
        assertEquals("NPE from toString", ex.getMessage());
    }

    @Test
    void toString_throwsIllegalArgumentException() {
        ThrowingToString source = new ThrowingToString(new IllegalArgumentException("bad argument"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CharacterConversions.toString(source, mockConverter));
        assertEquals("bad argument", ex.getMessage());
    }
}
