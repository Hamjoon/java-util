package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toCalendar_Test {

    /**
     * The Converter used for all tests.
     */
    private Converter converter;

    /**
     * A fixed time‑zone used for deterministic results.
     */
    private static final TimeZone TEST_TZ = TimeZone.getTimeZone("America/New_York");

    /**
     * A reference instant used across several test cases.
     */
    private static final Instant REFERENCE_INSTANT = Instant.parse("2023-03-15T12:34:56.789Z");

    @BeforeAll
    static void setupBeforeAll() {
        // Force the JVM default time‑zone to a known value so that any
        // code that falls back to the default behaves deterministically.
        TimeZone.setDefault(TEST_TZ);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Converter.  The library’s Converter class
        // now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the garbage collector in long test runs.
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Reset the default time‑zone to avoid side‑effects on other tests.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    /**
     * Verify conversion from a {@link java.util.Date}.
     */
    @Test
    void toCalendar_fromDate() {
        // given
        Date source = Date.from(REFERENCE_INSTANT);
        // when
        Calendar result = LocalDateConversions.toCalendar(source, converter);
        // then
        assertNotNull(result, "Resulting Calendar must not be null");
        assertEquals(TEST_TZ, result.getTimeZone(), "Calendar must use the expected time‑zone");
        assertEquals(REFERENCE_INSTANT.toEpochMilli(), result.getTimeInMillis(), "Calendar millis must match the source Date instant");
    }

    /**
     * Verify conversion from a {@link java.time.ZonedDateTime}.
     */
    @Test
    void toCalendar_fromZonedDateTime() {
        // given
        ZonedDateTime source = REFERENCE_INSTANT.atZone(ZoneId.of("Europe/Paris"));
        // when
        Calendar result = LocalDateConversions.toCalendar(source, converter);
        // then
        assertNotNull(result);
        assertEquals(TEST_TZ, result.getTimeZone());
        assertEquals(REFERENCE_INSTANT.toEpochMilli(), result.getTimeInMillis(), "Calendar millis must match the source ZonedDateTime instant");
    }

    /**
     * Verify conversion from a {@link java.time.LocalDateTime} (interpreted as the
     * Converter's time‑zone).
     */
    @Test
    void toCalendar_fromLocalDateTime() {
        // given
        LocalDateTime source = LocalDateTime.ofInstant(REFERENCE_INSTANT, ZoneId.of("UTC"));
        // when
        Calendar result = LocalDateConversions.toCalendar(source, converter);
        // then
        assertNotNull(result);
        assertEquals(TEST_TZ, result.getTimeZone());
        // The conversion first turns the LocalDateTime into a ZonedDateTime using the
        // Converter's time‑zone, therefore the resulting epoch millis must equal the
        // reference instant.
        assertEquals(REFERENCE_INSTANT.toEpochMilli(), result.getTimeInMillis(), "Calendar millis must match the source LocalDateTime instant interpreted in the Converter's zone");
    }

    /**
     * Verify conversion from a numeric epoch‑millis value (e.g., {@link Long}).
     */
    @Test
    void toCalendar_fromLongEpochMillis() {
        // given
        Long source = REFERENCE_INSTANT.toEpochMilli();
        // when
        Calendar result = LocalDateConversions.toCalendar(source, converter);
        // then
        assertNotNull(result);
        assertEquals(TEST_TZ, result.getTimeZone());
        assertEquals(source.longValue(), result.getTimeInMillis(), "Calendar millis must match the source epoch‑millis value");
    }

    /**
     * Verify conversion from an ISO‑8601 date‑time {@link String}.
     */
    @Test
    void toCalendar_fromIsoString() {
        // given
        // e.g. "2023-03-15T12:34:56.789Z"
        String source = REFERENCE_INSTANT.toString();
        // when
        Calendar result = LocalDateConversions.toCalendar(source, converter);
        // then
        assertNotNull(result);
        assertEquals(TEST_TZ, result.getTimeZone());
        assertEquals(REFERENCE_INSTANT.toEpochMilli(), result.getTimeInMillis(), "Calendar millis must match the instant parsed from the ISO‑8601 string");
    }

    /**
     * Verify that a {@code null} source results in a {@code null} Calendar.
     * The behaviour of {@code toZonedDateTime(null, …)} is to return {@code null},
     * consequently {@code toCalendar} should also return {@code null}.
     */
    @Test
    void toCalendar_fromNull() {
        // given
        Object source = null;
        // when
        Calendar result = LocalDateConversions.toCalendar(source, converter);
        // then
        assertNull(result, "Converting a null source should yield a null Calendar");
    }
}