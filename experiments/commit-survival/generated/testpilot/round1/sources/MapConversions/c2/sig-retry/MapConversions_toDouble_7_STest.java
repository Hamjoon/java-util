package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Unit tests for {@link MapConversions#toDouble(Map, Converter)}.
 *
 * The original test passed raw values (e.g., Integer, String) directly to the method,
 * which caused a {@code ClassCastException} because {@code toDouble} expects a {@code Map}
 * containing the value under a specific key (by convention the key is {@code "value"}).
 *
 * These tests construct the appropriate {@code Map<String,Object>} payloads and verify
 * the conversion logic for various scenarios.
 */
public class MapConversions_toDouble_7_STest {

    @Test
    public void testToDouble_withNumericInteger() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        Map<String, Object> map = new HashMap<>();
        map.put("value", 123); // Integer value

        // Act
        Double result = MapConversions.toDouble(map, converter);

        // Assert
        assertEquals(Double.valueOf(123.0), result);
    }

    @Test
    public void testToDouble_withNumericString() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        Map<String, Object> map = new HashMap<>();
        map.put("value", "45.67"); // String that can be parsed as a double

        // Act
        Double result = MapConversions.toDouble(map, converter);

        // Assert
        assertEquals(Double.valueOf(45.67), result);
    }

    @Test
    public void testToDouble_withInvalidString() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        Map<String, Object> map = new HashMap<>();
        map.put("value", "not a number"); // Non‑numeric string

        // Act
        Double result = MapConversions.toDouble(map, converter);

        // Assert
        assertNull(result);
    }

    @Test
    public void testToDouble_withNullMap() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // Act
        Double result = MapConversions.toDouble(null, converter);

        // Assert
        assertNull(result);
    }

    @Test
    public void testToDouble_withMissingValueKey() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        Map<String, Object> map = new HashMap<>(); // No "value" entry

        // Act
        Double result = MapConversions.toDouble(map, converter);

        // Assert
        assertNull(result);
    }
}
