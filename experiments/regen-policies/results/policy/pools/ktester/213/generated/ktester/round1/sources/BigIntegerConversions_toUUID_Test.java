package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toUUID_Test {

    @Mock
    private Converter // not used by the method, but required by signature
    converter;

    /**
     * Provides a stream of arguments for successful UUID conversion.
     * Each argument consists of:
     *   1. The {@link BigInteger} source value,
     *   2. The {@link Converter} to pass (null or the injected mock),
     *   3. The expected UUID string representation.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Zero – requires full padding to 32 hex digits
        Arguments.of(new BigInteger("0"), null, "00000000-0000-0000-0000-000000000000"), // Small positive number 1 – padding leaves most bits zero
        Arguments.of(new BigInteger("1"), null, "00000000-0000-0000-0000-000000000001"), // 0x123456789ABCDEF (15 hex digits) – high bits zero, low bits contain the value
        Arguments.of(new BigInteger("81985529216486895"), null, "00000000-0000-0123-4567-89abcdef0000"), // Maximum unsigned 128‑bit value (2^128‑1) – no padding required
        Arguments.of(new BigInteger("340282366920938463463374607431768211455"), null, "ffffffff-ffff-ffff-ffff-ffffffffffff"), // Value 2^128 – one extra hex digit, high‑order truncation
        Arguments.of(new BigInteger("340282366920938463463374607431768211456"), null, "10000000-0000-0000-0000-000000000000"), // Value 2^128 + 5 – extra low‑order bits are ignored, same UUID as above
        Arguments.of(new BigInteger("340282366920938463463374607431768211461"), null, "10000000-0000-0000-0000-000000000000"), // High 64 bits all ones, low 64 bits zero
        Arguments.of(new BigInteger("340282366920938463444927863358058659840"), null, "ffffffff-ffff-ffff-0000-000000000000"), // Hex length 31 – requires a single leading zero pad
        Arguments.of(new BigInteger("21267647932558653961849226946058125375"), null, "0fffffff-ffff-ffff-ffff-ffffffffffff"));
    }

    @Test
    void toUUID_convertsPositiveBigIntegerToExpectedUuid() {
        // GIVEN – a 128‑bit positive BigInteger (32 hex digits)
        String hex = "1234567890abcdef1234567890abcdef";
        BigInteger bigInt = new BigInteger(hex, 16);
        // WHEN – the conversion is performed
        UUID result = BigIntegerConversions.toUUID(bigInt, converter);
        // THEN – the UUID matches the format produced by the implementation
        String expectedUuidString = "12345678-90ab-cdef-1234-567890abcdef";
        UUID expected = UUID.fromString(expectedUuidString);
        assertEquals(expected, result);
    }

    @Test
    void toUUID_throwsExceptionWhenBigIntegerIsNegative() {
        // GIVEN – a negative BigInteger
        BigInteger negative = new BigInteger("-1");
        // WHEN / THEN – an IllegalArgumentException is thrown with the correct message
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toUUID(negative, converter));
        assertTrue(ex.getMessage().contains("Cannot convert a negative number"));
        assertTrue(ex.getMessage().contains("-1"));
    }

    @ParameterizedTest(name = "[{index}] BigInteger {0} → UUID {2}")
    @MethodSource("successfulConversionProvider")
    void toUUID_convertsBigIntegerToExpectedUuid(BigInteger from, Converter conv, String expectedUuidString) {
        // WHEN – perform conversion (use the supplied converter, which may be null)
        UUID result = BigIntegerConversions.toUUID(from, conv);
        // THEN – the UUID string matches the expected format
        UUID expected = UUID.fromString(expectedUuidString);
        assertEquals(expected, result);
    }

    @Test
    void toUUID_converterParameterNonNullHasNoEffect() {
        // GIVEN – a small positive BigInteger and a non‑null mock Converter
        BigInteger from = new BigInteger("1");
        // separate mock to emphasise non‑null
        Converter dummyConverter = org.mockito.Mockito.mock(Converter.class);
        // WHEN – conversion with a non‑null converter
        UUID result = BigIntegerConversions.toUUID(from, dummyConverter);
        // THEN – result equals the same UUID as when converter is null
        UUID expected = UUID.fromString("00000000-0000-0000-0000-000000000001");
        assertEquals(expected, result);
    }

    @Test
    void toUUID_throwsNullPointerExceptionWhenFromIsNull() {
        // GIVEN – a null source object
        Object nullFrom = null;
        // WHEN / THEN – a NullPointerException is thrown
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toUUID(nullFrom, converter));
    }

    @Test
    void toUUID_throwsClassCastExceptionWhenFromIsNotBigInteger() {
        // GIVEN – an Integer instead of a BigInteger
        Integer notABigInt = 123;
        // WHEN / THEN – a ClassCastException is thrown
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toUUID(notABigInt, converter));
    }
}
