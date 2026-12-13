package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import java.util.UUID;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toUUID_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter does not need any special options for these tests.
        // ConverterOptions is abstract, so we create an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared converter reference.
        converter = null;
    }

    /**
     * Supplies valid inputs together with the expected UUID string.
     * The {@code from} objects are either {@link BigInteger} instances created
     * from decimal or hexadecimal literals.
     */
    private static Stream<Arguments> provideValidBigIntegerInputs() {
        return Stream.of(// Zero input test
        Arguments.of(BigInteger.ZERO, "00000000-0000-0000-0000-000000000000"), // Small positive input with padding (value 1)
        Arguments.of(BigInteger.ONE, "00000000-0000-0000-0000-000000000001"), // Small positive input with padding (value 42)
        Arguments.of(BigInteger.valueOf(42), "00000000-0000-0000-002a-000000000000"), // Exact 128‑bit value (no padding needed)
        Arguments.of(new BigInteger("1234567890ABCDEF1234567890ABCDEF", 16), "12345678-90ab-cdef-1234-567890abcdef"), // Maximum 128‑bit value (2^128‑1)
        Arguments.of(new BigInteger("FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF", 16), "ffffffff-ffff-ffff-ffff-ffffffffffff"), // Large overflow input (> 2^128‑1). Only the lowest 128 bits are used,
        // which results in all zeros.
        Arguments.of(new BigInteger("100000000000000000000000000000000"), "00000000-0000-0000-0000-000000000000"));
    }

    private static Stream<Arguments> provideNegativeBigIntegerInputs() {
        return // Additional negative test (e.g., -12345) to ensure robustness
        Stream.// Additional negative test (e.g., -12345) to ensure robustness
        of(// Additional negative test (e.g., -12345) to ensure robustness
        Arguments.of(new BigInteger("-1")), Arguments.of(new BigInteger("-12345")));
    }

    @Test
    void shouldConvertPositiveBigIntegerToUuid() {
        // 0x0123456789abcdef0123456789abcdef (32 hex digits)
        BigInteger bigInt = new BigInteger("0123456789abcdef0123456789abcdef", 16);
        UUID expected = UUID.fromString("01234567-89ab-cdef-0123-456789abcdef");
        UUID actual = BigIntegerConversions.toUUID(bigInt, converter);
        assertEquals(expected, actual, "UUID conversion did not produce the expected value");
    }

    @Test
    void shouldPadSmallBigIntegerWithLeadingZeros() {
        // BigInteger value 1 -> hex "1", should be padded to 32 chars.
        BigInteger bigInt = BigInteger.ONE;
        UUID expected = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID actual = BigIntegerConversions.toUUID(bigInt, converter);
        assertEquals(expected, actual, "UUID conversion with padding is incorrect");
    }

    @Test
    void shouldRejectNegativeBigInteger() {
        BigInteger negative = new BigInteger("-1");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toUUID(negative, converter));
        assertTrue(ex.getMessage().contains("Cannot convert a negative number"), "Exception message should indicate negative numbers are not allowed");
    }

    /**
     * Parameterized test for all valid {@link BigInteger} inputs that should
     * produce a specific UUID string.
     */
    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("provideValidBigIntegerInputs")
    void shouldConvertBigIntegerToUuid(Object from, String expectedUuidString) {
        UUID expected = UUID.fromString(expectedUuidString);
        UUID actual = BigIntegerConversions.toUUID(from, converter);
        assertEquals(expected, actual, () -> "Conversion of " + from + " did not produce the expected UUID");
    }

    /**
     * Verifies that the {@code Converter} argument is ignored by the method.
     * A mock {@link Converter} is supplied, but the conversion result must be
     * identical to using the shared real converter.
     */
    @Test
    void shouldIgnoreConverterArgument() {
        // Value 42 (hex 2a) – same expected UUID as the small‑positive test.
        BigInteger bigInt = BigInteger.valueOf(42);
        UUID expected = UUID.fromString("00000000-0000-0000-002a-000000000000");
        // Create a mock Converter – it is never consulted inside toUUID().
        Converter mockConverter = Mockito.mock(Converter.class);
        UUID actual = BigIntegerConversions.toUUID(bigInt, mockConverter);
        assertEquals(expected, actual, "The converter argument should be ignored; result must match expected UUID");
    }

    /**
     * Verifies that passing a non‑{@link BigInteger} object results in a
     * {@link ClassCastException}.
     */
    @Test
    void shouldThrowClassCastExceptionForNonBigIntegerInput() {
        String notABigInteger = "not a big integer";
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toUUID(notABigInteger, converter), "A non‑BigInteger input must cause a ClassCastException");
    }

    /**
     * Verifies that a {@code null} {@code from} argument leads to a
     * {@link NullPointerException}.
     */
    @Test
    void shouldThrowNullPointerExceptionWhenFromIsNull() {
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toUUID(null, converter), "Passing null as the 'from' argument should throw NullPointerException");
    }
}
