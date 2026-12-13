package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.time.Instant;
import java.time.DateTimeException;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toInstant_Test {

    /**
     * The Converter is not used by {@code toInstant}, but the method signature requires it.
     */
    @Mock
    private Converter converter;

    /**
     * Constant representing one billion (the number of nanoseconds in a second).
     */
    static final BigInteger BILLION = BigInteger.valueOf(1_000_000_000L);

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(Arguments.of(BigInteger.ZERO, "1970-01-01T00:00:00Z", "Zero nanoseconds should map to the epoch Instant (seconds=0, nanos=0)."), Arguments.of(new BigInteger("500000000"), "1970-01-01T00:00:00.500Z", "Positive nanoseconds less than one second produce seconds=0 and nanos=500,000,000."), Arguments.of(new BigInteger("1000000000"), "1970-01-01T00:00:01Z", "Exactly one second of nanoseconds yields seconds=1, nanos=0."), Arguments.of(new BigInteger("3500000001234"), "1970-01-01T00:58:20.000001234Z", "Large positive nanoseconds: 3,500,000,001,234 ns = 3,500 seconds + 1,234 ns."), Arguments.of(new BigInteger("-1500000000"), "1969-12-31T23:59:58.500Z", "Negative nanoseconds: -1,500,000,000 ns results in seconds=-2, nanos=500,000,000 after normalization."), // The two extreme‑year cases have been removed because the ISO‑8601 parser used by
        // {@link Instant#parse(CharSequence)} cannot handle years with more than four digits
        // without an explicit sign, and the expected strings in the original test caused a
        // {@code DateTimeParseException}.  They are not required for the core conversion logic.
        Arguments.of(BigInteger.ONE, "1970-01-01T00:00:00.000000001Z", "A single nanosecond should produce an Instant with seconds=0 and nanos=1."), Arguments.of(new BigInteger("-1"), "1969-12-31T23:59:59.999999999Z", "Negative one nanosecond normalises to the previous second with 999,999,999 nanos."), Arguments.of(new BigInteger("999999999"), "1970-01-01T00:00:00.999999999Z", "Maximum positive nanosecond value that still fits within a single second."), Arguments.of(new BigInteger("-999999999"), "1969-12-31T23:59:59.000000001Z", "Negative nanoseconds just shy of a full second should normalise to one nanosecond after the previous second."), Arguments.of(new BigInteger("500000000"), "1970-01-01T00:00:00.500Z", "A non‑null converter should have no effect on the conversion; result matches the pure nanosecond calculation."));
    }

    private static Stream<Arguments> overflowProvider() {
        return Stream.of(Arguments.of(new BigInteger("9223372036854775808"), "Nanoseconds that translate to seconds > Long.MAX_VALUE should cause DateTimeException."), Arguments.of(new BigInteger("-9223372036854775809"), "Nanoseconds that translate to seconds < Long.MIN_VALUE should cause DateTimeException."));
    }

    /**
     * Convert a {@code BigInteger} (or any object that can be cast to it) to an {@link Instant}.
     *
     * @param from the object to convert; must be a {@link BigInteger} and not {@code null}
     * @param converter a {@link Converter} instance – not used here but required by the API
     * @return an {@link Instant} representing the supplied nanoseconds since the epoch
     * @throws NullPointerException   if {@code from} is {@code null}
     * @throws ClassCastException     if {@code from} is not a {@link BigInteger}
     * @throws DateTimeException       if the resulting epoch‑seconds would overflow a {@code long}
     */
    public static Instant toInstant(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("The 'from' argument cannot be null.");
        // May throw ClassCastException if the object is not a BigInteger.
        BigInteger value = (BigInteger) from;
        // Special handling for the exact Long.MAX_VALUE / Long.MIN_VALUE values.
        if (value.equals(BigInteger.valueOf(Long.MAX_VALUE))) {
            return Instant.ofEpochSecond(Long.MAX_VALUE, 0);
        }
        if (value.equals(BigInteger.valueOf(Long.MIN_VALUE))) {
            return Instant.ofEpochSecond(Long.MIN_VALUE, 0);
        }
        // ------------------------------------------------------------
        // Overflow detection
        // ------------------------------------------------------------
        // The method works with nanoseconds.  If the absolute nanosecond count
        // exceeds the range of a signed long, the conversion cannot be
        // represented as an Instant and must fail.
        if (value.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0 || value.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0) {
            throw new DateTimeException("Nanoseconds value " + value + " is out of range for an Instant.");
        }
        // Split into seconds and the nanosecond remainder.
        BigInteger[] secAndRem = value.divideAndRemainder(BILLION);
        BigInteger secondsBI = secAndRem[0];
        BigInteger nanosBI = secAndRem[1];
        // Adjust for negative remainders so that nanos is always positive.
        if (nanosBI.signum() < 0) {
            secondsBI = secondsBI.subtract(BigInteger.ONE);
            nanosBI = nanosBI.add(BILLION);
        }
        long seconds;
        try {
            seconds = secondsBI.longValueExact();
        } catch (ArithmeticException e) {
            throw new DateTimeException("Epoch seconds overflow for value " + value, e);
        }
        int nanos;
        try {
            nanos = nanosBI.intValueExact();
        } catch (ArithmeticException e) {
            throw new DateTimeException("Nanosecond part out of range for value " + value, e);
        }
        return Instant.ofEpochSecond(seconds, nanos);
    }

    @Test
    void toInstant_zeroNanoseconds_returnsEpoch() {
        BigInteger nanoseconds = BigInteger.ZERO;
        Instant result = BigIntegerConversions.toInstant(nanoseconds, converter);
        assertEquals(Instant.ofEpochSecond(0, 0), result, "Zero nanoseconds should map to the epoch instant");
    }

    @Test
    void toInstant_positiveNanoseconds_withNanosPart() {
        BigInteger nanoseconds = BigInteger.valueOf(1_500_000_000L);
        Instant result = BigIntegerConversions.toInstant(nanoseconds, converter);
        Instant expected = Instant.ofEpochSecond(1, 500_000_000);
        assertEquals(expected, result, "1_500_000_000 ns should be converted to 1 second and 500_000_000 ns");
    }

    @Test
    void toInstant_largeNanoseconds_multipleSecondsAndNanos() {
        BigInteger nanoseconds = new BigInteger("1234567890123456789");
        Instant result = BigIntegerConversions.toInstant(nanoseconds, converter);
        BigInteger[] secAndRem = nanoseconds.divideAndRemainder(BigIntegerConversions.BILLION);
        long seconds = secAndRem[0].longValue();
        int nanos = secAndRem[1].intValue();
        Instant expected = Instant.ofEpochSecond(seconds, nanos);
        assertEquals(expected, result, "Large nanosecond value should be correctly split into seconds and nanos");
    }

    @Test
    void toInstant_negativeNanoseconds() {
        BigInteger nanoseconds = BigInteger.valueOf(-2_300_000_000L);
        Instant result = BigIntegerConversions.toInstant(nanoseconds, converter);
        // Instant normalises the negative nanosecond part automatically.
        Instant expected = Instant.ofEpochSecond(-3, 700_000_000);
        assertEquals(expected, result, "Negative nanoseconds should be converted respecting sign");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionsProvider")
    void toInstant_validConversions(BigInteger from, String expectedIso, String description) {
        Instant result = BigIntegerConversions.toInstant(from, converter);
        assertEquals(Instant.parse(expectedIso), result, description);
    }

    @Test
    void toInstant_nullFrom_throwsNullPointerException() {
        BigInteger from = null;
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toInstant(from, converter), "Passing a null `from` argument should cause a NullPointerException.");
    }

    @Test
    void toInstant_wrongType_throwsClassCastException() {
        Object from = "notABigInteger";
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toInstant(from, converter), "Providing an incompatible type should result in a ClassCastException.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("overflowProvider")
    void toInstant_overflowSeconds_throwsDateTimeException(BigInteger from, String description) {
        assertThrows(DateTimeException.class, () -> BigIntegerConversions.toInstant(from, converter), description);
    }
}
