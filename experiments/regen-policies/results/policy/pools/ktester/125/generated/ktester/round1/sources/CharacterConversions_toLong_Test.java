package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toLong_Test {

    /**
     * A mock {@link Converter}. The method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// Normal conversion – valid Character input
        Arguments.of(Character.valueOf('A'), 65L), Arguments.of(Character.valueOf('\u03A9'), 937L), // Boundary values – extreme Unicode characters
        Arguments.of(Character.valueOf('\u0000'), 0L), Arguments.of(Character.valueOf('\uFFFF'), 65535L), // high‑surrogate
        Arguments.of(Character.valueOf('\uD800'), 55296L), // low‑surrogate
        Arguments.of(Character.valueOf('\uDC00'), 56320L), // Whitespace and control characters
        Arguments.of(Character.valueOf(' '), 32L), Arguments.of(Character.valueOf('\t'), 9L), Arguments.of(Character.valueOf('\n'), 10L), // Character wrapper via valueOf
        Arguments.of(Character.valueOf('m'), 109L), // Converter argument ignored – non‑null mock converter
        // test case will pass a mock later
        Arguments.of(Character.valueOf('z'), 122L));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Invalid types – Integer
        Arguments.of(Integer.valueOf(123), ClassCastException.class), // Invalid types – String
        Arguments.of("B", ClassCastException.class), // Null argument
        Arguments.of(null, NullPointerException.class), // Additional invalid types – StringBuilder
        Arguments.of(new StringBuilder("c"), ClassCastException.class), // Additional invalid types – plain Object
        Arguments.of(new Object(), ClassCastException.class));
    }

    @Test
    void toLong_WithCharacter_ReturnsCorrectLongValue() {
        // given
        // Unicode value 90
        Character input = 'Z';
        // when
        long result = CharacterConversions.toLong(input, mockConverter);
        // then
        assertEquals((long) 'Z', result, "The long value should be the numeric Unicode code point of the character");
    }

    @Test
    void toLong_WithString_ThrowsClassCastException() {
        // given
        String input = "A";
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toLong(input, mockConverter), "Casting a non‑character object to char should throw ClassCastException");
    }

    @Test
    void toLong_WithNull_ThrowsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toLong(input, mockConverter), "Casting null to char should throw NullPointerException due to unboxing");
    }

    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("normalConversionProvider")
    void toLong_NormalConversions(Object from, long expected) {
        // The converter argument is deliberately passed as null because the method ignores it.
        long result = CharacterConversions.toLong(from, null);
        assertEquals(expected, result, () -> "Casting " + from + " should yield long value " + expected);
    }

    @Test
    void toLong_WithNonNullConverter_IgnoresConverter() {
        // This test corresponds to the "Converter argument ignored" group.
        Converter anotherMock = Mockito.mock(Converter.class);
        long result = CharacterConversions.toLong(Character.valueOf('z'), anotherMock);
        assertEquals(122L, result, "The converter should be ignored and the result must be the code point of 'z'");
    }

    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("exceptionProvider")
    void toLong_ExceptionCases(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> CharacterConversions.toLong(from, null), () -> "Casting " + from + " should throw " + expectedException.getSimpleName());
    }

    @Test
    void toLong_WithThrowingConverter_IgnoresConverter() {
        // Create a mock that throws on any method invocation.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        // The method under test never calls the converter, so we expect a normal result.
        long result = CharacterConversions.toLong(Character.valueOf('x'), throwingConverter);
        assertEquals(120L, result, "Even when the Converter throws, toLong must ignore it and return the code point of 'x'");
    }
}
