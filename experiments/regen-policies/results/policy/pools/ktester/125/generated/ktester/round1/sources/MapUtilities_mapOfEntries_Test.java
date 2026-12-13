package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

// Mockito not actually used, but kept from template
@ExtendWith(MockitoExtension.class)
class MapUtilities_mapOfEntries_Test {

    /**
     * Supplies the two edge‑case inputs for the above parameterised test:
     * <ul>
     *   <li>{@code null}</li>
     *   <li>an empty {@code Map.Entry[]} array</li>
     * </ul>
     */
    private static Stream<Arguments> nullOrEmptyProvider() {
        return Stream.of(Arguments.of((Map.Entry<String, Integer>[]) null), Arguments.of((Map.Entry<String, Integer>[]) new Map.Entry[0]));
    }

    @Test
    void mapOfEntries_returnsEmptyUnmodifiableMapWhenNullOrEmpty() {
        // null argument
        Map<String, Integer> nullResult = MapUtilities.mapOfEntries((Map.Entry<String, Integer>[]) null);
        assertNotNull(nullResult);
        assertTrue(nullResult.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> nullResult.put("a", 1));
        // empty array
        Map<String, Integer> emptyResult = MapUtilities.mapOfEntries();
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> emptyResult.put("b", 2));
    }

    @Test
    void mapOfEntries_buildsMapFromProvidedEntries() {
        // Arrange – three distinct entries
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("one", 1);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("two", 2);
        Map.Entry<String, Integer> e3 = new AbstractMap.SimpleEntry<>("three", 3);
        // Act
        Map<String, Integer> result = MapUtilities.mapOfEntries(e1, e2, e3);
        // Assert – size and individual values
        assertEquals(3, result.size(), "Map should contain three entries");
        assertEquals(1, result.get("one"));
        assertEquals(2, result.get("two"));
        assertEquals(3, result.get("three"));
        // Assert – insertion order is preserved (LinkedHashMap semantics)
        var expectedOrder = new LinkedHashMap<String, Integer>();
        expectedOrder.put("one", 1);
        expectedOrder.put("two", 2);
        expectedOrder.put("three", 3);
        assertEquals(expectedOrder, result, "Map should preserve insertion order");
    }

    @Test
    void mapOfEntries_overwritesDuplicateKeysAndKeepsLastValue() {
        // Arrange – duplicate key "dup" appears twice
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("dup", 1);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("dup", 2);
        Map.Entry<String, Integer> e3 = new AbstractMap.SimpleEntry<>("unique", 3);
        // Act
        Map<String, Integer> result = MapUtilities.mapOfEntries(e1, e2, e3);
        // Assert – the second value overwrites the first
        assertEquals(2, result.get("dup"));
        assertEquals(3, result.get("unique"));
        assertEquals(2, result.size(), "Map should contain only two distinct keys");
    }

    @Test
    void mapOfEntries_throwsNPEWhenAnyEntryIsNull() {
        // Arrange – one good entry and one null entry
        Map.Entry<String, Integer> good = new AbstractMap.SimpleEntry<>("good", 10);
        Map.Entry<String, Integer> bad = null;
        // Act & Assert
        NullPointerException ex = assertThrows(NullPointerException.class, () -> MapUtilities.mapOfEntries(good, bad));
        assertEquals("Entries must not be null.", ex.getMessage(), "Exception message should match the contract");
    }

    @Test
    void mapOfEntries_returnsUnmodifiableMap() {
        // Arrange – two normal entries
        Map.Entry<String, String> e1 = new AbstractMap.SimpleEntry<>("k1", "v1");
        Map.Entry<String, String> e2 = new AbstractMap.SimpleEntry<>("k2", "v2");
        // Act
        Map<String, String> result = MapUtilities.mapOfEntries(e1, e2);
        // Assert – any mutating operation must fail
        assertThrows(UnsupportedOperationException.class, () -> result.put("k3", "v3"));
        assertThrows(UnsupportedOperationException.class, () -> result.remove("k1"));
        assertThrows(UnsupportedOperationException.class, result::clear);
    }

    /**
     * Verifies that a {@code null} array or an empty array yields an empty,
     * unmodifiable {@link LinkedHashMap}.
     */
    @ParameterizedTest(name = "{index} => entries={0}")
    @MethodSource("nullOrEmptyProvider")
    void mapOfEntries_nullOrEmpty_returnsEmptyUnmodifiableMap(Map.Entry<String, Integer>[] entries) {
        Map<String, Integer> result = MapUtilities.mapOfEntries(entries);
        assertNotNull(result, "Resulting map must never be null");
        assertTrue(result.isEmpty(), "Map should be empty for null or empty input");
        // The map must be immutable – any mutating operation should throw
        assertThrows(UnsupportedOperationException.class, () -> result.put("a", 1));
        assertThrows(UnsupportedOperationException.class, () -> result.remove("a"));
        assertThrows(UnsupportedOperationException.class, result::clear);
    }

    @Test
    void mapOfEntries_allowsNullKeyOrValueInsideEntry() {
        // Arrange – entry with a null key and another with a null value
        Map.Entry<String, String> nullKey = new AbstractMap.SimpleEntry<>(null, "value");
        Map.Entry<String, String> nullValue = new AbstractMap.SimpleEntry<>("key", null);
        // Act
        Map<String, String> result = MapUtilities.mapOfEntries(nullKey, nullValue);
        // Assert – map contains the null key and null value as expected
        assertTrue(result.containsKey(null), "Map should contain the null key");
        assertEquals("value", result.get(null));
        assertTrue(result.containsValue(null), "Map should contain the null value");
        assertNull(result.get("key"), "Value for 'key' should be null");
        // The map must still be immutable
        assertThrows(UnsupportedOperationException.class, () -> result.put("new", "val"));
    }
}
