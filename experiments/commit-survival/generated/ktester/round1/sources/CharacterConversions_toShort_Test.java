package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toShort_Test {

    @Mock
    private Converter // the Converter is not used by the method but we provide a mock
    converter;

    @AfterEach
    void teardownAfterEach() {
        // Verify that the mock converter was never interacted with
        // (the method under test should ignore the converter argument)
        org.mockito.Mockito.verifyNoInteractions(converter);
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// basic characters
        arguments(Character.valueOf('A'), (short) 65), arguments(Character.valueOf('B'), (short) 66), arguments(Character.valueOf('C'), (short) 67), // edge of positive short range
        arguments(Character.valueOf('\u0000'), (short) 0), arguments(Character.valueOf('\u0001'), (short) 1), arguments(Character.valueOf('\u7FFE'), (short) 32766), arguments(Character.valueOf('\u7FFF'), (short) 32767), // overflow into negative range
        arguments(Character.valueOf('\u8000'), (short) -32768), arguments(Character.valueOf('\u8001'), (short) -32767), arguments(Character.valueOf('\u8002'), (short) -32766), // assorted Unicode points
        // 0x1234
        arguments(Character.valueOf('\u1234'), (short) 4660), // 0xF000 → -4096
        arguments(Character.valueOf('\uF000'), (short) -4096), // 65534 → -2
        arguments(Character.valueOf('\uFFFE'), (short) -2), // 65533 → -3
        arguments(Character.valueOf('\uFFFD'), (short) -3), // 65535 → -1
        arguments(Character.valueOf('\uFFFF'), (short) -1));
    }

    private static Stream<Arguments> provideExceptionalConversions() {
        return Stream.of(// null source (converter may be null or non‑null – both lead to NPE)
        arguments(null, NullPointerException.class), // non‑Character objects
        arguments("123", ClassCastException.class), arguments(Integer.valueOf(5), ClassCastException.class), arguments(new StringBuilder("X"), ClassCastException.class), arguments(Boolean.TRUE, ClassCastException.class), arguments(Double.valueOf(3.14), ClassCastException.class), arguments(new int[] { 1, 2, 3 }, ClassCastException.class), arguments(new Object(), ClassCastException.class));
    }

    @Test
    void toShort_WithCharacter_ReturnsCorrectShort() {
        // given
        // Unicode value 90
        Character input = 'Z';
        // when
        short result = CharacterConversions.toShort(input, converter);
        // then
        assertEquals((short) 'Z', result);
    }

    @Test
    void toShort_WithDifferentCharacter_ReturnsCorrectShort() {
        // given
        // Unicode value 97
        Character input = 'a';
        // when
        short result = CharacterConversions.toShort(input, converter);
        // then
        assertEquals((short) 'a', result);
    }

    @Test
    void toShort_WithNull_ThrowsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toShort(input, converter));
    }

    @Test
    void toShort_WithNonCharacterObject_ThrowsClassCastException() {
        // given
        // Not a Character, cannot be cast to char
        Integer input = 65;
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toShort(input, converter));
    }

    /* --------------------------------------------------------------
     *  Successful conversions – the method returns the expected short.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("provideSuccessfulConversions")
    void toShort_ReturnsExpectedShort(Object from, short expected) {
        // when
        short result = CharacterConversions.toShort(from, converter);
        // then
        assertEquals(expected, result, () -> "Expected short value " + expected + " but got " + result);
    }

    /* --------------------------------------------------------------
     *  Exceptional conversions – the method should throw the expected
     *  exception (NullPointerException or ClassCastException).
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("provideExceptionalConversions")
    void toShort_ThrowsExpectedException(Object from, Class<? extends Throwable> expectedException) {
        // then
        assertThrows(expectedException, () -> CharacterConversions.toShort(from, converter));
    }
}
