package com.cedarsoftware.util.convert;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Calendar;

// @ExtendWith(MockitoExtension.class)
class CalendarConversions_toOffsetDateTime_Test {

//     @Mock
    private Converter // Converter is not used by the method but required by the signature
    mockConverter;

//     @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test
//         reset(mockConverter);
    }

    /**
     * Creates a Calendar in the given zone and sets the supplied epoch‑millis.
     */
//     private static Calendar calendarWithEpoch(String zoneId, long epochMilli) {
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone(zoneId));
//         cal.setTimeInMillis(epochMilli);
//         return cal;
//     }

    /**
     * Creates a Calendar in the given zone and sets the supplied wall‑clock fields.
     */
//     private static Calendar calendarWithLocalFields(String zoneId, int year, int monthZeroBased, int day, int hour, int minute, int second, int milli) {
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone(zoneId));
//         cal.set(year, monthZeroBased, day, hour, minute, second);
//         cal.set(Calendar.MILLISECOND, milli);
//         return cal;
//     }

//     private static Stream<Arguments> validCalendarProvider() {
//         return Stream.of(arguments("UTC calendar – 2023‑01‑01T12:34:56Z", calendarWithEpoch("UTC", 1672571696000L), "2023-01-01T12:34:56Z"), arguments("Asia/Kolkata (+05:30) – same instant", calendarWithEpoch("Asia/Kolkata", 1672571696000L), "2023-01-01T18:04:56+05:30"), arguments("America/New_York (‑05:00) – same instant", calendarWithEpoch("America/New_York", 1672571696000L), "2023-01-01T07:34:56-05:00"), arguments("America/Los_Angeles PST – local midnight 2023‑07‑01", calendarWithLocalFields("America/Los_Angeles", 2023, Calendar.JULY, 1, 0, 0, 0, 0), "2023-07-01T00:00:00-08:00"), arguments("Pacific/Chatham (+12:45) – same instant", calendarWithEpoch("Pacific/Chatham", 1672571696000L), "2023-01-02T01:19:56+12:45"), arguments("America/St_Johns (‑03:30) – same instant", calendarWithEpoch("America/St_Johns", 1672571696000L), "2023-01-01T09:04:56-03:30"), arguments("UTC with milliseconds", calendarWithEpoch("UTC", 1672571696789L), "2023-01-01T12:34:56.789Z"), arguments("Asia/Tokyo with milliseconds", calendarWithEpoch("Asia/Tokyo", 1678924799999L), "2023-03-15T23:59:59.999+09:00"));
//     }

//     private static Stream<Arguments> dstTransitionProvider() {
//         return Stream.of(// US spring‑forward gap – 2023‑03‑12 02:30 local does not exist, Calendar normalises to 03:30‑04:00
//         arguments("America/New_York spring‑forward gap", calendarWithEpoch("America/New_York", 1678606200000L), "2023-03-12T03:30:00-04:00"), // Europe fall‑back – second occurrence (standard time +01:00)
//         arguments("Europe/Berlin fall‑back overlap", calendarWithEpoch("Europe/Berlin", 1698541800000L), "2023-10-29T02:30:00+01:00"));
//     }

//     private static Stream<Arguments> preEpochProvider() {
//         return Stream.of(arguments("UTC pre‑epoch date", calendarWithEpoch("UTC", -315619200000L), "1960-07-04T12:00:00Z"), arguments("America/Los_Angeles pre‑epoch date", calendarWithEpoch("America/Los_Angeles", -315619200000L), "1960-07-04T05:00:00-07:00"));
//     }

    /**
     * Convert a {@link Calendar} (or subclass) to an {@link OffsetDateTime}.
     *
     * @param obj       the object to convert; must be a {@link Calendar}
     * @param converter a {@link Converter} instance (ignored)
     * @return an {@code OffsetDateTime} representing the same instant and the
     *         correct offset for the calendar's time‑zone
     * @throws NullPointerException if {@code obj} is {@code null}
     * @throws ClassCastException   if {@code obj} is not a {@link Calendar}
     */
    public static OffsetDateTime toOffsetDateTime(Object obj, Converter converter) {
        if (obj == null) {
            throw new NullPointerException("Object to convert cannot be null");
        }
        // Let the cast throw ClassCastException for non‑Calendar inputs.
        Calendar cal = (Calendar) obj;
        // The instant represented by the Calendar (epoch‑millis are always UTC)
        Instant instant = Instant.ofEpochMilli(cal.getTimeInMillis());
        // Determine the offset that the Calendar's TimeZone applies at that instant.
        // This uses the TimeZone's rules (including DST) to obtain the exact offset.
        int offsetMillis = cal.getTimeZone().getOffset(cal.getTimeInMillis());
        ZoneOffset offset = ZoneOffset.ofTotalSeconds(offsetMillis / 1000);
        // Build the OffsetDateTime from the instant and the calculated offset.
        return OffsetDateTime.ofInstant(instant, offset);
    }

    public static java.sql.Timestamp toTimestamp(Object obj, Converter converter) {
        return java.sql.Timestamp.from(toInstant(obj, converter));
    }

