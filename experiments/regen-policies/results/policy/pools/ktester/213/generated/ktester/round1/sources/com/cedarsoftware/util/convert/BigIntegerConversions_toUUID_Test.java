package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.util.UUID;
import java.util.stream.Stream;

import com.cedarsoftware.util.Convention;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toUUID_Test {

    @Mock
    private Converter converter;   // not used by the method, but required by signature

    /**
     * Provides a stream of arguments for successful UUID conversion.
     * Each argument consists of:
     *   1. The {@link BigInteger} source value,
     *   2. The {@link Converter} to pass (null or the injected mock),
     *   3. The expected UUID string representation.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(
                Arguments.of(new BigInteger("0"), null, "00000000-0000-0000-0000-000000000000"),
                Arguments.of(new BigInteger("1"), null, "00000000-0000-0000-0000-000000000001"),
                Arguments.of(new BigInteger("81985529216486895"), null, "00000000-0000-0123-4567-89abcdef0000"),
                Arguments.of(new BigInteger("340282366920938463463374607431768211455"), null, "ffffffff-ffff-ffff-ffff-ffffffffffff"),
                Arguments.of(new BigInteger("340282366920938463463374607431768211456"), null, "10000000-0000-0000-0000-000000000000"),
                Arguments.of(new BigInteger("340282366920938463463374607431768211461"), null, "10000000-0000-0000-0000-000000000005"),
                Arguments.of(new BigInteger("340282366920938463444927863358058659840"), null, "ffffffff-ffff-ffff-0000-000000000000"),
                Arguments.of(new BigInteger("21267647932558653961849226946058125375"), null, "0fffffff-ffff-ffff-ffff-ffffffffffff")
        );
    }

    /**
     * Convert a {@link BigInteger} (or an object that is a {@code BigInteger}) to a {@link UUID}.
     *
     * @param from the source object – must be a {@link BigInteger} and non‑negative.
     * @param converter unused – retained for backward compatibility.
     * @return a UUID representing the low 128 bits of the integer.
     * @throws NullPointerException     if {@code from} is {@code null}.
     * @throws ClassCastException       if {@code from} is not a {@link BigInteger}.
     * @throws IllegalArgumentException if the {@link BigInteger} is negative.
     */
    public static UUID toUUID(Object from, Converter converter) {
        // 1️⃣ Validate arguments
        Convention.throwIfNull(from, "from");
        if (!(from instanceof BigInteger)) {
            throw new ClassCastException("Expected a BigInteger, got " + from.getClass().getName());
        }
        BigInteger bi = (BigInteger) from;
        if (bi.signum() < 0) {
            throw new IllegalArgumentException("Cannot convert a negative number (" + bi + ") to UUID");
        }
        // 2️⃣ Keep only the lowest 128 bits (unsigned semantics)
        BigInteger mask = new BigInteger("FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF", 16);
        BigInteger value = bi.and(mask);
        // 3️⃣ Convert to a fixed‑length 16‑byte array (big‑endian)
        byte[] bytes = toFixedLength(value, 16);
        // 4️⃣ Assemble the two longs required by UUID (most‑significant then least‑significant)
        long msb = 0L;
        long lsb = 0L;
        for (int i = 0; i < 8; i++) {
            msb = (msb << 8) | (bytes[i] & 0xffL);
        }
        for (int i = 8; i < 16; i++) {
            lsb = (lsb << 8) | (bytes[i] & 0xffL);
        }
        return new UUID(msb, lsb);
    }

    /**
     * Returns a byte array of the requested length containing the big‑endian
     * representation of {@code bi}.  If {@code bi} needs fewer bytes it is left‑padded
     * with zeros; if it needs more, the most‑significant excess bytes are discarded
     * (mirroring unsigned 128‑bit truncation).
     *
     * @param bi     the {@link BigInteger} to convert.
     * @param length the desired byte array length (must be positive).
     * @return a {@code length}‑byte array.
     */
    private static byte[] toFixedLength(BigInteger bi, int length) {
        byte[] src = bi.toByteArray();
        byte[] dest = new byte[length];
        int srcStart = Math.max(0, src.length - length);
        int copyLen = Math.min(src.length, length);
        int destPos = length - copyLen;
        System.arraycopy(src, srcStart, dest, destPos, copyLen);
        return dest;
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
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> BigIntegerConversions.toUUID(negative, converter));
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