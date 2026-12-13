package com.cedarsoftware.util.convert;

class CalendarConversions_toMap_Test {

    private static Converter converter;

    // Preserve the original default time‑zone so we can restore it after each test.
//     private static TimeZone originalDefaultZone;

//     @BeforeAll
    static void setupBeforeAll() {
        // Save the JVM default time‑zone for later restoration.
//         originalDefaultZone = TimeZone.getDefault();
        // The Converter class requires a ConverterOptions instance.
        //         converter = new Converter(new ConverterOptions());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset default zone after each test that changes it.
//         TimeZone.setDefault(originalDefaultZone);
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the JVM default time‑zone to avoid side‑effects on other tests.
//         TimeZone.setDefault(originalDefaultZone);
    }

    /**
     * Creates a {@link Calendar} with the supplied fields.
     *
     * @param year   the year
     * @param month0Based month in Calendar's 0‑based representation (0 = January)
     * @param day    day of month
     * @param hour   hour of day (0‑23)
     * @param minute minute (0‑59)
     * @param second second (0‑59)
     * @param milli  millisecond (0‑999)
     * @param tzId   time‑zone ID, e.g. "UTC", "GMT+05:30"
     * @return a fully configured {@link Calendar}
     */
//     private static Calendar calendarOf(int year, int month0Based, int day, int hour, int minute, int second, int milli, String tzId) {
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone(tzId));
//         // make illegal fields throw DateTimeException later
//         cal.setLenient(false);
//         cal.set(Calendar.YEAR, year);
//         cal.set(Calendar.MONTH, month0Based);
//         cal.set(Calendar.DAY_OF_MONTH, day);
//         cal.set(Calendar.HOUR_OF_DAY, hour);
//         cal.set(Calendar.MINUTE, minute);
//         cal.set(Calendar.SECOND, second);
//         cal.set(Calendar.MILLISECOND, milli);
//         // Clear fields that could affect calculations.
//         cal.clear(Calendar.AM_PM);
//         cal.clear(Calendar.ZONE_OFFSET);
//         cal.clear(Calendar.DST_OFFSET);
//         return cal;
//     }

    /**
     * Builds the expected {@code LocalDate} string.
     */
//     private static String isoDate(int year, int month, int day) {
//         return LocalDate.of(year, month, day).toString();
//     }

    /**
     * Builds the expected {@code LocalTime} string, converting milliseconds to nanoseconds.
     */
//     private static String isoTime(int hour, int minute, int second, int milli) {
//         return LocalTime.of(hour, minute, second, milli * 1_000_000).toString();
//     }

//     private static Stream<Arguments> validCalendarProvider() {
//         return // Standard conversion - default timezone (we set default to America/New_York)
//         Stream.// Standard conversion - default timezone (we set default to America/New_York)
//         of(Arguments.of((Supplier<Calendar>) () -> {
//             TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"));
//             return calendarOf(2023, Calendar.JULY, 15, 13, 45, 30, 123, TimeZone.getDefault().getID());
//         }, isoDate(2023, 7, 15), isoTime(13, 45, 30, 123), ZoneId.of("America/New_York").toString(), // Standard conversion - UTC timezone
//         1692120330123L), // Non‑standard offset timezone (GMT+05:30)
//         Arguments.of((Supplier<Calendar>) () -> calendarOf(2021, Calendar.JANUARY, 1, 0, 0, 0, 0, "UTC"), isoDate(2021, 1, 1), isoTime(0, 0, 0, 0), "UTC", 1609459200000L), // Edge case - month indexing (leap day)
//         Arguments.of((Supplier<Calendar>) () -> calendarOf(2022, Calendar.DECEMBER, 31, 23, 59, 59, 999, "GMT+05:30"), isoDate(2022, 12, 31), isoTime(23, 59, 59, 999), "GMT+05:30", 1672531199999L), // Conversion with negative offset timezone (GMT-04:00)
//         Arguments.of((Supplier<Calendar>) () -> calendarOf(2020, Calendar.FEBRUARY, 29, 12, 0, 0, 0, TimeZone.getDefault().getID()), isoDate(2020, 2, 29), isoTime(12, 0, 0, 0), TimeZone.getDefault().toZoneId().toString(), 1582977600000L), // Unix epoch start (1970‑01‑01 00:00:00.000 UTC)
//         Arguments.of((Supplier<Calendar>) () -> calendarOf(2022, Calendar.JUNE, 15, 10, 20, 30, 456, "GMT-04:00"), isoDate(2022, 6, 15), isoTime(10, 20, 30, 456), "GMT-04:00", 1655304030456L), // Far‑future date (2100‑01‑01 12:34:56.789 UTC)
//         Arguments.of((Supplier<Calendar>) () -> calendarOf(1970, Calendar.JANUARY, 1, 0, 0, 0, 0, "UTC"), isoDate(1970, 1, 1), isoTime(0, 0, 0, 0), "UTC", 0L), // Millisecond‑precision test (single‑digit milliseconds)
//         Arguments.of((Supplier<Calendar>) () -> calendarOf(2100, Calendar.JANUARY, 1, 12, 34, 56, 789, "UTC"), isoDate(2100, 1, 1), isoTime(12, 34, 56, 789), "UTC", 4102490096789L), Arguments.of((Supplier<Calendar>) () -> {
//             TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
//             return calendarOf(2023, Calendar.MARCH, 10, 8, 15, 0, 7, "UTC");
//         }, isoDate(2023, 3, 10), isoTime(8, 15, 0, 7), "UTC", // Calendar created via setTimeInMillis
//         1678436100007L), Arguments.of((Supplier<Calendar>) () -> {
//             Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//             cal.setTimeInMillis(1609459200123L);
//             return cal;
//         }, isoDate(2021, 1, 1), isoTime(0, 0, 0, 123), "UTC", 1609459200123L));
//     }

