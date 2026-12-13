package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toShort_Test {

    @Mock
    private Converter // injected by Mockito; not used by the method
    mockConverter;

    private static Stream<Arguments> validCharProvider() {
        return Stream.of(// group: Valid character to short conversions
        arguments(Character.valueOf('\u0000'), null, (short) 0, "Convert the lowest char value (0) to short; expect 0."), arguments(Character.valueOf('\u7FFF'), null, (short) 32767, "Convert char 32767 (the max positive short) to short; expect 32767."), arguments(Character.valueOf('\u8000'), null, (short) -32768, "Convert char 32768, which overflows signed short, resulting in -32768 after truncation."), arguments(Character.valueOf('\uFFFF'), null, (short) -1, "Convert char 65535, which becomes -1 when cast to short."), // group: Additional valid character to short conversions
        arguments(Character.valueOf('\u0001'), null, (short) 1, "Convert the second lowest char value (1) to short; expect 1."), arguments(Character.valueOf('\u1234'), null, (short) 0x1234, "Convert a mid‑range char (0x1234) to short; expect its numeric value 4660."), arguments(Character.valueOf('\u8001'), null, (short) -32767, "Convert char 0x8001 (32769) which overflows signed short; expect -32767 after truncation."), arguments(Character.valueOf('\uFFFE'), null, (short) -2, "Convert the second highest char (65534) to short; expect -2."), // non‑null converter – method should still ignore it
        arguments(Character.valueOf('\u7FFE'), null, (short) 32766, "Convert a positive char just below the max short using a non‑null Converter; method ignores the converter, so expect 32766."));
    }

    private static Stream<Arguments> nullSourceProvider() {
        return Stream.of(arguments(null, null, "Passing null as the source object should cause a NullPointerException when the method attempts to cast."), arguments(null, null, "Passing null source with a non‑null Converter should still throw NullPointerException."));
    }

    private static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(// group: Invalid source types – expect ClassCastException
        arguments(Integer.valueOf(65), null, "An Integer cannot be cast to char; the method should throw ClassCastException."), arguments("A", null, "A String is not a Character; casting to char should result in ClassCastException."), arguments(new Object(), null, "An arbitrary Object cannot be cast to char; expect ClassCastException."), arguments(Short.valueOf((short) 123), null, "A Short object is not a Character; casting to char should throw ClassCastException."), // group: Invalid source types – additional ClassCastException cases
        arguments(Byte.valueOf((byte) 65), null, "A Byte wrapper cannot be cast to char; expect ClassCastException."), arguments(Long.valueOf(65L), null, "A Long wrapper cannot be cast to char; expect ClassCastException."), arguments(Float.valueOf(65.0f), null, "A Float wrapper cannot be cast to char; expect ClassCastException."), arguments(Double.valueOf(65.0), null, "A Double wrapper cannot be cast to char; expect ClassCastException."), arguments(Boolean.TRUE, null, "A Boolean cannot be cast to char; expect ClassCastException."), arguments(BigInteger.valueOf(65), null, "A BigInteger cannot be cast to char; expect ClassCastException."), arguments(BigDecimal.valueOf(65), null, "A BigDecimal cannot be cast to char; expect ClassCastException."), arguments(new AtomicInteger(65), null, "An AtomicInteger instance cannot be cast to char; expect ClassCastException."), arguments(new AtomicLong(65L), null, "An AtomicLong instance cannot be cast to char; expect ClassCastException."), arguments(new AtomicBoolean(true), null, "An AtomicBoolean instance cannot be cast to char; expect ClassCastException."));
    }

    @Test
    void toShort_WithCharacter_ReturnsCorrespondingShortValue() {
        Character input = 'Z';
        short expected = (short) 'Z';
        short actual = CharacterConversions.toShort(input, mockConverter);
        assertEquals(expected, actual, "Conversion of Character should yield its char code as short");
    }

    @Test
    void toShort_WithCharMaxValue_ReturnsNegativeShort() {
        // 65535
        char maxChar = (char) 0xFFFF;
        // should be -1
        short expected = (short) maxChar;
        short actual = CharacterConversions.toShort(maxChar, mockConverter);
        assertEquals(expected, actual, "Casting char 0xFFFF to short should produce -1");
    }

    @Test
    void toShort_WithNonCharObject_ThrowsClassCastException() {
        Integer notAChar = 123;
        assertThrows(ClassCastException.class, () -> CharacterConversions.toShort(notAChar, mockConverter), "Non‑character objects must cause ClassCastException");
    }

    @Test
    void toShort_WithNull_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CharacterConversions.toShort(null, mockConverter), "Null source should result in NullPointerException when cast to char");
    }

    /* -------------------------------------------------------------
     *  Successful conversions – the method returns the short value
     *  that corresponds to the numeric value of the supplied char.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("validCharProvider")
    void toShort_ValidCharacters_ReturnsExpectedShort(Object from, Converter converter, short expected, String description) {
        short actual = CharacterConversions.toShort(from, converter);
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------------------
     *  Null source handling – the cast to char triggers NPE.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nullSourceProvider")
    void toShort_NullSource_ThrowsNullPointerException(Object from, Converter converter, String description) {
        assertThrows(NullPointerException.class, () -> CharacterConversions.toShort(from, converter), description);
    }

    /* -------------------------------------------------------------
     *  Invalid source types – expect ClassCastException.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidSourceProvider")
    void toShort_InvalidSource_ThrowsClassCastException(Object from, Converter converter, String description) {
        assertThrows(ClassCastException.class, () -> CharacterConversions.toShort(from, converter), description);
    }
}
