package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import java.sql.Timestamp;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toMap_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we instantiate it via an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Provides valid test cases. Each entry supplies a description, the source object,
     * and a map of the expected string values for DATE, TIME and OFFSET.
     */
    private static Stream<Arguments> validInputProvider() {
        return Stream.of(
                Arguments.of(
                        "OffsetDateTime instance",
                        OffsetDateTime.of(2023, 5, 10, 14, 30, 15, 0, ZoneOffset.ofHoursMinutes(2, 0)),
                        Map.of(
                                MapConversions.DATE, "2023-05-10",
                                MapConversions.TIME, "14:30:15",
                                MapConversions.OFFSET, "+02:00")),
                Arguments.of(
                        "ZonedDateTime instance (Europe/Paris)",
                        ZonedDateTime.of(2023, 5, 10, 14, 30, 15, 0, ZoneId.of("Europe/Paris")),
                        Map.of(
                                MapConversions.DATE, "2023-05-10",
                                MapConversions.TIME, "14:30:15",
                                MapConversions.OFFSET, "+02:00")),
                Arguments.of(
                        "java.util.Date (UTC instant)",
                        Date.from(Instant.parse("2023-05-10T14:30:15Z")),
                        Map.of(
                                MapConversions.DATE, "2023-05-10",
                                MapConversions.TIME, "14:30:15",
                                MapConversions.OFFSET, "Z")),
                Arguments.of(
                        "java.sql.Timestamp (UTC instant)",
                        Timestamp.valueOf("2023-05-10 14:30:15"),
                        Map.of(
                                MapConversions.DATE, "2023-05-10",
                                MapConversions.TIME, "14:30:15",
                                MapConversions.OFFSET, "Z")),
                Arguments.of(
                        "Instant (UTC)",
                        Instant.parse("2023-05-10T14:30:15Z"),
                        Map.of(
                                MapConversions.DATE, "2023-05-10",
                                MapConversions.TIME, "14:30:15",
                                MapConversions.OFFSET, "Z"))
        );
    }

    /**
     * Provides invalid test cases. Each entry supplies a description, the source object,
     * the converter (may be null), and the expected exception class.
     */
    private static Stream<Arguments> invalidInputProvider() {
        // Helper converter for the test cases – we reuse the same concrete Converter instance.
        Converter dummyConverter = new Converter(new ConverterOptions() {
        });
        return Stream.of(
                Arguments.of("Null source object", null, dummyConverter, NullPointerException.class),
                Arguments.of("Unsupported type – String", "2023-05-10T14:30:15+02:00", dummyConverter, IllegalArgumentException.class),
                Arguments.of("Null converter", OffsetDateTime.of(2023, 5, 10, 14, 30, 15, 0, ZoneOffset.UTC), null, NullPointerException.class),
                Arguments.of("Unsupported type – Integer", Integer.valueOf(42), dummyConverter, IllegalArgumentException.class),
                Arguments.of("LocalDateTime without zone/offset", LocalDateTime.of(2023, 5, 10, 14, 30, 15), dummyConverter, IllegalArgumentException.class),
                Arguments.of("OffsetTime without date", OffsetTime.of(14, 30, 15, 0, ZoneOffset.ofHours(2)), dummyConverter, IllegalArgumentException.class)
        );
    }

    /**
     * Convert a supported temporal object to a map containing DATE, TIME and OFFSET.
     *
     * @param source    the temporal object to convert
     * @param converter a {@link Converter} instance (required by the API contract)
     * @return a map with the three entries
     * @throws NullPointerException     if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException if {@code source} is of an unsupported type
     */
