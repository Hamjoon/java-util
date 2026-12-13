package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.LinkedHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toMap_Test {

    /**
     * The Converter dependency required by the method under test.
     */
    @Mock
    private Converter mockConverter;

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred with the mock.
        // The method under test does not use the converter, so we expect zero interactions.
        verifyNoInteractions(mockConverter);
    }

    /**
     * Parameter source for normal and edge‑case conversions.
     */
    private static Stream<Arguments> provideValidLocalDateTimes() {
        return Stream.of(// Normal behavior (already covered but kept for completeness)
        Arguments.of(LocalDateTime.of(2023, 5, 17, 12, 30, 45), "2023-05-17T12:30:45", "Converts a valid LocalDateTime instance to a map containing the string representation."), // Boundary dates
        Arguments.of(LocalDateTime.MIN, "-999999999-01-01T00:00", "Earliest representable LocalDateTime (MIN)."), Arguments.of(LocalDateTime.MAX, "999999999-12-31T23:59:59.999999999", "Latest representable LocalDateTime (MAX)."), // Nanosecond precision
        Arguments.of(LocalDateTime.of(2023, 5, 17, 12, 30, 45, 123_456_789), "2023-05-17T12:30:45.123456789", "Ensures nanosecond component is preserved."), // Simple date‑time without nanoseconds
        Arguments.of(LocalDateTime.of(2021, 1, 1, 0, 0), "2021-01-01T00:00", "Simple midnight value."));
    }

    @Test
    void toMap_returnsMapContainingLocalDateTimeString() {
        // GIVEN
        LocalDateTime now = LocalDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000);
        // WHEN
        Map<?, ?> result = LocalDateTimeConversions.toMap(now, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.LOCAL_DATE_TIME), "Map should contain the expected key");
        assertEquals(now.toString(), result.get(MapConversions.LOCAL_DATE_TIME), "Map value should be the string representation of the LocalDateTime");
    }

    @Test
    void toMap_nullSource_throwsNullPointerException() {
        // GIVEN
        LocalDateTime nullLdt = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toMap(nullLdt, mockConverter), "Calling toMap with a null LocalDateTime should throw NPE because toString() is invoked");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideValidLocalDateTimes")
    void toMap_validInputs_returnExpectedString(LocalDateTime input, String expectedString, String description) {
        // WHEN
        Map<?, ?> result = LocalDateTimeConversions.toMap(input, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(expectedString, result.get(MapConversions.LOCAL_DATE_TIME));
    }

    @Test
    void toMap_invalidType_throwsClassCastException() {
        // GIVEN: a String instead of a LocalDateTime
        String notALocalDateTime = "2023-05-17T12:30:45";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toMap(notALocalDateTime, mockConverter), "Passing a non‑LocalDateTime object should result in ClassCastException");
    }

    @Test
    void toMap_nonNullConverter_isIgnored() {
        // GIVEN: a distinct mock Converter (different from the field mock)
        Converter anotherMock = mock(Converter.class);
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        // WHEN
        Map<?, ?> result = LocalDateTimeConversions.toMap(ldt, anotherMock);
        // THEN
        assertNotNull(result);
        assertEquals(ldt.toString(), result.get(MapConversions.LOCAL_DATE_TIME));
        // Verify that the *field* mockConverter was not touched (handled in @AfterEach)
        // and also that the passed mock was not used.
        verifyNoInteractions(anotherMock);
    }

    @Test
    void toMap_returnsLinkedHashMapWithCorrectProperties() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2021, 1, 1, 0, 0);
        // WHEN
        Map<?, ?> result = LocalDateTimeConversions.toMap(ldt, mockConverter);
        // THEN
        assertTrue(result instanceof LinkedHashMap, "The implementation should return a LinkedHashMap");
        assertEquals(1, result.size(), "Map must contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.LOCAL_DATE_TIME), "Map must contain the expected key");
        assertEquals(ldt.toString(), result.get(MapConversions.LOCAL_DATE_TIME), "Map value must match the LocalDateTime string representation");
    }

    @Test
    void toMap_multipleCallsProduceIndependentMaps() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2020, 6, 15, 10, 20, 30);
        // WHEN
        Map<?, ?> first = LocalDateTimeConversions.toMap(ldt, mockConverter);
        Map<?, ?> second = LocalDateTimeConversions.toMap(ldt, mockConverter);
        // THEN
        assertNotSame(first, second, "Each invocation should return a new map instance");
        assertEquals(first, second, "Both maps should contain identical content");
    }
}
