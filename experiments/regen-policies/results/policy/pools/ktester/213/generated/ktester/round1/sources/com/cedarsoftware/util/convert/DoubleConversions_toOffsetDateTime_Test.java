package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toOffsetDateTime_Test {

    private static Converter converter;

    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");

    private static final Instant SAMPLE_INSTANT = Instant.parse("2023-01-01T12:34:56Z");

//     private static final OffsetDateTime EXPECTED_OFFSET_DATE_TIME = OffsetDateTime.ofInstant(SAMPLE_INSTANT, TEST_ZONE).toOffsetDateTime();

    private static final ZoneId UTC = ZoneId.of("UTC");

    @BeforeAll
    static void setupBeforeAll() {
        // Create a mock Converter that returns TEST_ZONE from its options
        converter = mock(Converter.class);
        ConverterOptions opts = mock(ConverterOptions.class);
        when(opts.getZoneId()).thenReturn(TEST_ZONE);
        when(converter.getOptions()).thenReturn(opts);
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /* ---------------------------------------------------------------------- */
    private static Converter realConverter(ZoneId zone) {
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOpts = mock(ConverterOptions.class);
        when(mockOpts.getZoneId()).thenReturn(zone);
        when(mockConverter.getOptions()).thenReturn(mockOpts);
        return mockConverter;
    }

    /* ---------------------------------------------------------------------- */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// 1. java.util.Date → UTC
        Arguments.of(Date.from(Instant.parse("2023-03-15T12:30:45Z")), UTC, OffsetDateTime.ofInstant(Instant.parse("2023-03-15T12:30:45Z"), UTC)), // 2. Calendar (America/New_York) → same zone
        Arguments.of(calendarOf(2023, 3, 15, 8, 30, 45, "America/New_York"), ZoneId.of("America/New_York"), OffsetDateTime.of(2023, 3, 15, 8, 30, 45, 0, ZoneOffset.ofHours(-4))), // 3. Long epoch millis → Europe/Paris (+01:00)
        Arguments.of(1678888245000L, ZoneId.of("Europe/Paris"), OffsetDateTime.ofInstant(Instant.parse("2023-03-15T12:30:45Z"), ZoneId.of("Europe/Paris"))), // 4. ISO‑8601 String → UTC
        Arguments.of("2023-03-15T12:30:45Z", UTC, OffsetDateTime.ofInstant(Instant.parse("2023-03-15T12:30:45Z"), UTC)), // 8. java.sql.Timestamp with nanos → UTC
        Arguments.of(Timestamp.valueOf("2023-03-15 12:30:45.123"), UTC, OffsetDateTime.ofInstant(Instant.parse("2023-03-15T12:30:45.123Z"), UTC)), // 9. LocalDateTime → Asia/Tokyo (+09:00)
        Arguments.of(LocalDateTime.of(2023, 3, 15, 12, 30, 45), ZoneId.of("Asia/Tokyo"), OffsetDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneOffset.ofHours(9))), // 10. Instant epoch 0 → UTC
        Arguments.of(Instant.ofEpochSecond(0L), UTC, OffsetDateTime.ofInstant(Instant.ofEpochSecond(0L), UTC)), // 11. Instant negative epoch → America/Los_Angeles (-08:00)
        Arguments.of(Instant.ofEpochSecond(-86400L), ZoneId.of("America/Los_Angeles"), OffsetDateTime.ofInstant(Instant.ofEpochSecond(-86400L), ZoneId.of("America/Los_Angeles"))), // 12. ZonedDateTime (Europe/Berlin) → Asia/Kolkata (+05:30)
        Arguments.of(ZonedDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneId.of("Europe/Berlin")), ZoneId.of("Asia/Kolkata"), OffsetDateTime.ofInstant(ZonedDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneId.of("Europe/Berlin")).toInstant(), ZoneId.of("Asia/Kolkata"))), // 13. OffsetDateTime with -04:00 → UTC
        Arguments.of(OffsetDateTime.parse("2023-03-15T12:30:45-04:00"), UTC, OffsetDateTime.ofInstant(OffsetDateTime.parse("2023-03-15T12:30:45-04:00").toInstant(), UTC)), // 14. LocalDate → UTC (midnight)
        Arguments.of(LocalDate.of(2023, 3, 15), UTC, OffsetDateTime.ofInstant(LocalDate.of(2023, 3, 15).atStartOfDay(UTC).toInstant(), UTC)), // 15. LocalTime → UTC (epoch date)
        Arguments.of(LocalTime.of(12, 30, 45), UTC, OffsetDateTime.ofInstant(LocalDate.of(1970, 1, 1).atTime(LocalTime.of(12, 30, 45)).atZone(UTC).toInstant(), UTC)), // 16. OffsetTime (+02:00) → UTC
        Arguments.of(OffsetTime.of(12, 30, 45, 0, ZoneOffset.ofHours(2)), UTC, OffsetDateTime.ofInstant(OffsetDateTime.of(1970, 1, 1, 12, 30, 45, 0, ZoneOffset.ofHours(2)).toInstant(), UTC)), // 17. java.sql.Date → America/New_York (EDT -04:00)
        Arguments.of(java.sql.Date.valueOf("2023-03-15"), ZoneId.of("America/New_York"), OffsetDateTime.ofInstant(java.sql.Date.valueOf("2023-03-15").toInstant(), ZoneId.of("America/New_York"))), // 20. Calendar (America/New_York) just before DST fall‑back → same zone
        Arguments.of(calendarOf(2023, 11, 5, 1, 30, 0, "America/New_York"), ZoneId.of("America/New_York"), OffsetDateTime.of(2023, 11, 5, 1, 30, 0, 0, ZoneOffset.ofHours(-4))), // 21. Same Calendar but converter zone UTC → expressed in UTC
        Arguments.of(calendarOf(2023, 11, 5, 1, 30, 0, "America/New_York"), UTC, OffsetDateTime.ofInstant(calendarOf(2023, 11, 5, 1, 30, 0, "America/New_York").toInstant(), UTC)), // 22. Calendar (America/New_York) just after DST fall‑back → same zone
        Arguments.of(calendarOf(2023, 11, 5, 1, 30, 0, "America/New_York"), ZoneId.of("America/New_York"), // example additional case
        OffsetDateTime.of(2023, 11, 5, 1, 30, 0, 0, ZoneOffset.ofHours(-5))));
    }

    /* ---------------------------------------------------------------------- */
    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// 5. null source → NPE
        Arguments.of(null, UTC, NullPointerException.class, "null source"), // 6. null converter → NPE
        Arguments.of(Date.from(Instant.now()), null, NullPointerException.class, "null converter"), // 7. converter with null zoneId → NPE at atZone(null)
        Arguments.of(Date.from(Instant.now()), null, NullPointerException.class, "converter with null zoneId"), // 18. Invalid local date‑time during DST spring forward → DateTimeException
        Arguments.of("2023-03-12T02:30:00", ZoneId.of("America/New_York"), DateTimeException.class, "missing hour during DST start"), // 19. Malformed string → DateTimeParseException
        Arguments.of("2023-03-12T02:30:00", UTC, DateTimeParseException.class, "malformed string"), // 22. Unsupported type Boolean → IllegalArgumentException
        Arguments.of(Boolean.TRUE, UTC, IllegalArgumentException.class, "unsupported source type"), // 23. Long.MAX_VALUE epoch millis → DateTimeException (out of range)
        Arguments.of(Long.MAX_VALUE, UTC, DateTimeException.class, "epoch millis out of range"), // 24. Invalid offset in string → DateTimeParseException
        Arguments.of("2023-03-15T12:30:45+25:00", UTC, DateTimeParseException.class, "invalid offset in string"), // 25. Converter whose getOptions() returns null → NPE
        Arguments.of(Date.from(Instant.now()), "options-null", NullPointerException.class, "converter with null options"), // 26. Converter with invalid ZoneId → DateTimeException
        Arguments.of(Date.from(Instant.now()), "invalid-zone", DateTimeException.class, "converter with invalid zone"), // 27. Converter with invalid ZoneId string (handled same as above)
        Arguments.of(ZonedDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneId.of("Europe/Paris")), "invalid-zone", DateTimeException.class, "converter with invalid zone"));
    }

    /* ---------------------------------------------------------------------- */
    private static Calendar calendarOf(int year, int month, int day, int hour, int minute, int second, String zoneId) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
        cal.setLenient(false);
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    @Test
    void toOffsetDateTime_fromInstant_returnsSameInstantWithZone() {
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(SAMPLE_INSTANT, converter);
        assertEquals(EXPECTED_OFFSET_DATE_TIME, result);
    }

    @Test
    void toOffsetDateTime_fromDate_returnsSameInstantWithZone() {
        java.util.Date date = java.util.Date.from(SAMPLE_INSTANT);
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(date, converter);
        assertEquals(EXPECTED_OFFSET_DATE_TIME, result);
    }

    @Test
    void toOffsetDateTime_fromLongEpochMillis_returnsSameInstantWithZone() {
        Long epochMillis = SAMPLE_INSTANT.toEpochMilli();
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(epochMillis, converter);
        assertEquals(EXPECTED_OFFSET_DATE_TIME, result);
    }

    @Test
    void toOffsetDateTime_fromCalendar_returnsSameInstantWithZone() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(TEST_ZONE));
        cal.setTimeInMillis(SAMPLE_INSTANT.toEpochMilli());
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(cal, converter);
        assertEquals(EXPECTED_OFFSET_DATE_TIME, result);
    }

    @Test
    void toOffsetDateTime_fromStringIso8601_returnsSameInstantWithZone() {
        // "2023-01-01T12:34:56Z"
        String isoString = SAMPLE_INSTANT.toString();
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(isoString, converter);
        assertEquals(EXPECTED_OFFSET_DATE_TIME, result);
    }

    @Test
    void toOffsetDateTime_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DoubleConversions.toOffsetDateTime(null, converter));
    }

    @ParameterizedTest(name = "[{index}] from={0}, zone={1}")
    @MethodSource("successfulConversionProvider")
    void toOffsetDateTime_successful(Object from, ZoneId zone, OffsetDateTime expected) {
        Converter conv = realConverter(zone);
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(from, conv);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0}, zone={1}")
    @MethodSource("exceptionConversionProvider")
    void toOffsetDateTime_exceptions(Object from, Object zoneOrFlag, Class<? extends Throwable> expectedException, String description) {
        Converter conv;
        if (zoneOrFlag == null) {
            // Build a converter whose options return null for zoneId
            ConverterOptions opts = mock(ConverterOptions.class);
            when(opts.getZoneId()).thenReturn(null);
            conv = mock(Converter.class);
            when(conv.getOptions()).thenReturn(opts);
        } else if (zoneOrFlag instanceof String) {
            String flag = (String) zoneOrFlag;
            switch(flag) {
                case "options-null":
                    conv = mock(Converter.class);
                    when(conv.getOptions()).thenReturn(null);
                    break;
                case "invalid-zone":
                    ConverterOptions badOpts = mock(ConverterOptions.class);
                    when(badOpts.getZoneId()).thenThrow(DateTimeException.class);
                    conv = mock(Converter.class);
                    when(conv.getOptions()).thenReturn(badOpts);
                    break;
                default:
                    throw new IllegalArgumentException("Unexpected flag: " + flag);
            }
        } else {
            // Normal case: a real ZoneId is supplied
            conv = realConverter((ZoneId) zoneOrFlag);
        }
        assertThrows(expectedException, () -> DoubleConversions.toOffsetDateTime(from, conv), description);
    }
}