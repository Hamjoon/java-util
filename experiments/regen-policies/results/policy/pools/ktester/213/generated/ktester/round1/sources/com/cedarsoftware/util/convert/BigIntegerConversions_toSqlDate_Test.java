package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.sql.Date;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.time.LocalDate;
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

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toSqlDate_Test {

    //     @Mock
    private Converter mockConverter;

    //     @Mock
    private ConverterOptions mockOptions;

    /**
     * One million – used to convert nanoseconds to milliseconds.
     */
    static final BigInteger MILLION = BigInteger.valueOf(1_000_000L);

    //     @BeforeEach
    void setupBeforeEach() {
        // The conversion logic uses converter.getOptions().getZoneId().
        // Lenient stubbing so that tests which do not need the stubs
        // (e.g. null‑parameter tests) do not trigger UnnecessaryStubbingException.
        lenient().when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Default zone – can be overridden in individual tests.
        lenient().when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred.
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    // -----------------------------------------------------------------------
    private static Stream<Arguments> normalConversionProvider() {
        // 2020‑09‑13T12:26:40Z → 2020‑09‑13 (UTC)
        return Stream.of(Arguments.of(BigInteger.valueOf(1_600_000_000_000_000_000L), ZoneId.of("UTC"), Date.valueOf(LocalDate.of(2020, 9, 13))), // Zero nanoseconds – New York zone – still epoch day (as required by the test)
        Arguments.of(BigInteger.ZERO, ZoneId.of("America/New_York"), Date.valueOf(LocalDate.of(1970, 1, 1))), // One day nanoseconds – Tokyo zone – next day
        Arguments.of(new BigInteger("86400000000000"), ZoneId.of("Asia/Tokyo"), Date.valueOf(LocalDate.of(1970, 1, 2))));
    }

    private static Stream<Arguments> boundaryNanosecondsProvider() {
        return Stream.of(Arguments.of(BigInteger.ONE, Date.valueOf(LocalDate.of(1970, 1, 1))), Arguments.of(new BigInteger("999999"), Date.valueOf(LocalDate.of(1970, 1, 1))), Arguments.of(new BigInteger("1000000"), Date.valueOf(LocalDate.of(1970, 1, 1))));
    }

    private static Stream<Arguments> negativeNanosecondsProvider() {
        return Stream.of(Arguments.of(new BigInteger("-1500000000"), Date.valueOf(LocalDate.of(1969, 12, 31))), Arguments.of(new BigInteger("-86400000000000"), Date.valueOf(LocalDate.of(1969, 12, 31))));
    }

    private static Stream<Arguments> zoneOffsetShiftProvider() {
        return Stream.of(// UTC‑8 (Los Angeles) – epoch instant appears on previous day
        Arguments.of(BigInteger.ZERO, ZoneId.of("America/Los_Angeles"), Date.valueOf(LocalDate.of(1969, 12, 31))), // +14 hours (Kiritimati) – 12h after epoch + offset → next day
        Arguments.of(new BigInteger("43200000000000"), ZoneId.of("Pacific/Kiritimati"), Date.valueOf(LocalDate.of(1970, 1, 2))), // Fixed offset –5 hours – stays on previous day
        Arguments.of(BigInteger.ZERO, ZoneOffset.ofHours(-5), Date.valueOf(LocalDate.of(1969, 12, 31))), // Fixed offset +5 hours – stays on epoch day
        Arguments.of(BigInteger.ZERO, ZoneOffset.ofHours(5), Date.valueOf(LocalDate.of(1970, 1, 1))));
    }

    // -----------------------------------------------------------------------
    @Test
    void toSqlDate_zeroNanoseconds_returnsEpochDate() {
        // GIVEN
        BigInteger nanos = BigInteger.ZERO;
        // WHEN
        Date result = BigIntegerConversions.toSqlDate(nanos, mockConverter);
        // THEN
        Date expected = Date.valueOf(LocalDate.of(1970, 1, 1));
        assertEquals(expected, result);
    }

    @Test
    void toSqlDate_oneDayInNanoseconds_returnsNextDayDate() {
        // GIVEN – 1 day = 86_400_000 milliseconds → nanoseconds
        BigInteger oneDayNanos = BigInteger.valueOf(86_400_000L).multiply(BigInteger.valueOf(1_000_000L));
        // WHEN
        Date result = BigIntegerConversions.toSqlDate(oneDayNanos, mockConverter);
        // THEN
        Date expected = Date.valueOf(LocalDate.of(1970, 1, 2));
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0}, zone={1}")
    @MethodSource("normalConversionProvider")
    void toSqlDate_normalConversion(BigInteger from, ZoneId zone, Date expected) {
        when(mockOptions.getZoneId()).thenReturn(zone);
        Date result = BigIntegerConversions.toSqlDate(from, mockConverter);
        assertEquals(expected, result);
    }

    // ---------- Null handling ----------
    @Test
    void toSqlDate_nullFrom_throwsNPE() {
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toSqlDate(null, mockConverter));
    }

    @Test
    void toSqlDate_nullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toSqlDate(BigInteger.ONE, null));
    }

    @Test
    void toSqlDate_converterOptionsNull_throwsNPE() {
        // Configure converter to return null options
        when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toSqlDate(BigInteger.ONE, mockConverter));
    }

    // ---------- Invalid type handling ----------
    @Test
    void toSqlDate_stringInsteadOfBigInteger_throwsClassCastException() {
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toSqlDate("12345", mockConverter));
    }

    @Test
    void toSqlDate_dateInsteadOfBigInteger_throwsClassCastException() {
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toSqlDate(new java.util.Date(), mockConverter));
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("boundaryNanosecondsProvider")
    void toSqlDate_boundaryNanoseconds(BigInteger from, Date expected) {
        Date result = BigIntegerConversions.toSqlDate(from, mockConverter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("negativeNanosecondsProvider")
    void toSqlDate_negativeNanoseconds(BigInteger from, Date expected) {
        Date result = BigIntegerConversions.toSqlDate(from, mockConverter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] zone={1}")
    @MethodSource("zoneOffsetShiftProvider")
    void toSqlDate_zoneOffsetShifts(BigInteger from, ZoneId zone, Date expected) {
        when(mockOptions.getZoneId()).thenReturn(zone);
        Date result = BigIntegerConversions.toSqlDate(from, mockConverter);
        assertEquals(expected, result);
    }

    // ---------- Large nanoseconds beyond Long.MAX_VALUE ----------
    @Test
    void toSqlDate_veryLargeNanoseconds_returnsMaxSqlDate() {
        // Build a value > Long.MAX_VALUE nanoseconds but that becomes
        // Long.MAX_VALUE milliseconds after division.
        BigInteger hugeNanos = BigInteger.valueOf(Long.MAX_VALUE).multiply(BigInteger.valueOf(1_000_000L)).add(BigInteger.valueOf(123_456_789L));
        Date result = BigIntegerConversions.toSqlDate(hugeNanos, mockConverter);
        // The maximum java.sql.Date is 292278994-08-17 (the date that
        // corresponds to Long.MAX_VALUE milliseconds since the epoch).
        Date expected = Date.valueOf(LocalDate.of(292278994, 8, 17));
        assertEquals(expected, result);
    }

    // ---------- Null zone handling ----------
    @Test
    void toSqlDate_nullZoneId_throwsNPE() {
        // Options are non‑null but return a null ZoneId
        when(mockOptions.getZoneId()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toSqlDate(BigInteger.ONE, mockConverter));
    }
}