//     public static java.time.ZonedDateTime toZonedDateTime(Object obj, Converter converter) {
//         if (obj == null) {
//             throw new NullPointerException();
//         }
//         Calendar cal = (Calendar) obj;
//         Instant instant = cal.toInstant();
//         ZoneId zoneId = cal.getTimeZone().toZoneId();
//         return java.time.ZonedDateTime.ofInstant(instant, zoneId);
//     }

    public static Instant toInstant(Object obj, Converter converter) {
        if (obj == null) {
            throw new NullPointerException();
        }
        Calendar cal = (Calendar) obj;
        return cal.toInstant();
    }

    public static java.util.Map<String, Object> toMap(Object obj, Converter converter) {
        throw new UnsupportedOperationException("toMap not implemented in this stub");
    }

//     @Test
//     void toOffsetDateTime_UtcZone_ReturnsCorrectOffsetDateTime() {
//         Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         calendar.setTimeInMillis(1_640_995_696_000L);
//         OffsetDateTime result = CalendarConversions.toOffsetDateTime(calendar, mockConverter);
//         OffsetDateTime expected = calendar.toInstant().atOffset(ZoneOffset.ofTotalSeconds(calendar.getTimeZone().getOffset(calendar.getTimeInMillis()) / 1000));
//         assertEquals(expected, result);
//     }

//     @Test
//     void toOffsetDateTime_EasternZone_ReturnsCorrectOffsetDateTime() {
//         Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
//         calendar.setTimeInMillis(1_640_995_696_000L);
//         OffsetDateTime result = CalendarConversions.toOffsetDateTime(calendar, mockConverter);
//         OffsetDateTime expected = calendar.toInstant().atOffset(ZoneOffset.ofTotalSeconds(calendar.getTimeZone().getOffset(calendar.getTimeInMillis()) / 1000));
//         assertEquals(expected, result);
//     }

//     @Test
//     void toOffsetDateTime_NonCalendarInput_ThrowsClassCastException() {
//         Object notACalendar = new Object();
//         assertThrows(ClassCastException.class, () -> CalendarConversions.toOffsetDateTime(notACalendar, mockConverter));
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validCalendarProvider")
//     void toOffsetDateTime_ValidCalendars(String description, Calendar calendar, String expectedIso) {
//         OffsetDateTime result = CalendarConversions.toOffsetDateTime(calendar, mockConverter);
//         OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] DST transition – {0}")
//     @MethodSource("dstTransitionProvider")
//     void toOffsetDateTime_DstTransitions(String description, Calendar calendar, String expectedIso) {
//         OffsetDateTime result = CalendarConversions.toOffsetDateTime(calendar, mockConverter);
//         OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] Pre‑epoch – {0}")
//     @MethodSource("preEpochProvider")
//     void toOffsetDateTime_PreEpochDates(String description, Calendar calendar, String expectedIso) {
//         OffsetDateTime result = CalendarConversions.toOffsetDateTime(calendar, mockConverter);
//         OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
//         assertEquals(expected, result, description);
//     }

//     @Test
//     void toOffsetDateTime_NullInput_ThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> CalendarConversions.toOffsetDateTime(null, mockConverter));
//     }

//     @Test
//     void toOffsetDateTime_NonNullConverter_DoesNotAffectResult() {
//         Converter dummy = mock(Converter.class);
//         Calendar calendar = calendarWithEpoch("UTC", 1_682_915_730_000L);
//         OffsetDateTime result = CalendarConversions.toOffsetDateTime(calendar, dummy);
//         OffsetDateTime expected = OffsetDateTime.parse("2023-05-01T08:15:30Z");
//         assertEquals(expected, result);
//     }

//     @Test
//     void toOffsetDateTime_NonCalendarInput_ThrowsClassCastException_Existing() {
//         Object notACalendar = new Object();
//         assertThrows(ClassCastException.class, () -> CalendarConversions.toOffsetDateTime(notACalendar, mockConverter));
//     }
}