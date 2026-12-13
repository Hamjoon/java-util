package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_asString_Test {

    class Person {

        final String name;

        Person(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "Person:" + name;
        }
    }

    /**
     * Simple custom class used in the basic behaviour test.
     */
    static class TestObject {

        @Override
        public String toString() {
            return "TestObject:custom";
        }
    }

    /**
     * toString returns null
     */
    static class NullToString {

        @Override
        public String toString() {
            return null;
        }
    }

    /**
     * toString throws a RuntimeException
     */
    static class ExceptionToString {

        @Override
        public String toString() {
            throw new RuntimeException("RuntimeException");
        }
    }

    /**
     * toString returns three spaces
     */
    static class StringWithWhitespace {

        @Override
        public String toString() {
            return "   ";
        }
    }

    /**
     * toString returns Japanese characters
     */
    static class StringWithUnicode {

        @Override
        public String toString() {
            return "こんにちは";
        }
    }

    /**
     * toString throws IllegalArgumentException
     */
    static class IllegalArgumentExceptionToString {

        @Override
        public String toString() {
            throw new IllegalArgumentException("IllegalArgumentException");
        }
    }

    /**
     * toString throws NullPointerException
     */
    static class NullPointerExceptionToString {

        @Override
        public String toString() {
            throw new NullPointerException("NullPointerException");
        }
    }

    /**
     * custom unchecked exception
     */
    static class CustomUncheckedException extends RuntimeException {

        CustomUncheckedException(String msg) {
            super(msg);
        }
    }

    /**
     * toString throws the custom unchecked exception
     */
    static class CustomUncheckedExceptionToString {

        @Override
        public String toString() {
            throw new CustomUncheckedException("CustomUncheckedException");
        }
    }

    /**
     * toString throws AssertionError
     */
    static class AssertionErrorToString {

        @Override
        public String toString() {
            throw new AssertionError("AssertionError");
        }
    }

    /**
     * toString throws StackOverflowError
     */
    static class StackOverflowErrorToString {

        @Override
        public String toString() {
            throw new StackOverflowError("StackOverflowError");
        }
    }

    static Stream<Arguments> basicBehaviourProvider() {
        return Stream.of(// null input
        Arguments.of(null, null), // plain String – should return the same instance (identity check later)
        Arguments.of("plain string", "plain string"), // Integer wrapper
        Arguments.of(Integer.valueOf(123), "123"), // Boolean wrapper
        Arguments.of(Boolean.TRUE, "true"), // java.util.Date – default toString includes locale‑specific zone info;
        // we use a known epoch value and compare the exact string.
        Arguments.of(new java.util.Date(0L), "Thu Jan 01 00:00:00 UTC 1970"), // custom object with overridden toString
        Arguments.of(new TestObject(), "TestObject:custom"));
    }

    static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// StringBuilder – its toString returns the built content
        Arguments.of(new StringBuilder("builder"), "builder"), // Enum constant – default toString returns name
        Arguments.of(java.time.DayOfWeek.FRIDAY, "FRIDAY"), // UUID – already covered above but kept for completeness
        Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), "123e4567-e89b-12d3-a456-426614174000"), // BigDecimal – already covered above but kept for completeness
        Arguments.of(new BigDecimal("12345.6789"), "12345.6789"), // Custom class whose toString returns null
        Arguments.of(new NullToString(), null), // Custom class whose toString throws RuntimeException
        // The test for exception propagation lives in a dedicated method,
        // but we include the expected message here for completeness.
        // The actual assertion will be performed by assertThrows.
        Arguments.of(new ExceptionToString(), "RuntimeException"), // Whitespace‑only string
        Arguments.of(new StringWithWhitespace(), "   "), // Unicode string
        Arguments.of(new StringWithUnicode(), "こんにちは"));
    }

    static Stream<Arguments> exceptionPropagationProvider() {
        return Stream.of(Arguments.of(new IllegalArgumentExceptionToString(), IllegalArgumentException.class), Arguments.of(new NullPointerExceptionToString(), NullPointerException.class), Arguments.of(new CustomUncheckedExceptionToString(), CustomUncheckedException.class), Arguments.of(new AssertionErrorToString(), AssertionError.class), Arguments.of(new StackOverflowErrorToString(), StackOverflowError.class));
    }

    @Test
    @DisplayName("asString(null) should return null")
    void asString_givenNull_returnsNull() {
        // given
        Object input = null;
        // when
        String result = StringConversions.asString(input);
        // then
        assertNull(result, "Result should be null when input is null");
    }

    @Test
    @DisplayName("asString(String) should return the same string")
    void asString_givenString_returnsSameInstance() {
        // given
        String input = "sample text";
        // when
        String result = StringConversions.asString(input);
        // then
        assertSame(input, result, "Result should be the exact same String instance");
    }

    @Test
    @DisplayName("asString(Integer) should return integer's toString")
    void asString_givenInteger_returnsStringRepresentation() {
        // given
        Integer input = 42;
        // when
        String result = StringConversions.asString(input);
        // then
        assertEquals("42", result);
    }

    @Test
    @DisplayName("asString(BigDecimal) should return its toString")
    void asString_givenBigDecimal_returnsStringRepresentation() {
        // given
        BigDecimal input = new BigDecimal("12345.6789");
        // when
        String result = StringConversions.asString(input);
        // then
        assertEquals("12345.6789", result);
    }

    @Test
    @DisplayName("asString(LocalDate) should return ISO‑8601 formatted date")
    void asString_givenLocalDate_returnsIsoDate() {
        // given
        LocalDate input = LocalDate.of(2023, 3, 15);
        // when
        String result = StringConversions.asString(input);
        // then
        assertEquals("2023-03-15", result);
    }

    @Test
    @DisplayName("asString(UUID) should return UUID string")
    void asString_givenUuid_returnsUuidString() {
        // given
        UUID input = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        // when
        String result = StringConversions.asString(input);
        // then
        assertEquals("123e4567-e89b-12d3-a456-426614174000", result);
    }

    @Test
    @DisplayName("asString(custom object) should use overridden toString")
    void asString_givenCustomObject_usesCustomToString() {
        // given
        class Person {

            final String name;

            Person(String name) {
                this.name = name;
            }

            @Override
            public String toString() {
                return "Person:" + name;
            }
        }
        Person input = new Person("Alice");
        // when
        String result = StringConversions.asString(input);
        // then
        assertEquals("Person:Alice", result);
    }

    @Test
    @DisplayName("asString(array) should return the default array toString")
    void asString_givenArray_returnsDefaultArrayString() {
        // given
        int[] input = { 1, 2, 3 };
        // when
        String result = StringConversions.asString(input);
        // then
        // The default toString for an int[] looks like "[I@<hash>"
        assertTrue(result.matches("\\[I@.+"), "Result should match the default int[] toString pattern");
    }

    @ParameterizedTest(name = "{index}: asString({0}) → {1}")
    @MethodSource("basicBehaviourProvider")
    @DisplayName("asString – basic behaviour")
    void asString_basicBehaviour(Object input, String expected) {
        // when
        String result = StringConversions.asString(input);
        // then
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "{index}: asString({0}) → {1}")
    @MethodSource("edgeCaseProvider")
    @DisplayName("asString – edge cases")
    void asString_edgeCases(Object input, String expected) {
        if (expected == null) {
            // Expect a null result (toString() returns null)
            assertNull(StringConversions.asString(input));
        } else {
            assertEquals(expected, StringConversions.asString(input));
        }
    }

    @ParameterizedTest(name = "{index}: asString throws {1}")
    @MethodSource("exceptionPropagationProvider")
    @DisplayName("asString – exception propagation")
    void asString_exceptionPropagation(Object input, Class<? extends Throwable> expectedException) {
        Throwable thrown = assertThrows(expectedException, () -> StringConversions.asString(input));
        // Verify that the exception message matches the class name (as defined in the helpers)
        assertEquals(expectedException.getSimpleName(), thrown.getMessage(), "Exception message should equal the exception class name");
    }

    @Test
    @DisplayName("asString(mock) should return value defined by mock's toString")
    void asString_givenMockitoMock_returnsMockedString() {
        // Arrange – a mock whose toString() is stubbed
        Object mock = mock(Object.class);
        when(mock.toString()).thenReturn("mocked value");
        // Act
        String result = StringConversions.asString(mock);
        // Assert
        assertEquals("mocked value", result);
        // Verify that toString() was indeed called exactly once
        verify(mock, times(1)).toString();
    }
}
