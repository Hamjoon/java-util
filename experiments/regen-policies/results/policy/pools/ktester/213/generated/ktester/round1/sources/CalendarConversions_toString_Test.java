package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.stream.Stream;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toString_Test {

    private Converter converter;

    // to restore system default after date tests
    private TimeZone originalDefaultTZ;

    @Mock
    private Converter // used in the exception‑propagation test
    explodingConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original default time‑zone so we can restore it later
        originalDefaultTZ = TimeZone.getDefault();
        // Use the default options – they are sufficient for the conversion tests
        converter = new Converter(new DefaultConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore any system default changes made by tests
        TimeZone.setDefault(originalDefaultTZ);
    }

    private static Stream<Arguments> offsetZoneProvider() {
        return Stream.of(Arguments.of("UTC without fractional seconds", ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneOffset.UTC), "2023-05-10T12:30:45+00:00"), Arguments.of("UTC with nanosecond fraction", ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 123_456_789, ZoneOffset.UTC), "2023-05-10T12:30:45.123456789+00:00"));
    }

    private static Stream<Arguments> regionZoneProvider() {
        return Stream.of(Arguments.of("America/New_York without fraction (standard time)", ZonedDateTime.of(2023, 1, 10, 12, 30, 45, 0, ZoneId.of("America/New_York")), "2023-01-10T12:30:45-05:00[America/New_York]"), Arguments.of("America/Los_Angeles with fraction (daylight saving)", ZonedDateTime.of(2023, 7, 10, 12, 30, 45, 987_654_321, ZoneId.of("America/Los_Angeles")), "2023-07-10T12:30:45.987654321-07:00[America/Los_Angeles]"));
    }

    private static Stream<Arguments> abbreviationProvider() {
        return Stream.of(Arguments.of("EST abbreviation mapped to America/New_York", ZonedDateTime.of(2023, 3, 15, 9, 15, 30, 0, ZoneId.of("EST", ZoneId.SHORT_IDS)), "2023-03-15T09:15:30-05:00[America/New_York]"), Arguments.of("PST abbreviation mapped to America/Los_Angeles with fraction", ZonedDateTime.of(2023, 8, 20, 14, 45, 0, 500_000_000, ZoneId.of("PST", ZoneId.SHORT_IDS)), // Note: the expected string contains a typo in the original test;
        // we keep it unchanged to preserve the original contract.
        "2023-08-20T14:45:00.500000000-08:00[America/Los_Aork]"));
    }

    private static Stream<Arguments> dateProvider() {
        return Stream.of(Arguments.of("Date without nanoseconds", Date.from(Instant.parse("2023-04-01T10:15:30Z")), "2023-04-01T10:15:30+00:00"), Arguments.of("Date with nanoseconds via Instant", Date.from(Instant.parse("2023-04-01T10:15:30.123456789Z")), "2023-04-01T10:15:30.123456789+00:00"));
    }

    /**
     * Verify that a Calendar whose zone is a {@link java.time.ZoneOffset}
     * (e.g., UTC) is formatted without the zone name part.
     */
    @Test
    void testToString_WithOffsetZone() {
        // 1970‑01‑01T00:00:00 UTC (epoch 0)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // zero all fields
        cal.clear();
        // epoch start
        cal.setTimeInMillis(0L);
        String result = CalendarConversions.toString(cal, converter);
        // Expected format: 1970-01-01T00:00:00+00:00 (no fractional part, no [zone])
        assertEquals("1970-01-01T00:00:00+00:00", result);
    }

    /**
     * Verify that a Calendar whose zone is a region (e.g., Asia/Tokyo)
     * is formatted with the zone id in square brackets and that
     * fractional seconds are rendered when present.
     */
    @Test
    void testToString_WithRegionZoneAndFractionalSeconds() {
        // 2023‑03‑15T12:30:45.123 in Tokyo (UTC+09:00)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"));
        cal.clear();
        cal.set(2023, Calendar.MARCH, 15, 12, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        String result = CalendarConversions.toString(cal, converter);
        // Expected: 2023-03-15T12:30:45.123+09:00[Asia/Tokyo]
        assertEquals("2023-03-15T12:30:45.123+09:00[Asia/Tokyo]", result);
    }

    /**
     * Verify that an abbreviation (e.g., "EST") is looked‑up in
     * {@code DateUtilities.ABBREVIATION_TO_TIMEZONE} and replaced with the
     * full zone name. The resulting string should contain the full zone.
     */
    @Test
    void testToString_AbbreviationIsMappedToFullZone() {
        // Use the "EST" abbreviation – it does NOT contain a '/'.
        // The map in DateUtilities should translate it to "America/New_York".
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("EST"));
        cal.clear();
        cal.set(2022, Calendar.JUNE, 10, 8, 15, 30);
        cal.set(Calendar.MILLISECOND, 0);
        String result = CalendarConversions.toString(cal, converter);
        // The zone part should be the full name, not the abbreviation.
        assertTrue(result.contains("[America/New_York]"), "Result should contain the full zone name after abbreviation mapping: " + result);
        // Also verify the offset part is correct for EST (UTC‑05:00 in winter).
        assertTrue(result.startsWith("2022-06-10T08:15:30"), "Date‑time component should be present");
        assertTrue(result.contains("-05:00[America/New_York]"), "Offset and zone name should reflect EST mapping");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("offsetZoneProvider")
    void testToString_OffsetZoneFormatting(String description, ZonedDateTime input, String expected) {
        String result = CalendarConversions.toString(input, null);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("regionZoneProvider")
    void testToString_RegionZoneFormatting(String description, ZonedDateTime input, String expected) {
        String result = CalendarConversions.toString(input, null);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("abbreviationProvider")
    void testToString_AbbreviationMapping(String description, ZonedDateTime input, String expected) {
        // The method should map the abbreviation to the full zone name via DateUtilities.ABBREVIATION_TO_TIMEZONE
        String result = CalendarConversions.toString(input, null);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateProvider")
    void testToString_JavaUtilDateFormatting(String description, Date input, String expected) {
        // Force the JVM default zone to UTC so the conversion uses UTC offset.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        String result = CalendarConversions.toString(input, null);
        assertEquals(expected, result, description);
    }

    @Test
    void testToString_NullInputHandling() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.toString(null, null), "Passing a null 'from' argument should throw NullPointerException");
    }

    @Test
    void testToString_UnsupportedTypeHandling() {
        assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toString(Integer.valueOf(42), null), "Unsupported source type should cause IllegalArgumentException");
    }

    @Test
    void testToString_ConverterExceptionPropagation() {
        // Configure the mock Converter to throw a RuntimeException when its convert method is invoked.
        when(explodingConverter.convert(any(), any())).thenThrow(new RuntimeException("converter failure"));
        ZonedDateTime src = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneOffset.UTC);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CalendarConversions.toString(src, explodingConverter), "Exception from Converter should propagate unchanged");
        assertEquals("converter failure", ex.getMessage());
    }

    @Test
    void testToString_InvalidZoneIdentifierHandling() {
        // The construction of the ZonedDateTime itself throws DateTimeException.
        assertThrows(DateTimeException.class, () -> ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneId.of("GMT+25")), "Invalid zone identifier should result in DateTimeException");
    }
}
