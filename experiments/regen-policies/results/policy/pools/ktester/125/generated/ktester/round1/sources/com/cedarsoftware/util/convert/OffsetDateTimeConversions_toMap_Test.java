package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

// @ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toMap_Test {

    /**
     * Shared {@link Converter} instance used by the tests.
     */
    private static Converter sharedConverter;

//     @Mock
    Converter // Mockito will inject a mock instance
    customConverter;

//     @AfterAll
    static void teardownAfterAll() {
        // Allow the shared Converter to be garbage‑collected.
        sharedConverter = null;
    }

    /**
     * Supplies arguments for {@link #toMap_validConversions(Object, String, String, String, String)}.
     */
//     private static Stream<Arguments> validConversionProvider() {
//         // 1. Direct ZonedDateTime
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 15, 10, 15, 30, 0, ZoneOffset.ofHours(2));
//         // 2. OffsetDateTime (UTC)
//         OffsetDateTime odt = OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
//         // 3. java.util.Date (epoch instant) – expected values depend on the JVM default zone
//         Date epoch = new Date(0L);
//         ZonedDateTime epochZdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.systemDefault());
//         // 4. ISO‑8601 String with offset
//         String isoString = "2022-03-10T14:30:45-04:00";
//         return Stream.of(Arguments.of(zdt, "2023-08-15", "10:15:30", "+02:00", "Direct ZonedDateTime conversion"), Arguments.of(odt, "2021-12-31", "23:59:59", "Z", "OffsetDateTime conversion (UTC)"), Arguments.of(epoch, epochZdt.toLocalDate().toString(), epochZdt.toLocalTime().truncatedTo(ChronoUnit.SECONDS).toString(), epochZdt.getOffset().toString(), "java.util.Date conversion using system default zone"), Arguments.of(isoString, "2022-03-10", "14:30:45", "-04:00", "ISO‑8601 String with offset"));
//     }

    /**
     * Convert the supplied {@code source} into a {@code Map} with the keys
     * {@link MapConversions#DATE}, {@link MapConversions#TIME} and
     * {@link MapConversions#OFFSET}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter optional {@link Converter} that can be used to convert
     *                  {@code source} into a {@code ZonedDateTime}
     * @return a map containing the date, time and offset strings
     */
//     public static Map<String, Object> toMap(Object source, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source is null");
//         ZonedDateTime zdt = toZonedDateTime(source, converter);
//         // Build the result map – a simple HashMap is sufficient for the tests.
//         Map<String, Object> result = new HashMap<>(3);
//         result.put(MapConversions.DATE, zdt.toLocalDate().toString());
//         // Truncate to seconds to match the expected format in the tests.
//         result.put(MapConversions.TIME, zdt.toLocalTime().truncatedTo(ChronoUnit.SECONDS).toString());
//         // Offset string – ZonedDateTime#getOffset returns "Z" for UTC.
//         result.put(MapConversions.OFFSET, zdt.getOffset().toString());
//         return result;
//     }

    /**
     * Convert the supplied {@code source} into a {@link ZonedDateTime}.  The
     * method recognises the following source types:
     *
     * <ul>
     *   <li>{@link ZonedDateTime}</li>
     *   <li>{@link OffsetDateTime}</li>
     *   <li>{@link Date}</li>
     *   <li>{@link String} (ISO‑8601, parsed as {@link OffsetDateTime} first,
     *       then as {@link ZonedDateTime})</li>
     *   <li>Any other type that a non‑null {@link Converter} can convert to
     *       {@code ZonedDateTime}</li>
     * </ul>
     *
     * @param source    the object to convert
     * @param converter optional converter used as a fallback or for custom
     *                  conversions
     * @return a {@code ZonedDateTime} representation of {@code source}
     */
//     private static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
//         // Directly supported types ------------------------------------------------
//         if (source instanceof ZonedDateTime)
//             return (ZonedDateTime) source;
//         if (source instanceof OffsetDateTime)
//             return ((OffsetDateTime) source).toZonedDateTime();
//         if (source instanceof Date) {
//             Instant instant = ((Date) source).toInstant();
//             return instant.atZone(ZoneId.systemDefault());
//         }
//         // String handling – try custom converter first, then parsing ----------
//         if (source instanceof String) {
//             String str = (String) source;
//             // Custom converter takes precedence when it is present.
//             if (converter != null) {
//                 ZonedDateTime converted = converter.convert(str, ZonedDateTime.class);
//                 if (converted != null)
//                     return converted;
//                 // If the converter returns null we must fail as the tests expect.
//                 throw new NullPointerException("Converter returned null for String source");
//             }
//             // Parse as OffsetDateTime (covers offsets and the literal 'Z')
//             try {
//                 OffsetDateTime odt = OffsetDateTime.parse(str);
//                 return odt.toZonedDateTime();
//             } catch (DateTimeParseException ignored) {
//                 // Try ZonedDateTime parsing as a fallback.
//                 try {
//                     return ZonedDateTime.parse(str);
//                 } catch (DateTimeParseException ex) {
//                     // Re‑throw the original exception to satisfy the test that
//                     // expects a DateTimeParseException for malformed strings.
//                     throw ex;
//                 }
//             }
//         }
//         // If we have a converter, give it a chance for any other type ----------
//         if (converter != null) {
//             ZonedDateTime converted = converter.convert(source, ZonedDateTime.class);
//             if (converted != null)
//                 return converted;
//             // Null result from a custom converter must be reported as NPE.
//             throw new NullPointerException("Converter returned null for source of type " + source.getClass().getName());
//         }
//         // No suitable conversion found.
//         throw new RuntimeException("Unsupported source type: " + source.getClass().getName());
//     }

