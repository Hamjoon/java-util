package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Comparator;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentNavigableMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_lastKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private ConcurrentNavigableMapNullSafe<String, Integer> mapWithComparator;

    @BeforeEach
    void setupBeforeEach() {
        // Default map – natural ordering of String
        map = new ConcurrentNavigableMapNullSafe<>();
        // Map with a custom comparator (reverse order) to verify that null is still
        // considered the *last* element in the natural (ascending) view, regardless of comparator
        Comparator<String> reverse = Comparator.<String>reverseOrder();
        mapWithComparator = new ConcurrentNavigableMapNullSafe<>(reverse);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy
        map = null;
        mapWithComparator = null;
    }

    @Test
    void testLastKeyWithoutNull() {
        // Populate map with several keys; natural order: "a" < "b" < "c"
        map.put("a", 1);
        map.put("c", 3);
        map.put("b", 2);
        // The greatest key according to natural ordering is "c"
        assertEquals("c", map.lastKey());
        // Verify that removing the greatest key updates the result
        map.remove("c");
        assertEquals("b", map.lastKey());
        // Verify that an empty map throws NoSuchElementException (as per NavigableMap contract)
        map.clear();
        assertThrows(java.util.NoSuchElementException.class, map::lastKey);
    }

    @Test
    void testLastKeyWithNullKeyPresent() {
        // Insert normal keys and a null key; null is considered *last* in the ascending view
        map.put("x", 10);
        map.put("y", 20);
        map.put(null, 99);
        // Because null is treated as the greatest element, lastKey should return null
        assertNull(map.lastKey());
        // Removing the null key should cause the lastKey to fall back to the greatest non‑null key
        map.remove(null);
        assertEquals("y", map.lastKey());
    }

    @Test
    void testLastKeyWithCustomComparatorAndNullKey() {
        // Using a map with a reverse‑order comparator.
        // Even though the comparator reverses the natural order, the contract of
        // ConcurrentNavigableMapNullSafe still treats null as the *last* element in the
        // ascending view (i.e., the view presented by the map itself).
        mapWithComparator.put("a", 1);
        mapWithComparator.put("b", 2);
        mapWithComparator.put(null, 42);
        // The map view is still ascending (null considered last), so lastKey must be null
        assertNull(mapWithComparator.lastKey());
        // After removing the null key, the highest key according to the reverse comparator
        // is the *lowest* natural key, i.e., "a"
        mapWithComparator.remove(null);
        assertEquals("a", mapWithComparator.lastKey());
    }

    @Test
    void lastKey_normalBehavior_withoutNull() {
        // Map contains three non‑null keys "a", "b", "c". The natural ordering makes "c" greatest.
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals("c", map.lastKey(), "Expected the greatest key 'c' to be returned");
    }

    @Test
    void lastKey_normalBehavior_withNullPresent() {
        // Map contains null key and two non‑null keys "a", "b".
        // According to the class contract null is the greatest element, so lastKey() should be null.
        map.put(null, 0);
        map.put("a", 1);
        map.put("b", 2);
        assertNull(map.lastKey(), "When a null key is present it should be returned as the last key");
    }

    @Test
    void lastKey_emptyMap_throwsException() {
        // The map is empty; NavigableMap contract requires NoSuchElementException.
        assertTrue(map.isEmpty(), "Map should be empty before invoking lastKey()");
        assertThrows(NoSuchElementException.class, map::lastKey, "Calling lastKey() on an empty map must throw NoSuchElementException");
    }

    @Test
    void lastKey_onlyNullKey_returnsNull() {
        // Only a null key is stored.
        map.put(null, 123);
        assertNull(map.lastKey(), "When the only key is null, lastKey() must return null");
    }

    @Test
    void lastKey_customComparator_reverseOrder_withoutNull() {
        // Comparator orders strings in reverse: "c" < "b" < "a".
        // The greatest key according to this comparator is "a".
        mapWithComparator.put("c", 3);
        mapWithComparator.put("b", 2);
        mapWithComparator.put("a", 1);
        assertEquals("a", mapWithComparator.lastKey(), "With a reverse comparator the greatest key should be 'a'");
    }

    @Test
    void lastKey_afterRemovalOfGreatestKey_usingPollLastEntry() {
        // Initial keys: "a", "b", "c". Remove greatest via pollLastEntry().
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // pollLastEntry should remove "c"
        ConcurrentNavigableMap.Entry<String, Integer> removed = map.pollLastEntry();
        assertNotNull(removed, "pollLastEntry should return the removed entry");
        assertEquals("c", removed.getKey(), "Removed entry should be the greatest key 'c'");
        // Now the greatest key must be "b"
        assertEquals("b", map.lastKey(), "After removing 'c', lastKey() should return 'b'");
    }

    @Test
    void lastKey_mixedIntegerKeys() {
        // Use a map with Integer keys to verify that lastKey works with non‑String types.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(5, "five");
        intMap.put(17, "seventeen");
        intMap.put(42, "forty‑two");
        assertEquals(Integer.valueOf(42), intMap.lastKey(), "The greatest integer key (42) should be returned");
    }

    @Test
    void lastKey_incomparableKeys_throwsClassCastException() {
        // Map with heterogeneous key types that cannot be compared.
        ConcurrentNavigableMapNullSafe<Object, Integer> mixedMap = new ConcurrentNavigableMapNullSafe<>();
        mixedMap.put("a", 1);
        // Integer and String are not mutually comparable
        mixedMap.put(1, 2);
        // The underlying ConcurrentSkipListMap will attempt to compare the keys when lastKey() is called.
        assertThrows(ClassCastException.class, mixedMap::lastKey, "Mixing incomparable key types must result in ClassCastException");
    }

    @Test
    void lastKey_internalMapIsNull_throwsNullPointerException() throws Exception {
        // Simulate a corrupted instance where the internal map reference is null.
        ConcurrentNavigableMapNullSafe<String, Integer> brokenMap = new ConcurrentNavigableMapNullSafe<>();
        // Use reflection to set the protected field 'internalMap' (declared in AbstractConcurrentNullSafeMap) to null.
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(brokenMap, null);
        // Invoking lastKey() should now throw NullPointerException because it tries to call
        // ((ConcurrentSkipListMap) internalMap).lastKey() on a null reference.
        assertThrows(NullPointerException.class, brokenMap::lastKey, "If internalMap is null, lastKey() must throw NullPointerException");
    }
}