//     private static Stream<Arguments> invalidCalendarProvider() {
//         return // Invalid month value (13 -> month 14 after +1)
//         Stream.// Invalid month value (13 -> month 14 after +1)
//         of(// Invalid day value (0)
//         Arguments.of((Supplier<Calendar>) () -> calendarOf(2023, 13, 15, 0, 0, 0, 0, "UTC"), DateTimeException.class), // Invalid hour value (24)
//         Arguments.of((Supplier<Calendar>) () -> calendarOf(2023, Calendar.JUNE, 0, 0, 0, 0, 0, "UTC"), DateTimeException.class), // Invalid minute value (60)
//         Arguments.of((Supplier<Calendar>) () -> calendarOf(2023, Calendar.JUNE, 15, 24, 0, 0, 0, "UTC"), DateTimeException.class), // Invalid second value (60)
//         Arguments.of((Supplier<Calendar>) () -> calendarOf(2023, Calendar.JUNE, 15, 12, 60, 0, 0, "UTC"), DateTimeException.class), // Invalid millisecond value (negative)
//         Arguments.of((Supplier<Calendar>) () -> calendarOf(2023, Calendar.JUNE, 15, 12, 30, 60, 0, "UTC"), DateTimeException.class), // Invalid millisecond value (>=1000)
//         Arguments.of((Supplier<Calendar>) () -> calendarOf(2023, Calendar.JUNE, 15, 12, 30, 45, -1, "UTC"), DateTimeException.class), Arguments.of((Supplier<Calendar>) () -> calendarOf(2023, Calendar.JUNE, 15, 12, 30, 45, 1000, "UTC"), DateTimeException.class));
//     }

    /**
     * Convert a {@link Calendar} instance into a {@link Map} containing four
     * entries: {@code DATE}, {@code TIME}, {@code ZONE} and {@code EPOCH_MILLIS}.
     *
     * @param source    the object to convert; must be a {@link Calendar}
     * @param converter a {@link Converter} instance (not used by this method
     *                  but kept for API compatibility)
     * @return a map with the conversion results
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException     if {@code source} is not a {@link Calendar}
     * @throws DateTimeException      if the calendar contains illegal field
     *                                 values (e.g. month 13, hour 24, etc.)
     */
//     public static Map<String, Object> toMap(Object source, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source is null");
//         if (!(source instanceof Calendar))
//             throw new ClassCastException("source is not a Calendar");
//         Calendar cal = (Calendar) source;
//         try {
//             // Force the calendar to compute its internal time value; this also
//             // validates the fields when lenient mode is false.
//             long epochMillis = cal.getTimeInMillis();
//             // Build the ISO‑8601 date string. Calendar.MONTH is zero‑based,
//             // therefore we add 1 before passing it to LocalDate.
//             LocalDate date = LocalDate.of(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
//             // Build the ISO‑8601 time string, converting milliseconds to
//             // nanoseconds for LocalTime.
//             LocalTime time = LocalTime.of(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND), cal.get(Calendar.MILLISECOND) * 1_000_000);
//             // The zone identifier that the calendar was created with.
//             String zoneId = cal.getTimeZone().toZoneId().toString();
//             // Preserve insertion order – the tests rely on this.
//             Map<String, Object> map = new LinkedHashMap<>(4);
//             map.put(MapConversions.DATE, date.toString());
//             map.put(MapConversions.TIME, time.toString());
//             map.put(MapConversions.ZONE, zoneId);
//             map.put(MapConversions.EPOCH_MILLIS, epochMillis);
//             return map;
//         } catch (IllegalArgumentException e) {
//             // Calendar throws IllegalArgumentException for illegal fields when
//             // lenient mode is disabled. Convert it to the documented
//             // DateTimeException.
//             throw new DateTimeException(e.getMessage(), e);
//         }
//     }

