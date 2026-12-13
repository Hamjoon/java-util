package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.AbstractMap.SimpleEntry;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_remove_Test {

    /* --------------------------------------------------------------------- */
    private static void setInternalVal(CompactMap<?, ?> map, Object newVal) throws Exception {
        Field f = CompactMap.class.getDeclaredField("val");
        f.setAccessible(true);
        f.set(map, newVal);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeFromEmptyMap_returnsNull_andLeavesMapEmpty() {
        // compactSize = 3 so we stay in the “empty” state for the whole test
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        assertTrue(map.isEmpty(), "Map should start empty");
        assertNull(map.remove("anyKey"), "Removing a non‑existent key must return null");
        assertTrue(map.isEmpty(), "Map must stay empty after a failed remove");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeSingleEntry_returnsValue_andMapBecomesEmpty() {
        CompactMap<String, Double> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Double> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        // put the single entry – this forces the internal “single entry” representation
        assertNull(map.put("value", 10.0d));
        assertEquals(1, map.size());
        Double removed = map.remove("value");
        assertEquals(10.0d, removed);
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeFromCompactArray_returnsCorrectValue_andLeavesRemainingEntry() {
        // compactSize = 4 → the map will stay in the compact‑array state while we have 2 entries
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 4;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // Populate two entries – this triggers the Object[] storage
        assertNull(map.put("a", 1));
        assertNull(map.put("b", 2));
        assertEquals(2, map.size());
        // Remove one
        Integer removed = map.remove("a");
        assertEquals(1, removed);
        assertEquals(1, map.size());
        // The remaining entry must still be accessible
        assertEquals(2, map.get("b"));
        // Removing the remaining entry should bring the map back to empty
        assertEquals(2, map.remove("b"));
        assertTrue(map.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeFromBackingMap_returnsValue_andKeepsOtherEntries() {
        // compactSize = 2 → after three puts the implementation will switch to a real Map
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 2;
            }

            @Override
            protected Map<String, String> getNewMap() {
                // Use a LinkedHashMap to preserve insertion order for deterministic tests
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // three entries force transition to the backing map
        assertNull(map.put("k1", "v1"));
        assertNull(map.put("k2", "v2"));
        assertNull(map.put("k3", "v3"));
        assertEquals(3, map.size());
        // Remove one entry
        String removed = map.remove("k2");
        assertEquals("v2", removed);
        assertEquals(2, map.size());
        // Verify the other two entries are still present
        assertEquals("v1", map.get("k1"));
        assertEquals("v3", map.get("k3"));
        // Removing a non‑existent key must return null
        assertNull(map.remove("doesNotExist"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeFromCompactArray_existingKey_returnsValue() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // manually craft the internal array: ["a",1,"b",2]
        Object[] internal = new Object[] { "a", 1, "b", 2 };
        setInternalVal(map, internal);
        assertEquals(2, map.size());
        Integer removed = map.remove("a");
        assertEquals(1, removed);
        // after removal the array should contain only the second pair
        assertEquals(1, map.size());
        assertEquals(2, map.get("b"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeFromCompactArray_nonExistingKey_returnsNull() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Object[] internal = new Object[] { "a", 1, "b", 2 };
        setInternalVal(map, internal);
        assertEquals(2, map.size());
        assertNull(map.remove("c"));
        // unchanged
        assertEquals(2, map.size());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeFromCompactArray_nullKey_present() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Object[] internal = new Object[] { null, 42, "x", 99 };
        setInternalVal(map, internal);
        assertEquals(2, map.size());
        Integer removed = map.remove(null);
        assertEquals(42, removed);
        assertEquals(1, map.size());
        assertEquals(99, map.get("x"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeFromCompactArray_nullKey_absent() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Object[] internal = new Object[] { "a", 1, "b", 2 };
        setInternalVal(map, internal);
        assertEquals(2, map.size());
        assertNull(map.remove(null));
        assertEquals(2, map.size());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeFromCompactArray_singleEntry_present() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Object[] internal = new Object[] { "solo", 99 };
        setInternalVal(map, internal);
        assertEquals(1, map.size());
        Integer removed = map.remove("solo");
        assertEquals(99, removed);
        assertTrue(map.isEmpty());
    }

    @Test
    void removeFromCompactArray_singleEntry_nonMatching() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Object[] internal = new Object[] { "solo", 99 };
        setInternalVal(map, internal);
        assertEquals(1, map.size());
        assertNull(map.remove("other"));
        assertEquals(1, map.size());
        assertEquals(99, map.get("solo"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeFromMap_existingKey_returnsValue() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 2;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Map<String, Integer> backing = new LinkedHashMap<>();
        backing.put("x", 10);
        backing.put("y", 20);
        setInternalVal(map, backing);
        assertEquals(2, map.size());
        Integer removed = map.remove("y");
        assertEquals(20, removed);
        assertEquals(1, map.size());
        assertEquals(10, map.get("x"));
    }

    @Test
    void removeFromMap_nonExistingKey_returnsNull() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 2;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Map<String, Integer> backing = new LinkedHashMap<>();
        backing.put("x", 10);
        backing.put("y", 20);
        setInternalVal(map, backing);
        assertEquals(2, map.size());
        assertNull(map.remove("z"));
        assertEquals(2, map.size());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeFromMap_nullKey_present() throws Exception {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 2;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Map<String, String> backing = new LinkedHashMap<>();
        backing.put(null, "nullValue");
        setInternalVal(map, backing);
        assertEquals(1, map.size());
        String removed = map.remove(null);
        assertEquals("nullValue", removed);
        assertTrue(map.isEmpty());
    }

    @Test
    void removeFromMap_nullKey_absent() throws Exception {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 2;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Map<String, String> backing = new LinkedHashMap<>();
        backing.put("a", "A");
        setInternalVal(map, backing);
        assertEquals(1, map.size());
        assertNull(map.remove(null));
        assertEquals(1, map.size());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeFromMap_keyWithNullValue() throws Exception {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 2;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Map<String, String> backing = new LinkedHashMap<>();
        backing.put("nil", null);
        setInternalVal(map, backing);
        assertEquals(1, map.size());
        // returns the stored null value
        assertNull(map.remove("nil"));
        assertTrue(map.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeFromCompactArray_keyWithNullValue() throws Exception {
        CompactMap<String, Object> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Object[] internal = new Object[] { "empty", null, "x", 5 };
        setInternalVal(map, internal);
        assertEquals(2, map.size());
        // returns stored null
        assertNull(map.remove("empty"));
        assertEquals(1, map.size());
        assertEquals(5, map.get("x"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeWithMismatchedKeyType_returnsNull() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 2;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Map<String, Integer> backing = new LinkedHashMap<>();
        backing.put("123", 5);
        setInternalVal(map, backing);
        assertEquals(1, map.size());
        // Integer key does not match String key
        assertNull(map.remove(123));
        assertEquals(1, map.size());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeWhenArraySizeEqualsCompactSize_threshold() throws Exception {
        // default in docs
        final int COMPACT_SIZE = 50;
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                // Return the constant directly to avoid any type‑inference issues
                return 50;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // Build an Object[] with 25 key/value pairs (size = 50)
        Object[] internal = new Object[COMPACT_SIZE];
        for (int i = 0; i < 25; i++) {
            internal[i * 2] = "key" + i;
            internal[i * 2 + 1] = i * 100;
        }
        // Ensure the target key is present (overwrite an existing key)
        internal[24] = "key25";
        internal[25] = 2500;
        setInternalVal(map, internal);
        // size() counts pairs, so expect 25 entries
        assertEquals(25, map.size());
        Integer removed = map.remove("key25");
        assertEquals(2500, removed);
        // after removal we have 24 entries → internal array length 48
        assertEquals(24, map.size());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeFromCorruptedOddLengthArray_throwsArrayIndexOutOfBounds() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // odd length array: 3 elements
        Object[] corrupted = new Object[] { "k1", 1, "k2" };
        setInternalVal(map, corrupted);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> map.remove("anyKey"));
    }

    @Test
    void removeFromCorruptedOddLengthArray_nullKey_throwsArrayIndexOutOfBounds() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // odd length array ending with a null key
        Object[] corrupted = new Object[] { "a", 10, null };
        setInternalVal(map, corrupted);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> map.remove(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeWhenInternalIsString_throwsClassCastException() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        setInternalVal(map, "not a map nor array");
        assertThrows(ClassCastException.class, () -> map.remove("irrelevant"));
    }

    @Test
    void removeWhenInternalIsInteger_throwsClassCastException() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        setInternalVal(map, Integer.valueOf(42));
        assertThrows(ClassCastException.class, () -> map.remove(123));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeWhenInternalIsNull_throwsNullPointerException() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        setInternalVal(map, null);
        assertThrows(NullPointerException.class, () -> map.remove("any"));
    }

    @Test
    void removeWhenInternalIsNull_andKeyIsNull_throwsNullPointerException() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        setInternalVal(map, null);
        assertThrows(NullPointerException.class, () -> map.remove(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeSingleEntryMapEntry_matchingKey_returnsValue_andEmptiesMap() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        SimpleEntry<String, Integer> entry = new SimpleEntry<>("k", 100);
        setInternalVal(map, entry);
        assertEquals(1, map.size());
        Integer removed = map.remove("k");
        assertEquals(100, removed);
        assertTrue(map.isEmpty());
    }

    @Test
    void removeSingleEntryMapEntry_nonMatchingKey_returnsNull_andLeavesIntact() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        SimpleEntry<String, Integer> entry = new SimpleEntry<>("k", 100);
        setInternalVal(map, entry);
        assertEquals(1, map.size());
        assertNull(map.remove("other"));
        assertEquals(1, map.size());
        // internal entry should still be present
        assertEquals(100, map.get("k"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeSingleEntryMap_matchingKey_returnsValue_andEmptiesMap() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Map<String, Integer> singleMap = new LinkedHashMap<>();
        singleMap.put("only", 777);
        setInternalVal(map, singleMap);
        assertEquals(1, map.size());
        Integer removed = map.remove("only");
        assertEquals(777, removed);
        assertTrue(map.isEmpty());
    }

    @Test
    void removeSingleEntryMap_nonMatchingKey_returnsNull_andLeavesMap() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Map<String, Integer> singleMap = new LinkedHashMap<>();
        singleMap.put("only", 777);
        setInternalVal(map, singleMap);
        assertEquals(1, map.size());
        assertNull(map.remove("missing"));
        assertEquals(1, map.size());
        assertEquals(777, map.get("only"));
    }
}
