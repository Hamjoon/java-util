package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toMap_Test {

    /**
     * The Converter is not used by {@code LocalTimeConversions.toMap}, but the method signature requires it.
     */
    @Mock
    private Converter mockConverter;

    /* --------------------------------------------------------------------- *
     *  Helper to obtain the TIME key (falls back to literal "time" if the
     *  constant cannot be accessed via reflection).                               *
     * --------------------------------------------------------------------- */
    private static String getTimeKey() {
        try {
            Field f = MapConversions.class.getField("TIME");
            return (String) f.get(null);
        } catch (Exception e) {
            return "time";
        }
    }

    /**
     * Supplies the various valid {@code LocalTime} instances together with their expected map values.
     */
    private static Stream<Arguments> validLocalTimeProvider() {
        return Stream.of(// regular time with nanoseconds
        arguments(LocalTime.of(13, 45, 30, 123_456_789), "13:45:30.123456789"), // midnight (no seconds, no nanos)
        arguments(LocalTime.MIDNIGHT, "00:00"), // maximum time (full precision)
        arguments(LocalTime.MAX, "23:59:59.999999999"), // seconds precision (no nanos)
        arguments(LocalTime.of(12, 30, 45), "12:30:45"), // minute precision (no seconds, no nanos)
        arguments(LocalTime.of(23, 0), "23:00"), // nanosecond precision with trailing zeros (should be trimmed)
        arguments(LocalTime.of(1, 2, 3, 120_000_000), "01:02:03.12"), // another example with no nanos to ensure simple hour‑minute format
        arguments(LocalTime.of(9, 5, 0, 0), "09:05"));
    }

    @Test
    void toMap_returnsMapWithTimeKeyAndStringValue() {
        // GIVEN
        LocalTime localTime = LocalTime.of(13, 45, 30, 123_456_789);
        // ISO‑8601 representation
        String expectedString = localTime.toString();
        // WHEN
        Map<String, Object> result = LocalTimeConversions.toMap(localTime, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        // MapConversions.TIME is the key used by the implementation; fall back to literal if unavailable.
        String expectedKey;
        try {
            expectedKey = (String) MapConversions.class.getField("TIME").get(null);
        } catch (Exception e) {
            // If the constant cannot be accessed, use the known literal value.
            expectedKey = "time";
        }
        assertTrue(result.containsKey(expectedKey), "Map should contain the TIME key");
        assertEquals(expectedString, result.get(expectedKey), "Value should be the LocalTime string representation");
    }

    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        // GIVEN
        Object nullObject = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toMap(nullObject, mockConverter), "Passing null as the source should throw NullPointerException");
    }

    @Test
    void toMap_nonLocalTime_throwsClassCastException() {
        // GIVEN
        Object notALocalTime = "2023-01-01T12:00:00";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toMap(notALocalTime, mockConverter), "Passing a non‑LocalTime object should throw ClassCastException");
    }

    /* --------------------------------------------------------------------- *
     *  Parameterized tests for all valid LocalTime → Map conversions.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} => expected=\"{1}\"")
    @MethodSource("validLocalTimeProvider")
    void toMap_validLocalTime_returnsMapWithExpectedString(LocalTime from, String expectedString) {
        // WHEN
        Map<String, Object> result = LocalTimeConversions.toMap(from, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        String timeKey = getTimeKey();
        assertTrue(result.containsKey(timeKey), "Map should contain the TIME key");
        assertEquals(expectedString, result.get(timeKey), "Map value must be the ISO‑8601 string representation of the LocalTime");
    }

    /* --------------------------------------------------------------------- *
     *  Non‑null Converter argument – the method should ignore it.
     * --------------------------------------------------------------------- */
    @Test
    void toMap_nonNullConverter_isIgnored() {
        // GIVEN
        LocalTime localTime = LocalTime.of(9, 5, 0, 0);
        // "09:05"
        String expectedString = localTime.toString();
        // WHEN – we deliberately pass the mockConverter (non‑null)
        Map<String, Object> result = LocalTimeConversions.toMap(localTime, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        String timeKey = getTimeKey();
        assertTrue(result.containsKey(timeKey), "Map should contain the TIME key");
        assertEquals(expectedString, result.get(timeKey), "Converter argument is ignored; result must match the LocalTime string");
    }
}
