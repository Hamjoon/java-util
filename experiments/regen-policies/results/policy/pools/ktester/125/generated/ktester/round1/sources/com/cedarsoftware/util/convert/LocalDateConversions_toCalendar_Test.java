package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.sql.Timestamp;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class LocalDateConversions_toCalendar_Test {

//     @Mock
    private Converter mockConverter;

//     @Mock
    private ConverterOptions mockOptions;

    private static final TimeZone TEST_TIME_ZONE = TimeZone.getTimeZone("UTC");

    private static final TimeZone DEFAULT_TIME_ZONE = TimeZone.getTimeZone("UTC");

//     @BeforeEach
    void setupBeforeEach() {
        // Default stubbing – each test can override the returned TimeZone.
//         when(mockConverter.getOptions()).thenReturn(mockOptions);
//         when(mockOptions.getTimeZone()).thenReturn(DEFAULT_TIME_ZONE);
    }

    /**
     * Provides a stream of arguments covering all “Valid conversions” cases.
     *
     * Each argument consists of:
     * <ul>
     *   <li>source object (LocalDate, LocalDateTime, Date, Timestamp, ZonedDateTime)</li>
     *   <li>the time‑zone ID that the mock {@link ConverterOptions} should return</li>
     *   <li>the expected epoch‑millisecond value of the resulting Calendar</li>
     *   <li>a short description (used only for readability in the test name)</li>
     * </ul>
     */
//     private static Stream<Arguments> validConversionProvider() {
//         // 1. LocalDate → start of day in converter's zone (UTC)
//         LocalDate ld = LocalDate.of(2023, 3, 15);
//         ZonedDateTime zdtFromLd = ld.atStartOfDay(ZoneId.of("UTC"));
//         long epochLd = zdtFromLd.toInstant().toEpochMilli();
//         // 2. LocalDateTime with America/New_York zone
//         LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 30, 45);
//         ZonedDateTime zdtFromLdt = ldt.atZone(ZoneId.of("America/New_York"));
//         long epochLdt = zdtFromLdt.toInstant().toEpochMilli();
//         // 3. java.util.Date (UTC)
//         Instant instantDate = Instant.parse("2023-03-15T08:00:00Z");
//         Date date = Date.from(instantDate);
//         long epochDate = instantDate.toEpochMilli();
//         // 4. java.sql.Timestamp with Asia/Tokyo zone
//         Timestamp ts = Timestamp.valueOf("2023-03-15 14:45:30");
//         ZonedDateTime zdtFromTs = ts.toLocalDateTime().atZone(ZoneId.of("Asia/Tokyo"));
//         long epochTs = zdtFromTs.toInstant().toEpochMilli();
//         // 5. ZonedDateTime source already in Europe/Paris
//         ZonedDateTime sourceZdt = ZonedDateTime.of(2023, 3, 15, 9, 0, 0, 0, ZoneId.of("Europe/Paris"));
//         long epochZdt = sourceZdt.toInstant().toEpochMilli();
//         return Stream.of(Arguments.of(ld, "UTC", epochLd, "LocalDate → start of day in UTC"), Arguments.of(ldt, "America/New_York", epochLdt, "LocalDateTime interpreted in America/New_York"), Arguments.of(date, "UTC", epochDate, "java.util.Date transferred unchanged (UTC)"), Arguments.of(ts, "Asia/Tokyo", epochTs, "Timestamp interpreted in Asia/Tokyo"), Arguments.of(sourceZdt, "Europe/Paris", epochZdt, "ZonedDateTime preserved with Europe/Paris zone"));
//     }

    /**
     * Convert a supported date‑time object to a {@link Calendar} that uses the
     * time‑zone configured in the supplied {@link Converter}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the {@link Converter} providing conversion options; must not be {@code null}
     * @return a {@link Calendar} representing the same instant as {@code source}
     * @throws NullPointerException     if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException if {@code source} is of an unsupported type
     */
    public static Calendar toCalendar(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        // Convert the source to a ZonedDateTime using the converter's time‑zone
        ZonedDateTime zdt = toZonedDateTime(source, converter);
        // Build the Calendar in the converter's time‑zone and set the instant
        TimeZone tz = converter.getOptions().getTimeZone();
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(zdt.toInstant().toEpochMilli());
        return cal;
    }

    /**
     * Convert a supported source object to a {@link ZonedDateTime}.  The conversion
     * uses the time‑zone supplied by the {@link ConverterOptions} of the given
     * {@link Converter}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the {@link Converter} providing conversion options; must not be {@code null}
     * @return a {@link ZonedDateTime} representing the same instant as {@code source}
     */
    static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        Objects.requireNonNull(source, "source is null");
        Objects.requireNonNull(converter, "converter is null");
        ZoneId zone = converter.getOptions().getTimeZone().toZoneId();
        if (source instanceof ZonedDateTime zdt) {
            // Already a ZonedDateTime – keep it as‑is
            return zdt;
        }
        if (source instanceof LocalDate ld) {
            // Start of day in the converter's zone
            return ld.atStartOfDay(zone);
        }
        if (source instanceof LocalDateTime ldt) {
            // Interpret the LocalDateTime in the converter's zone
            return ldt.atZone(zone);
        }
        if (source instanceof Date date) {
            // Date (and Timestamp) represent an instant in UTC; map it to the desired zone
            return date.toInstant().atZone(zone);
        }
        if (source instanceof Timestamp ts) {
            // Timestamp is a subclass of Date, but we treat it explicitly for clarity
            return ts.toInstant().atZone(zone);
        }
        // If we reach here the type is unsupported
        throw new IllegalArgumentException("Unsupported source type for toZonedDateTime: " + source.getClass());
    }

