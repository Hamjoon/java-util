package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toOffsetDateTime_Test {

    /**
     * Shared {@link Converter} used by all test cases.
     */
    private static Converter converter;

    /**
     * Fixed zone used for deterministic results.
     */
    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");

//     @BeforeAll
    static void setupBeforeAll() {
        // Create a mock Converter whose options return the deterministic TEST_ZONE.
//         converter = Mockito.mock(Converter.class);
//         ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
//         Mockito.when(converter.getOptions()).thenReturn(mockOptions);
//         Mockito.when(mockOptions.getZoneId()).thenReturn(TEST_ZONE);
    }

    /**
     * Convert a source object to an {@link Instant} using the supplied {@link Converter}
     * for zone information where required.
     *
     * @param source   the object to convert; must not be {@code null}
     * @param converter the converter that provides {@link ConverterOptions};
     *                  must not be {@code null} and its options must provide a non‑null {@link ZoneId}
     * @return an {@link Instant} representing the same point on the timeline as {@code source}
     * @throws NullPointerException   if {@code source}, {@code converter},
     *                                {@code converter.getOptions()}, or the zone id are {@code null}
     * @throws IllegalArgumentException if {@code source} is of an unsupported type
     */
    public static Instant toInstant(Object source, Converter converter) {
        // ----- argument validation -------------------------------------------------
        if (source == null)
            throw new NullPointerException("source is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("converter.getOptions() is null");
        ZoneId zone = options.getZoneId();
        if (zone == null)
            throw new NullPointerException("converter options return null ZoneId");
        // ----- actual conversion ----------------------------------------------------
        if (source instanceof Instant) {
            return (Instant) source;
        }
        if (source instanceof Date) {
            return ((Date) source).toInstant();
        }
        if (source instanceof LocalDateTime) {
            // Interpret the LocalDateTime in the converter's zone
            return ((LocalDateTime) source).atZone(zone).toInstant();
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toInstant();
        }
        if (source instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) source).toInstant();
        }
        // ----- unsupported type ----------------------------------------------------
        throw new IllegalArgumentException("Unsupported source type for toInstant conversion: " + source.getClass());
    }

    /**
     * Convert a source object to an {@link OffsetDateTime}.  The conversion is
     * performed by first obtaining an {@link Instant} (via {@link #toInstant(Object, Converter)})
     * and then applying the zone supplied by the {@link Converter}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the converter that supplies the target {@link ZoneId}
     * @return an {@link OffsetDateTime} representing the same instant as {@code source}
     * @throws NullPointerException   if any argument or required configuration is {@code null}
     * @throws IllegalArgumentException if {@code source} is of an unsupported type
     * @throws DateTimeException       if the resulting {@link OffsetDateTime} is out of range
     */
    public static OffsetDateTime toOffsetDateTime(Object source, Converter converter) {
        // The toInstant method already validates arguments and throws the correct
        // exception types, so we simply delegate to it.
        Instant instant = toInstant(source, converter);
        // At this point we know the converter and its options are non‑null.
        ZoneId zone = converter.getOptions().getZoneId();
        // Convert the instant to the target zone and then to OffsetDateTime.
        // Any range problems will naturally result in a DateTimeException,
        // which the test suite expects.
        return instant.atZone(zone).toOffsetDateTime();
    }

    /**
     * Convert a source object to a {@link ZonedDateTime}.  This method mirrors
     * {@link #toOffsetDateTime(Object, Converter)} but returns a {@link ZonedDateTime}
     * instead.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the converter that supplies the target {@link ZoneId}
     * @return a {@link ZonedDateTime} representing the same instant as {@code source}
     * @throws NullPointerException   if any argument or required configuration is {@code null}
     * @throws IllegalArgumentException if {@code source} is of an unsupported type
     * @throws DateTimeException       if the resulting {@link ZonedDateTime} is out of range
     */
    public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        Instant instant = toInstant(source, converter);
        ZoneId zone = converter.getOptions().getZoneId();
        return instant.atZone(zone);
    }

//     @Test
//     void toOffsetDateTime_fromInstant() {
//         Instant instant = Instant.parse("2023-01-02T03:04:05Z");
//         OffsetDateTime expected = instant.atZone(TEST_ZONE).toOffsetDateTime();
//         OffsetDateTime actual = DateConversions.toOffsetDateTime(instant, converter);
//         assertEquals(expected, actual, "OffsetDateTime conversion from Instant should match expected value");
//     }

