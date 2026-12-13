package com.cedarsoftware.util.convert;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toLocalDate_Test {

    /**
     * Shared Converter instance used for all tests.
     */
    private static Converter converter;

    /**
     * Preserve the original default time‑zone so we can restore it after the suite.
     */
//     private static TimeZone originalDefaultZone;

//     @BeforeAll
    static void setupBeforeAll() {
        // Force UTC to make date calculations deterministic.
//         originalDefaultZone = TimeZone.getDefault();
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // Converter requires a ConverterOptions instance.
        //         converter = new Converter(new ConverterOptions());
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone.
//         TimeZone.setDefault(originalDefaultZone);
        converter = null;
    }

    /**
     * Provides a stream of arguments where the conversion is expected to succeed
     * and return a non‑null {@link LocalDate}.
     */
//     private static Stream<Arguments> successfulConversionProvider() {
//         return // Direct ZonedDateTime input
//         Stream.// Direct ZonedDateTime input
//         of(// ISO‑8601 date‑time string with offset
//         Arguments.of(ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC")), LocalDate.of(2022, 12, 31), "ZonedDateTime should be converted by extracting its date part."), // java.util.Date instance
//         Arguments.of("2023-03-15T10:15:30+02:00", LocalDate.of(2023, 3, 15), "ISO‑8601 date‑time string with offset should yield the correct date."), // LocalDate input (should be returned unchanged)
//         Arguments.of(Date.from(Instant.parse("1970-01-02T00:00:00Z")), LocalDate.of(1970, 1, 2), "java.util.Date representing 1970‑01‑02 UTC should map to that LocalDate."), // LocalDateTime input (treated as system default zone midnight)
//         Arguments.of(LocalDate.of(2025, 5, 20), LocalDate.of(2025, 5, 20), "LocalDate input should be returned unchanged."), // Instant input
//         Arguments.of(LocalDateTime.of(2024, 2, 29, 12, 30, 45), LocalDate.of(2024, 2, 29), "LocalDateTime should be converted to ZonedDateTime in default zone and keep the date."), // java.sql.Timestamp input
//         Arguments.of(Instant.parse("2000-01-01T15:00:00Z"), LocalDate.of(2000, 1, 1), "Instant should be interpreted in the default zone and yield the same calendar day."), // Calendar input (UTC calendar)
//         Arguments.of(Timestamp.valueOf("1999-12-31 23:59:59"), LocalDate.of(1999, 12, 31), "Timestamp should be converted to the same calendar date."), // Plain ISO‑8601 date string (no time)
//         Arguments.of(createUtcCalendar(2022, Calendar.MARCH, 15), LocalDate.of(2022, 3, 15), "Calendar set to UTC date should preserve that date."), // OffsetDateTime input
//         Arguments.of("2023-07-04", LocalDate.of(2023, 7, 4), "Plain ISO‑8601 date string should be parsed as start‑of‑day in default zone."), // Epoch milliseconds as Long
//         Arguments.of(OffsetDateTime.of(2021, 11, 30, 22, 0, 0, 0, ZoneOffset.ofHours(-5)), LocalDate.of(2021, 11, 30), "OffsetDateTime should be normalized to ZonedDateTime without changing the date."), Arguments.of(Long.valueOf(0L), LocalDate.of(1970, 1, 1), "Long epoch milliseconds should map to the epoch day."));
//     }

    /**
     * Helper to create a {@link Calendar} instance set to UTC with the given date.
     */
//     private static Calendar createUtcCalendar(int year, int month, int dayOfMonth) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.clear();
//         cal.set(year, month, dayOfMonth, 0, 0, 0);
//         return cal;
//     }

    /**
     * Returns an immutable empty map – the real implementation returns conversion options.
     */
//     public Map<String, Object> getOptions() {
//         return Collections.emptyMap();
//     }

//     @Test
//     void testNullInputReturnsNull() {
//         assertNull(StringConversions.toLocalDate(null, converter), "Converting a null source should return null.");
//     }

//     @Test
//     void testStringInputConvertedToLocalDate() {
//         String isoDate = "2023-05-10";
//         LocalDate expected = LocalDate.of(2023, 5, 10);
//         LocalDate actual = StringConversions.toLocalDate(isoDate, converter);
//         assertEquals(expected, actual, "String in ISO‑8601 format should be converted to the correct LocalDate.");
//     }

//     @Test
//     void testDateInputConvertedToLocalDate() {
//         // 2023‑05‑10T15:30:00Z -> LocalDate 2023‑05‑10
//         Date javaDate = Date.from(Instant.parse("2023-05-10T15:30:00Z"));
//         LocalDate expected = LocalDate.of(2023, 5, 10);
//         LocalDate actual = StringConversions.toLocalDate(javaDate, converter);
//         assertEquals(expected, actual, "java.util.Date should be converted to the correct LocalDate (date portion only).");
//     }

//     @Test
//     void testLocalDateInputReturnedUnchanged() {
//         LocalDate source = LocalDate.of(2022, 12, 31);
//         LocalDate result = StringConversions.toLocalDate(source, converter);
//         assertSame(source, result, "When the source is already a LocalDate, the same instance should be returned.");
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("successfulConversionProvider")
//     void testSuccessfulConversions(Object from, LocalDate expected, String description) {
//         LocalDate actual = StringConversions.toLocalDate(from, converter);
//         assertEquals(expected, actual, description);
//     }

//     @Test
//     void testUnsupportedTypeReturnsNull() {
//         Object unsupported = new Object();
//         assertNull(StringConversions.toLocalDate(unsupported, converter), "Unsupported source type should result in null.");
//     }

//     @Test
//     void testInvalidIsoDateStringThrowsDateTimeParseException() {
//         String badDate = "2023-02-30";
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toLocalDate(badDate, converter), "Parsing a non‑existent ISO date should throw DateTimeParseException.");
//     }

//     @Test
//     void testMalformedDateStringThrowsDateTimeParseException() {
//         String malformed = "not-a-date";
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toLocalDate(malformed, converter), "Malformed date string should cause DateTimeParseException.");
//     }

//     @Test
//     void testInvalidOffsetFormatThrowsDateTimeParseException() {
//         String badOffset = "2023-03-15T10:15:30+99:99";
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toLocalDate(badOffset, converter), "Invalid offset format should result in DateTimeParseException.");
//     }

//     @Test
//     void testNullConverterThrowsNullPointerException() {
//         LocalDate source = LocalDate.of(2022, 1, 1);
//         assertThrows(NullPointerException.class, () -> StringConversions.toLocalDate(source, null), "Passing a null Converter should cause NullPointerException.");
//     }

//     @Test
//     void testUnsupportedNumericTypeThrowsIllegalArgumentException() {
//         Float unsupportedNumber = Float.valueOf(123.45f);
//         assertThrows(IllegalArgumentException.class, () -> StringConversions.toLocalDate(unsupportedNumber, converter), "Unsupported numeric type (Float) should cause IllegalArgumentException.");
//     }
}