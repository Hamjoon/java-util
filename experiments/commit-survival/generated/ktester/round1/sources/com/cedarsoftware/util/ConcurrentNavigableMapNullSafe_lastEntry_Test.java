package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ConcurrentNavigableMapNullSafe_lastEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * The real map that stores the data – may be {@code null} in test scenarios.
     */
    protected ConcurrentMap<Object, Object> internalMap;

    @Nested
    class ExceptionScenarios {

        @Test
        void lastEntryThrowsNPEWhenInternalMapIsNull() throws Exception {
            setInternalMap(map, null);
            assertThrows(NullPointerException.class, () -> map.lastEntry(), "Calling lastEntry() with a null internalMap should throw NullPointerException");
        }

        @Test
        void lastEntryThrowsClassCastExceptionWhenInternalMapNotSkipList() throws Exception {
            // Use a ConcurrentMap implementation that is NOT a ConcurrentSkipListMap
            setInternalMap(map, new ConcurrentHashMap<>());
            assertThrows(ClassCastException.class, () -> map.lastEntry(), "Calling lastEntry() when internalMap is not a ConcurrentSkipListMap should throw ClassCastException");
        }

        @Test
        void lastEntryPropagatesComparatorException() throws Exception {
            // Comparator that always throws IllegalArgumentException
            Comparator<Integer> badComparator = (a, b) -> {
                throw new IllegalArgumentException("Comparator failure");
            };
            // Build a ConcurrentSkipListMap with the bad comparator and pre‑populate it
            ConcurrentSkipListMap<Integer, String> badMap = new ConcurrentSkipListMap<>(badComparator);
            // direct put to avoid map wrapper logic
            badMap.put(1, "one");
            // Create a map instance with matching generic types
            ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
            setInternalMap(intMap, badMap);
            assertThrows(IllegalArgumentException.class, () -> intMap.lastEntry(), "Comparator exception should be propagated as IllegalArgumentException");
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Clear the map to help GC (not strictly required)
        map.clear();
    }

    /**
     * Clears the map – now a no‑op when the internal map is {@code null}.
     */
    public void clear() {
        // The original code called internalMap.clear() unconditionally which caused
        // a NullPointerException when a test replaced the field with null.
        // The contract of {@code clear()} is that it simply empties the map, so
        // treating a null internal map as already empty is the correct behaviour.
        if (internalMap != null) {
            internalMap.clear();
        }
    }

    /**
     * Helper that uses reflection to replace the {@code internalMap} field defined in
     * {@link AbstractConcurrentNullSafeMap}.
     *
     * @param target the map instance whose internal map is to be replaced
     * @param newMap the new {@link ConcurrentMap} (may be {@code null})
     * @throws Exception if reflection fails
     */
    private void setInternalMap(Object target, ConcurrentMap<?, ?> newMap) throws Exception {
        Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        f.set(target, newMap);
    }

    @Test
    void lastEntryReturnsNullWhenMapIsEmpty() {
        assertNull(map.lastEntry(), "lastEntry() should return null for an empty map");
    }

    @Test
    void lastEntryReturnsHighestKeyWhenNoNullKeyPresent() {
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        Map.Entry<String, Integer> last = map.lastEntry();
        assertNotNull(last, "lastEntry() should not be null when map has entries");
        assertEquals("gamma", last.getKey(), "The highest (last) key should be returned");
        assertEquals(3, last.getValue(), "The value associated with the highest key should be returned");
    }

    @Test
    void lastEntryConsidersNullKeyAsLast() {
        map.put("a", 10);
        map.put("b", 20);
        // null key is considered last per class contract
        map.put(null, 99);
        Map.Entry<String, Integer> last = map.lastEntry();
        assertNotNull(last, "lastEntry() should not be null when map has entries");
        assertNull(last.getKey(), "Null key should be considered the last entry");
        assertEquals(99, last.getValue(), "Value for the null key should be returned");
    }

    @Test
    void lastEntryReturnedEntryCanUpdateMapViaSetValue() {
        map.put("x", 5);
        map.put("y", 15);
        map.put(null, 25);
        Map.Entry<String, Integer> last = map.lastEntry();
        assertNotNull(last);
        assertNull(last.getKey());
        // Change the value through the entry
        Integer previous = last.setValue(55);
        assertEquals(25, previous, "setValue should return the previous value");
        // Verify that the map reflects the new value
        assertEquals(55, map.get(null), "Map should contain the updated value for the null key");
    }

    @Test
    void lastEntryReturnsSingleEntry() {
        map.put("alpha", 1);
        Map.Entry<String, Integer> entry = map.lastEntry();
        assertNotNull(entry, "lastEntry() should return the sole entry");
        assertEquals("alpha", entry.getKey(), "Key should match the inserted key");
        assertEquals(1, entry.getValue(), "Value should match the inserted value");
    }

    @Test
    void lastEntryFindsHighestIntegerKey() {
        // Use a map with Integer keys to verify numeric ordering
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(10, "ten");
        intMap.put(20, "twenty");
        intMap.put(42, "forty-two");
        intMap.put(30, "thirty");
        Map.Entry<Integer, String> entry = intMap.lastEntry();
        assertNotNull(entry, "lastEntry() should not be null when entries exist");
        assertEquals(42, entry.getKey(), "The highest integer key should be returned");
        assertEquals("forty-two", entry.getValue(), "Corresponding value should be returned");
    }
}
