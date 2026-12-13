package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.LocalDateTime;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toMap_Test {

    /**
     * Mocked options supplied to the {@link Converter} constructor.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * Instance of {@link Converter} used in the tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter constructor expects a non‑null ConverterOptions.
        // We mock it to return an empty overrides map so that the static USER_DB
        // is not polluted with test data.
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        converter = new Converter(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        converter = null;
    }

    /**
     * Parameter source for valid conversion scenarios.
     * Each element is an array: { LocalDate to convert, expected ISO‑8601 string, Converter to use }.
     */
    private static Stream<Arguments> validScenarios() {
        return Stream.of(// converter = null
        Arguments.of(LocalDate.of(2023, 5, 17), "2023-05-17", null), // converter = real instance (created in @BeforeEach)
        Arguments.of(LocalDate.of(1970, 1, 1), "1970-01-01", "real"));
    }

    private static Stream<Arguments> invalidTypeScenarios() {
        return Stream.of(Arguments.of("not a date"), Arguments.of(LocalDateTime.now()));
    }

    private static Stream<Arguments> boundaryDateScenarios() {
        return Stream.of(Arguments.of(LocalDate.MIN, "-999999999-01-01"), Arguments.of(LocalDate.MAX, "999999999-12-31"), // leap day
        Arguments.of(LocalDate.of(2000, 2, 29), "2000-02-29"));
    }

    @Test
    void toMap_returnsMapWithDateKeyAndStringValue() {
        // GIVEN
        // any arbitrary date
        LocalDate input = LocalDate.of(2023, 5, 17);
        // WHEN
        Map<String, Object> result = LocalDateConversions.toMap(input, converter);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertEquals(input.toString(), result.get(MapConversions.DATE), "Map value should be the ISO‑8601 string representation of the LocalDate");
    }

    @Test
    void toMap_nullInput_throwsNullPointerException() {
        // GIVEN
        LocalDate input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toMap(input, converter), "Passing a null LocalDate should result in NPE");
    }

    @ParameterizedTest(name = "toMap({0}) with converter={2} produces map with date \"{1}\"")
    @MethodSource("validScenarios")
    void toMap_validScenarios(LocalDate input, String expectedString, String converterFlag) {
        // GIVEN
        Converter usedConverter = "real".equals(converterFlag) ? converter : null;
        // WHEN
        Map<String, Object> result = LocalDateConversions.toMap(input, usedConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertEquals(expectedString, result.get(MapConversions.DATE), "Map value must be the ISO‑8601 representation of the LocalDate");
    }

    @ParameterizedTest(name = "toMap({0}) should throw ClassCastException")
    @MethodSource("invalidTypeScenarios")
    void toMap_invalidType_throwsClassCastException(Object badInput) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toMap(badInput, null), "Supplying a non‑LocalDate object must result in ClassCastException");
    }

    @ParameterizedTest(name = "toMap({0}) should produce date string \"{1}\"")
    @MethodSource("boundaryDateScenarios")
    void toMap_boundaryDates(LocalDate input, String expectedString) {
        // WHEN
        Map<String, Object> result = LocalDateConversions.toMap(input, null);
        // THEN
        assertEquals(expectedString, result.get(MapConversions.DATE), "Boundary date must be formatted correctly");
    }

    @Test
    void toMap_returnedMapIsMutable() {
        // GIVEN
        LocalDate input = LocalDate.of(2023, 5, 17);
        // WHEN
        Map<String, Object> result = LocalDateConversions.toMap(input, null);
        // THEN – the map should allow additional entries without throwing
        assertDoesNotThrow(() -> result.put("extra", "value"), "The returned map should be mutable");
        assertEquals(2, result.size(), "Map should contain the original entry plus the new one");
        assertEquals("value", result.get("extra"), "New entry must be stored correctly");
    }
}