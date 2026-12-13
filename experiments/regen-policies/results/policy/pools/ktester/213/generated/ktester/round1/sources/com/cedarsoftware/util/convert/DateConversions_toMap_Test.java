package com.cedarsoftware.util.convert;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toMap_Test {

    /**
     * Converter used for the tests – created fresh for each test to avoid state leakage.
     */
    private Converter converter;

    /**
     * Fresh mock for every test – created in the {@code @BeforeEach} method.
     */
//     @Mock
    private Converter mockConverter;

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly required but keeps the pattern clear.
        converter = null;
    }

    /* --------------------------------------------------------------
     *  Data provider for successful conversions.
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> successfulConversionProvider() {
//         return // Null handling – source null, converter returns null (handled in separate test)
//         Stream.// Null handling – source null, converter returns null (handled in separate test)
//         of(// Standard java.util.Date
//         // java.time.Instant
//         Arguments.of("Standard java.util.Date (epoch)", new Date(0L), "1970-01-01T00:00:00.000Z"), // java.time.Instant
//         Arguments.of("LocalDateTime with millis", LocalDateTime.of(2023, 5, 15, 13, 45, 30, 123_000_000), "2023-05-15T13:45:30.123"), // java.sql.Date (date only)
//         Arguments.of("Instant (epoch‑millis)", Instant.ofEpochMilli(1684233930123L), "2023-05-16T13:45:30.123Z"), // java.sql.Timestamp
//         Arguments.of("SQL Date", java.sql.Date.valueOf(LocalDate.of(2022, 12, 31)), "2022-12-31"), // Custom converter – upper‑case transformation
//         Arguments.of("SQL Timestamp", java.sql.Timestamp.valueOf(LocalDateTime.of(2022, 12, 31, 23, 59, 59, 999_000_000)), "2022-12-31T23:59:59.999"), // java.time.LocalDate
//         Arguments.of("Custom UpperCase Converter", "custom-object", "CUSTOM-OBJECT"), // java.time.LocalTime
//         Arguments.of("LocalDate", LocalDate.of(2021, 12, 31), "2021-12-31"), // ZonedDateTime with zone id
//         Arguments.of("LocalTime with millis", LocalTime.of(23, 59, 59, 987_000_000), "23:59:59.987"), // OffsetDateTime
//         Arguments.of("ZonedDateTime (Europe/Paris)", ZonedDateTime.of(2022, 3, 27, 2, 30, 0, 0, ZoneId.of("Europe/Paris")), "2022-03-27T02:30:00+01:00[Europe/Paris]"), // YearMonth
//         Arguments.of("OffsetDateTime (+05:30)", OffsetDateTime.of(2022, 6, 15, 12, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30)), "2022-06-15T12:00:00+05:30"), // Year
//         Arguments.of("YearMonth", YearMonth.of(2020, 2), "2020-02"), // MonthDay (leap day)
//         Arguments.of("Year", Year.of(1999), "1999"), // Calendar (UTC, epoch)
//         Arguments.of("MonthDay (leap day)", MonthDay.of(2, 29), "02-29"), // AtomicLong (epoch millis)
//         Arguments.of("Calendar (epoch UTC)", getUtcCalendarAtEpoch(), "1970-01-01T00:00:00.000Z"), // BigDecimal (scale > 3, rounded)
//         Arguments.of("AtomicLong (epoch millis)", new AtomicLong(1622548800123L), "2021-06-01T12:00:00.123Z"), // BigInteger
//         Arguments.of("BigDecimal (scale > 3)", new BigDecimal("12345.678901"), "12345.679"), // Far future LocalDateTime
//         Arguments.of("BigInteger", new BigInteger("9876543210"), "9876543210"), // Far past Date (negative epoch)
//         Arguments.of("Far future LocalDateTime (year 9999)", LocalDateTime.of(9999, 12, 31, 23, 59, 59, 999_000_000), "9999-12-31T23:59:59.999"), Arguments.of("Far past Date (1960)", new Date(-315619200000L), "1960-01-01T00:00:00.000Z"));
//     }

    /**
     * Helper to create a {@link Calendar} set to the epoch in UTC.
     */
//     private static Calendar getUtcCalendarAtEpoch() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(0L);
//         return cal;
//     }

    /**
     * Convert the supplied {@code source} object into a map containing a single
     * entry with the key {@link MapConversions#DATE}.  The conversion of the
     * source to a {@link String} is delegated to the provided {@code converter}.
     *
     * @param source    the object to be converted; may be {@code null}
     * @param converter the {@link Converter} used for the conversion; must not be {@code null}
     * @return a map with exactly one entry whose key is {@code MapConversions.DATE}
     */