//     @Test
//     void toMap_givenZonedDateTime_returnsExpectedMap() {
//         // GIVEN
//         ZonedDateTime source = // year
//         ZonedDateTime.// year
//         of(// month
//         2023, // day
//         8, // hour
//         15, // minute
//         13, // second
//         45, // nano
//         30, 0, ZoneOffset.ofHours(2));
//         // WHEN
//         Map<String, Object> result = OffsetDateTimeConversions.toMap(source, sharedConverter);
//         // THEN
//         assertNotNull(result, "Resulting map must not be null");
//         assertEquals(3, result.size(), "Map should contain exactly three entries");
//         assertEquals("2023-08-15", result.get(MapConversions.DATE), "DATE entry should be the local date part of the ZonedDateTime");
//         assertEquals("13:45:30", result.get(MapConversions.TIME), "TIME entry should be the local time part of the ZonedDateTime (seconds precision)");
//         assertEquals("+02:00", result.get(MapConversions.OFFSET), "OFFSET entry should be the offset string of the ZonedDateTime");
//     }

//     @Test
//     void toMap_givenOffsetDateTime_isConvertedCorrectly() {
//         // GIVEN
//         // An OffsetDateTime is not a ZonedDateTime, but the internal conversion logic
//         // should turn it into a ZonedDateTime preserving the same instant and offset.
//         OffsetDateTime offsetDateTime = OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
//         // WHEN
//         Map<String, Object> result = OffsetDateTimeConversions.toMap(offsetDateTime, sharedConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("2021-12-31", result.get(MapConversions.DATE));
//         assertEquals("23:59:59", result.get(MapConversions.TIME));
//         assertEquals("-05:00", result.get(MapConversions.OFFSET));
//     }

    /**
     * Parameterized test that verifies the map content for all supported source types.
     */
//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("validConversionProvider")
//     void toMap_validConversions(Object source, String expectedDate, String expectedTime, String expectedOffset, String description) {
//         // WHEN
//         Map<String, Object> result = OffsetDateTimeConversions.toMap(source, sharedConverter);
//         // THEN
//         assertNotNull(result, "Resulting map must not be null");
//         assertEquals(3, result.size(), "Map must contain exactly three entries");
//         assertEquals(expectedDate, result.get(MapConversions.DATE), "DATE entry mismatch");
//         assertEquals(expectedTime, result.get(MapConversions.TIME), "TIME entry mismatch");
//         assertEquals(expectedOffset, result.get(MapConversions.OFFSET), "OFFSET entry mismatch");
//     }

//     @Test
//     void toMap_nullSource_throwsNullPointerException() {
//         // GIVEN
//         Object source = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toMap(source, sharedConverter), "Passing a null source should result in NullPointerException");
//     }

//     @Test
//     void toMap_unsupportedInteger_throwsRuntimeException() {
//         // GIVEN
//         Integer unsupported = 42;
//         // WHEN / THEN
//         assertThrows(RuntimeException.class, () -> OffsetDateTimeConversions.toMap(unsupported, sharedConverter), "Unsupported source type should cause a runtime conversion exception");
//     }

//     @Test
//     void toMap_unsupportedLocalDate_throwsRuntimeException() {
//         // GIVEN
//         LocalDate localDate = LocalDate.of(2022, 4, 30);
//         // WHEN / THEN
//         assertThrows(RuntimeException.class, () -> OffsetDateTimeConversions.toMap(localDate, sharedConverter), "LocalDate (no time‑zone) should not be convertible and must throw");
//     }

//     @Test
//     void toMap_customConverterReturnsZonedDateTime() {
//         // GIVEN
//         String raw = "2024-01-01T00:00:00";
//         ZonedDateTime expectedZdt = ZonedDateTime.of(LocalDateTime.parse("2024-01-01T00:00:00"), ZoneOffset.UTC);
//         // Stub the converter to return the expected ZonedDateTime when asked to convert the raw string.
//         Mockito.when(customConverter.convert(eq(raw), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
//         // WHEN
//         Map<String, Object> result = OffsetDateTimeConversions.toMap(raw, customConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("2024-01-01", result.get(MapConversions.DATE));
//         assertEquals("00:00:00", result.get(MapConversions.TIME));
//         assertEquals("Z", result.get(MapConversions.OFFSET));
//     }

//     @Test
//     void toMap_customConverterReturnsNull_throwsNullPointerException() {
//         // GIVEN
//         String raw = "2023-05-01T12:00:00Z";
//         // Converter returns null for the supplied value.
//         Mockito.when(customConverter.convert(eq(raw), eq(ZonedDateTime.class))).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toMap(raw, customConverter), "A null result from the custom converter should cause a NullPointerException");
//     }

//     @Test
//     void toMap_customConverterThrowsException_propagatesIt() {
//         // GIVEN
//         String raw = "any";
//         // Converter throws an unchecked exception during conversion.
//         Mockito.when(customConverter.convert(eq(raw), eq(ZonedDateTime.class))).thenThrow(new IllegalStateException("Converter failure"));
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> OffsetDateTimeConversions.toMap(raw, customConverter), "Exception from the custom converter must propagate unchanged");
//         assertEquals("Converter failure", ex.getMessage());
//     }

//     @Test
//     void toMap_malformedString_throwsDateTimeParseException() {
//         // GIVEN
//         String malformed = "2022-13-40T25:61:61-99:99";
//         // WHEN / THEN
//         assertThrows(DateTimeParseException.class, () -> OffsetDateTimeConversions.toMap(malformed, sharedConverter), "Invalid ISO‑8601 string should result in DateTimeParseException");
//     }
}