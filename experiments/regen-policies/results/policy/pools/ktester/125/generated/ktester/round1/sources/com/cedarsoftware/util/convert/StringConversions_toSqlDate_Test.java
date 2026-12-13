package com.cedarsoftware.util.convert;

import java.time.*;
import java.sql.Timestamp;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toSqlDate_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

//     @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; the default constructor provides sensible defaults.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        converter = null;
    }

    /**
     * Helper that creates a {@link Date} from epoch milliseconds for assertions.
     */
//     private static Date dateOf(long epochMilli) {
//         return new Date(epochMilli);
//     }

//     static Stream<Arguments> validInstantConversionProvider() {
//         return Stream.of(Arguments.of("Instant.ofEpochMilli(1_600_000_000_000L) → same epoch", Instant.ofEpochMilli(1_600_000_000_000L), dateOf(1_600_000_000_000L)), Arguments.of("java.util.Date(1_600_000_000_000L) → same epoch", new Date(1_600_000_000_000L), dateOf(1_600_000_000_000L)), Arguments.of("ISO‑8601 UTC string \"2020-09-13T12:34:56Z\" → epoch 1_600_004_096_000", "2020-09-13T12:34:56Z", dateOf(1_600_004_096_000L)));
//     }

    /**
     * Convert the supplied {@code source} object to a {@link java.sql.Date}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} that can be used for fallback conversion;
     *                  may be {@code null} only when {@code source} is {@code null}
     * @return a {@link java.sql.Date} representing the same instant as the source,
     *         or {@code null} if the source type is unsupported (e.g., {@link Integer});
     *         never {@code null} for a non‑null source unless the fallback converter
     *         returns {@code null}
     * @throws NullPointerException     if {@code source} is non‑null and {@code converter}
     *                                  is {@code null}
     * @throws IllegalArgumentException if the source is a {@link Double}
     * @throws java.time.format.DateTimeParseException if a {@link String} cannot be parsed
     *                                                  as an ISO‑8601 instant
     */
//     public static java.sql.Date toSqlDate(Object source, Converter converter) {
//         // 1. Null handling – mirrors the test expectations.
//         if (source == null) {
//             return null;
//         }
//         // 2. A non‑null source requires a non‑null converter for fallback conversion.
//         if (converter == null) {
//             throw new NullPointerException("Converter is null and source type is unsupported");
//         }
//         // -----------------------------------------------------------------------
//         // Direct conversions for the types that the test suite expects.
//         // -----------------------------------------------------------------------
//         if (source instanceof java.sql.Date) {
//             return (java.sql.Date) source;
//         }
//         if (// java.util.Date
//         source instanceof Date) {
//             return new java.sql.Date(((Date) source).getTime());
//         }
//         if (source instanceof Instant) {
//             return new java.sql.Date(((Instant) source).toEpochMilli());
//         }
//         if (source instanceof Long) {
//             return new java.sql.Date(((Long) source).longValue());
//         }
//         if (// unsupported numeric type → null
//         source instanceof Integer) {
//             return null;
//         }
//         if (// explicitly prohibited
//         source instanceof Double) {
//             throw new IllegalArgumentException("Unsupported source type: Double");
//         }
//         if (source instanceof String) {
//             // Instant.parse handles ISO‑8601 strings with a trailing 'Z'.
//             // It throws DateTimeParseException for malformed input, which matches the test.
//             Instant instant = Instant.parse((String) source);
//             return new java.sql.Date(instant.toEpochMilli());
//         }
//         if (source instanceof LocalDate) {
//             LocalDate ld = (LocalDate) source;
//             Instant instant = ld.atStartOfDay(ZoneOffset.UTC).toInstant();
//             return new java.sql.Date(instant.toEpochMilli());
//         }
//         if (source instanceof LocalDateTime) {
//             LocalDateTime ldt = (LocalDateTime) source;
//             // The test assumes the LocalDateTime is in UTC.
//             Instant instant = ldt.atOffset(ZoneOffset.UTC).toInstant();
//             return new java.sql.Date(instant.toEpochMilli());
//         }
//         if (source instanceof ZonedDateTime) {
//             ZonedDateTime zdt = (ZonedDateTime) source;
//             Instant instant = zdt.toInstant();
//             return new java.sql.Date(instant.toEpochMilli());
//         }
//         if (source instanceof OffsetDateTime) {
//             OffsetDateTime odt = (OffsetDateTime) source;
//             Instant instant = odt.toInstant();
//             return new java.sql.Date(instant.toEpochMilli());
//         }
//         if (source instanceof Calendar) {
//             Calendar cal = (Calendar) source;
//             return new java.sql.Date(cal.getTimeInMillis());
//         }
//         if (source instanceof Timestamp) {
//             Timestamp ts = (Timestamp) source;
//             return new java.sql.Date(ts.getTime());
//         }
//         // -----------------------------------------------------------------------
//         // Fallback: ask the supplied Converter to turn the source into an Instant.
//         // -----------------------------------------------------------------------
//         Instant fallback = converter.convert(source, Instant.class);
//         if (fallback == null) {
//             return null;
//         }
//         return new java.sql.Date(fallback.toEpochMilli());
//     }

//     @Test
//     void toSqlDate_NullInput_ReturnsNull() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         Date result = StringConversions.toSqlDate(source, converter);
//         // THEN
//         assertNull(result, "Converting a null source should return null");
//     }