//     @Test
//     void toOffsetDateTime_fromDate() {
//         Instant instant = Instant.parse("2023-01-02T03:04:05Z");
//         Date date = Date.from(instant);
//         OffsetDateTime expected = instant.atZone(TEST_ZONE).toOffsetDateTime();
//         OffsetDateTime actual = DateConversions.toOffsetDateTime(date, converter);
//         assertEquals(expected, actual, "OffsetDateTime conversion from java.util.Date should match expected value");
//     }

//     @Test
//     void toOffsetDateTime_fromLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.of(2023, 1, 2, 3, 4, 5);
//         // toInstant will interpret the LocalDateTime using the Converter's zone (TEST_ZONE)
//         OffsetDateTime expected = ldt.atZone(TEST_ZONE).toOffsetDateTime();
//         OffsetDateTime actual = DateConversions.toOffsetDateTime(ldt, converter);
//         assertEquals(expected, actual, "OffsetDateTime conversion from LocalDateTime should match expected value");
//     }

//     @Test
//     void toOffsetDateTime_fromZonedDateTime() {
//         ZonedDateTime sourceZdt = ZonedDateTime.of(2023, 1, 2, 3, 4, 5, 0, ZoneId.of("America/New_York"));
//         // The conversion first obtains the Instant, then re‑applies TEST_ZONE
//         OffsetDateTime expected = sourceZdt.toInstant().atZone(TEST_ZONE).toOffsetDateTime();
//         OffsetDateTime actual = DateConversions.toOffsetDateTime(sourceZdt, converter);
//         assertEquals(expected, actual, "OffsetDateTime conversion from ZonedDateTime should respect the target zone");
//     }

//     @Test
//     void toOffsetDateTime_fromTimestamp() {
//         Timestamp ts = Timestamp.valueOf("2023-01-02 03:04:05.123456789");
//         Instant instant = ts.toInstant();
//         OffsetDateTime expected = instant.atZone(TEST_ZONE).toOffsetDateTime();
//         OffsetDateTime actual = DateConversions.toOffsetDateTime(ts, converter);
//         assertEquals(expected, actual, "OffsetDateTime conversion from java.sql.Timestamp should match expected value");
//     }

//     @Test
//     void toOffsetDateTime_nullFrom_throwsNullPointerException() {
//         // Passing a null source should result in NPE because toInstant cannot handle null.
//         assertThrows(NullPointerException.class, () -> DateConversions.toOffsetDateTime(null, converter), "Null source object should cause NullPointerException");
//     }

//     @Test
//     void toOffsetDateTime_nullConverter_throwsNullPointerException() {
//         // Providing a null Converter leads to NPE when the method accesses converter.getOptions().
//         Instant instant = Instant.now();
//         assertThrows(NullPointerException.class, () -> DateConversions.toOffsetDateTime(instant, null), "Null converter should cause NullPointerException");
//     }

//     @Test
//     void toOffsetDateTime_converterWithNullOptions_throwsNullPointerException() {
//         // Mock a Converter that returns null for getOptions().
//         Converter mockConverter = Mockito.mock(Converter.class);
//         Mockito.when(mockConverter.getOptions()).thenReturn(null);
//         Instant instant = Instant.now();
//         assertThrows(NullPointerException.class, () -> DateConversions.toOffsetDateTime(instant, mockConverter), "Converter with null options should cause NullPointerException");
//     }

//     @Test
//     void toOffsetDateTime_converterWithNullZoneId_throwsNullPointerException() {
//         // Mock a Converter whose options return a null ZoneId.
//         Converter mockConverter = Mockito.mock(Converter.class);
//         ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
//         Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
//         Mockito.when(mockOptions.getZoneId()).thenReturn(null);
//         Instant instant = Instant.now();
//         assertThrows(NullPointerException.class, () -> DateConversions.toOffsetDateTime(instant, mockConverter), "Converter with null ZoneId should cause NullPointerException");
//     }

//     @Test
//     void toOffsetDateTime_unsupportedSource_throwsIllegalArgumentException() {
//         // A String that cannot be parsed to an Instant should cause IllegalArgumentException.
//         String badSource = "not-a-date";
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toOffsetDateTime(badSource, converter), "Unsupported source type should propagate IllegalArgumentException");
//     }

//     @Test
//     void toOffsetDateTime_instantOutOfRange_throwsDateTimeException() {
//         // Instant far beyond the supported range for OffsetDateTime.
//         Instant outOfRange = Instant.ofEpochSecond(Long.MAX_VALUE);
//         // The conversion to OffsetDateTime involves atZone, which should throw DateTimeException.
//         assertThrows(DateTimeException.class, () -> DateConversions.toOffsetDateTime(outOfRange, converter), "Instant beyond OffsetDateTime range should cause DateTimeException");
//     }
}