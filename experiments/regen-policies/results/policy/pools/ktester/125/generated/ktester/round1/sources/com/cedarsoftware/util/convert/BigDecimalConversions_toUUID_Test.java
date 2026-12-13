package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toUUID_Test {

    /**
     * System under test – the static method {@code BigDecimalConversions.toUUID(...)}
     */
    private Converter converter;

    /**
     * Mocked static version of {@link BigIntegerConversions} used to verify delegation.
     */
    private MockedStatic<BigIntegerConversions> bigIntegerConversionsMock;

    @BeforeEach
    void setupBeforeEach() {
        // Use a Mockito mock for Converter – we never invoke any real logic on it.
        converter = mock(Converter.class);
        // Mock all static calls of BigIntegerConversions for the duration of each test.
        bigIntegerConversionsMock = mockStatic(BigIntegerConversions.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference with other tests.
        if (bigIntegerConversionsMock != null) {
            bigIntegerConversionsMock.close();
        }
    }

    /**
     * Convert a {@link BigInteger} (treated as a signed 128‑bit two's‑complement value)
     * into a {@link UUID}. This mirrors the typical conversion performed by
     * {@code BigIntegerConversions.toUUID}.
     */
    private static UUID uuidFromBigInteger(BigInteger bi) {
        long most = bi.shiftRight(64).longValue();
        long least = bi.longValue();
        return new UUID(most, least);
    }

    private static Stream<Arguments> validConversionProvider() {
        BigDecimal zero = new BigDecimal("0");
        UUID nil = new UUID(0L, 0L);
        BigDecimal largePos = new BigDecimal("123456789012345678901234567890123456");
        UUID largePosUuid = uuidFromBigInteger(largePos.toBigInteger());
        BigDecimal minusOne = new BigDecimal("-1");
        UUID minusOneUuid = uuidFromBigInteger(minusOne.toBigInteger());
        BigDecimal fractional = new BigDecimal("12345.6789");
        UUID fractionalUuid = uuidFromBigInteger(fractional.toBigInteger());
        return Stream.of(Arguments.of(zero, nil), Arguments.of(largePos, largePosUuid), Arguments.of(minusOne, minusOneUuid), Arguments.of(fractional, fractionalUuid));
    }

    private static Stream<Arguments> scaleHandlingProvider() {
        BigDecimal trailingZeros = new BigDecimal("12345.0000");
        UUID tzUuid = uuidFromBigInteger(trailingZeros.toBigInteger());
        BigDecimal scientific = new BigDecimal("1E3");
        UUID sciUuid = uuidFromBigInteger(scientific.toBigInteger());
        BigDecimal smallNeg = new BigDecimal("-1E-2");
        UUID zeroUuid = new UUID(0L, 0L);
        return Stream.of(Arguments.of(trailingZeros, tzUuid), Arguments.of(scientific, sciUuid), Arguments.of(smallNeg, zeroUuid));
    }

    private static Stream<Arguments> boundaryProvider() {
        BigDecimal maxUnsigned = new BigDecimal("340282366920938463463374607431768211455");
        UUID maxUnsignedUuid = uuidFromBigInteger(maxUnsigned.toBigInteger());
        BigDecimal maxSigned = new BigDecimal("170141183460469231731687303715884105727");
        UUID maxSignedUuid = uuidFromBigInteger(maxSigned.toBigInteger());
        BigDecimal minSigned = new BigDecimal("-170141183460469231731687303715884105728");
        UUID minSignedUuid = uuidFromBigInteger(minSigned.toBigInteger());
        return Stream.of(Arguments.of(maxUnsigned, maxUnsignedUuid), Arguments.of(maxSigned, maxSignedUuid), Arguments.of(minSigned, minSignedUuid));
    }

    @Test
    void testToUUIDDelegatesToBigIntegerConversions() {
        UUID expectedUuid = UUID.randomUUID();
        String hex = expectedUuid.toString().replace("-", "");
        BigInteger bigInt = new BigInteger(hex, 16);
        BigDecimal from = new BigDecimal(bigInt);
        bigIntegerConversionsMock.when(() -> BigIntegerConversions.toUUID(bigInt, converter)).thenReturn(expectedUuid);
        UUID actualUuid = BigDecimalConversions.toUUID(from, converter);
        assertEquals(expectedUuid, actualUuid, "The UUID returned by toUUID should match the stubbed value");
        bigIntegerConversionsMock.verify(() -> BigIntegerConversions.toUUID(bigInt, converter), times(1));
    }

    /* --------------------------------------------------------------
     *  Valid conversion scenarios (parameterized)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: toUUID({0}) => {1}")
    @MethodSource("validConversionProvider")
    void testValidConversions(BigDecimal from, UUID expectedUuid) {
        BigInteger expectedBigInt = from.toBigInteger();
        bigIntegerConversionsMock.when(() -> BigIntegerConversions.toUUID(expectedBigInt, converter)).thenReturn(expectedUuid);
        UUID actual = BigDecimalConversions.toUUID(from, converter);
        assertEquals(expectedUuid, actual, () -> "Expected UUID " + expectedUuid + " for input " + from);
        bigIntegerConversionsMock.verify(() -> BigIntegerConversions.toUUID(expectedBigInt, converter), times(1));
    }

    /* --------------------------------------------------------------
     *  Scale handling scenarios (parameterized)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: scale test {0}")
    @MethodSource("scaleHandlingProvider")
    void testScaleHandling(BigDecimal from, UUID expectedUuid) {
        BigInteger expectedBigInt = from.toBigInteger();
        bigIntegerConversionsMock.when(() -> BigIntegerConversions.toUUID(expectedBigInt, converter)).thenReturn(expectedUuid);
        UUID actual = BigDecimalConversions.toUUID(from, converter);
        assertEquals(expectedUuid, actual, () -> "Scale handling failed for input " + from);
        bigIntegerConversionsMock.verify(() -> BigIntegerConversions.toUUID(expectedBigInt, converter), times(1));
    }

    /* --------------------------------------------------------------
     *  Boundary value scenarios (parameterized)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: boundary test {0}")
    @MethodSource("boundaryProvider")
    void testBoundaryValues(BigDecimal from, UUID expectedUuid) {
        BigInteger expectedBigInt = from.toBigInteger();
        bigIntegerConversionsMock.when(() -> BigIntegerConversions.toUUID(expectedBigInt, converter)).thenReturn(expectedUuid);
        UUID actual = BigDecimalConversions.toUUID(from, converter);
        assertEquals(expectedUuid, actual, () -> "Boundary conversion failed for input " + from);
        bigIntegerConversionsMock.verify(() -> BigIntegerConversions.toUUID(expectedBigInt, converter), times(1));
    }

    /* --------------------------------------------------------------
     *  Invalid input / exceptional paths
     * -------------------------------------------------------------- */
    @Test
    void testNullFromThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toUUID(null, converter), "Casting null to BigDecimal should throw NPE");
    }

    @Test
    void testNonBigDecimalFromThrowsClassCastException() {
        Object notABigDecimal = "not a BigDecimal";
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toUUID(notABigDecimal, converter), "Passing a non‑BigDecimal should result in ClassCastException");
    }

    @Test
    void testOverflowThrowsIllegalArgumentException() {
        BigDecimal overflow = new BigDecimal("340282366920938463463374607431768211456");
        BigInteger overflowBigInt = overflow.toBigInteger();
        bigIntegerConversionsMock.when(() -> BigIntegerConversions.toUUID(overflowBigInt, converter)).thenThrow(new IllegalArgumentException("Value out of UUID range"));
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toUUID(overflow, converter), "Overflow value should propagate IllegalArgumentException");
        bigIntegerConversionsMock.verify(() -> BigIntegerConversions.toUUID(overflowBigInt, converter), times(1));
    }

    @Test
    void testUnderflowThrowsIllegalArgumentException() {
        BigDecimal underflow = new BigDecimal("-340282366920938463463374607431768211457");
        BigInteger underflowBigInt = underflow.toBigInteger();
        bigIntegerConversionsMock.when(() -> BigIntegerConversions.toUUID(underflowBigInt, converter)).thenThrow(new IllegalArgumentException("Value out of UUID range"));
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toUUID(underflow, converter), "Underflow value should propagate IllegalArgumentException");
        bigIntegerConversionsMock.verify(() -> BigIntegerConversions.toUUID(underflowBigInt, converter), times(1));
    }

    @Test
    void testNullConverterThrowsNullPointerException() {
        BigDecimal zero = new BigDecimal("0");
        BigInteger zeroBigInt = zero.toBigInteger();
        bigIntegerConversionsMock.when(() -> BigIntegerConversions.toUUID(zeroBigInt, null)).thenThrow(new NullPointerException("Converter is null"));
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toUUID(zero, null), "Passing a null Converter should result in NullPointerException");
        bigIntegerConversionsMock.verify(() -> BigIntegerConversions.toUUID(zeroBigInt, null), times(1));
    }
}