//     @Test
//     void toCalendar_givenZonedDateTime_returnsCalendarWithSameInstantAndConfiguredTimeZone() {
//         // GIVEN
//         ZonedDateTime source = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000, ZoneId.of("America/New_York"));
//         // WHEN
//         Calendar result = LocalDateConversions.toCalendar(source, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting Calendar should not be null");
//         assertEquals(DEFAULT_TIME_ZONE, result.getTimeZone(), "Calendar should use the time‑zone supplied by ConverterOptions");
//         assertEquals(source.toInstant().toEpochMilli(), result.getTimeInMillis(), "Calendar epoch milli should match the source ZonedDateTime instant");
//     }

//     @Test
//     void toCalendar_givenDate_returnsCalendarWithSameInstantAndConfiguredTimeZone() {
//         // GIVEN
//         long epochMilli = Instant.parse("2022-12-01T08:15:30.250Z").toEpochMilli();
//         Date source = new Date(epochMilli);
//         // WHEN
//         Calendar result = LocalDateConversions.toCalendar(source, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting Calendar should not be null");
//         assertEquals(DEFAULT_TIME_ZONE, result.getTimeZone(), "Calendar should use the time‑zone supplied by ConverterOptions");
//         assertEquals(epochMilli, result.getTimeInMillis(), "Calendar epoch milli should match the source Date instant");
//     }

//     @Test
//     void toCalendar_givenLocalDateTime_assumesConverterTimeZone() {
//         // GIVEN
//         LocalDateTime ldt = LocalDateTime.of(2021, 3, 10, 14, 20, 5, 500_000_000);
//         ZonedDateTime expected = ldt.atZone(DEFAULT_TIME_ZONE.toZoneId());
//         // WHEN
//         Calendar result = LocalDateConversions.toCalendar(ldt, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting Calendar should not be null");
//         assertEquals(DEFAULT_TIME_ZONE, result.getTimeZone(), "Calendar should use the time‑zone supplied by ConverterOptions");
//         assertEquals(expected.toInstant().toEpochMilli(), result.getTimeInMillis(), "Calendar epoch milli should reflect LocalDateTime interpreted in the converter's time‑zone");
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("validConversionProvider")
//     void toCalendar_validConversions(Object source, String zoneId, long expectedEpochMilli, String _description) {
//         // GIVEN – configure the mock converter to return the required zone
//         TimeZone tz = TimeZone.getTimeZone(zoneId);
//         when(mockOptions.getTimeZone()).thenReturn(tz);
//         // WHEN
//         Calendar result = LocalDateConversions.toCalendar(source, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting Calendar should not be null");
//         assertEquals(tz, result.getTimeZone(), "Calendar must use the time‑zone supplied by ConverterOptions");
//         assertEquals(expectedEpochMilli, result.getTimeInMillis(), "Calendar epoch milli does not match expected value for source: " + source);
//     }

//     @Test
//     void toCalendar_nullSource_throwsNullPointerException() {
//         // GIVEN
//         Object source = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> LocalDateConversions.toCalendar(source, mockConverter), "Passing a null source should result in NullPointerException");
//     }

//     @Test
//     void toCalendar_nullConverter_throwsNullPointerException() {
//         // GIVEN
//         LocalDate source = LocalDate.of(2023, 3, 15);
//         Converter nullConverter = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> LocalDateConversions.toCalendar(source, nullConverter), "Passing a null Converter should result in NullPointerException");
//     }
}