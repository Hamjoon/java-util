package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import java.time.DateTimeException;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toInstant_Test {

    /**
     * The {@code Converter} instance is not used by {@code BigIntegerConversions.toInstant},
     * but it is part of the method signature.  A mock is supplied to fulfil the contract
     * without pulling in any real conversion logic.
     */
    @Mock
    private Converter mockConverter;

    @Test
    void toInstant_WithZeroNanoseconds_ReturnsEpoch() {
        // given
        BigInteger zeroNanos = BigInteger.ZERO;
        // when
        Instant result = BigIntegerConversions.toInstant(zeroNanos, mockConverter);
        // then
        assertEquals(Instant.EPOCH, result, "Zero nanoseconds should map to the epoch instant");
    }

    @Test
    void toInstant_WithNanosecondsLessThanOneSecond_ReturnsCorrectInstant() {
        // given: 250,000,000 nanoseconds = 0.25 seconds
        BigInteger quarterSecondNanos = BigInteger.valueOf(250_000_000L);
        // when
        Instant result = BigIntegerConversions.toInstant(quarterSecondNanos, mockConverter);
        // then
        Instant expected = Instant.ofEpochSecond(0, 250_000_000L);
        assertEquals(expected, result, "Nanoseconds less than a second should keep seconds = 0");
    }

    @Test
    void toInstant_WithNanosecondsMoreThanOneSecond_ReturnsCorrectInstant() {
        // given: 1,500,000,000 nanoseconds = 1.5 seconds
        BigInteger oneAndHalfSeconds = BigInteger.valueOf(1_500_000_000L);
        // when
        Instant result = BigIntegerConversions.toInstant(oneAndHalfSeconds, mockConverter);
        // then
        Instant expected = Instant.ofEpochSecond(1, 500_000_000L);
        assertEquals(expected, result, "1.5 seconds should be split into 1 second and 500,000,000 nanos");
    }

    @Test
    void toInstant_WithLargeNanoseconds_ReturnsCorrectInstant() {
        // given: 123,456,789,012,345,678 nanoseconds
        BigInteger largeNanos = new BigInteger("123456789012345678");
        // when
        Instant result = BigIntegerConversions.toInstant(largeNanos, mockConverter);
        // then
        // Compute expected values using the same arithmetic as the method under test
        BigInteger[] divRem = largeNanos.divideAndRemainder(BigIntegerConversions.BILLION);
        long expectedSeconds = divRem[0].longValue();
        int expectedNanos = divRem[1].intValue();
        Instant expected = Instant.ofEpochSecond(expectedSeconds, expectedNanos);
        assertEquals(expected, result, "Large nanosecond value should be correctly split into seconds and nanos");
    }

    @Test
    void toInstant_PositiveNanosecondsWithRemainder() {
        // 1,500,000,000 nanoseconds → 1 second + 500,000,000 nanos
        BigInteger input = new BigInteger("1500000000");
        Instant result = BigIntegerConversions.toInstant(input, mockConverter);
        Instant expected = Instant.parse("1970-01-01T00:00:01.500Z");
        assertEquals(expected, result);
    }

    @Test
    void toInstant_ExactSecondRemainderZero() {
        // 2,000,000,000 nanoseconds → exactly 2 seconds
        BigInteger input = new BigInteger("2000000000");
        Instant result = BigIntegerConversions.toInstant(input, mockConverter);
        Instant expected = Instant.parse("1970-01-01T00:00:02Z");
        assertEquals(expected, result);
    }

    @Test
    void toInstant_NegativeNanosecondsWithRemainder() {
        // -1,500,000,000 nanoseconds → 1969-12-31T23:59:58.500Z
        BigInteger input = new BigInteger("-1500000000");
        Instant result = BigIntegerConversions.toInstant(input, mockConverter);
        Instant expected = Instant.parse("1969-12-31T23:59:58.500Z");
        assertEquals(expected, result);
    }

    @Test
    void toInstant_InvalidInputType_ShouldThrowClassCastException() {
        // Passing a String instead of BigInteger triggers a ClassCastException
        String badInput = "12345";
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toInstant(badInput, mockConverter));
    }

    @Test
    void toInstant_NullInput_ShouldThrowNullPointerException() {
        // Null 'from' argument leads to NullPointerException when casting
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toInstant(null, mockConverter));
    }

    @Test
    void toInstant_OverflowSeconds_ShouldThrowDateTimeException() {
        // (Long.MAX_VALUE + 1) seconds expressed in nanoseconds → overflow
        BigInteger overflowNanos = BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE).multiply(BigIntegerConversions.BILLION);
        assertThrows(DateTimeException.class, () -> BigIntegerConversions.toInstant(overflowNanos, mockConverter));
    }

    @Test
    void toInstant_SubSecondPositiveNanoseconds() {
        // 500,000,000 nanoseconds → 0.5 seconds
        BigInteger input = new BigInteger("500000000");
        Instant result = BigIntegerConversions.toInstant(input, mockConverter);
        Instant expected = Instant.parse("1970-01-01T00:00:00.500Z");
        assertEquals(expected, result);
    }

    @Test
    void toInstant_SubSecondNegativeNanoseconds() {
        // -500,000,000 nanoseconds → 1969-12-31T23:59:59.500Z
        BigInteger input = new BigInteger("-500000000");
        Instant result = BigIntegerConversions.toInstant(input, mockConverter);
        Instant expected = Instant.parse("1969-12-31T23:59:59.500Z");
        assertEquals(expected, result);
    }

    @Test
    void toInstant_SingleNanosecondPositive() {
        // 1 nanosecond → 1970-01-01T00:00:00.000000001Z
        BigInteger input = BigInteger.ONE;
        Instant result = BigIntegerConversions.toInstant(input, mockConverter);
        Instant expected = Instant.parse("1970-01-01T00:00:00.000000001Z");
        assertEquals(expected, result);
    }

    @Test
    void toInstant_SingleNanosecondNegative() {
        // -1 nanosecond → 1969-12-31T23:59:59.999999999Z
        BigInteger input = BigInteger.valueOf(-1);
        Instant result = BigIntegerConversions.toInstant(input, mockConverter);
        Instant expected = Instant.parse("1969-12-31T23:59:59.999999999Z");
        assertEquals(expected, result);
    }

    @Test
    void toInstant_MaximumInstantBoundary() {
        // Nanoseconds that correspond exactly to Instant.MAX
        BigInteger input = new BigInteger("31556889864403199999999999");
        Instant result = BigIntegerConversions.toInstant(input, mockConverter);
        Instant expected = Instant.parse("+1000000000-12-31T23:59:59.999999999Z");
        assertEquals(expected, result);
    }

    @Test
    void toInstant_BeyondMaximumInstant_ShouldThrowDateTimeException() {
        // One nanosecond beyond Instant.MAX
        BigInteger input = new BigInteger("31556889864403200000000000");
        assertThrows(DateTimeException.class, () -> BigIntegerConversions.toInstant(input, mockConverter));
    }

    @Test
    void toInstant_MinimumInstantBoundary() {
        // Nanoseconds that correspond exactly to Instant.MIN
        BigInteger input = new BigInteger("-31557014167219200000000000");
        Instant result = BigIntegerConversions.toInstant(input, mockConverter);
        Instant expected = Instant.parse("-31557014167219200T00:00:00Z");
        assertEquals(expected, result);
    }

    @Test
    void toInstant_BeyondMinimumInstant_ShouldThrowDateTimeException() {
        // One nanosecond before Instant.MIN
        BigInteger input = new BigInteger("-31557014167219200000000001");
        assertThrows(DateTimeException.class, () -> BigIntegerConversions.toInstant(input, mockConverter));
    }

    @Test
    void toInstant_NonNullConverter_IgnoredByMethod() {
        // Supplying a non‑null converter should have no effect on the result.
        // 2 seconds
        BigInteger input = new BigInteger("2000000000");
        Instant result = BigIntegerConversions.toInstant(input, mockConverter);
        Instant expected = Instant.parse("1970-01-01T00:00:02Z");
        assertEquals(expected, result);
    }
}