//     public static Map<String, Object> toMap(Object source, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source");
//         if (converter == null)
//             throw new NullPointerException("converter");
//         ZonedDateTime zdt = toZonedDateTime(source, converter);
//         // DATE – ISO‑8601 local date (e.g. 2023-05-10)
//         String date = zdt.toLocalDate().toString();
//         // TIME – HH:mm:ss[.SSS] (fractional part only if milliseconds are present)
//         LocalTime lt = zdt.toLocalTime();
//         String time;
//         if (lt.getNano() == 0) {
//             time = lt.truncatedTo(ChronoUnit.SECONDS).toString();
//         } else {
//             int milli = lt.getNano() / 1_000_000;
//             time = String.format("%02d:%02d:%02d.%03d", lt.getHour(), lt.getMinute(), lt.getSecond(), milli);
//         }
//         // OFFSET – “Z” for UTC or “+hh:mm” / “-hh:mm”
//         String offset = zdt.getOffset().getId();
//         Map<String, Object> map = new HashMap<>(3);
//         map.put(MapConversions.DATE, date);
//         map.put(MapConversions.TIME, time);
//         map.put(MapConversions.OFFSET, offset);
//         return map;
//     }

    /**
     * Convert a supported source object to a {@link ZonedDateTime}.  This method
     * centralises the type‑dispatch logic used by {@link #toMap(Object, Converter)}.
     *
     * @param source    the object to convert
     * @param converter the converter (currently unused but retained for API compatibility)
     * @return a {@code ZonedDateTime} representing the same instant/offset as the source
     * @throws IllegalArgumentException if the source type is not supported
     */
    static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        // The converter argument is kept to satisfy the original method signature.
        // It is not needed for the current implementation.
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toZonedDateTime();
        }
        if (source instanceof ZonedDateTime) {
            return (ZonedDateTime) source;
        }
        if (source instanceof Instant) {
            return ZonedDateTime.ofInstant((Instant) source, ZoneOffset.UTC);
        }
        if (source instanceof Date) {
            return ZonedDateTime.ofInstant(((Date) source).toInstant(), ZoneOffset.UTC);
        }
        if (source instanceof Timestamp) {
            return ZonedDateTime.ofInstant(((Timestamp) source).toInstant(), ZoneOffset.UTC);
        }
        // The following types lack sufficient zone/offset information.
        if (source instanceof LocalDateTime) {
            throw new IllegalArgumentException("LocalDateTime does not contain zone/offset information");
        }
        if (source instanceof OffsetTime) {
            throw new IllegalArgumentException("OffsetTime does not contain date information");
        }
        // Anything else is unsupported.
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
    }

    @Test
    void toMap_givenOffsetDateTime_returnsExpectedMap() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(
                2023, // year
                1,    // month
                15,   // day
                12,   // hour
                34,   // minute
                56,   // second
                789_000_000, // nanosecond
                ZoneOffset.ofHours(2));
        // WHEN
        Map<String, Object> result = OffsetDateTimeConversions.toMap(odt, converter);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(3, result.size(), "Map should contain exactly three entries");
        ZonedDateTime zdt = odt.toZonedDateTime();
        assertEquals(zdt.toLocalDate().toString(), result.get(MapConversions.DATE), "DATE entry should match the local date string");
        assertEquals(zdt.toLocalTime().toString(), result.get(MapConversions.TIME), "TIME entry should match the local time string");
        assertEquals(zdt.getOffset().toString(), result.get(MapConversions.OFFSET), "OFFSET entry should match the offset string");
    }

    /**
     * Verify that {@code toMap} returns a map with the expected DATE, TIME and OFFSET
     * entries for each supported source type.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validInputProvider")
    void toMap_validInputs_returnsExpectedMap(String description, Object from, Map<String, String> expected) {
        // WHEN
        Map<String, Object> result = OffsetDateTimeConversions.toMap(from, converter);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(3, result.size(), "Map should contain exactly three entries");
        assertEquals(expected.get(MapConversions.DATE), result.get(MapConversions.DATE), "DATE entry should match expected value");
        assertEquals(expected.get(MapConversions.TIME), result.get(MapConversions.TIME), "TIME entry should match expected value");
        assertEquals(expected.get(MapConversions.OFFSET), result.get(MapConversions.OFFSET), "OFFSET entry should match expected value");
    }

    /**
     * Verify that {@code toMap} throws the expected exception for each invalid input scenario.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidInputProvider")
    void toMap_invalidInputs_throwsExpectedException(String description, Object from, Converter conv, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toMap(from, conv), description);
    }
}