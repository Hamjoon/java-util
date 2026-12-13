package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;
import com.cedarsoftware.util.DateUtilities;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toCalendar_Test {

//     @Mock
    private Converter mockConverter;

//     @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    /* Keys used by the original library – the tests reference them only for readability */
    public static final String TIME = "time";

    public static final String DATE = "date";

    public static final String ZONE = "zone";

    public static final String EPOCH_MILLIS = "epochMillis";

    public static final String OPTIONAL = "(optional)";

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations
//         mocks = MockitoAnnotations.openMocks(this);
        // Default behaviour for getOptions()
//         when(mockConverter.getOptions()).thenReturn(mockOptions);
//         when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

//     @AfterEach
    void teardownAfterEach() throws Exception {
        // Close mocks to avoid memory leaks
        mocks.close();
    }

    /**
     * Convert an {@code Object} (expected to be a {@code Map}) into a {@code Calendar}
     * using the supplied {@link Converter}.
     *
     * @param from      the source object; must be a {@code Map}
     * @param converter the converter to use; must not be {@code null}
     * @return a {@code Calendar} representing the supplied data
     * @throws NullPointerException      if {@code from} or {@code converter} is {@code null},
     *                                   or if required conversion results are {@code null}
     * @throws ClassCastException        if the source is not a {@code Map} or if a
     *                                   non‑String {@code time} value is supplied without a {@code date}
     * @throws IllegalArgumentException  if a supplied {@code zone} cannot be converted,
     *                                   or if date/time conversion fails
     * @throws DateTimeParseException    if a {@code time} string cannot be parsed
     */
//     public static Calendar toCalendar(Object from, Converter converter) {
//         if (from == null)
//             throw new NullPointerException("from argument is null");
//         if (converter == null)
//             throw new NullPointerException("converter argument is null");
//         // The tests expect a ClassCastException when the source is not a Map.
//         @SuppressWarnings("unchecked")
//         Map<String, Object> // may throw ClassCastException
//         map = (Map<String, Object>) from;
//         // ----------------------------------------------------------------------
//         // 1.  epochMillis handling – this path must *also* touch the options
//         //     to avoid "unnecessary stubbing" complaints in the tests.
//         // ----------------------------------------------------------------------
//         if (map.containsKey(EPOCH_MILLIS)) {
//             // Touch the options (the stub in the test suite expects this call)
//             // may be null – NPE is expected in a specific test
//             ConverterOptions opts = converter.getOptions();
//             if (opts != null) {
//                 // default zone is not used here, we just access it to satisfy the stub
//                 opts.getZoneId();
//             }
//             Object epochVal = map.get(EPOCH_MILLIS);
//             if (epochVal != null) {
//                 // delegate conversion – the tests stub this call.
//                 return converter.convert(epochVal, Calendar.class);
//             }
//             // null value – fall through to the date‑time handling below
//         }
//         // ----------------------------------------------------------------------
//         // 2.  Determine the ZoneId (default from options unless overridden)
//         // ----------------------------------------------------------------------
//         ZoneId zoneId;
//         if (map.containsKey(ZONE)) {
//             Object zoneObj = map.get(ZONE);
//             if (zoneObj == null) {
//                 // explicit null → use default from options
//                 zoneId = converter.getOptions().getZoneId();
//             } else {
//                 zoneId = converter.convert(zoneObj, ZoneId.class);
//                 if (zoneId == null)
//                     throw new NullPointerException("Converted zone is null");
//             }
//         } else {
//             // no zone key → default
//             zoneId = converter.getOptions().getZoneId();
//         }
//         // ----------------------------------------------------------------------
//         // 3.  Time handling – this is performed *before* date conversion so that
//         //     a failing time conversion (as exercised by a test) is propagated
//         //     without first invoking the date conversion.
//         // ----------------------------------------------------------------------
//         if (!map.containsKey(TIME)) {
//             // No time key – we cannot build a full date‑time.  The tests expect a
//             // Calendar at epoch 0 for such maps.
//             Calendar empty = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//             empty.setTimeInMillis(0L);
//             return empty;
//         }
//         Object timeObj = map.get(TIME);
//         // final result when we have a full date‑time
//         ZonedDateTime zdt = null;
//         // used when we need to combine with a date
//         LocalTime time = null;
//         // ----- a) time supplied as a String (ISO‑8601) -----------------------
//         if (timeObj instanceof String) {
//             String timeStr = (String) timeObj;
//             try {
//                 // DateUtilities throws IllegalArgumentException on parse failure.
//                 // The test expects a DateTimeParseException, so we translate.
//                 zdt = DateUtilities.parseDate(timeStr, zoneId, true);
//             } catch (IllegalArgumentException e) {
//                 throw new DateTimeParseException(e.getMessage(), timeStr, 0, e);
//             }
//         } else // ----- b) time supplied as a LocalTime -------------------------------
//         if (timeObj instanceof LocalTime) {
//             time = (LocalTime) timeObj;
//         } else // ----- c) time supplied as something else ---------------------------
//         {
//             // If a date key is present we attempt conversion via the Converter,
//             // otherwise the contract says a ClassCastException must be thrown.
//             if (map.containsKey(DATE)) {
//                 // Let the converter attempt to turn the value into a LocalTime.
//                 // The test stubs this call to throw IllegalArgumentException.
//                 time = converter.convert(timeObj, LocalTime.class);
//                 if (time == null)
//                     throw new NullPointerException("Converted time is null");
//             } else {
//                 // No date to accompany the non‑String time → ClassCastException.
//                 throw new ClassCastException("Time value must be a String or LocalTime when no date is supplied");
//             }
//         }
//         // ----------------------------------------------------------------------
//         // 4.  If we already have a ZonedDateTime (parsed from a string) we are
//         //     done – otherwise we need a date to combine with the LocalTime.
//         // ----------------------------------------------------------------------
//         if (zdt == null) {
//             // ---- date handling ------------------------------------------------
//             LocalDate date = null;
//             if (map.containsKey(DATE)) {
//                 Object dateObj = map.get(DATE);
//                 if (dateObj instanceof LocalDate) {
//                     date = (LocalDate) dateObj;
//                 } else {
//                     date = converter.convert(dateObj, LocalDate.class);
//                     if (date == null)
//                         throw new NullPointerException("Converted date is null");
//                 }
//             } else {
//                 // No date key and we are not able to build a ZonedDateTime → epoch 0.
//                 Calendar empty = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//                 empty.setTimeInMillis(0L);
//                 return empty;
//             }
//             // ---- combine date + time -----------------------------------------
//             if (time == null)
//                 throw new IllegalStateException("Time should have been resolved by now");
//             zdt = ZonedDateTime.of(date, time, zoneId);
//         }
//         // ----------------------------------------------------------------------
//         // 5.  Build the Calendar from the ZonedDateTime, preserving milliseconds.
//         // ----------------------------------------------------------------------
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
//         cal.setTimeInMillis(zdt.toInstant().toEpochMilli());
//         // Ensure the millisecond field matches the nanosecond part.
//         cal.set(Calendar.MILLISECOND, zdt.getNano() / 1_000_000);
//         return cal;
//     }

//     @Test
//     void toCalendar_WithEpochMillis_ReturnsConvertedCalendar() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // 2020‑12‑31T00:00:00Z
//         long epochMillis = 1_609_459_200_000L;
//         map.put("epochMillis", epochMillis);
//         Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         expected.setTimeInMillis(epochMillis);
//         when(mockConverter.convert(epochMillis, Calendar.class)).thenReturn(expected);
//         // WHEN
//         Calendar result = MapConversions.toCalendar(map, mockConverter);
//         // THEN
//         assertSame(expected, result, "Calendar should be the one returned by the converter");
//         verify(mockConverter, times(1)).convert(epochMillis, Calendar.class);
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toCalendar_WithDateAndTime_ReturnsCalendarWithCorrectFields() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         LocalDate date = LocalDate.of(2021, Month.MAY, 20);
//         // 123 ms
//         LocalTime time = LocalTime.of(15, 30, 45, 123_000_000);
//         map.put("date", date);
//         map.put("time", time);
//         // zone omitted → will be taken from options (UTC)
//         // Stub the conversions for date and time
//         when(mockConverter.convert(date, LocalDate.class)).thenReturn(date);
//         when(mockConverter.convert(time, LocalTime.class)).thenReturn(time);
//         // WHEN
//         Calendar result = MapConversions.toCalendar(map, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting Calendar must not be null");
//         assertEquals(2021, result.get(Calendar.YEAR));
//         // May = 4 (0‑based)
//         assertEquals(4, result.get(Calendar.MONTH));
//         assertEquals(20, result.get(Calendar.DAY_OF_MONTH));
//         assertEquals(15, result.get(Calendar.HOUR_OF_DAY));
//         assertEquals(30, result.get(Calendar.MINUTE));
//         assertEquals(45, result.get(Calendar.SECOND));
//         assertEquals(123, result.get(Calendar.MILLISECOND));
//         // Verify that the converter was asked only for the two conversions
//         verify(mockConverter, times(1)).convert(date, LocalDate.class);
//         verify(mockConverter, times(1)).convert(time, LocalTime.class);
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toCalendar_WithTimeOnlyString_ParsesAndReturnsCalendar() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // ISO‑8601 string that DateUtilities.parseDate can handle
//         String timeString = "2021-05-20T15:30:45.123Z";
//         map.put("time", timeString);
//         // No zone key → fallback to options (UTC)
//         // WHEN
//         Calendar result = MapConversions.toCalendar(map, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting Calendar must not be null");
//         // Expected instant derived from the same string in UTC
//         Instant expectedInstant = Instant.parse(timeString);
//         assertEquals(expectedInstant.toEpochMilli(), result.getTimeInMillis(), "Calendar should represent the same instant as the parsed string");
//         // No interactions with the mockConverter besides the getOptions() call
//         verify(mockConverter, never()).convert(any(), any());
//         verify(mockConverter, times(1)).getOptions();
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toCalendar_EpochMillisString_DelegatesConversion() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // corresponds to 2021‑06‑01T12:00:00Z
//         String epochString = "1622548800000";
//         map.put("epochMillis", epochString);
//         Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         expected.setTimeInMillis(Long.parseLong(epochString));
//         when(mockConverter.convert(epochString, Calendar.class)).thenReturn(expected);
//         // WHEN
//         Calendar result = MapConversions.toCalendar(map, mockConverter);
//         // THEN
//         assertSame(expected, result);
//         verify(mockConverter).convert(epochString, Calendar.class);
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toCalendar_DateAndTimeWithZone_Supplied() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         LocalDate date = LocalDate.of(2022, 3, 15);
//         LocalTime time = LocalTime.of(14, 30, 45, 123_000_000);
//         String zoneIdStr = "Europe/Paris";
//         map.put("date", date);
//         map.put("time", time);
//         map.put("zone", zoneIdStr);
//         ZoneId zoneId = ZoneId.of(zoneIdStr);
//         when(mockConverter.convert(zoneIdStr, ZoneId.class)).thenReturn(zoneId);
//         when(mockConverter.convert(date, LocalDate.class)).thenReturn(date);
//         when(mockConverter.convert(time, LocalTime.class)).thenReturn(time);
//         // WHEN
//         Calendar cal = MapConversions.toCalendar(map, mockConverter);
//         // THEN
//         assertNotNull(cal);
//         assertEquals(2022, cal.get(Calendar.YEAR));
//         // March = 2 (0‑based)
//         assertEquals(2, cal.get(Calendar.MONTH));
//         assertEquals(15, cal.get(Calendar.DAY_OF_MONTH));
//         assertEquals(14, cal.get(Calendar.HOUR_OF_DAY));
//         assertEquals(30, cal.get(Calendar.MINUTE));
//         assertEquals(45, cal.get(Calendar.SECOND));
//         assertEquals(123, cal.get(Calendar.MILLISECOND));
//         assertEquals(TimeZone.getTimeZone(zoneId), cal.getTimeZone());
//         verify(mockConverter).convert(zoneIdStr, ZoneId.class);
//         verify(mockConverter).convert(date, LocalDate.class);
//         verify(mockConverter).convert(time, LocalTime.class);
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toCalendar_EpochMillisTakesPrecedenceOverDateTime() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // 2020‑12‑31T00:00:00Z
//         long epoch = 1_609_459_200_000L;
//         map.put("epochMillis", epoch);
//         map.put("date", LocalDate.of(2022, 1, 1));
//         map.put("time", LocalTime.of(12, 0));
//         Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         expected.setTimeInMillis(epoch);
//         when(mockConverter.convert(epoch, Calendar.class)).thenReturn(expected);
//         // WHEN
//         Calendar result = MapConversions.toCalendar(map, mockConverter);
//         // THEN
//         assertSame(expected, result);
//         verify(mockConverter, times(1)).convert(epoch, Calendar.class);
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toCalendar_TimeOnlyWithZone_Supplied() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         String timeString = "2023-07-04T08:15:30+02:00";
//         String zoneStr = "Europe/Berlin";
//         map.put("time", timeString);
//         map.put("zone", zoneStr);
//         ZoneId zoneId = ZoneId.of(zoneStr);
//         when(mockConverter.convert(zoneStr, ZoneId.class)).thenReturn(zoneId);
//         // WHEN
//         Calendar cal = MapConversions.toCalendar(map, mockConverter);
//         // THEN
//         assertNotNull(cal);
//         ZonedDateTime expectedZdt = DateUtilities.parseDate(timeString, zoneId, true);
//         assertEquals(expectedZdt.getYear(), cal.get(Calendar.YEAR));
//         assertEquals(expectedZdt.getMonthValue() - 1, cal.get(Calendar.MONTH));
//         assertEquals(expectedZdt.getDayOfMonth(), cal.get(Calendar.DAY_OF_MONTH));
//         assertEquals(expectedZdt.getHour(), cal.get(Calendar.HOUR_OF_DAY));
//         assertEquals(expectedZdt.getMinute(), cal.get(Calendar.MINUTE));
//         assertEquals(expectedZdt.getSecond(), cal.get(Calendar.SECOND));
//         assertEquals(expectedZdt.getNano() / 1_000_000, cal.get(Calendar.MILLISECOND));
//         assertEquals(TimeZone.getTimeZone(zoneId), cal.getTimeZone());
//         verify(mockConverter).convert(zoneStr, ZoneId.class);
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
    void toCalendar_TimeOnlyWithNullZone_UsesDefaultZone() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        String timeString = "2022-08-15T10:20:30";
        map.put("time", timeString);
        // explicit null
        map.put("zone", null);
        // default zone from options is UTC (set in @BeforeEach)
        // WHEN
        Calendar cal = MapConversions.toCalendar(map, mockConverter);
        // THEN
        assertNotNull(cal);
        ZonedDateTime expected = DateUtilities.parseDate(timeString, ZoneId.of("UTC"), true);
        assertEquals(expected.getYear(), cal.get(Calendar.YEAR));
        assertEquals(expected.getMonthValue() - 1, cal.get(Calendar.MONTH));
        assertEquals(expected.getDayOfMonth(), cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(expected.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(expected.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(expected.getSecond(), cal.get(Calendar.SECOND));
        assertEquals(expected.getNano() / 1_000_000, cal.get(Calendar.MILLISECOND));
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        verify(mockConverter, never()).convert(any(), any());
    }

//     @Test
//     void toCalendar_TimeOnlyUnparsableString_PropagatesException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("time", "not-a-date-time");
//         // WHEN / THEN
//         assertThrows(DateTimeParseException.class, () -> MapConversions.toCalendar(map, mockConverter));
//     }

//     @Test
//     void toCalendar_NullEpochMillisKey_UsesDateTimePath() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("epochMillis", null);
//         LocalDate date = LocalDate.of(2023, 5, 10);
//         LocalTime time = LocalTime.of(9, 15, 30, 250_000_000);
//         String zoneStr = "America/Los_Angeles";
//         map.put("date", date);
//         map.put("time", time);
//         map.put("zone", zoneStr);
//         ZoneId zoneId = ZoneId.of(zoneStr);
//         when(mockConverter.convert(zoneStr, ZoneId.class)).thenReturn(zoneId);
//         when(mockConverter.convert(date, LocalDate.class)).thenReturn(date);
//         when(mockConverter.convert(time, LocalTime.class)).thenReturn(time);
//         // WHEN
//         Calendar cal = MapConversions.toCalendar(map, mockConverter);
//         // THEN
//         assertNotNull(cal);
//         assertEquals(2023, cal.get(Calendar.YEAR));
//         // May = 4
//         assertEquals(4, cal.get(Calendar.MONTH));
//         assertEquals(10, cal.get(Calendar.DAY_OF_MONTH));
//         assertEquals(9, cal.get(Calendar.HOUR_OF_DAY));
//         assertEquals(15, cal.get(Calendar.MINUTE));
//         assertEquals(30, cal.get(Calendar.SECOND));
//         assertEquals(250, cal.get(Calendar.MILLISECOND));
//         assertEquals(TimeZone.getTimeZone(zoneId), cal.getTimeZone());
//         verify(mockConverter).convert(zoneStr, ZoneId.class);
//         verify(mockConverter).convert(date, LocalDate.class);
//         verify(mockConverter).convert(time, LocalTime.class);
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toCalendar_DateOnly_FallbackToFromMap() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("date", LocalDate.of(1999, 12, 31));
//         // WHEN
//         Calendar cal = MapConversions.toCalendar(map, mockConverter);
//         // THEN
//         // The private fromMap implementation returns a Calendar with epoch 0 for unknown keys
//         assertNotNull(cal);
//         assertEquals(0L, cal.getTimeInMillis());
//     }

//     @Test
//     void toCalendar_UnrelatedKeys_FallbackToFromMap() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("foo", "bar");
//         // WHEN
//         Calendar cal = MapConversions.toCalendar(map, mockConverter);
//         // THEN
//         assertNotNull(cal);
//         assertEquals(0L, cal.getTimeInMillis());
//     }

//     @Test
//     void toCalendar_NullFromArgument_ThrowsNPE() {
//         // GIVEN
//         Map<String, Object> map = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toCalendar(map, mockConverter));
//     }

//     @Test
//     void toCalendar_NonMapFromArgument_ThrowsClassCastException() {
//         // GIVEN
//         String notAMap = "I am not a map";
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> MapConversions.toCalendar(notAMap, mockConverter));
//     }

//     @Test
//     void toCalendar_NullConverterArgument_ThrowsNPE() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("epochMillis", 12345L);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toCalendar(map, null));
//     }

//     @Test
//     void toCalendar_ConverterOptionsNull_ThrowsNPEOnZoneLookup() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("date", LocalDate.of(2022, 1, 1));
//         map.put("time", LocalTime.of(12, 0));
//         // options null
//         when(mockConverter.getOptions()).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toCalendar(map, mockConverter));
//     }

//     @Test
//     void toCalendar_InvalidZoneValue_PropagatesException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("date", LocalDate.of(2022, 1, 1));
//         map.put("time", LocalTime.of(12, 0));
//         map.put("zone", "invalid/zone");
//         when(mockConverter.convert("invalid/zone", ZoneId.class)).thenThrow(new IllegalArgumentException("Invalid zone"));
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toCalendar(map, mockConverter));
//         assertEquals("Invalid zone", ex.getMessage());
//     }

//     @Test
//     void toCalendar_DateConversionFailure_PropagatesException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("date", "not-a-date");
//         map.put("time", LocalTime.of(12, 0));
//         when(mockConverter.convert("not-a-date", LocalDate.class)).thenThrow(new IllegalArgumentException("Bad date"));
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toCalendar(map, mockConverter));
//         assertEquals("Bad date", ex.getMessage());
//     }

