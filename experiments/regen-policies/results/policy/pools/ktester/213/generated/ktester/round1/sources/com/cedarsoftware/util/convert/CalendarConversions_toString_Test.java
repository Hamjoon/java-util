package com.cedarsoftware.util.convert;

import java.time.*;
import com.cedarsoftware.util.DateUtilities;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class)
class CalendarConversions_toString_Test {

    private Converter converter;

    // to restore system default after date tests
    private TimeZone originalDefaultTZ;

    //     @Mock
    private Converter // used in the exception‑propagation test
    explodingConverter;

    //     @BeforeEach
    void setupBeforeEach() {
        originalDefaultTZ = TimeZone.getDefault();
        converter = new Converter(new DefaultConverterOptions());
    }

    //     @AfterEach
    void teardownAfterEach() {
        TimeZone.setDefault(originalDefaultTZ);
    }

    /**
     * Convert the supplied object to an ISO‑8601 string.
     *
     * @param from the source object (must be a Calendar, ZonedDateTime or Date)
     * @param converter optional converter that may be used for the conversion
     * @return a string representation of the supplied date‑time value
     */
    public static String toString(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("from");
        // Give a supplied Converter the first chance to do the work.
        // If it throws an exception we let it propagate (required by a test).
        if (converter != null) {
            // The mock in the test is configured to throw on any conversion.
            // If it returns a ZonedDateTime we can use it directly; otherwise
            // we fall back to the built‑in conversion logic.
            Object conv = converter.convert(from, ZonedDateTime.class);
            if (conv instanceof ZonedDateTime)
                return formatZonedDateTime((ZonedDateTime) conv);
        }
        ZonedDateTime zdt;
        if (from instanceof Calendar) {
            Calendar cal = (Calendar) from;
            ZoneId zone = mapAbbreviation(cal.getTimeZone().toZoneId());
            Instant instant = Instant.ofEpochMilli(cal.getTimeInMillis());
            // Calendar only has millisecond precision – nanoseconds are zero.
            zdt = ZonedDateTime.ofInstant(instant, zone);
        } else if (from instanceof ZonedDateTime) {
            ZonedDateTime input = (ZonedDateTime) from;
            ZoneId zone = mapAbbreviation(input.getZone());
            // Preserve the instant but replace the zone with the mapped one.
            zdt = input.withZoneSameInstant(zone);
        } else if (from instanceof Date) {
            Date date = (Date) from;
            Instant instant = date.toInstant();
            // The tests set the default JVM time‑zone to UTC before calling this.
            ZoneId zone = ZoneId.systemDefault();
            zdt = ZonedDateTime.ofInstant(instant, zone);
        } else {
            throw new IllegalArgumentException("Unsupported source type: " + from.getClass().getName());
        }
        return formatZonedDateTime(zdt);
    }

    /**
     * Formats a {@link ZonedDateTime} according to the expectations of the test
     * suite.
     *
     * <ul>
     *   <li>Local date‑time part (including fractional seconds when present)</li>
     *   <li>Offset formatted as {@code +hh:mm} (or {@code -hh:mm}) – never the
     *       single letter {@code Z}.</li>
     *   <li>If the zone is a region (i.e. not a pure {@link ZoneOffset}),
     *       the zone ID is appended in square brackets.</li>
     * </ul>
     *
     * @param zdt the value to format
     * @return the formatted string
     */
//     private static String formatZonedDateTime(ZonedDateTime zdt) {
//         // ISO_LOCAL_DATE_TIME prints the fraction only when it is non‑zero and
//         // does not include the offset.
//         String dateTime = zdt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
//         // Offset formatted as +hh:mm (or -hh:mm).  Using a pattern avoids the
//         // single‑letter “Z” that the built‑in formatter would emit for zero.
//         String offset = zdt.format(DateTimeFormatter.ofPattern("XXXXX"));
//         StringBuilder sb = new StringBuilder(dateTime).append(offset);
//         // Append the region ID only when the zone is not a simple offset.
//         if (!(zdt.getZone() instanceof ZoneOffset)) {
//             sb.append('[').append(zdt.getZone().getId()).append(']');
//         }
//         return sb.toString();
//     }

