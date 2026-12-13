package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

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
        return Stream.of(// Minimum value – midnight UTC
        Arguments.of(BigInteger.ZERO, ZoneId.of("UTC"), OffsetTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC"))), // Maximum nanosecond of a day – 23:59:59.999_999_999 in New York (zone offset is handled by OffsetTime.ofInstant)
        Arguments.of(new BigInteger("86399999999999"), ZoneId.of("America/New_York"), OffsetTime.ofInstant(Instant.ofEpochSecond(86_399, 999_999_999L), ZoneId.of("America/New_York"))), // Typical middle‑range value – 1_234_567_890_123 ns in Europe/Paris
        Arguments.of(new BigInteger("1234567890123"), ZoneId.of("Europe/Paris"), OffsetTime.ofInstant(Instant.ofEpochSecond(1_234, 567_890_123L), ZoneId.of("Europe/Paris"))), // Same typical value but with a +05:30 offset (Asia/Kolkata)
        Arguments.of(new BigInteger("1234567890123"), ZoneId.of("Asia/Kolkata"), OffsetTime.ofInstant(Instant.ofEpochSecond(1_234, 567_890_123L), ZoneId.of("Asia/Kolkata"))));
    }

    private static Stream<Arguments> validEdgeConversionsProvider() {
        return Stream.of(// Largest sub‑second value (0 s + 999 999 999 ns)
        Arguments.of(new BigInteger("999999999"), ZoneId.of("UTC"), OffsetTime.of(0, 0, 0, 999_999_999, ZoneOffset.UTC)), // Exact start of the last second of the day (86 399 s, 0 ns)
        Arguments.of(new BigInteger("86399000000000"), ZoneId.of("UTC"), OffsetTime.of(23, 59, 59, 0, ZoneOffset.UTC)));
    }

    @Test
    void toOffsetTime_zeroNanoseconds_returnsMidnightUtc() {
        // GIVEN
        // 0 seconds, 0 nanos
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
        // 1 second + 500,000,000 nanoseconds = 1.5 seconds total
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
