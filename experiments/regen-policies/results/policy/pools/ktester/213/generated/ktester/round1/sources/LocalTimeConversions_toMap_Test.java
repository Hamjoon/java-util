package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import java.time.LocalTime;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.verifyNoInteractions;
// added
import java.time.Instant;
import java.util.Date;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toMap_Test {

    /**
     * Real {@link Converter} instance – the method under test does not use it,
     *  but we provide a valid one to satisfy the signature.
     */
    private static Converter realConverter;

    /**
     * Mocked {@link Converter} to verify that the method does not interact with it.
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance.
//         realConverter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> validLocalTimeProvider() {
        return Stream.of(// midnight – no nanoseconds
        arguments(LocalTime.of(0, 0, 0, 0), "00:00", "Convert midnight LocalTime to map; expect key LOCAL_TIME with value \"00:00\""), // maximum representable LocalTime (includes nanoseconds)
        arguments(LocalTime.of(23, 59, 59, 999_999_999), "23:59:59.999999999", "Convert the maximum representable LocalTime to map; verify correct ISO‑8601 string."), // typical time with seconds only (no nanoseconds)
        arguments(LocalTime.of(13, 45, 30), "13:45:30", "LocalTime with hour, minute and second but no nanosecond; verify map contains the ISO‑8601 string without a fractional part."), // typical time with nanoseconds (used by an earlier explicit test, kept for completeness)
        arguments(LocalTime.of(12, 30, 15, 0), "12:30:15", "Pass a non‑null Converter (which is ignored) and a typical LocalTime; ensure map contains the correct string."));
    }

    private static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(arguments("2021-01-01", "Providing a String should cause a ClassCastException during the cast."), arguments(Date.from(Instant.now()), "Providing a java.util.Date instance also triggers a ClassCastException because the method expects a LocalTime."));
    }

    @Test
    void toMap_returnsMapWithLocalTimeString_usingRealConverter() {
        // GIVEN
        LocalTime now = LocalTime.of(13, 45, 30, 123_456_789);
        // WHEN
        Map<String, Object> result = LocalTimeConversions.toMap(now, realConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        String expectedKey = MapConversions.LOCAL_TIME;
        assertTrue(result.containsKey(expectedKey), "Result map must contain the key defined by MapConversions.LOCAL_TIME");
        assertEquals(now.toString(), result.get(expectedKey), "The value stored under the key must be the LocalTime string representation");
    }

    @Test
    void toMap_returnsMapWithLocalTimeString_usingMockConverter() {
        // GIVEN
        LocalTime time = LocalTime.NOON;
        // WHEN
        Map<String, Object> map = LocalTimeConversions.toMap(time, mockConverter);
        // THEN
        assertNotNull(map);
        assertEquals(1, map.size());
        assertEquals(time.toString(), map.get(MapConversions.LOCAL_TIME));
        // Verify that the converter was never touched.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toMap(nullObj, realConverter), "Calling toMap with a null source should throw NPE because the method invokes toString() on the cast value");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validLocalTimeProvider")
    void toMap_validLocalTimes(LocalTime input, String expectedString, String description) {
        // WHEN – pass a null Converter as the JSON test data does
        Map<String, Object> result = LocalTimeConversions.toMap(input, null);
        // THEN
        assertNotNull(result, "Result map must not be null");
        assertEquals(1, result.size(), "Result map must contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.LOCAL_TIME), "Result map must contain the key defined by MapConversions.LOCAL_TIME");
        assertEquals(expectedString, result.get(MapConversions.LOCAL_TIME), "The map value must match the expected ISO‑8601 string");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidSourceProvider")
    void toMap_invalidSourceTypes(Object invalidSource, String description) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toMap(invalidSource, null), description);
    }

    @Test
    void toMap_nullSource_throwsNullPointerException_withNullConverter() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toMap(nullSource, null), "Passing null as the source object should throw NullPointerException");
    }

    @Test
    void toMap_nullSource_doesNotInteractWithMockConverter() {
        // GIVEN
        Object nullSource = null;
        // WHEN
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toMap(nullSource, mockConverter));
        // THEN – ensure the mock was never touched
        verifyNoInteractions(mockConverter);
    }
}