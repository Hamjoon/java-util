package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toMap_Test {

    /**
     * Mocked {@link Converter} – the method under test does not use it, but the signature requires it.
     */
    @Mock
    private Converter converter;

    /**
     * Auto‑closeable handle for the Mockito session.
     */
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        mocks.close();
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> validLocalDateTimeProvider() {
        // Create a mock Converter for the non‑null case – we do not need any behaviour from it.
        Converter mockConverter = Mockito.mock(Converter.class);
        return Stream.of(arguments("Proper LocalDateTime instance (2023‑08‑15T13:45:30) with null converter", LocalDateTime.of(2023, 8, 15, 13, 45, 30), null, "2023-08-15", "13:45:30"), arguments("Proper LocalDateTime instance (1999‑12‑31T23:59:59.999) with non‑null converter", LocalDateTime.of(1999, 12, 31, 23, 59, 59, 999_000_000), mockConverter, "1999-12-31", "23:59:59.999"));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> boundaryLocalDateTimeProvider() {
        return Stream.of(arguments("LocalDateTime.MIN", LocalDateTime.MIN, "-999999999-01-01", "00:00"), arguments("LocalDateTime.MAX", LocalDateTime.MAX, "999999999-12-31", "23:59:59.999999999"));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> invalidTypeProvider() {
        return Stream.of(arguments("Supplying a java.util.Date should cause ClassCastException", new java.util.Date()), arguments("Supplying a String representation should cause ClassCastException", "2023-08-15T13:45:30"));
    }

    @Test
    void toMapProducesMapWithDateAndTimeStrings() {
        // GIVEN
        LocalDateTime now = LocalDateTime.of(2023, 5, 17, 14, 23, 45, 123_000_000);
        // WHEN
        Map<?, ?> result = LocalDateTimeConversions.toMap(now, converter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        // The keys are defined in MapConversions
        String expectedDate = now.toLocalDate().toString();
        String expectedTime = now.toLocalTime().toString();
        assertEquals(expectedDate, result.get(MapConversions.DATE), "DATE entry should match the LocalDate string");
        assertEquals(expectedTime, result.get(MapConversions.TIME), "TIME entry should match the LocalTime string");
    }

    @Test
    void toMapThrowsClassCastExceptionWhenSourceIsNotLocalDateTime() {
        // GIVEN
        Object notALocalDateTime = "2023-05-17T14:23:45";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toMap(notALocalDateTime, converter), "Providing a non‑LocalDateTime source must result in ClassCastException");
    }

    /**
     * Parameterized test covering the two valid {@link LocalDateTime} scenarios
     * described in the JSON test cases.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validLocalDateTimeProvider")
    void toMapProducesCorrectMapForValidInputs(String description, LocalDateTime input, Converter suppliedConverter, String expectedDate, String expectedTime) {
        // WHEN
        Map<?, ?> result = LocalDateTimeConversions.toMap(input, suppliedConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertEquals(expectedDate, result.get(MapConversions.DATE), "DATE entry mismatch");
        assertEquals(expectedTime, result.get(MapConversions.TIME), "TIME entry mismatch");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryLocalDateTimeProvider")
    void toMapHandlesBoundaryValues(String description, LocalDateTime input, String expectedDate, String expectedTime) {
        // WHEN
        Map<?, ?> result = LocalDateTimeConversions.toMap(input, null);
        // THEN
        assertNotNull(result);
        assertEquals(expectedDate, result.get(MapConversions.DATE));
        assertEquals(expectedTime, result.get(MapConversions.TIME));
    }

    @Test
    void toMapOmitsFractionWhenNanosecondIsZero() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 0, 0, 0, 0);
        // WHEN
        Map<?, ?> result = LocalDateTimeConversions.toMap(ldt, null);
        // THEN
        assertEquals("2023-01-01", result.get(MapConversions.DATE));
        assertEquals("00:00", result.get(MapConversions.TIME));
    }

    @Test
    void toMapThrowsNullPointerExceptionWhenSourceIsNull() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toMap(nullSource, null), "A null `from` argument should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidTypeProvider")
    void toMapThrowsClassCastExceptionForInvalidSource(String description, Object invalidSource) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toMap(invalidSource, null), description);
    }
}
