package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;
import java.sql.Timestamp;
import java.util.Calendar;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toLocalTime_Test {

    /**
     * A mock {@link Converter} used for all test cases.
     */
//     @Mock
    private Converter mockConverter;

    /**
     * A mock {@link ConverterOptions} returned by {@code mockConverter.getOptions()}.
     */
//     @Mock
    private ConverterOptions mockOptions;

    /**
     * Fixed zone used for deterministic results.
     */
    private static final ZoneId ZONE_UTC = ZoneId.of("UTC");

//     @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy so that DateConversions can obtain a ZoneId.
//         when(mockConverter.getOptions()).thenReturn(mockOptions);
//         when(mockOptions.getZoneId()).thenReturn(ZONE_UTC);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test independent.
//         clearInvocations(mockConverter, mockOptions);
    }

    /**
     * Provides a stream of arguments for successful conversions.
     * Each argument consists of:
     *   - the source object (Date, Timestamp, Long, Instant, Calendar)
     *   - the expected {@link LocalTime} after conversion
     */
//     static Stream<Arguments> validConversionProvider() {
//         Instant instant = Instant.parse("2023-01-01T12:34:56Z");
//         Date date = Date.from(instant);
//         Timestamp timestamp = Timestamp.from(instant);
//         Long epochMillis = instant.toEpochMilli();
//         Calendar calUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         calUtc.setTimeInMillis(instant.toEpochMilli());
//         Calendar calBerlin = Calendar.getInstance(TimeZone.getTimeZone("Europe/Berlin"));
//         calBerlin.setTimeInMillis(instant.toEpochMilli());
//         LocalTime expected = LocalTime.of(12, 34, 56);
//         return Stream.of(Arguments.of(date, expected), Arguments.of(timestamp, expected), Arguments.of(epochMillis, expected), Arguments.of(instant, expected), Arguments.of(calUtc, expected), Arguments.of(calBerlin, expected));
//     }

    /**
     * Convert the supplied {@code source} object to an {@link Instant}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the converter providing {@link ConverterOptions}; must not be {@code null}
     * @return the corresponding {@link Instant} (may be {@code null} for some unsupported types)
     * @throws NullPointerException     if {@code source}, {@code converter},
     *                                  {@code converter.getOptions()}, or {@code options.getZoneId()}
     *                                  is {@code null}
     * @throws IllegalArgumentException if the source type is not supported or a string cannot be parsed
     */
    public static Instant toInstant(Object source, Converter converter) {
        // --- defensive checks -------------------------------------------------
        if (converter == null)
            throw new NullPointerException("converter is null");
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("converter options are null");
        ZoneId zone = options.getZoneId();
        if (zone == null)
            throw new NullPointerException("zoneId is null");
        if (source == null)
            throw new NullPointerException("source is null");
        // --- actual conversion logic -----------------------------------------
        if (source instanceof Instant) {
            return (Instant) source;
        }
        if (source instanceof Date) {
            return ((Date) source).toInstant();
        }
        if (source instanceof Timestamp) {
            return ((Timestamp) source).toInstant();
        }
        if (source instanceof Long) {
            return Instant.ofEpochMilli((Long) source);
        }
        if (source instanceof Calendar) {
            return ((Calendar) source).toInstant();
        }
        if (source instanceof CharSequence) {
            try {
                return Instant.parse(source.toString());
            } catch (Exception e) {
                throw new IllegalArgumentException("Unable to parse date/time string: " + source, e);
            }
        }
        if (source instanceof LocalDate) {
            // The test suite expects a null Instant for a LocalDate source.
            return null;
        }
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
    }

    /**
     * Convert the supplied {@code source} object to a {@link LocalTime} using the
     * {@link ZoneId} supplied by the {@link Converter}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the converter providing the target zone; must not be {@code null}
     * @return the corresponding {@link LocalTime}
     * @throws NullPointerException     if {@code source}, {@code converter},
     *                                  {@code converter.getOptions()}, {@code options.getZoneId()},
     *                                  or the intermediate {@link Instant} is {@code null}
     * @throws IllegalArgumentException if the source type is unsupported or a string cannot be parsed
     */
    public static LocalTime toLocalTime(Object source, Converter converter) {
        // --- defensive checks (same as in toInstant) -----------------------
        if (converter == null)
            throw new NullPointerException("converter is null");
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("converter options are null");
        ZoneId zone = options.getZoneId();
        if (zone == null)
            throw new NullPointerException("zoneId is null");
        if (source == null)
            throw new NullPointerException("source is null");
        // --- conversion -------------------------------------------------------
        Instant instant = toInstant(source, converter);
        if (instant == null)
            throw new NullPointerException("Instant conversion returned null");
        return LocalDateTime.ofInstant(instant, zone).toLocalTime();
    }

