package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toMap_Test {

    /**
     * Mocked Converter – the method under test does not use it, but the signature requires it.
     */
    @Mock
    private Converter mockConverter;

    @Test
    @DisplayName("toMap should return a map containing the ISO‑8601 string of the LocalDate")
    void toMap_convertsLocalDateToMap() {
        // GIVEN
        LocalDate source = LocalDate.of(2023, 5, 17);
        // WHEN
        Map<String, Object> result = LocalDateConversions.toMap(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertEquals(source.toString(), result.get(MapConversions.DATE), "Map entry for key MapConversions.DATE must match LocalDate.toString()");
    }

    /* --------------------------------------------------------------
     * Group: toMap - valid LocalDate conversion
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("toMap should return a map containing the ISO‑8601 string of a valid LocalDate")
    void toMap_validLocalDate() {
        // GIVEN
        LocalDate source = LocalDate.of(2023, 8, 15);
        // WHEN
        Map<String, Object> result = LocalDateConversions.toMap(source, null);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertEquals(source.toString(), result.get(MapConversions.DATE), "Map entry for key MapConversions.DATE must match LocalDate.toString()");
    }

    /* --------------------------------------------------------------
     * Group: toMap - null from
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("toMap should throw NullPointerException when the source object is null")
    void toMap_nullFrom_throwsNPE() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toMap(nullSource, null), "Casting null to LocalDate and calling toString() should throw NPE");
    }

    /* --------------------------------------------------------------
     * Group: toMap - non‑LocalDate input
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("toMap should throw ClassCastException when the source is not a LocalDate")
    void toMap_nonLocalDateInput_throwsClassCastException() {
        // GIVEN
        String notALocalDate = "2023-08-15";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toMap(notALocalDate, null), "Explicit cast to LocalDate should fail for a String argument");
    }

    /* --------------------------------------------------------------
     * Group: toMap - non‑null converter
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("toMap ignores a non‑null Converter and still returns the correct map")
    void toMap_nonNullConverter_ignored() {
        // GIVEN
        LocalDate source = LocalDate.of(2023, 8, 15);
        // mockConverter is injected by MockitoExtension and is non‑null
        // WHEN
        Map<String, Object> result = LocalDateConversions.toMap(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(source.toString(), result.get(MapConversions.DATE), "Map entry must contain the ISO‑8601 string regardless of the Converter argument");
    }

    /* --------------------------------------------------------------
     * Group: toMap - leap day
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("toMap correctly handles a leap‑year date")
    void toMap_leapDay() {
        // GIVEN
        LocalDate leapDay = LocalDate.of(2020, 2, 29);
        // WHEN
        Map<String, Object> result = LocalDateConversions.toMap(leapDay, null);
        // THEN
        assertEquals("2020-02-29", result.get(MapConversions.DATE), "Leap‑year date should be formatted as ISO‑8601 string");
    }

    /* --------------------------------------------------------------
     * Group: toMap - minimum LocalDate
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("toMap correctly handles LocalDate.MIN")
    void toMap_minimumLocalDate() {
        // GIVEN
        // -999999999-01-01
        LocalDate min = LocalDate.MIN;
        // WHEN
        Map<String, Object> result = LocalDateConversions.toMap(min, null);
        // THEN
        assertEquals("-999999999-01-01", result.get(MapConversions.DATE), "Minimum LocalDate should be represented correctly");
    }

    /* --------------------------------------------------------------
     * Group: toMap - maximum LocalDate
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("toMap correctly handles LocalDate.MAX")
    void toMap_maximumLocalDate() {
        // GIVEN
        // +999999999-12-31
        LocalDate max = LocalDate.MAX;
        // WHEN
        Map<String, Object> result = LocalDateConversions.toMap(max, null);
        // THEN
        assertEquals("+999999999-12-31", result.get(MapConversions.DATE), "Maximum LocalDate should be represented correctly");
    }
}
