package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.sql.Timestamp;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toLocalDate_Test {

    private Converter converter;

    @Mock
    private Converter // used for the “nonNullMockConverter” case
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> successfulConversionsProvider() {
        ZoneId systemZone = ZoneId.systemDefault();
        // LocalDate (direct)
        LocalDate ld = LocalDate.of(2023, 8, 15);
        // LocalDateTime
        LocalDateTime ldt = LocalDateTime.of(2023, 8, 15, 10, 30, 45);
        LocalDate expectedFromLdt = ldt.atZone(systemZone).toLocalDate();
        // ZonedDateTime (UTC)
        ZonedDateTime zdt = ZonedDateTime.of(2023, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        // OffsetDateTime
        OffsetDateTime odt = OffsetDateTime.of(2022, 2, 28, 5, 0, 0, 0, ZoneOffset.ofHours(-5));
        // java.util.Date
        Date utilDate = Date.from(Instant.parse("2021-07-04T12:00:00Z"));
        LocalDate expectedFromDate = utilDate.toInstant().atZone(systemZone).toLocalDate();
        // Calendar (America/New_York, 2020‑01‑15 08:00)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        cal.set(2020, Calendar.JANUARY, 15, 8, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        ZonedDateTime calZdt = cal.toInstant().atZone(systemZone);
        // Instant
        Instant instant = Instant.parse("2019-03-10T23:45:00Z");
        LocalDate expectedFromInstant = instant.atZone(systemZone).toLocalDate();
        return Stream.of(Arguments.of(ld, ld, "Directly passing a LocalDate should return the same date without any conversion."), Arguments.of(ldt, expectedFromLdt, "A LocalDateTime is converted to a ZonedDateTime (system default zone) and the date part is extracted."), Arguments.of(zdt, zdt.toLocalDate(), "A ZonedDateTime with explicit zone should yield its local date."), Arguments.of(odt, odt.toZonedDateTime().toLocalDate(), "An OffsetDateTime is first turned into a ZonedDateTime (using its offset) and then the date part is taken."), Arguments.of(utilDate, expectedFromDate, "java.util.Date is interpreted as an instant in the system default time‑zone; the resulting date should match the UTC instant's date."), Arguments.of(cal, calZdt.toLocalDate(), "A Calendar instance with a specific time‑zone should be converted to a ZonedDateTime and then to its date component."), Arguments.of(instant, expectedFromInstant, "Instant is treated as an instant in UTC; after conversion to ZonedDateTime (system default zone) the date part is extracted."));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        ZoneId systemZone = ZoneId.systemDefault();
        // Leap day
        LocalDate leap = LocalDate.of(2020, 2, 29);
        // Epoch Date (0 ms)
        Date epoch = new Date(0L);
        // Far‑future LocalDateTime
        LocalDateTime farFuture = LocalDateTime.of(9999, 12, 31, 23, 59, 59);
        LocalDate expectedFromFarFuture = farFuture.atZone(systemZone).toLocalDate();
        return Stream.of(Arguments.of(leap, leap, "Leap day should be preserved when a LocalDate representing 2020‑02‑29 is passed."), Arguments.of(epoch, LocalDate.of(1970, 1, 1), "Date representing the Unix epoch (0 ms) should be converted to 1970‑01‑01 in the system default zone."), Arguments.of(farFuture, expectedFromFarFuture, "Far‑future LocalDateTime should yield the same calendar date after conversion."));
    }

    private static Stream<Arguments> sqlTypesProvider() {
        ZoneId systemZone = ZoneId.systemDefault();
        Timestamp ts = Timestamp.valueOf("2021-11-05 14:22:33");
        LocalDate expectedFromTs = ts.toInstant().atZone(systemZone).toLocalDate();
        java.sql.Date sqlDate = java.sql.Date.valueOf("1999-12-31");
        LocalDate expectedFromSqlDate = sqlDate.toLocalDate();
        return Stream.of(Arguments.of(ts, expectedFromTs, "Timestamp should be treated as an instant in the system default zone and the date part extracted."), Arguments.of(sqlDate, expectedFromSqlDate, "java.sql.Date directly represents a calendar date; conversion should return the same date."));
    }

    private static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(Arguments.of(LocalTime.of(12, 34, 56), "LocalTime does not contain date information; conversion to LocalDate should fail with an IllegalArgumentException."), Arguments.of(OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC), "OffsetTime lacks a date component; the method should reject it."), Arguments.of(Duration.ofHours(5), "Duration represents a time span, not a point in time; conversion to LocalDate is invalid."), Arguments.of("2022-01-01", "Plain String is not a supported source type for date conversion."), Arguments.of(UUID.randomUUID(), "A UUID object is not a recognized source type for date conversion; the method should throw IllegalArgumentException."), Arguments.of(new BigDecimal("12345.67"), "A BigDecimal does not represent a point in time; conversion to LocalDate should fail with IllegalArgumentException."), Arguments.of(YearMonth.of(2023, 5), "YearMonth lacks a day component; the method cannot derive a LocalDate and must throw IllegalArgumentException."), Arguments.of(ZoneOffset.UTC, "ZoneOffset represents only an offset, not a date‑time; conversion to LocalDate is invalid."), Arguments.of(ZoneId.of("America/New_York"), "ZoneId alone does not contain date information; attempting conversion should result in IllegalArgumentException."), Arguments.of(new Object(), "A generic Object is not a supported source type; the method should reject it with IllegalArgumentException."));
    }

    @Test
    void shouldReturnSameLocalDateWhenSourceIsLocalDate() {
        LocalDate source = LocalDate.of(2023, Month.APRIL, 15);
        LocalDate result = DoubleConversions.toLocalDate(source, converter);
        assertEquals(source, result);
    }

    @Test
    void shouldConvertUtilDateToLocalDate() {
        // 2023‑04‑15T10:20:30Z (instant)
        Date source = Date.from(Instant.parse("2023-04-15T10:20:30Z"));
        ZoneId zone = ZoneId.systemDefault();
        LocalDate expected = source.toInstant().atZone(zone).toLocalDate();
        LocalDate result = DoubleConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertSqlTimestampToLocalDate() {
        Timestamp source = Timestamp.valueOf("2023-04-15 23:45:12.123");
        ZoneId zone = ZoneId.systemDefault();
        LocalDate expected = source.toInstant().atZone(zone).toLocalDate();
        LocalDate result = DoubleConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertLocalDateTimeToLocalDate() {
        LocalDateTime source = LocalDateTime.of(2023, 4, 15, 8, 30, 45);
        ZoneId zone = ZoneId.systemDefault();
        LocalDate expected = source.atZone(zone).toLocalDate();
        LocalDate result = DoubleConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertZonedDateTimeToLocalDate() {
        ZonedDateTime source = ZonedDateTime.of(2023, 4, 15, 14, 0, 0, 0, ZoneId.of("America/New_York"));
        LocalDate expected = source.toLocalDate();
        LocalDate result = DoubleConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertOffsetDateTimeToLocalDate() {
        OffsetDateTime source = OffsetDateTime.of(2023, 4, 15, 14, 0, 0, 0, ZoneOffset.ofHours(-4));
        // OffsetDateTime is first turned into a ZonedDateTime (same instant, same offset)
        LocalDate expected = source.toZonedDateTime().toLocalDate();
        LocalDate result = DoubleConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        assertNull(DoubleConversions.toLocalDate(null, converter));
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("successfulConversionsProvider")
    void testSuccessfulConversions(Object from, LocalDate expected, String description) {
        // The JSON specifies a null converter for all these cases.
        LocalDate result = DoubleConversions.toLocalDate(from, null);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("edgeCasesProvider")
    void testEdgeCases(Object from, LocalDate expected, String description) {
        LocalDate result = DoubleConversions.toLocalDate(from, null);
        assertEquals(expected, result, description);
    }

    @Test
    void shouldHandleOffsetDateTimeWithDateShift() {
        // Save current default zone and force UTC for deterministic behaviour
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 0, 30, 0, 0, ZoneOffset.ofHours(2));
            // 2023‑01‑01T00:30+02:00 => 2022‑12‑31T22:30Z => in UTC zone the date is 2022‑12‑31
            LocalDate expected = LocalDate.of(2022, 12, 31);
            LocalDate result = DoubleConversions.toLocalDate(odt, null);
            assertEquals(expected, result, "OffsetDateTime at 2023‑01‑01T00:30+02:00 converts to UTC 2022‑12‑31T22:30; interpreted in UTC zone the resulting LocalDate is 2022‑12‑31.");
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("sqlTypesProvider")
    void testSqlTypes(Object from, LocalDate expected, String description) {
        LocalDate result = DoubleConversions.toLocalDate(from, null);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("unsupportedTypesProvider")
    void testUnsupportedTypes(Object from, String description) {
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toLocalDate(from, null), description);
    }

    @Test
    void shouldThrowNullPointerExceptionWhenSourceIsNull() {
        assertThrows(NullPointerException.class, () -> DoubleConversions.toLocalDate(null, null), "Passing a null source object should result in a NullPointerException.");
    }

    @Test
    void shouldReturnSameLocalDateWhenConverterIsNonNullButNotNeeded() {
        LocalDate source = LocalDate.of(2022, 5, 10);
        // mockConverter is injected but conversion logic does not need it
        LocalDate result = DoubleConversions.toLocalDate(source, mockConverter);
        assertEquals(source, result, "When a non‑null Converter is supplied but no custom conversion is needed, the method should still return the original date.");
        // Verify that we never called any method on the mock (conversion is short‑circuit)
        verifyNoInteractions(mockConverter);
    }
}