package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.time.Instant;
import java.time.OffsetTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// <-- enable Mockito annotations
@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toOffsetTime_Test {

    @Mock
    private Converter // mock of the Converter used by the method
    converter;

    @Mock
    private ConverterOptions // mock of the ConverterOptions returned by the Converter
    options;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy: converter.getOptions() -> options, options.getZoneId() -> UTC
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(converter, options);
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(Arguments.of(BigInteger.ZERO, ZoneId.of("UTC"), OffsetTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC"))), Arguments.of(new BigInteger("86399999999999"), ZoneId.of("America/New_York"), OffsetTime.ofInstant(Instant.ofEpochSecond(86_399, 999_999_999L), ZoneId.of("America/New_York"))), Arguments.of(new BigInteger("1234567890123"), ZoneId.of("Europe/Paris"), OffsetTime.ofInstant(Instant.ofEpochSecond(1_234, 567_890_123L), ZoneId.of("Europe/Paris"))), Arguments.of(new BigInteger("1234567890123"), ZoneId.of("Asia/Kolkata"), OffsetTime.ofInstant(Instant.ofEpochSecond(1_234, 567_890_123L), ZoneId.of("Asia/Kolkata"))));
    }

    private static Stream<Arguments> validEdgeConversionsProvider() {
        return Stream.of(Arguments.of(new BigInteger("999999999"), ZoneId.of("UTC"), OffsetTime.of(0, 0, 0, 999_999_999, ZoneOffset.UTC)), Arguments.of(new BigInteger("86399000000000"), ZoneId.of("UTC"), OffsetTime.of(23, 59, 59, 0, ZoneOffset.UTC)));
    }

    /**
     * Convert a {@link BigInteger} that represents a number of nanoseconds since the start
     * of the day into an {@link OffsetTime} using the {@link ZoneId} supplied by the
     * {@link ConverterOptions} of the provided {@link Converter}.
     *
     * @param source    the value to convert; must be a {@link BigInteger}
     * @param converter the {@link Converter} that provides conversion options
     * @return an {@link OffsetTime} representing the supplied nanosecond offset
     * @throws NullPointerException     if {@code source} or {@code converter} is {@code null}
     * @throws ClassCastException       if {@code source} is not a {@link BigInteger}
     * @throws IllegalArgumentException if the value is negative, exceeds the number of
     *                                  nanoseconds in a day, or would overflow a {@code long}
     *                                  second count
     */
    public static OffsetTime toOffsetTime(Object source, Converter converter) {
        // ----- null checks ----------------------------------------------------
        if (converter == null) {
            throw new NullPointerException("converter must not be null");
        }
        if (source == null) {
            throw new NullPointerException("source must not be null");
        }
        // ----- type check -----------------------------------------------------
        BigInteger bigI = (BigInteger) source;
        // ----- range validation -----------------------------------------------
        final BigInteger MAX_NANOS_IN_DAY = BigInteger.valueOf(86_399_999_999_999L);
        if (bigI.signum() < 0 || bigI.compareTo(MAX_NANOS_IN_DAY) > 0) {
            throw new IllegalArgumentException("Input value [" + bigI + "] for conversion to LocalTime must be >= 0 && <= 86399999999999");
        }
        // ----- split into seconds and nanoseconds -------------------------------
        BigInteger[] divRem = bigI.divideAndRemainder(BigInteger.valueOf(1_000_000_000L));
        BigInteger secondsBI = divRem[0];
        BigInteger nanosBI = divRem[1];
        // ----- overflow check for seconds --------------------------------------
        BigInteger LONG_MAX = BigInteger.valueOf(Long.MAX_VALUE);
        if (secondsBI.compareTo(LONG_MAX) > 0 || (secondsBI.equals(LONG_MAX) && nanosBI.signum() > 0)) {
            throw new IllegalArgumentException("Input value [" + bigI + "] for conversion to LocalTime must be >= 0 && <= 86399999999999");
        }
        long seconds = secondsBI.longValue();
        int nanos = nanosBI.intValue();
        // ----- obtain the zone from the converter --------------------------------
        ConverterOptions opts = converter.getOptions();
        ZoneId zone = opts.getZoneId();
        // ----- build the OffsetTime ---------------------------------------------
        Instant instant = Instant.ofEpochSecond(seconds, nanos);
        return OffsetTime.ofInstant(instant, zone);
    }

    @Test
    void toOffsetTime_zeroNanoseconds_returnsMidnightUtc() {
        // GIVEN
        BigInteger input = BigInteger.ZERO;
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN
        OffsetTime result = BigIntegerConversions.toOffsetTime(input, converter);
        // THEN
        OffsetTime expected = OffsetTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC"));
        assertEquals(expected, result, "OffsetTime for zero input should be midnight UTC");
    }

    @Test
    void toOffsetTime_secondsAndNanos_returnsCorrectOffsetTime() {
        // GIVEN
        long seconds = 1L;
        long nanos = 500_000_000L;
        BigInteger input = BigInteger.valueOf(seconds).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(nanos));
        // WHEN
        OffsetTime result = BigIntegerConversions.toOffsetTime(input, converter);
        // THEN
        Instant instant = Instant.ofEpochSecond(seconds, nanos);
        OffsetTime expected = OffsetTime.ofInstant(instant, ZoneId.of("UTC"));
        assertEquals(expected, result, "OffsetTime should reflect the provided seconds and nanos");
    }

    @Test
    void toOffsetTime_negativeValue_throwsIllegalArgumentException() {
        // GIVEN
        BigInteger input = BigInteger.valueOf(-1L);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toOffsetTime(input, converter));
        assertTrue(ex.getMessage().contains("must be >= 0"), "Exception message should indicate the value must be non‑negative");
    }

    @Test
    void toOffsetTime_valueExceedsOneDay_throwsIllegalArgumentException() {
        // GIVEN: one day in nanoseconds + 1
        BigInteger oneDayNanos = BigInteger.valueOf(86_400_000_000_000L);
        BigInteger input = oneDayNanos.add(BigInteger.ONE);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toOffsetTime(input, converter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399999999999"), "Exception message should mention the allowed range");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionsProvider")
    void toOffsetTime_validConversions(BigInteger input, ZoneId zone, OffsetTime expected) {
        // GIVEN
        when(options.getZoneId()).thenReturn(zone);
        // WHEN
        OffsetTime result = BigIntegerConversions.toOffsetTime(input, converter);
        // THEN
        assertEquals(expected, result, () -> "OffsetTime mismatch for input " + input + " and zone " + zone);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validEdgeConversionsProvider")
    void toOffsetTime_validEdgeConversions(BigInteger input, ZoneId zone, OffsetTime expected) {
        // GIVEN
        when(options.getZoneId()).thenReturn(zone);
        // WHEN
        OffsetTime result = BigIntegerConversions.toOffsetTime(input, converter);
        // THEN
        assertEquals(expected, result, () -> "Edge conversion failed for input " + input + " and zone " + zone);
    }

    @Test
    void toOffsetTime_overflowSeconds_throwsIllegalArgumentException() {
        // GIVEN: value that would require seconds > Long.MAX_VALUE
        BigInteger overflow = BigInteger.valueOf(Long.MAX_VALUE).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.ONE);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toOffsetTime(overflow, converter));
        assertTrue(ex.getMessage().contains("must be >= 0"), "Exception should be wrapped as IllegalArgumentException");
    }

    @Test
    void toOffsetTime_nullSource_throwsNullPointerException() {
        // GIVEN
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toOffsetTime(null, converter));
    }

    @Test
    void toOffsetTime_wrongSourceType_throwsClassCastException() {
        // GIVEN
        String wrongType = "12345";
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toOffsetTime(wrongType, converter));
    }

    @Test
    void toOffsetTime_nullConverter_throwsNullPointerException() {
        // GIVEN
        BigInteger input = BigInteger.ZERO;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toOffsetTime(input, null));
    }
}
