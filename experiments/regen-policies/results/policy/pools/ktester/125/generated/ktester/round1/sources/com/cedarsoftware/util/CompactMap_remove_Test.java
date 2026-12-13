package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;

class CompactMap_remove_Test {

    /* --------------------------------------------------------------
     *  1.  Removing from an empty map
     * -------------------------------------------------------------- */
    @Test
    void removeFromEmptyMap_returnsNullAndLeavesSizeZero() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        assertTrue(map.isEmpty(), "Map should start empty");
        assertNull(map.remove("anyKey"), "Removing a non‑existent key must return null");
        assertTrue(map.isEmpty(), "Map must stay empty after a failed remove");
    }

    /* --------------------------------------------------------------
     *  2.  Removing the only entry (single‑value optimisation)
     * -------------------------------------------------------------- */
    @Test
    void removeSingleEntry_returnsValueAndEmptiesMap() {
        CompactMap<String, Double> map = new CompactMap<>() {

            @Override
            protected String getSingleValueKey() {
                return "value";
            }

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Double> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        // put the single entry using the special key
        assertNull(map.put("value", 10.0d), "First put must return null");
        assertEquals(1, map.size());
        Double removed = map.remove("value");
        assertEquals(10.0d, removed, "Removed value must match the stored one");
        assertEquals(0, map.size(), "Map must be empty after removing the only entry");
        assertTrue(map.isEmpty());
    }

    /* --------------------------------------------------------------
     *  3.  Removing from a compact array (size 2 … compactSize)
     * -------------------------------------------------------------- */
    @Test
    void removeFromCompactArray_transitionsCorrectly() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        // Fill the map with two entries – this forces the internal Object[] representation
        assertNull(map.put("a", 1));
        assertNull(map.put("b", 2));
        assertEquals(2, map.size());
        // Remove one entry
        Integer removed = map.remove("a");
        assertEquals(1, removed);
        assertEquals(1, map.size());
        // The map should now be in the single‑entry state; removing the last entry empties it
        removed = map.remove("b");
        assertEquals(2, removed);
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
    }

    /* --------------------------------------------------------------
     *  4.  Removing from a backing map (size > compactSize)
     * -------------------------------------------------------------- */
    @Test
    void removeFromBackingMap_behavesLikeStandardMap() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() // trigger backing map after 2 entries
            {
                return 2;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        // Add three entries – after the third, CompactMap switches to a regular Map
        assertNull(map.put("k1", "v1"));
        assertNull(map.put("k2", "v2"));
        assertNull(map.put("k3", "v3"));
        assertEquals(3, map.size());
        // Remove a key that exists
        String removed = map.remove("k2");
        assertEquals("v2", removed);
        assertEquals(2, map.size());
        // Removing a non‑existent key returns null and does not change size
        assertNull(map.remove("doesNotExist"));
        assertEquals(2, map.size());
    }

    /* --------------------------------------------------------------
     *  5.  Removing a null key when the map contains a null entry
     * -------------------------------------------------------------- */
    @Test
    void removeNullKey_whenNullEntryExists_returnsValueAndEmptiesMap() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        // put a null key
        assertNull(map.put(null, "nullValue"));
        assertEquals(1, map.size());
        // removal of the null key should succeed
        String removed = map.remove(null);
        assertEquals("nullValue", removed);
        assertTrue(map.isEmpty(), "Map must be empty after removing the only entry");
    }

    /* --------------------------------------------------------------
     *  6.  Removing a null key from an empty map (already covered but kept for completeness)
     * -------------------------------------------------------------- */
    @Test
    void removeNullKey_fromEmptyMap_returnsNull() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        assertTrue(map.isEmpty());
        assertNull(map.remove(null));
        assertTrue(map.isEmpty());
    }

    /* --------------------------------------------------------------
     *  7.  Case‑insensitive removal
     * -------------------------------------------------------------- */
    @Test
    void removeCaseInsensitiveKey_returnsValue() {
        // Build a case‑insensitive CompactMap via the builder API
        CompactMap<String, String> map = CompactMap.<String, String>builder().caseSensitive(// disable case sensitivity
        false).build();
        // Populate with a mixed‑case key
        assertNull(map.put("Key", "valueCase"));
        assertEquals(1, map.size());
        // Removal using a differently‑cased key must succeed
        String removed = map.remove("kEy");
        assertEquals("valueCase", removed);
        assertTrue(map.isEmpty(), "Map should be empty after removal");
    }

    /* --------------------------------------------------------------
     *  8.  Removing from an unmodifiable backing map
     * -------------------------------------------------------------- */
    @Test
    void removeFromUnmodifiableMap_throwsUnsupportedOperationException() throws Exception {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 2;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        // Fill the map so it switches to the backing‑map representation
        map.put("a", "1");
        map.put("b", "2");
        map.put("c", "3");
        assertEquals(3, map.size());
        // Replace the internal map with an unmodifiable view via reflection
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> backing = (Map<String, String>) valField.get(map);
        Map<String, String> unmodifiable = Collections.unmodifiableMap(backing);
        valField.set(map, unmodifiable);
        // Attempting to remove must propagate the UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> map.remove("b"));
    }

    /* --------------------------------------------------------------
     *  9.  Corrupted compact array (odd length) triggers ArrayIndexOutOfBoundsException
     * -------------------------------------------------------------- */
    @Test
    void removeFromCorruptedCompactArray_throwsArrayIndexOutOfBoundsException() throws Exception {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        // Force the internal representation to a malformed Object[]
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        // An odd‑length array (e.g., only a key without a matching value)
        Object[] corrupted = new Object[] { "alpha" };
        valField.set(map, corrupted);
        // The remove implementation will try to read the missing value element
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> map.remove("alpha"));
    }

    /* --------------------------------------------------------------
     * 10.  Internal val set to null triggers NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void removeWhenInternalValIsNull_throwsNullPointerException() throws Exception {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        // Directly nullify the private field
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(map, null);
        // Any remove call now dereferences a null field inside handleSingleEntryRemove
        assertThrows(NullPointerException.class, () -> map.remove("anyKey"));
    }

    /* --------------------------------------------------------------
     * 11.  Parameterized test for null‑key removal in two distinct states
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @CsvSource({ "'empty map',          'empty',   'null',    'null'", "'map with null key', 'nullKey', 'null',    'nullValue'" })
    void removeNullKeyParameterized(String description, String state, String keyLiteral, String expectedLiteral) throws Exception {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        // Prepare the map according to the requested state
        if ("nullKey".equals(state)) {
            map.put(null, "nullValue");
            assertEquals(1, map.size());
        }
        // Perform removal
        String result = map.remove(null);
        String expected = "null".equals(expectedLiteral) ? null : expectedLiteral;
        assertEquals(expected, result, description);
    }
}