//     public static Map<String, Object> toMap(Object source, Converter converter) {
//         // The map must always contain the DATE key.
//         Map<String, Object> result = new HashMap<>(1);
//         if (source == null) {
//             // Null source → null value (no conversion attempted)
//             result.put(MapConversions.DATE, null);
//         } else {
//             // Delegate conversion to the supplied Converter.
//             // Any exception (including NPE when converter is null) propagates.
//             String converted = converter.convert(source, String.class);
//             result.put(MapConversions.DATE, converted);
//         }
//         return result;
//     }

    /**
     * Helper method used by other conversion utilities.  It simply returns the
     * string representation of a {@link java.util.Date} (or {@code null} if the
     * date itself is {@code null}).  This method is retained for backward
     * compatibility but is no longer used by {@link #toMap(Object, Converter)}.
     *
     * @param date the date to convert; may be {@code null}
     * @return the ISO‑8601 string representation or {@code null}
     */
    public static String toString(java.util.Date date) {
        return date == null ? null : date.toInstant().toString();
    }

//     @Test
//     void toMap_ShouldReturnMapContainingDateString_ForNonNullDate() {
//         // GIVEN
//         Date now = new Date();
//         // WHEN
//         Map<String, Object> result = DateConversions.toMap(now, converter);
//         // THEN
//         assertNotNull(result, "Resulting map must not be null");
//         assertEquals(1, result.size(), "Map must contain exactly one entry");
//         assertTrue(result.containsKey(MapConversions.DATE), "Map must contain the DATE key");
//         // The value must be the String representation produced by the Converter.
//         String expected = converter.convert(now, String.class);
//         assertEquals(expected, result.get(MapConversions.DATE), "Map value should be the string conversion of the supplied Date");
//     }

//     @Test
//     void toMap_ShouldReturnMapWithNullValue_WhenSourceIsNull() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         Map<String, Object> result = DateConversions.toMap(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting map must not be null even when source is null");
//         assertEquals(1, result.size(), "Map must contain exactly one entry");
//         assertTrue(result.containsKey(MapConversions.DATE), "Map must contain the DATE key");
//         assertNull(result.get(MapConversions.DATE), "Value for DATE key must be null when source is null");
//     }

    /* --------------------------------------------------------------
     *  Successful conversions – the converter returns a non‑null string.
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("successfulConversionProvider")
//     void toMap_ShouldReturnMapWithConvertedString(String description, Object from, String converterResult) {
//         // arrange – program the mock to return the expected string for the given input
//         when(mockConverter.convert(eq(from), eq(String.class))).thenReturn(converterResult);
//         // act
//         Map<String, Object> result = DateConversions.toMap(from, mockConverter);
//         // assert – map contract
//         assertNotNull(result, "Resulting map must never be null");
//         assertEquals(1, result.size(), "Map must contain exactly one entry");
//         assertTrue(result.containsKey(MapConversions.DATE), "Map must contain the DATE key");
//         assertEquals(converterResult, result.get(MapConversions.DATE), "Map value must be the string supplied by the Converter");
//         // verify that the converter was called exactly once with the correct arguments
//         verify(mockConverter, times(1)).convert(eq(from), eq(String.class));
//     }

    /* --------------------------------------------------------------
     *  Exceptional cases – null converter, converter throwing, etc.
     * -------------------------------------------------------------- */
//     @Test
//     void toMap_ShouldPropagateNullPointerException_WhenConverterIsNull() {
//         Date date = new Date();
//         assertThrows(NullPointerException.class, () -> DateConversions.toMap(date, null), "A null Converter should cause a NPE (propagated from toString)");
//     }

//     @Test
//     void toMap_ShouldStoreNullValue_WhenConverterReturnsNull() {
//         Date epoch = new Date(0L);
//         when(mockConverter.convert(eq(epoch), eq(String.class))).thenReturn(null);
//         Map<String, Object> result = DateConversions.toMap(epoch, mockConverter);
//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertTrue(result.containsKey(MapConversions.DATE));
//         assertNull(result.get(MapConversions.DATE), "Converter returned null → map value must be null");
//     }

//     @Test
//     void toMap_ShouldPropagateRuntimeException_FromConverter() {
//         String trigger = "trigger";
//         when(mockConverter.convert(eq(trigger), eq(String.class))).thenThrow(new RuntimeException("converter failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> DateConversions.toMap(trigger, mockConverter), "Exceptions from the Converter must not be swallowed");
//         assertEquals("converter failure", ex.getMessage());
//     }

//     @Test
//     void toMap_ShouldPropagateIllegalArgumentException_ForUnsupportedSource() {
//         Object unsupported = new Object();
//         when(mockConverter.convert(eq(unsupported), eq(String.class))).thenThrow(new IllegalArgumentException("unsupported type"));
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DateConversions.toMap(unsupported, mockConverter));
//         assertEquals("unsupported type", ex.getMessage());
//     }
}