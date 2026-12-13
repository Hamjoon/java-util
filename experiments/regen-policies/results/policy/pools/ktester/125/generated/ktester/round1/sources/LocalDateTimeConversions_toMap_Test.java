package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toMap_Test {

    /**
     * Shared Converter instance – created once for the whole test suite.
     */
    private static Converter sharedConverter;

    /**
     * Fresh Converter instance for each test (if needed).
     */
    private Converter converter;

    /**
     * Simple holder for a single conversion test case.
     */
    private static final class ConversionCase {

        final LocalDateTime from;

        // may be null – the test will substitute the default instance
        final Converter converter;

        final String expectedDate;

        final String expectedTime;

        final String description;

        ConversionCase(LocalDateTime from, Converter converter, String expectedDate, String expectedTime, String description) {
            this.from = from;
            this.converter = converter;
            this.expectedDate = expectedDate;
            this.expectedTime = expectedTime;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Converter that can be reused. The method under test does not use it,
        // but providing a fully‑initialised instance mirrors real‑world usage.
        // The Converter now requires a ConverterOptions instance.
//         sharedConverter = new Converter(new ConverterOptions());
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a new instance per test to avoid accidental state leakage.
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // No mutable resources to clean up; method kept for symmetry with the template.
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared converter.
        sharedConverter = null;
    }

    private static Stream<ConversionCase> successfulConversionProvider() {
        return Stream.of(// typical case with three‑digit fraction
        new ConversionCase(LocalDateTime.of(2023, 1, 15, 9, 30, 45, 123_000_000), null, "2023-01-15", "09:30:45.123", "Typical conversion with 3‑digit nanos"), // zero nanoseconds – fraction part must be omitted
        new ConversionCase(LocalDateTime.of(2023, 1, 15, 9, 30, 45, 0), null, "2023-01-15", "09:30:45", "Zero nanoseconds – no fraction"), // maximum nanoseconds – full 9‑digit fraction
        new ConversionCase(LocalDateTime.of(2023, 1, 15, 9, 30, 45, 999_999_999), null, "2023-01-15", "09:30:45.999999999", "Maximum nanoseconds"), // non‑null converter (mock) – should be ignored
        new ConversionCase(LocalDateTime.of(2023, 1, 15, 9, 30, 45, 123_000_000), mock(Converter.class), "2023-01-15", "09:30:45.123", "Non‑null converter is ignored"));
    }

    @Test
    void toMapReturnsMapWithCorrectDateAndTimeStrings() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 13, 45, 30, 123_456_789);
        // WHEN
        Map<?, ?> result = LocalDateTimeConversions.toMap(ldt, converter);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals("2023-05-17", result.get(MapConversions.DATE), "Map should contain the ISO‑8601 date string under the DATE key");
        assertEquals("13:45:30.123456789", result.get(MapConversions.TIME), "Map should contain the ISO‑8601 time string (including nanos) under the TIME key");
    }

    @Test
    void toMapHandlesLocalDateTimeWithoutNanos() {
        // GIVEN – nanos = 0
        LocalDateTime ldt = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
        // WHEN
        Map<?, ?> result = LocalDateTimeConversions.toMap(ldt, sharedConverter);
        // THEN
        assertNotNull(result);
        assertEquals("2021-12-31", result.get(MapConversions.DATE));
        assertEquals("23:59:59", result.get(MapConversions.TIME));
    }

    @Test
    void toMapThrowsClassCastExceptionWhenSourceIsNotLocalDateTime() {
        // GIVEN
        Object notALocalDateTime = "2023-01-15T09:30:45";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toMap(notALocalDateTime, converter), "Providing a non‑LocalDateTime should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("successfulConversionProvider")
    void toMapProducesCorrectDateAndTimeStrings(ConversionCase tc) {
        // GIVEN
        Object from = tc.from;
        Converter conv = tc.converter != null ? tc.converter : converter;
        // WHEN
        Map<?, ?> result = LocalDateTimeConversions.toMap(from, conv);
        // THEN
        assertNotNull(result, "Result map must not be null");
        assertEquals(tc.expectedDate, result.get(MapConversions.DATE), "Incorrect DATE value");
        assertEquals(tc.expectedTime, result.get(MapConversions.TIME), "Incorrect TIME value");
    }

    @Test
    void toMapThrowsNullPointerExceptionWhenFromIsNull() {
        // GIVEN
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toMap(from, converter), "A null 'from' argument should trigger NPE");
    }
}