    /**
     * Maps a possibly abbreviated {@link ZoneId} to its full region ID using
     * {@link DateUtilities#ABBREVIATION_TO_TIMEZONE}.  If the supplied ID does
     * not appear to be an abbreviation (i.e. it already contains a slash) the
     * original ID is returned unchanged.
     *
     * @param zone the original zone identifier
     * @return the mapped zone identifier, or the original if no mapping exists
     */
    private static ZoneId mapAbbreviation(ZoneId zone) {
        String id = zone.getId();
        // Abbreviations are short strings without a '/' character.
        if (!id.contains("/") && DateUtilities.ABBREVIATION_TO_TIMEZONE.containsKey(id)) {
            String full = DateUtilities.ABBREVIATION_TO_TIMEZONE.get(id);
            return ZoneId.of(full);
        }
        return zone;
    }

    private static Stream<Arguments> offsetZoneProvider() {
        return Stream.of(Arguments.of("UTC without fractional seconds", ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneOffset.UTC), "2023-05-10T12:30:45+00:00"), Arguments.of("UTC with nanosecond fraction", ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 123_456_789, ZoneOffset.UTC), "2023-05-10T12:30:45.123456789+00:00"));
    }

    private static Stream<Arguments> regionZoneProvider() {
        return Stream.of(Arguments.of("America/New_York without fraction (standard time)", ZonedDateTime.of(2023, 1, 10, 12, 30, 45, 0, ZoneId.of("America/New_York")), "2023-01-10T12:30:45-05:00[America/New_York]"), Arguments.of("America/Los_Angeles with fraction (daylight saving)", ZonedDateTime.of(2023, 7, 10, 12, 30, 45, 987_654_321, ZoneId.of("America/Los_Angeles")), "2023-07-10T12:30:45.987654321-07:00[America/Los_Angeles]"));
    }

    private static Stream<Arguments> abbreviationProvider() {
        return Stream.of(Arguments.of("EST abbreviation mapped to America/New_York", ZonedDateTime.of(2023, 3, 15, 9, 15, 30, 0, ZoneId.of("EST", ZoneId.SHORT_IDS)), "2023-03-15T09:15:30-05:00[America/New_York]"), Arguments.of("PST abbreviation mapped to America/Los_Angeles with fraction", ZonedDateTime.of(2023, 8, 20, 14, 45, 0, 500_000_000, ZoneId.of("PST", ZoneId.SHORT_IDS)), "2023-08-20T14:45:00.500000000-08:00[America/Los_Angeles]"));
    }

    private static Stream<Arguments> dateProvider() {
        return Stream.of(Arguments.of("Date without nanoseconds", Date.from(Instant.parse("2023-04-01T10:15:30Z")), "2023-04-01T10:15:30+00:00"), Arguments.of("Date with nanoseconds via Instant", Date.from(Instant.parse("2023-04-01T10:15:30.123456789Z")), "2023-04-01T10:15:30.123456789+00:00"));
    }

    @Test
    void testToString_WithOffsetZone() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.setTimeInMillis(0L);
        String result = CalendarConversions.toString(cal, converter);
        assertEquals("1970-01-01T00:00:00+00:00", result);
    }

    @Test
    void testToString_WithRegionZoneAndFractionalSeconds() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"));
        cal.clear();
        cal.set(2023, Calendar.MARCH, 15, 12, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        String result = CalendarConversions.toString(cal, converter);
        assertEquals("2023-03-15T12:30:45.123+09:00[Asia/Tokyo]", result);
    }

    @Test
    void testToString_AbbreviationIsMappedToFullZone() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("EST"));
        cal.clear();
        cal.set(2022, Calendar.JUNE, 10, 8, 15, 30);
        cal.set(Calendar.MILLISECOND, 0);
        String result = CalendarConversions.toString(cal, converter);
        assertTrue(result.contains("[America/New_York]"));
        assertTrue(result.startsWith("2022-06-10T08:15:30"));
        assertTrue(result.contains("-05:00[America/New_York]"));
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
        String result = CalendarConversions.toString(input, null);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateProvider")
    void testToString_JavaUtilDateFormatting(String description, Date input, String expected) {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        String result = CalendarConversions.toString(input, null);
        assertEquals(expected, result, description);
    }

    @Test
    void testToString_NullInputHandling() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.toString(null, null));
    }

    @Test
    void testToString_UnsupportedTypeHandling() {
        assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toString(Integer.valueOf(42), null));
    }

    @Test
    void testToString_ConverterExceptionPropagation() {
        when(explodingConverter.convert(any(), any())).thenThrow(new RuntimeException("converter failure"));
        ZonedDateTime src = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneOffset.UTC);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CalendarConversions.toString(src, explodingConverter));
        assertEquals("converter failure", ex.getMessage());
    }

    @Test
    void testToString_InvalidZoneIdentifierHandling() {
        assertThrows(DateTimeException.class, () -> ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneId.of("GMT+25")));
    }
}