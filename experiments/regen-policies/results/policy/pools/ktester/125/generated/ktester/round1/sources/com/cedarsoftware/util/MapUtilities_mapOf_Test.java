package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MapUtilities_mapOf_Test {

    /* ---------------------------------------------------------------------- */
    @Test
    void mapOfCreatesUnmodifiableLinkedHashMapWithCorrectEntries() {
        Map<String, Integer> result = MapUtilities.mapOf("one", 1, "two", 2, "three", 3);
        // Verify content
        assertEquals(3, result.size());
        assertEquals(1, result.get("one"));
        assertEquals(2, result.get("two"));
        assertEquals(3, result.get("three"));
        // Verify insertion order (LinkedHashMap preserves order)
        Iterator<String> keyIter = result.keySet().iterator();
        assertEquals("one", keyIter.next());
        assertEquals("two", keyIter.next());
        assertEquals("three", keyIter.next());
        // Verify immutability
        assertThrows(UnsupportedOperationException.class, () -> result.put("four", 4));
        assertThrows(UnsupportedOperationException.class, () -> result.remove("one"));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void mapOfWithNullReturnsEmptyUnmodifiableMap() {
        // Use a concrete type for the map so we can call put() in the lambda.
        Map<Object, Object> result = MapUtilities.mapOf((Object[]) null);
        assertTrue(result.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> result.put("x", "y"));
    }

    @Test
    void mapOfWithNoArgumentsReturnsEmptyUnmodifiableMap() {
        // Use a concrete type for the map so we can call put() in the lambda.
        Map<Object, Object> result = MapUtilities.mapOf();
        assertTrue(result.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> result.put("x", "y"));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void mapOfWithOddNumberOfArgumentsThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapUtilities.mapOf("onlyKey"));
        assertTrue(ex.getMessage().contains("Invalid number of arguments"));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void mapOfExceedingMaximumEntriesThrows() {
        // Build 11 key/value pairs (22 objects)
        Object[] many = new Object[22];
        for (int i = 0; i < 22; i++) {
            // simple integer values; even indices are keys, odd are values
            many[i] = i;
        }
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapUtilities.mapOf(many));
        assertTrue(ex.getMessage().contains("Too many entries"));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void mapOfAcceptsNullKeysAndValues() {
        Map<String, String> result = MapUtilities.mapOf(null, "nullKey", "nullValue", null, "bothNull", null);
        assertEquals(3, result.size());
        assertEquals("nullKey", result.get(null));
        assertNull(result.get("nullValue"));
        assertNull(result.get("bothNull"));
        // Still unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> result.put("newKey", "newValue"));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void mapOfGenericInferenceWorks() {
        // The compiler should infer <Integer, String>
        Map<Integer, String> map = MapUtilities.mapOf(1, "one", 2, "two");
        assertEquals("one", map.get(1));
        assertEquals("two", map.get(2));
        assertThrows(UnsupportedOperationException.class, () -> map.clear());
    }
}
