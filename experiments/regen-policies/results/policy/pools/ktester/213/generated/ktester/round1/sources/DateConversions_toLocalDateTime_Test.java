package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.TimeZone;
import java.util.stream.Stream;
import java.util.Date;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class DateConversions_toLocalDateTime_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The real Converter is cheap to create and gives us the full conversion matrix.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        // System default zone is used by the Converter for Instant/Date conversions.
        ZoneId systemZone = ZoneId.systemDefault();
        return Stream.of(// Direct LocalDateTime – should return the same value (not necessarily the same instance)
        Arguments.of(LocalDateTime.of(2023, 5, 10, 15, 30, 45), LocalDateTime.of(2023, 5, 10, 15, 30, 45)), // ZonedDateTime (UTC)
        Arguments.of(ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC")), LocalDateTime.of(2022, 12, 31, 23, 59, 59)), // java.util.Date (epoch)
        Arguments.of(new java.util.Date(0L), LocalDateTime.ofInstant(Instant.ofEpochMilli(0L), systemZone)), // java.sql.Timestamp with fractional seconds
        Arguments.of(Timestamp.valueOf("2021-07-15 12:34:56.789"), LocalDateTime.of(2021, 7, 15, 12, 34, 56, 789_000_000)), // Instant (converted using system default zone)
        Arguments.of(Instant.parse("2020-01-01T10:20:30Z"), LocalDateTime.ofInstant(Instant.parse("2020-01-01T10:20:30Z"), systemZone)), // OffsetDateTime (offset ignored)
        Arguments.of(OffsetDateTime.parse("2024-03-08T14:15:16+02:00"), LocalDateTime.of(2024, 3, 8, 14, 15, 16)), // LocalDate (start of day)
        Arguments.of(LocalDate.of(1999, 12, 31), LocalDateTime.of(1999, 12, 31, 0, 0, 0)), // ISO‑8601 string with offset – offset is ignored
        Arguments.of("2022-08-15T09:45:30+03:00", LocalDateTime.of(2022, 8, 15, 9, 45, 30)));
    }

    private static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(// Unsupported Integer type
        Arguments.of(12345, IllegalArgumentException.class), // Boolean value
        Arguments.of(true, IllegalArgumentException.class), // BigDecimal (unsupported)
        Arguments.of(new BigDecimal("123.45"), IllegalArgumentException.class));
    }

    private static Stream<Arguments> malformedStringProvider() {
        return Stream.of(// Invalid date‑time pattern
        Arguments.of("2022-13-40T25:61:61", DateTimeParseException.class));
    }

    @Test
    void toLocalDateTime_fromLocalDateTime_returnsSameInstance() {
        // truncate nanos for deterministic comparison
        LocalDateTime now = LocalDateTime.now().withNano(0);
        LocalDateTime result = DateConversions.toLocalDateTime(now, converter);
        assertEquals(now, result);
    }

    @Test
    void toLocalDateTime_fromZonedDateTime_convertsCorrectly() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 13, 45, 30, 123_456_789, ZoneId.of("Europe/Paris"));
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime result = DateConversions.toLocalDateTime(zdt, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromInstant_convertsCorrectly() {
        Instant instant = Instant.parse("2022-12-01T10:15:30.123Z");
        // Converter will treat the Instant as being in the system default zone.
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.ofInstant(instant, zone);
        LocalDateTime result = DateConversions.toLocalDateTime(instant, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromDate_convertsCorrectly() {
        // java.util.Date stores milliseconds since epoch.
        // 2022-01-01T00:00:00Z
        Date date = new Date(1_640_995_200_000L);
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.ofInstant(date.toInstant(), zone);
        LocalDateTime result = DateConversions.toLocalDateTime(date, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromCalendar_convertsCorrectly() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        // 2022-01-01T00:00:00Z
        cal.setTimeInMillis(1_640_995_200_000L);
        ZoneId zone = ZoneId.of("UTC");
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(cal.getTimeInMillis()), zone);
        LocalDateTime result = DateConversions.toLocalDateTime(cal, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromStringISO8601_convertsCorrectly() {
        String iso = "2023-07-15T12:34:56.789";
        LocalDateTime expected = LocalDateTime.parse(iso);
        LocalDateTime result = DateConversions.toLocalDateTime(iso, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_fromLongEpochMillis_convertsCorrectly() {
        // 2022-01-01T00:00:00Z
        long epochMillis = 1_640_995_200_000L;
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), zone);
        LocalDateTime result = DateConversions.toLocalDateTime(epochMillis, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_nullInput_returnsNull() {
        assertNull(DateConversions.toLocalDateTime(null, converter));
    }

    @ParameterizedTest(name = "[{index}] from {0} → {1}")
    @MethodSource("validConversionProvider")
    void toLocalDateTime_validConversions(Object from, LocalDateTime expected) {
        LocalDateTime result = DateConversions.toLocalDateTime(from, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLocalDateTime_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DateConversions.toLocalDateTime(null, converter));
    }

    @Test
    void toLocalDateTime_nullConverter_throwsNullPointerException() {
        LocalDateTime source = LocalDateTime.of(2023, 1, 1, 0, 0);
        assertThrows(NullPointerException.class, () -> DateConversions.toLocalDateTime(source, null));
    }

    @ParameterizedTest(name = "[{index}] from {0} should throw {1}")
    @MethodSource("invalidSourceProvider")
    void toLocalDateTime_invalidSources(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DateConversions.toLocalDateTime(from, converter));
    }

    @ParameterizedTest(name = "[{index}] malformed string \"{0}\" throws {1}")
    @MethodSource("malformedStringProvider")
    void toLocalDateTime_malformedStringThrows(String malformed, Class<? extends Throwable> expected) {
        assertThrows(expected, () -> DateConversions.toLocalDateTime(malformed, converter));
    }
}