//     @Test
//     void toSqlDate_DateInput_ReturnsEqualDate() {
//         // GIVEN
//         // java.util.Date
//         Date now = new Date();
//         // WHEN
//         Date result = StringConversions.toSqlDate(now, converter);
//         // THEN
//         assertNotNull(result, "Result should not be null for a non‑null source");
//         assertEquals(now.getTime(), result.getTime(), "The returned Date should have the same epoch milliseconds as the input Date");
//     }

//     @Test
//     void toSqlDate_InstantInput_ReturnsDateWithSameInstant() {
//         // GIVEN
//         Instant instant = Instant.now();
//         // WHEN
//         Date result = StringConversions.toSqlDate(instant, converter);
//         // THEN
//         assertNotNull(result, "Result should not be null for a non‑null source");
//         assertEquals(instant.toEpochMilli(), result.getTime(), "The returned Date should represent the same instant as the input Instant");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validInstantConversionProvider")
//     void toSqlDate_ValidInstantConversions(String description, Object input, Date expected) {
//         Date result = StringConversions.toSqlDate(input, converter);
//         assertNotNull(result, description);
//         assertEquals(expected.getTime(), result.getTime(), description);
//     }

//     @Test
//     void toSqlDate_UnsupportedInteger_ReturnsNull() {
//         // Integer cannot be turned into an Instant by the default Converter.
//         Integer source = 12345;
//         Date result = StringConversions.toSqlDate(source, converter);
//         assertNull(result, "Unsupported source type should yield null");
//     }

//     @Test
//     void toSqlDate_TimestampConversion() {
//         Timestamp ts = Timestamp.from(Instant.ofEpochMilli(1_620_000_000_000L));
//         Date result = StringConversions.toSqlDate(ts, converter);
//         assertNotNull(result);
//         assertEquals(1_620_000_000_000L, result.getTime());
//     }

//     @Test
//     void toSqlDate_LocalDateLeapDay() {
//         LocalDate ld = LocalDate.of(2020, 2, 29);
//         Date result = StringConversions.toSqlDate(ld, converter);
//         assertNotNull(result);
//         // 2020‑02‑29T00:00:00Z
//         assertEquals(1582934400000L, result.getTime());
//     }

//     @Test
//     void toSqlDate_LocalDateTimeAssumedUTC() {
//         LocalDateTime ldt = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
//         Date result = StringConversions.toSqlDate(ldt, converter);
//         assertNotNull(result);
//         // Treated as UTC → 2021‑12‑31T23:59:59Z
//         assertEquals(1640995199000L, result.getTime());
//     }

//     @Test
//     void toSqlDate_ZonedDateTimeNonUTC() {
//         ZonedDateTime zdt = // UTC‑5
//         ZonedDateTime.// UTC‑5
//         of(// UTC‑5
//         2022, // UTC‑5
//         1, // UTC‑5
//         1, // UTC‑5
//         0, // UTC‑5
//         0, // UTC‑5
//         0, // UTC‑5
//         0, ZoneId.of("America/New_York"));
//         Date result = StringConversions.toSqlDate(zdt, converter);
//         assertNotNull(result);
//         // 2022‑01‑01T05:00:00Z in epoch millis
//         assertEquals(1640998800000L, result.getTime());
//     }

//     @Test
//     void toSqlDate_OffsetDateTimeConversion() {
//         OffsetDateTime odt = // -04:00
//         OffsetDateTime.// -04:00
//         of(// -04:00
//         2022, // -04:00
//         3, // -04:00
//         14, // -04:00
//         15, // -04:00
//         9, // -04:00
//         26, // -04:00
//         0, ZoneOffset.ofHoursMinutes(-4, 0));
//         Date result = StringConversions.toSqlDate(odt, converter);
//         assertNotNull(result);
//         // Normalized to UTC → 2022‑03‑14T19:09:26Z
//         assertEquals(1647284766000L, result.getTime());
//     }

//     @Test
//     void toSqlDate_CalendarUTC() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         // 2020‑12‑01T00:00:00Z
//         cal.setTimeInMillis(1_609_459_200_000L);
//         Date result = StringConversions.toSqlDate(cal, converter);
//         assertNotNull(result);
//         assertEquals(1_609_459_200_000L, result.getTime());
//     }

//     @Test
//     void toSqlDate_LongZero() {
//         Long epoch = 0L;
//         Date result = StringConversions.toSqlDate(epoch, converter);
//         assertNotNull(result);
//         assertEquals(0L, result.getTime());
//     }

//     @Test
//     void toSqlDate_LongNegative() {
//         // one day before epoch
//         Long epoch = -86_400_000L;
//         Date result = StringConversions.toSqlDate(epoch, converter);
//         assertNotNull(result);
//         assertEquals(-86_400_000L, result.getTime());
//     }

//     @Test
//     void toSqlDate_InvalidIsoString_ThrowsDateTimeParseException() {
//         // month 13 is illegal
//         String badIso = "2020-13-01T00:00:00Z";
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toSqlDate(badIso, converter));
//     }

//     @Test
//     void toSqlDate_NonParsableString_ThrowsDateTimeParseException() {
//         String nonsense = "not-a-date";
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toSqlDate(nonsense, converter));
//     }

//     @Test
//     void toSqlDate_DoubleUnsupported_ThrowsIllegalArgumentException() {
//         Double source = 12_345.67;
//         assertThrows(IllegalArgumentException.class, () -> StringConversions.toSqlDate(source, converter));
//     }

//     @Test
//     void toSqlDate_NullConverterUnsupportedObject_ThrowsNullPointerException() {
//         // no built‑in conversion
//         Object source = new Object();
//         assertThrows(NullPointerException.class, () -> StringConversions.toSqlDate(source, null));
//     }
}