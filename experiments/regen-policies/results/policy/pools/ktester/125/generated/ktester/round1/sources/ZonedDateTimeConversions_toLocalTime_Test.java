package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.CompactMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static com.cedarsoftware.util.convert.MapConversions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toLocalTime_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} used by all tests.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The library supplies a constructor that requires a ConverterOptions instance.
        // Using a default‑constructed options object provides the standard configuration.
//         converter = new Converter(new ConverterOptions());
        // Force the default zone to UTC so that “default zone” expectations are stable.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
//         defaultConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to release; null‑ify for completeness.
        converter = null;
        defaultConverter = null;
    }

    /**
     * Valid conversion cases – each entry provides the source object and the expected LocalTime as a string.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// ZonedDateTime (UTC)
        Arguments.of(ZonedDateTime.of(2023, 3, 15, 12, 34, 56, 0, ZoneId.of("UTC")), "12:34:56"), // OffsetDateTime (+02)
        Arguments.of(OffsetDateTime.of(2023, 3, 15, 8, 15, 30, 0, ZoneOffset.ofHours(2)), "08:15:30"), // LocalDateTime (interpreted in default zone – UTC)
        Arguments.of(LocalDateTime.of(2023, 5, 1, 23, 59, 59), "23:59:59"), // java.util.Date epoch (0 ms) → 00:00 UTC
        Arguments.of(new Date(0L), "00:00"), // java.sql.Timestamp
        Arguments.of(Timestamp.valueOf("2023-07-20 15:45:10"), "15:45:10"), // ISO‑8601 date‑time without zone – interpreted as default zone (UTC)
        Arguments.of("2023-05-01T10:20:30", "10:20:30"), // Long epoch milliseconds – 2020‑09‑13T12:26:40Z
        Arguments.of(Long.valueOf(1600000000000L), "12:26:40"), // Calendar in America/New_York set to epoch 0 → 19:00 (UTC‑5)
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("America/New_York")) {

            {
                setTimeInMillis(0L);
            }
        }, "19:00"), // java.sql.Date (date only) → midnight UTC
        Arguments.of(java.sql.Date.valueOf("2023-01-01"), "00:00"), // Instant at UTC 12:34:56
        Arguments.of(Instant.parse("2023-03-15T12:34:56Z"), "12:34:56"), // CompactMap with DATE, TIME, ZONE
        Arguments.of(new CompactMap() {

            {
                put(DATE, "2023-03-15");
                put(TIME, "12:34:56");
                put(ZONE, "UTC");
            }
        }, "12:34:56"), // Plain time string
        Arguments.of("23:59:59", "23:59:59"), // ISO‑8601 with offset +02 → converted to UTC (08:20:30)
        Arguments.of("2023-05-01T10:20:30+02:00", "08:20:30"), // Negative epoch milliseconds (one hour before epoch) → 23:00 previous day
        Arguments.of(Long.valueOf(-3600000L), "23:00"), // AtomicLong with negative epoch ms
        Arguments.of(new AtomicLong(-3600000L), "23:00"), // OffsetDateTime with -05 offset → 17:00 UTC
        Arguments.of(OffsetDateTime.of(2023, 3, 15, 12, 0, 0, 0, ZoneOffset.ofHours(-5)), "17:00:00"));
    }

    /**
     * Cases that are expected to throw an exception – each entry provides the source object and the exception class.
     */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// null source
        Arguments.of(null, NullPointerException.class), // unsupported Boolean
        Arguments.of(Boolean.TRUE, IllegalArgumentException.class), // empty string
        Arguments.of("", DateTimeParseException.class), // malformed month
        Arguments.of("2023-13-01T10:20:30", DateTimeParseException.class), // invalid day
        Arguments.of("2023-02-30 12:00:00", DateTimeParseException.class), // Map missing DATE
        Arguments.of(new CompactMap() {

            {
                put(TIME, "12:34:56");
                put(ZONE, "UTC");
            }
        }, IllegalArgumentException.class), // Map missing TIME
        Arguments.of(new CompactMap() {

            {
                put(DATE, "2023-03-15");
                put(ZONE, "UTC");
            }
        }, IllegalArgumentException.class), // Map missing ZONE
        Arguments.of(new CompactMap() {

            {
                put(DATE, "2023-03-15");
                put(TIME, "12:34:56");
            }
        }, IllegalArgumentException.class), // Map with impossible date
        Arguments.of(new CompactMap() {

            {
                put(DATE, "2023-02-30");
                put(TIME, "12:34:56");
                put(ZONE, "UTC");
            }
        }, DateTimeParseException.class), // Map with invalid time (hour 25)
        Arguments.of(new CompactMap() {

            {
                put(DATE, "2023-03-15");
                put(TIME, "25:00:00");
                put(ZONE, "UTC");
            }
        }, DateTimeParseException.class), // Map with unrecognizable zone
        Arguments.of(new CompactMap() {

            {
                put(DATE, "2023-03-15");
                put(TIME, "12:34:56");
                put(ZONE, "Invalid/Zone");
            }
        }, DateTimeException.class), // Unsupported numeric type: BigDecimal
        Arguments.of(BigDecimal.valueOf(12345.67), IllegalArgumentException.class), // AtomicLong with null value (default constructor)
        Arguments.of(new AtomicLong(), IllegalArgumentException.class));
    }

    @Test
    void toLocalTime_givenZonedDateTime_returnsSameLocalTime() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(LocalDate.of(2023, Month.MARCH, 15), LocalTime.of(13, 45, 30, 123_456_789), ZoneId.of("America/New_York"));
        // WHEN
        LocalTime result = ZonedDateTimeConversions.toLocalTime(zdt, converter);
        // THEN
        assertNotNull(result, "Resulting LocalTime should not be null");
        assertEquals(zdt.toLocalTime(), result, "The LocalTime returned must be identical to the one contained in the source ZonedDateTime");
    }

    @Test
    void toLocalTime_givenOffsetDateTime_returnsConvertedLocalTime() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(LocalDate.of(2022, Month.DECEMBER, 31), LocalTime.of(23, 59, 59, 999_999_999), ZoneOffset.ofHours(-5));
        // WHEN
        LocalTime result = ZonedDateTimeConversions.toLocalTime(odt, converter);
        // THEN
        assertNotNull(result);
        assertEquals(odt.toLocalTime(), result);
    }

    @Test
    void toLocalTime_givenStringRepresentation_returnsParsedLocalTime() {
        // GIVEN
        String isoString = "2021-07-20T08:15:30+02:00[Europe/Paris]";
        // WHEN
        LocalTime result = ZonedDateTimeConversions.toLocalTime(isoString, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.parse(isoString);
        assertEquals(expected.toLocalTime(), result);
    }

    @Test
    void toLocalTime_givenNull_throwsNullPointerException() {
        // GIVEN
        Object nullInput = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalTime(nullInput, converter), "A null source should result in a NullPointerException because the private helper returns null");
    }

    @ParameterizedTest(name = "[{index}] convert {0} → {1}")
    @MethodSource("validConversionProvider")
    void toLocalTime_validConversions(Object source, String expectedTimeString) {
        // WHEN
        LocalTime result = ZonedDateTimeConversions.toLocalTime(source, defaultConverter);
        // THEN
        assertNotNull(result, "Result should never be null for valid input");
        assertEquals(LocalTime.parse(expectedTimeString), result, () -> "Expected LocalTime " + expectedTimeString + " but got " + result);
    }

    @ParameterizedTest(name = "[{index}] source {0} should throw {1}")
    @MethodSource("exceptionProvider")
    void toLocalTime_exceptionalCases(Object source, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toLocalTime(source, defaultConverter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + source);
    }

    /**
     * Special case where the {@link Converter} argument itself is {@code null}.
     */
    @Test
    void toLocalTime_nullConverter_throwsNullPointerException() {
        // any non‑null source
        Object source = ZonedDateTime.now();
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalTime(source, null), "Passing a null Converter must result in NullPointerException");
    }
}