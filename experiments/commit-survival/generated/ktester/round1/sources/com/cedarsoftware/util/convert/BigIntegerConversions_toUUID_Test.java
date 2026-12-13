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
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toUUID_Test {

    /**
     * The Converter is not used by the method under test, but we provide a mock to satisfy the signature.
     */
    @Mock
    private static Converter mockConverter;

    @AfterAll
    static void teardownAfterAll() {
        // Reset the static mock reference.
        mockConverter = null;
    }

    /**
     * Supplies valid inputs together with the expected UUID string.
     */
    private static Stream<Arguments> provideValidBigIntegerInputs() {
        return Stream.of(// Zero input → all‑zero UUID
        Arguments.of(BigInteger.ZERO, "00000000-0000-0000-0000-000000000000"), // Minimal positive input (1)
        Arguments.of(BigInteger.ONE, "00000000-0000-0000-0000-000000000001"), // Padding required: 64‑bit decimal value
        Arguments.of(new BigInteger("12345678901234567890"), "00000000-0000-0000-AB54-A98CEB1F0AD2"), // Full‑width 128‑bit value (hex 1234567890abcdef1234567890abcdef)
        Arguments.of(new BigInteger("1234567890abcdef1234567890abcdef", 16), "12345678-90ab-cdef-1234-567890abcdef"), // Maximum 128‑bit unsigned integer (2^128‑1)
        Arguments.of(new BigInteger("340282366920938463463374607431768211455"), "ffffffff-ffff-ffff-ffff-ffffffffffff"));
    }

    /**
     * Supplies inputs that are expected to cause an exception.
     *
     * The third argument is a fragment of the expected exception message,
     * or {@code null} when the message is not asserted.
     */
    private static Stream<Arguments> provideInvalidInputs() {
        return Stream.of(// Negative input
        Arguments.of(new BigInteger("-1"), IllegalArgumentException.class, "Cannot convert a negative number [-1] to a UUID"), // Non‑BigInteger input (String)
        Arguments.of("notABigInteger", ClassCastException.class, null), // Null input
        Arguments.of(null, NullPointerException.class, null));
    }

    @Test
    void toUUID_convertsPositiveBigIntegerCorrectly() {
        // GIVEN a small positive BigInteger (value 1)
        BigInteger one = BigInteger.ONE;
        // WHEN converting to UUID
        UUID uuid = BigIntegerConversions.toUUID(one, mockConverter);
        // THEN the UUID should be the padded representation of 1:
        // "00000000-0000-0000-0000-000000000001"
        UUID expected = UUID.fromString("00000000-0000-0000-0000-000000000001");
        assertEquals(expected, uuid);
    }

    @Test
    void toUUID_convertsFullWidthBigIntegerCorrectly() {
        // GIVEN a 128‑bit value expressed in hexadecimal
        // 0x1234567890abcdef1234567890abcdef
        BigInteger big = new BigInteger("1234567890abcdef1234567890abcdef", 16);
        // WHEN converting to UUID
        UUID uuid = BigIntegerConversions.toUUID(big, mockConverter);
        // THEN the UUID string should be built exactly as the method does:
        // highBitsHex = "1234567890abcdef"
        // lowBitsHex  = "1234567890abcdef"
        // UUID string = "12345678-90ab-cdef-1234-567890abcdef"
        UUID expected = UUID.fromString("12345678-90ab-cdef-1234-567890abcdef");
        assertEquals(expected, uuid);
    }

    @Test
    void toUUID_throwsWhenNegativeBigInteger() {
        // GIVEN a negative BigInteger
        BigInteger negative = new BigInteger("-42");
        // WHEN / THEN an IllegalArgumentException is thrown
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toUUID(negative, mockConverter));
        assertTrue(ex.getMessage().contains("Cannot convert a negative number"));
    }

    /**
     * Parameterized test that verifies correct UUID creation for a variety of
     * valid {@link BigInteger} inputs, including zero, small positive numbers,
     * values that require padding, and the maximum 128‑bit unsigned integer.
     */
    @ParameterizedTest(name = "[{index}] from={0} → expected UUID={1}")
    @MethodSource("provideValidBigIntegerInputs")
    void toUUID_returnsExpectedUuid(Object from, String expectedUuidString) {
        // WHEN
        UUID result = BigIntegerConversions.toUUID(from, mockConverter);
        // THEN
        UUID expected = UUID.fromString(expectedUuidString);
        assertEquals(expected, result, () -> "UUID conversion mismatch for input " + from);
    }

    /**
     * Parameterized test that checks the method throws the correct exception
     * type (and, where appropriate, a message containing a specific fragment)
     * for invalid inputs such as negative numbers, non‑BigInteger objects,
     * and {@code null}.
     */
    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("provideInvalidInputs")
    void toUUID_throwsExpectedException(Object from, Class<? extends Throwable> expectedException, String expectedMessageFragment) {
        // WHEN / THEN
        Throwable thrown = assertThrows(expectedException, () -> BigIntegerConversions.toUUID(from, mockConverter));
        if (expectedMessageFragment != null) {
            assertTrue(thrown.getMessage().contains(expectedMessageFragment), () -> "Exception message [" + thrown.getMessage() + "] does not contain expected fragment [" + expectedMessageFragment + "]");
        }
    }
}