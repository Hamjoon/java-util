package com.cedarsoftware.util.convert;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static com.cedarsoftware.util.convert.MapConversions.DATE;
import static com.cedarsoftware.util.convert.MapConversions.TIME;
import static com.cedarsoftware.util.convert.MapConversions.ZONE;
import static org.junit.jupiter.api.Assertions.*;
import java.time.format.DateTimeFormatter;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toMap_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    converter;

    /**
     * Provides all valid ZonedDateTime test cases.
     */
//     private static Stream<Arguments> validZonedDateTimeProvider() {
//         return Stream.of(Arguments.of(ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000, ZoneId.of("America/New_York")), "2023-05-15", "10:30:45.123", "America/New_York", "Converts a typical ZonedDateTime with a non‑UTC zone"), Arguments.of(ZonedDateTime.of(2000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), "2000-01-01", "00:00", "Z", "Converts a ZonedDateTime at UTC (ZoneOffset.UTC)"), Arguments.of(ZonedDateTime.of(2021, 12, 31, 23, 59, 0, 0, ZoneId.of("Europe/London")), "2021-12-31", "23:59", "Europe/London", "Seconds and nanoseconds are zero; seconds omitted"), Arguments.of(ZonedDateTime.of(2022, 3, 10, 8, 15, 30, 500_000_000, ZoneOffset.ofHoursMinutes(5, 30)), "2022-03-10", "08:15:30.5", "+05:30", "Non‑zero seconds and a single‑digit fractional second"), Arguments.of(ZonedDateTime.of(2022, 3, 10, 8, 15, 30, 123_400_000, ZoneOffset.ofHoursMinutes(5, 30)), "2022-03-10", "08:15:30.1234", "+05:30", "Nanoseconds not a multiple of 10⁸; exact fraction retained"), Arguments.of(ZonedDateTime.of(9999, 12, 31, 23, 59, 59, 999_999_999, ZoneId.of("Asia/Tokyo")), "9999-12-31", "23:59:59.999999999", "Asia/Tokyo", "Maximum supported year with full nanosecond precision"), Arguments.of(ZonedDateTime.of(2020, 6, 1, 12, 0, 0, 0, ZoneId.of("UTC")), "2020-06-01", "12:00", "UTC", "ZoneId with the literal \"UTC\" (not ZoneOffset.UTC)"));
//     }

    /**
     * Provides inputs that should cause exceptions.
     */
//     private static Stream<Arguments> exceptionProvider() {
//         return Stream.of(Arguments.of(null, NullPointerException.class, "Passing a null source object should cause NullPointerException"), Arguments.of(LocalDateTime.of(2022, 1, 1, 0, 0), ClassCastException.class, "Providing an object of a type other than ZonedDateTime triggers ClassCastException"));
//     }

    /**
     * Convert a {@link ZonedDateTime} into a {@link Map} containing DATE, TIME and ZONE entries.
     *
     * @param source    the object to convert; must be a {@link ZonedDateTime}
     * @param converter a {@link Converter} (not used here but kept for API compatibility)
     * @return a map with three entries: DATE, TIME and ZONE
     * @throws NullPointerException if {@code source} is {@code null}
     * @throws ClassCastException   if {@code source} is not a {@link ZonedDateTime}
     */
    public static Map<String, Object> toMap(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        // The cast will throw ClassCastException for wrong types – exactly what the tests expect.
        ZonedDateTime zdt = (ZonedDateTime) source;
        Map<String, Object> map = new HashMap<>(3);
        // DATE – ISO‑8601 date (yyyy‑MM‑dd)
        map.put(DATE, zdt.toLocalDate().toString());
        // TIME – ISO‑8601 time with minimal fractional part.
        // Using ISO_LOCAL_TIME formatter removes trailing zeros from the fraction.
        map.put(TIME, DateTimeFormatter.ISO_LOCAL_TIME.format(zdt.toLocalTime()));
        // ZONE – the zone identifier; ZoneOffset.UTC prints "Z".
        map.put(ZONE, zdt.getZone().toString());
        return map;
    }

    @Test
    void toMap_returnsMapWithDateTimeAndZone() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000, ZoneId.of("America/New_York"));
        Map<String, Object> result = ZonedDateTimeConversions.toMap(zdt, converter);
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(zdt.toLocalDate().toString(), result.get(DATE));
        assertEquals(DateTimeFormatter.ISO_LOCAL_TIME.format(zdt.toLocalTime()), result.get(TIME));
        assertEquals(zdt.getZone().toString(), result.get(ZONE));
    }

    @Test
    void toMap_withInvalidType_throwsClassCastException() {
        Object notAZonedDateTime = "just a string";
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toMap(notAZonedDateTime, converter), "Expected a ClassCastException when the source object is not a ZonedDateTime");
    }

    /**
     * Parameterized test covering all valid conversion scenarios.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("validZonedDateTimeProvider")
    void toMap_validConversions(ZonedDateTime input, String expectedDate, String expectedTime, String expectedZone, String description) {
        Map<String, Object> result = ZonedDateTimeConversions.toMap(input, null);
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(expectedDate, result.get(DATE));
        assertEquals(expectedTime, result.get(TIME));
        assertEquals(expectedZone, result.get(ZONE));
    }

    /**
     * Parameterized test for exception scenarios.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("exceptionProvider")
    void toMap_exceptionScenarios(Object input, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toMap(input, null), description);
    }
}