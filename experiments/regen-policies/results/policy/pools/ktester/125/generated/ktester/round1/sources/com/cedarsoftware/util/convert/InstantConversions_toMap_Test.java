package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toMap_Test {

    /**
     * Shared Converter instance – the method under test does not use it, but a non‑null value is required.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a real Converter (no special configuration needed for this test)
        // ConverterOptions is abstract, so we instantiate an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release any static resources if needed (none for this test)
        converter = null;
    }

    private static Stream<Arguments> validInstantConversions() {
        return Stream.of(Arguments.of("Instant representing the epoch start (1970‑01‑01T00:00:00Z)", Instant.ofEpochSecond(0L, 0), 0L, 0), Arguments.of("Positive epoch second with non‑zero nanoseconds (2021‑01‑01T00:00:00.123456789Z)", Instant.ofEpochSecond(1_609_459_200L, 123_456_789), 1_609_459_200L, 123_456_789), Arguments.of("Negative epoch seconds with a small nanosecond part (1969‑12‑31T23:59:59.000000500Z)", Instant.ofEpochSecond(-1L, 500), -1L, 500), Arguments.of("Edge case with the maximum long value for seconds and the maximum nanosecond value", Instant.ofEpochSecond(Long.MAX_VALUE, 999_999_999), Long.MAX_VALUE, 999_999_999));
    }

    private static Stream<Arguments> validEdgeNanoseconds() {
        return Stream.of(Arguments.of("Zero seconds with the maximum nanosecond fraction", Instant.ofEpochSecond(0L, 999_999_999), 0L, 999_999_999), Arguments.of("Positive epoch seconds with zero nanoseconds", Instant.ofEpochSecond(123_456_789L, 0), 123_456_789L, 0), Arguments.of("Negative epoch seconds together with the maximum nanosecond value", Instant.ofEpochSecond(-123_456_789L, 999_999_999), -123_456_789L, 999_999_999));
    }

    private static Stream<Arguments> extremeInstantValues() {
        return Stream.of(Arguments.of("Instant.MAX far‑future value", Instant.MAX, // value from Instant.MAX.getEpochSecond()
        31_556_889_864_403_199L, 999_999_999), Arguments.of("Instant.MIN far‑past value", Instant.MIN, // value from Instant.MIN.getEpochSecond()
        -31_557_014_167_219_200L, 0));
    }

    @Test
    void toMap_withTypicalInstant_returnsCorrectMap() {
        // given
        // 2021‑06‑01T12:00:00Z
        long expectedSeconds = 1_622_548_800L;
        int expectedNanos = 123_456_789;
        Instant instant = Instant.ofEpochSecond(expectedSeconds, expectedNanos);
        // when
        Map<String, Object> result = InstantConversions.toMap(instant, converter);
        // then
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertTrue(result.containsKey("seconds"), "Map must contain key \"seconds\"");
        assertTrue(result.containsKey("nanos"), "Map must contain key \"nanos\"");
        assertEquals(expectedSeconds, result.get("seconds"));
        assertEquals(expectedNanos, result.get("nanos"));
    }

    @Test
    void toMap_withEpochInstant_returnsZeroValues() {
        // given
        // 1970‑01‑01T00:00:00Z
        Instant epochInstant = Instant.EPOCH;
        // when
        Map<String, Object> result = InstantConversions.toMap(epochInstant, converter);
        // then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(0L, result.get("seconds"));
        assertEquals(0, result.get("nanos"));
    }

    @Test
    void toMap_withNullConverter_worksBecauseConverterIsUnused() {
        // given
        Instant instant = Instant.now();
        // when
        Map<String, Object> result = InstantConversions.toMap(instant, null);
        // then
        assertNotNull(result);
        assertEquals(instant.getEpochSecond(), result.get("seconds"));
        assertEquals(instant.getNano(), result.get("nanos"));
    }

    @Test
    void toMap_withInvalidSource_throwsClassCastException() {
        // given
        Object notAnInstant = "2021-01-01T00:00:00Z";
        // when / then
        assertThrows(ClassCastException.class, () -> InstantConversions.toMap(notAnInstant, converter));
    }

    /**
     * Group: Valid Instant conversions
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validInstantConversions")
    void toMap_validInstants(String description, Instant instant, Long expectedSeconds, Integer expectedNanos) {
        Map<String, Object> result = InstantConversions.toMap(instant, null);
        assertNotNull(result, "Result map must not be null");
        assertEquals(expectedSeconds, result.get("seconds"), "Seconds value mismatch");
        assertEquals(expectedNanos, result.get("nanos"), "Nanos value mismatch");
    }

    /**
     * Group: Valid edge nanoseconds
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validEdgeNanoseconds")
    void toMap_edgeNanoseconds(String description, Instant instant, Long expectedSeconds, Integer expectedNanos) {
        Map<String, Object> result = InstantConversions.toMap(instant, null);
        assertNotNull(result);
        assertEquals(expectedSeconds, result.get("seconds"));
        assertEquals(expectedNanos, result.get("nanos"));
    }

    /**
     * Group: Converter argument usage
     */
    @Test
    void toMap_withNonNullConverter_ignoresConverter() {
        // given
        Instant instant = Instant.ofEpochSecond(42L, 42);
        // a dummy Converter – we can safely reuse the shared instance or create a mock
        Converter dummy = new Converter(new ConverterOptions() {
        });
        // when
        Map<String, Object> result = InstantConversions.toMap(instant, dummy);
        // then
        assertNotNull(result);
        assertEquals(42L, result.get("seconds"));
        assertEquals(42, result.get("nanos"));
    }

    /**
     * Group: Extreme Instant values
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("extremeInstantValues")
    void toMap_extremeInstants(String description, Instant instant, Long expectedSeconds, Integer expectedNanos) {
        Map<String, Object> result = InstantConversions.toMap(instant, null);
        assertNotNull(result);
        assertEquals(expectedSeconds, result.get("seconds"));
        assertEquals(expectedNanos, result.get("nanos"));
    }

    /**
     * Group: Invalid inputs
     */
    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        // given
        Object nullFrom = null;
        // when / then
        assertThrows(NullPointerException.class, () -> InstantConversions.toMap(nullFrom, null));
    }

    @Test
    void toMap_nonInstantFrom_throwsClassCastException() {
        // given
        Object notAnInstant = "not-an-instant";
        // when / then
        assertThrows(ClassCastException.class, () -> InstantConversions.toMap(notAnInstant, null));
    }

    @Test
    void toMap_currentInstant_anyValuesReturned() {
        // given
        Instant now = Instant.now();
        // when
        Map<String, Object> result = InstantConversions.toMap(now, null);
        // then
        assertNotNull(result);
        assertEquals(2, result.size());
        // seconds must be a Long equal to now.getEpochSecond()
        assertEquals(now.getEpochSecond(), result.get("seconds"));
        // nanos must be an Integer between 0 and 999,999,999 inclusive
        int nanos = (Integer) result.get("nanos");
        assertTrue(nanos >= 0 && nanos <= 999_999_999, "Nanos should be within the valid range");
    }
}