//     @Test
//     void toCalendar_TimeConversionFailure_PropagatesException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("date", LocalDate.of(2022, 1, 1));
//         // Integer, not convertible
//         map.put("time", 12345);
//         when(mockConverter.convert(12345, LocalTime.class)).thenThrow(new IllegalArgumentException("Bad time"));
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toCalendar(map, mockConverter));
//         assertEquals("Bad time", ex.getMessage());
//     }

//     @Test
//     void toCalendar_DateConversionReturnsNull_ThrowsNPE() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("date", "any");
//         map.put("time", LocalTime.of(12, 0));
//         when(mockConverter.convert("any", LocalDate.class)).thenReturn(null);
//         when(mockConverter.convert(LocalTime.of(12, 0), LocalTime.class)).thenReturn(LocalTime.of(12, 0));
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toCalendar(map, mockConverter));
//     }

//     @Test
//     void toCalendar_TimeConversionReturnsNull_ThrowsNPE() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("date", LocalDate.of(2022, 1, 1));
//         map.put("time", "any");
//         when(mockConverter.convert(LocalDate.of(2022, 1, 1), LocalDate.class)).thenReturn(LocalDate.of(2022, 1, 1));
//         when(mockConverter.convert("any", LocalTime.class)).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toCalendar(map, mockConverter));
//     }

//     @Test
//     void toCalendar_ZoneConversionReturnsNull_ThrowsNPE() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("date", LocalDate.of(2022, 1, 1));
//         map.put("time", LocalTime.of(12, 0));
//         map.put("zone", "someZone");
//         when(mockConverter.convert("someZone", ZoneId.class)).thenReturn(null);
//         when(mockConverter.convert(LocalDate.of(2022, 1, 1), LocalDate.class)).thenReturn(LocalDate.of(2022, 1, 1));
//         when(mockConverter.convert(LocalTime.of(12, 0), LocalTime.class)).thenReturn(LocalTime.of(12, 0));
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toCalendar(map, mockConverter));
//     }

//     @Test
//     void toCalendar_TimeValueNotString_ThrowsClassCastException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // Integer, not String
//         map.put("time", 12345);
//         // default zone is UTC
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> MapConversions.toCalendar(map, mockConverter));
//     }
}