package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalTime;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toMap_Test {

    private Converter converter;

    /**
     * Mockito mock – used in the new parameterised tests.
     */
    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // The method under test does not actually use the Converter, but we provide a real instance
        // to satisfy the signature and to guard against future changes.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Provides a stream of valid {@link LocalTime} instances together with their expected
     * ISO‑8601 string representation. The expected map JSON shown in the original test case
     * (e.g. {@code {"time":"13:45:30"}}) is reproduced by asserting the map entry directly.
     */
    private static Stream<Arguments> validLocalTimes() {
        return Stream.of(arguments(LocalTime.of(13, 45, 30), "13:45:30"), arguments(LocalTime.of(0, 0, 0), "00:00"), arguments(LocalTime.of(23, 59, 59, 999_999_999), "23:59:59.999999999"));
    }

    @Test
    void toMap_returnsMapWithTimeKey_andStringValue() {
        // GIVEN
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        // ISO‑8601 representation
        String expectedString = time.toString();
        // WHEN
        Map<String, Object> result = LocalTimeConversions.toMap(time, converter);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.TIME), "Map should contain the TIME key");
        assertEquals(expectedString, result.get(MapConversions.TIME), "Map value for TIME key should be the LocalTime's string representation");
    }

    @Test
    void toMap_nullSource_throwsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toMap(nullSource, converter), "Passing null as the source should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] toMap should convert {0} to map entry \"{1}\"")
    @MethodSource("validLocalTimes")
    void toMap_validLocalTime_parameterised(LocalTime input, String expectedString) {
        // GIVEN – using the Mockito mock to verify that the method does not interact with it
        // (the implementation does not call any method on the Converter)
        // WHEN
        Map<String, Object> result = LocalTimeConversions.toMap(input, mockConverter);
        // THEN
        assertNotNull(result, "Result map must not be null");
        assertEquals(1, result.size(), "Result map must contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.TIME), "Result map must contain the TIME key");
        assertEquals(expectedString, result.get(MapConversions.TIME), "The value associated with TIME must match the LocalTime's ISO‑8601 string");
    }

    @Test
    void toMap_invalidType_throwsClassCastException() {
        // GIVEN: an object that is NOT a LocalTime
        String notATime = "not a time";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toMap(notATime, mockConverter), "Providing a non‑LocalTime object should result in a ClassCastException");
    }
}