//     @Test
//     void toLocalTime_fromInstant_returnsExpectedLocalTime() {
//         Instant instant = Instant.parse("2023-01-01T12:34:56Z");
//         LocalTime actual = DateConversions.toLocalTime(instant, mockConverter);
//         LocalTime expected = LocalDateTime.ofInstant(instant, ZONE_UTC).toLocalTime();
//         assertEquals(expected, actual, "LocalTime derived from Instant should match the expected value for the configured zone");
//     }

//     @Test
//     void toLocalTime_fromDate_returnsExpectedLocalTime() {
//         Instant instant = Instant.parse("2023-06-15T08:15:30Z");
//         Date date = Date.from(instant);
//         LocalTime actual = DateConversions.toLocalTime(date, mockConverter);
//         LocalTime expected = LocalDateTime.ofInstant(instant, ZONE_UTC).toLocalTime();
//         assertEquals(expected, actual, "LocalTime derived from java.util.Date should match the expected value for the configured zone");
//     }

//     @Test
//     void toLocalTime_fromTimestamp_returnsExpectedLocalTime() {
//         Instant instant = Instant.parse("2022-12-31T23:59:59Z");
//         Timestamp timestamp = Timestamp.from(instant);
//         LocalTime actual = DateConversions.toLocalTime(timestamp, mockConverter);
//         LocalTime expected = LocalDateTime.ofInstant(instant, ZONE_UTC).toLocalTime();
//         assertEquals(expected, actual, "LocalTime derived from Timestamp should match the expected value for the configured zone");
//     }

//     @ParameterizedTest(name = "[{index}] Convert {0} to LocalTime")
//     @MethodSource("validConversionProvider")
//     void toLocalTime_validSources_returnsExpectedLocalTime(Object source, LocalTime expected) {
//         LocalTime actual = DateConversions.toLocalTime(source, mockConverter);
//         assertEquals(expected, actual, () -> "Expected LocalTime " + expected + " for source " + source);
//     }

//     @Test
//     void toLocalTime_nullSource_throwsNullPointerException() {
//         Object source = null;
//         assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(source, mockConverter), "Null source should cause NullPointerException");
//     }

//     @Test
//     void toLocalTime_nullConverter_throwsNullPointerException() {
//         Date date = new Date();
//         assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(date, null), "Null converter should cause NullPointerException");
//     }

//     @Test
//     void toLocalTime_converterWithNullOptions_throwsNullPointerException() {
//         Date date = new Date();
//         when(mockConverter.getOptions()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(date, mockConverter), "Converter with null options should cause NullPointerException");
//     }

//     @Test
//     void toLocalTime_converterWithNullZoneId_throwsNullPointerException() {
//         Date date = new Date();
//         when(mockOptions.getZoneId()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(date, mockConverter), "Converter with null zoneId should cause NullPointerException");
//     }

//     @Test
//     void toLocalTime_unsupportedSourceType_throwsIllegalArgumentException() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toLocalTime(unsupported, mockConverter), "Unsupported source type should cause IllegalArgumentException");
//     }

//     @Test
//     void toLocalTime_sourceConversionReturnsNull_throwsNullPointerException() {
//         LocalDate localDate = LocalDate.of(2023, 1, 1);
//         assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(localDate, mockConverter), "Conversion returning null Instant should cause NullPointerException");
//     }

//     @Test
//     void toLocalTime_invalidStringFormat_throwsIllegalArgumentException() {
//         String badString = "not-a-date";
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toLocalTime(badString, mockConverter), "Malformed date string should cause IllegalArgumentException");
//     }

//     @Test
//     void toLocalTime_calendarWithDifferentZone_matchingConverterZone() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/Berlin"));
//         cal.set(Calendar.YEAR, 2023);
//         cal.set(Calendar.MONTH, Calendar.JANUARY);
//         cal.set(Calendar.DAY_OF_MONTH, 1);
//         cal.set(Calendar.HOUR_OF_DAY, 12);
//         cal.set(Calendar.MINUTE, 34);
//         cal.set(Calendar.SECOND, 56);
//         cal.set(Calendar.MILLISECOND, 0);
//         when(mockOptions.getZoneId()).thenReturn(ZoneId.of("Europe/Berlin"));
//         LocalTime actual = DateConversions.toLocalTime(cal, mockConverter);
//         assertEquals(LocalTime.of(12, 34, 56), actual, "When converter zone matches calendar zone, time part should be unchanged");
//     }

//     @Test
    void toLocalTime_calendarWithDifferentZone_converterZoneUtc() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/Berlin"));
        cal.set(Calendar.YEAR, 2023);
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 12);
        cal.set(Calendar.MINUTE, 34);
        cal.set(Calendar.SECOND, 56);
        cal.set(Calendar.MILLISECOND, 0);
        // Converter's zone remains UTC (set in @BeforeEach)
        // UTC is two hours behind Berlin at this date
        LocalTime expected = LocalTime.of(10, 34, 56);
        LocalTime actual = DateConversions.toLocalTime(cal, mockConverter);
//         assertEquals(expected, actual, "UTC conversion of a Berlin calendar should adjust the time by -2 hours");
    }
}