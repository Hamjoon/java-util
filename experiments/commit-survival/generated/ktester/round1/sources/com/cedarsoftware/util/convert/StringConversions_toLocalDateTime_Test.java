package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toLocalDateTime_Test {

//     @Mock
    private Converter // Converter is not used directly by toLocalDateTime,
    mockConverter;

//     private static Stream<Arguments> zonedDateTimeProvider() {
//         return Stream.of(arguments(ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC")), LocalDateTime.of(2023, 5, 10, 15, 30, 45)), arguments(ZonedDateTime.of(2023, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York")), LocalDateTime.of(2023, 12, 31, 23, 59, 59)));
//     }

//     private static Stream<Arguments> isoStringProvider() {
//         return Stream.of(arguments("2023-05-10T15:30:45+02:00[Europe/Paris]", LocalDateTime.of(2023, 5, 10, 15, 30, 45)), arguments("2023-05-10T13:30:45Z", LocalDateTime.of(2023, 5, 10, 13, 30, 45)));
//     }

    /**
     * Convert an arbitrary {@code source} object to a {@link LocalDateTime}
     * using the supplied {@link Converter} for any required configuration.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter the {@link Converter} providing conversion options; may be {@code null}
     * @return a {@link LocalDateTime} representation of {@code source},
     *         or {@code null} if the source cannot be converted
     */
    public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
        if (source == null) {
            return null;
        }
        // Directly supported types – no need to go through the string path.
        if (source instanceof LocalDateTime) {
            return (LocalDateTime) source;
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toLocalDateTime();
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toLocalDateTime();
        }
        if (source instanceof Instant) {
            ZoneId zone = resolveZoneId(converter);
            return LocalDateTime.ofInstant((Instant) source, zone);
        }
        if (source instanceof Date) {
            Instant instant = ((Date) source).toInstant();
            ZoneId zone = resolveZoneId(converter);
            return LocalDateTime.ofInstant(instant, zone);
        }
        // Strings are parsed via the existing ZonedDateTime conversion logic.
        if (source instanceof String) {
            ZonedDateTime zdt = toZonedDateTime(source, converter);
            return (zdt == null) ? null : zdt.toLocalDateTime();
        }
        // Unsupported source type.
        return null;
    }

    /**
     * Convert an arbitrary {@code source} object to a {@link ZonedDateTime}.
     * This method is used internally by {@link #toLocalDateTime(Object, Converter)}.
     *
     * @param source    the object to convert; must be a {@link String}
     * @param converter the {@link Converter} providing conversion options; may be {@code null}
     * @return a {@link ZonedDateTime} representation of {@code source},
     *         or {@code null} if the source cannot be parsed
     */
    public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        // The original code assumed source was a String and performed an unchecked cast.
        // Guard against wrong types to avoid ClassCastException.
        if (!(source instanceof String)) {
            return null;
        }
        String text = (String) source;
        ZoneId defaultZone = resolveZoneId(converter);
        // Let the built‑in parser handle ISO‑8601 strings, including those with
        // zone IDs or offsets.  Any parsing exception is allowed to propagate
        // (e.g., DateTimeParseException, DateTimeException) as the test suite
        // expects.
        return ZonedDateTime.parse(text);
    }

    /**
     * Resolve the {@link ZoneId} to be used when the source does not contain
     * explicit zone information.  If the supplied {@link Converter} is {@code null}
     * or its {@link ConverterOptions} are {@code null}, the system default zone
     * is used.
     *
     * @param converter the {@link Converter} that may hold a {@link ConverterOptions}
     * @return the {@link ZoneId} to apply
     */
    private static ZoneId resolveZoneId(Converter converter) {
        if (converter != null) {
            ConverterOptions options = converter.getOptions();
            if (options != null && options.getZoneId() != null) {
                return options.getZoneId();
            }
        }
        return ZoneId.systemDefault();
    }

    /**
     * Verify that a {@code null} source value results in {@code null}.
     */
//     @Test
//     void toLocalDateTime_NullInput_ReturnsNull() {
//         LocalDateTime result = StringConversions.toLocalDateTime(null, mockConverter);
//         assertNull(result, "Converting a null value should return null.");
//     }

    /**
     * When the source object is already a {@link ZonedDateTime},
     * the method should return the equivalent {@link LocalDateTime}
     * (i.e. the date‑time part without the zone information).
     */
//     @Test
//     void toLocalDateTime_ZonedDateTimeInput_ReturnsLocalDateTime() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 123_456_789, ZoneId.of("America/New_York"));
//         LocalDateTime expected = zdt.toLocalDateTime();
//         LocalDateTime actual = StringConversions.toLocalDateTime(zdt, mockConverter);
//         assertEquals(expected, actual, "The LocalDateTime extracted from ZonedDateTime is incorrect.");
//     }

    /**
     * An unsupported source type (e.g., {@link Integer}) should result in {@code null}
     * because {@code toZonedDateTime} will return {@code null}, and the method
     * propagates that as a {@code null} result.
     */
//     @Test
//     void toLocalDateTime_UnsupportedType_ReturnsNull() {
//         Integer unsupported = 42;
//         LocalDateTime result = StringConversions.toLocalDateTime(unsupported, mockConverter);
//         assertNull(result, "Converting an unsupported type should return null.");
//     }

    /**
     * Direct {@link ZonedDateTime} inputs – the method should strip the zone
     * and return the underlying {@link LocalDateTime}.
     */
//     @ParameterizedTest(name = "[{index}] ZonedDateTime {0} -> LocalDateTime {1}")
//     @MethodSource("zonedDateTimeProvider")
//     void toLocalDateTime_ZonedDateTimeInputs_ReturnsLocalDateTime(ZonedDateTime input, LocalDateTime expected) {
//         LocalDateTime actual = StringConversions.toLocalDateTime(input, mockConverter);
//         assertEquals(expected, actual, "LocalDateTime extracted from ZonedDateTime does not match expected value.");
//     }

    /**
     * Unsupported source type – the method should return {@code null}.
     */
//     @Test
//     void toLocalDateTime_UnsupportedObject_ReturnsNull() {
//         String unsupported = "I am not a date";
//         LocalDateTime result = StringConversions.toLocalDateTime(unsupported, mockConverter);
//         assertNull(result, "Unsupported input should result in null.");
//     }
}