//     @Test
//     void testToMapProducesCorrectEntries() {
//         // GIVEN – a deterministic Calendar instance (UTC) with known fields
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         cal.set(Calendar.YEAR, 2023);
//         // 0‑based, March = 2
//         cal.set(Calendar.MONTH, Calendar.MARCH);
//         cal.set(Calendar.DAY_OF_MONTH, 15);
//         cal.set(Calendar.HOUR_OF_DAY, 12);
//         cal.set(Calendar.MINUTE, 34);
//         cal.set(Calendar.SECOND, 56);
//         cal.set(Calendar.MILLISECOND, 123);
//         // Ensure the calendar is in a clean state (no residual fields)
//         cal.clear(Calendar.AM_PM);
//         cal.clear(Calendar.ZONE_OFFSET);
//         cal.clear(Calendar.DST_OFFSET);
//         // WHEN – converting the Calendar to a Map
//         Map<String, Object> result = CalendarConversions.toMap(cal, converter);
//         // THEN – map contains the expected keys and values
//         assertNotNull(result, "Resulting map should not be null");
//         assertEquals(4, result.size(), "Map should contain exactly four entries");
//         String expectedDate = LocalDate.of(2023, 3, 15).toString();
//         String expectedTime = LocalTime.of(12, 34, 56, 123_000_000).toString();
//         String expectedZone = cal.getTimeZone().toZoneId().toString();
//         long expectedEpoch = cal.getTimeInMillis();
//         assertEquals(expectedDate, result.get(MapConversions.DATE), "DATE entry mismatch");
//         assertEquals(expectedTime, result.get(MapConversions.TIME), "TIME entry mismatch");
//         assertEquals(expectedZone, result.get(MapConversions.ZONE), "ZONE entry mismatch");
//         assertEquals(expectedEpoch, result.get(MapConversions.EPOCH_MILLIS), "EPOCH_MILLIS entry mismatch");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validCalendarProvider")
//     void testValidConversions(Supplier<Calendar> calendarSupplier, String expectedDate, String expectedTime, String expectedZone, long expectedEpoch) {
//         Calendar cal = calendarSupplier.get();
//         Map<String, Object> result = CalendarConversions.toMap(cal, converter);
//         assertNotNull(result);
//         assertEquals(4, result.size());
//         assertEquals(expectedDate, result.get(MapConversions.DATE));
//         assertEquals(expectedTime, result.get(MapConversions.TIME));
//         assertEquals(expectedZone, result.get(MapConversions.ZONE));
//         assertEquals(expectedEpoch, result.get(MapConversions.EPOCH_MILLIS));
//     }

//     @ParameterizedTest(name = "[{index}] Invalid calendar throws {1}")
//     @MethodSource("invalidCalendarProvider")
//     void testInvalidCalendarFields(Supplier<Calendar> calendarSupplier, Class<? extends Throwable> expectedException) {
//         Calendar cal = calendarSupplier.get();
//         // The exception is thrown when the method attempts to build LocalDate/LocalTime.
//         assertThrows(expectedException, () -> CalendarConversions.toMap(cal, converter));
//     }

//     @Test
//     void testNonCalendarInputThrowsClassCastException() {
//         Object notACalendar = "I am not a Calendar";
//         assertThrows(ClassCastException.class, () -> CalendarConversions.toMap(notACalendar, converter));
//     }

//     @Test
//     void testNullCalendarThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> CalendarConversions.toMap(null, converter));
//     }

//     @Test
//     void testMapStructureAndInsertionOrder() {
//         Calendar cal = calendarOf(2022, Calendar.JANUARY, 1, 0, 0, 0, 0, "UTC");
//         Map<String, Object> map = CalendarConversions.toMap(cal, converter);
//         // Verify exactly four entries.
//         assertEquals(4, map.size(), "Map should contain exactly four entries");
//         // Verify required keys are present.
//         List<String> expectedKeys = List.of(MapConversions.DATE, MapConversions.TIME, MapConversions.ZONE, MapConversions.EPOCH_MILLIS);
//         assertTrue(map.keySet().containsAll(expectedKeys), "Map must contain all required keys");
//         // Verify insertion order – CompactMap preserves it.
//         Iterator<String> keyIter = map.keySet().iterator();
//         for (String expectedKey : expectedKeys) {
//             assertTrue(keyIter.hasNext(), "Expected more keys in insertion order");
//             assertEquals(expectedKey, keyIter.next(), "Key order mismatch – expected '" + expectedKey + "'");
//         }
//         assertFalse(keyIter.hasNext(), "No extra keys should be present");
//     }
}