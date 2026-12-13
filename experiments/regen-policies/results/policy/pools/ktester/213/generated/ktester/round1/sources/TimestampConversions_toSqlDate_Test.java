package com.cedarsoftware.util.convert;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.Instant;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toSqlDate_Test {

    /**
     * Converter used for all tests – created once for the whole test class.
     */
    private static Converter converter;

    /**
     * Converter used for the basic tests – created once for the whole test class.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Default options are sufficient – they use the system default ZoneId.
        defaultConverter = new Converter(new DefaultConverterOptions());
        // For the tests that use the static {@code converter} field we simply reuse the default one.
        converter = defaultConverter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up.
        converter = null;
        defaultConverter = null;
    }

    /**
     * Helper that creates a {@link Timestamp} from a ISO‑8601 date string and time components.
     */
    private static Timestamp createTimestamp(String dateStr, int hour, int minute, int second, int nanos) {
        return Timestamp.from(LocalDate.parse(dateStr).atTime(hour, minute, second, nanos).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * Data provider for {@link #testTimestampToSqlDate_successful}.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        // 2023‑03‑15 10:20:30.123 UTC → date stays 2023‑03‑15
        Timestamp ts1 = Timestamp.from(Instant.parse("2023-03-15T10:20:30.123Z"));
        Date exp1 = Date.valueOf("2023-03-15");
        // 2023‑12‑31 23:45:00.000 UTC → in America/New_York (UTC‑5) it becomes 2024‑01‑01
        Timestamp ts2 = Timestamp.from(Instant.parse("2023-12-31T23:45:00.000Z"));
        Date exp2 = Date.valueOf("2024-01-01");
        // 2022‑02‑28 00:00:00.000 UTC → in Asia/Tokyo (+9) still 2022‑02‑28
        Timestamp ts3 = Timestamp.from(Instant.parse("2022-02-28T00:00:00.000Z"));
        Date exp3 = Date.valueOf("2022-02-28");
        return Stream.of(Arguments.of(ts1, ZoneId.of("UTC"), exp1), Arguments.of(ts2, ZoneId.of("America/New_York"), exp2), Arguments.of(ts3, ZoneId.of("Asia/Tokyo"), exp3));
    }

    @Test
    void testTimestampToSqlDate_basicScenarios() {
        // 1888‑01‑02 12:30:45.123456789
        Timestamp ts1 = createTimestamp("1888-01-02", 12, 30, 45, 123_456_789);
        Date sqlDate1 = TimestampConversions.toSqlDate(ts1, converter);
        assertEquals(Date.valueOf(LocalDate.of(1888, 1, 2)), sqlDate1, "SQL Date should match the local date part of the timestamp");
        // 1969‑12‑31 23:59:59.999999999 (edge of year)
        Timestamp ts2 = createTimestamp("1969-12-31", 23, 59, 59, 999_999_999);
        Date sqlDate2 = TimestampConversions.toSqlDate(ts2, converter);
        assertEquals(Date.valueOf(LocalDate.of(1969, 12, 31)), sqlDate2, "SQL Date should correctly handle the last day of the year");
        // 1970‑01‑01 00:00:00.000000001 (first day of epoch)
        Timestamp ts3 = createTimestamp("1970-01-01", 0, 0, 0, 1);
        Date sqlDate3 = TimestampConversions.toSqlDate(ts3, converter);
        assertEquals(Date.valueOf(LocalDate.of(1970, 1, 1)), sqlDate3, "SQL Date should correctly handle the epoch start date");
        // 2023‑06‑15 15:30:00.500000000 (mid‑year)
        Timestamp ts4 = createTimestamp("2023-06-15", 15, 30, 0, 500_000_000);
        Date sqlDate4 = TimestampConversions.toSqlDate(ts4, converter);
        assertEquals(Date.valueOf(LocalDate.of(2023, 6, 15)), sqlDate4, "SQL Date should match the date part irrespective of time‑of‑day");
    }

    @Test
    void testTimestampToSqlDate_withDifferentSystemZone() {
        // This test demonstrates that the conversion respects the ZoneId supplied by the Converter.
        // We create a Converter that explicitly uses UTC as its ZoneId.
        Converter utcConverter = mock(Converter.class);
        DefaultConverterOptions utcOptions = mock(DefaultConverterOptions.class);
        when(utcConverter.getOptions()).thenReturn(utcOptions);
        when(utcOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // 2022‑03‑27 01:30:00 in the system default zone may be a different calendar day in UTC.
        Timestamp ts = createTimestamp("2022-03-27", 1, 30, 0, 0);
        Date sqlDate = TimestampConversions.toSqlDate(ts, utcConverter);
        // Convert using the same logic the method uses for verification.
        Date expected = Date.valueOf(ts.toInstant().atZone(ZoneId.of("UTC")).toLocalDate());
        assertEquals(expected, sqlDate, "SQL Date should be calculated using the Converter's ZoneId (UTC in this case)");
    }

    /**
     * Parameterized test for the "Successful conversion" group.
     *
     * <p>Each argument supplies:
     * <ul>
     *   <li>a {@link Timestamp} instance</li>
     *   <li>a {@link ZoneId} that the {@link Converter} should expose</li>
     *   <li>the expected {@link java.sql.Date}</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulConversionProvider")
    void testTimestampToSqlDate_successful(Timestamp ts, ZoneId zoneId, Date expected) {
        // Build a Converter that returns the supplied ZoneId via its options.
        Converter converter = mock(Converter.class);
        DefaultConverterOptions options = mock(DefaultConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(zoneId);
        Date result = TimestampConversions.toSqlDate(ts, converter);
        assertEquals(expected, result, "The converted java.sql.Date does not match the expectation");
    }

    @Test
    void testTimestampToSqlDate_nullFrom() {
        // from == null should raise NPE when the method attempts to cast and call toInstant()
        assertThrows(NullPointerException.class, () -> TimestampConversions.toSqlDate(null, defaultConverter), "Passing a null 'from' argument must result in NullPointerException");
    }

    @Test
    void testTimestampToSqlDate_nullConverter() {
        Timestamp ts = Timestamp.valueOf("2023-03-15 10:20:30.123");
        // converter == null → NPE on converter.getOptions()
        assertThrows(NullPointerException.class, () -> TimestampConversions.toSqlDate(ts, null), "Passing a null 'converter' argument must result in NullPointerException");
    }

    @Test
    void testTimestampToSqlDate_nullConverterOptions() {
        Timestamp ts = Timestamp.valueOf("2023-03-15 10:20:30.123");
        // Mock a Converter whose getOptions() returns null
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> TimestampConversions.toSqlDate(ts, converter), "If converter.getOptions() returns null, a NullPointerException is expected");
    }

    @Test
    void testTimestampToSqlDate_nullZoneIdInOptions() {
        Timestamp ts = Timestamp.valueOf("2023-03-15 10:20:30.123");
        // Mock a Converter with options that return a null ZoneId
        Converter converter = mock(Converter.class);
        DefaultConverterOptions options = mock(DefaultConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> TimestampConversions.toSqlDate(ts, converter), "A null ZoneId inside the options should cause NullPointerException");
    }

    @Test
    void testTimestampToSqlDate_invalidFromType() {
        // Provide a java.util.Date instead of java.sql.Timestamp
        java.util.Date notATimestamp = new java.util.Date();
        // The method casts to Timestamp, so a ClassCastException is expected.
        assertThrows(ClassCastException.class, () -> TimestampConversions.toSqlDate(notATimestamp, defaultConverter), "Supplying a non‑Timestamp 'from' argument must trigger ClassCastException");
    }
}
