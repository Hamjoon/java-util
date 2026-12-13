package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map.Entry;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_higherEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to aid GC (not strictly necessary)
        map.clear();
    }

    @Test
    void higherEntryOnEmptyMapReturnsNull() {
        // GIVEN an empty map
        // WHEN we ask for a higher entry
        Entry<String, Integer> result = map.higherEntry("anyKey");
        // THEN there is no entry
        assertNull(result);
    }

    @Test
    void higherEntryFindsNextKeyInNaturalOrder() {
        // GIVEN a map with several keys
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // WHEN we request the entry higher than "a"
        Entry<String, Integer> result = map.higherEntry("a");
        // THEN we receive the entry for "b"
        assertNotNull(result);
        assertEquals("b", result.getKey());
        assertEquals(2, result.getValue());
    }

    @Test
    void higherEntryReturnsNullWhenNoGreaterKeyExists() {
        // GIVEN a map where "z" is the greatest (non‑null) key
        map.put("x", 10);
        map.put("y", 20);
        map.put("z", 30);
        // WHEN we ask for a higher entry than the greatest key
        Entry<String, Integer> result = map.higherEntry("z");
        // THEN there is no greater key, so null is returned
        assertNull(result);
    }

    @Test
    void higherEntryHandlesNullKeyAsGreatestElement() {
        // GIVEN a map with normal keys and a null key (null is considered last)
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 99);
        // WHEN we request the entry higher than the greatest non‑null key ("b")
        Entry<String, Integer> result = map.higherEntry("b");
        // THEN the null key entry is returned
        assertNotNull(result);
        assertNull(result.getKey());
        assertEquals(99, result.getValue());
        // AND WHEN we request the entry higher than null (null is the greatest)
        Entry<String, Integer> afterNull = map.higherEntry(null);
        // THEN there is no entry after null
        assertNull(afterNull);
    }

    @Test
    void higherEntryWorksWithComparatorProvidedAtConstruction() {
        // GIVEN a map with a reverse order comparator (largest key first)
        ConcurrentNavigableMapNullSafe<Integer, String> reverseMap = new ConcurrentNavigableMapNullSafe<>(java.util.Collections.reverseOrder());
        reverseMap.put(3, "three");
        reverseMap.put(2, "two");
        reverseMap.put(1, "one");
        reverseMap.put(null, "null");
        // WHEN we ask for the entry higher than 2 (in reverse order, higher means smaller key)
        Entry<Integer, String> result = reverseMap.higherEntry(2);
        // THEN we should get the entry with key 1
        assertNotNull(result);
        assertEquals(1, result.getKey());
        assertEquals("one", result.getValue());
        // Cleanup
        reverseMap.clear();
    }

    @Test
    void higherEntryNullKeyReturnsFirstRealEntry() {
        // GIVEN a map with several non‑null keys and a null key
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put(null, 99);
        // WHEN we request the entry higher than null (null is masked to a sentinel that sorts before any real key)
        Entry<String, Integer> result = map.higherEntry(null);
        // THEN the entry with the smallest real key ("alpha") is returned
        assertNotNull(result);
        assertEquals("alpha", result.getKey());
        assertEquals(10, result.getValue());
    }

    @Test
    void higherEntryNullKeyOnEmptyMapReturnsNull() {
        // GIVEN an empty map
        // WHEN we request higherEntry(null)
        Entry<String, Integer> result = map.higherEntry(null);
        // THEN null is returned
        assertNull(result);
    }

    @Test
    void higherEntryNormalOrderingIntegerKeys() {
        // GIVEN a map with integer keys
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(5, "b");
        intMap.put(10, "c");
        // WHEN key = 3 (between 1 and 5)
        Entry<Integer, String> e1 = intMap.higherEntry(3);
        assertNotNull(e1);
        assertEquals(5, e1.getKey());
        assertEquals("b", e1.getValue());
        // WHEN key = 1 (exact match)
        Entry<Integer, String> e2 = intMap.higherEntry(1);
        assertNotNull(e2);
        assertEquals(5, e2.getKey());
        assertEquals("b", e2.getValue());
        // WHEN key = 0 (smaller than smallest key)
        Entry<Integer, String> e3 = intMap.higherEntry(0);
        assertNotNull(e3);
        assertEquals(1, e3.getKey());
        assertEquals("a", e3.getValue());
    }

    @Test
    void higherEntryKeyGreaterThanMaximumReturnsNull() {
        // GIVEN a map with integer keys up to 10
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(5, "b");
        intMap.put(10, "c");
        // WHEN we ask for a key greater than the max
        Entry<Integer, String> result = intMap.higherEntry(20);
        assertNull(result);
    }

    @Test
    void higherEntryWithNonComparableKeyThrowsClassCastException() {
        // GIVEN a map with Integer keys
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        // WHEN we pass a String key, a ClassCastException should be thrown
        assertThrows(ClassCastException.class, () -> intMap.higherEntry((Integer) (Object) "string-key"));
    }

    @Test
    void higherEntryReturnedEntryIsMutableAndUpdatesUnderlyingMap() {
        // GIVEN a map with a single entry
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "orig");
        // WHEN we request higherEntry for a lower key
        Entry<Integer, String> entry = intMap.higherEntry(1);
        assertNotNull(entry);
        assertEquals(2, entry.getKey());
        assertEquals("orig", entry.getValue());
        // AND we mutate the entry's value
        entry.setValue("new");
        // THEN the underlying map reflects the change
        assertEquals("new", intMap.get(2));
        // AND the entry itself reflects the new value
        assertEquals("new", entry.getValue());
    }

    @Test
    void higherEntryWhenInternalMapIsNullThrowsNullPointerException() throws Exception {
        // GIVEN a map whose internal ConcurrentSkipListMap has been set to null via reflection
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        // WHEN we call higherEntry, a NullPointerException is expected
        assertThrows(NullPointerException.class, () -> map.higherEntry("any"));
    }

    @Test
    void higherEntryWithComparatorThatThrowsExceptionPropagatesRuntimeException() {
        // GIVEN a comparator that throws for any comparison
        Comparator<Integer> explodingComparator = (a, b) -> {
            throw new RuntimeException("Comparator exploded");
        };
        ConcurrentNavigableMapNullSafe<Integer, String> explodingMap = new ConcurrentNavigableMapNullSafe<>(explodingComparator);
        // Populate with a single entry so that the map is not empty
        explodingMap.put(5, "five");
        // WHEN higherEntry triggers the comparator, the RuntimeException should propagate
        RuntimeException ex = assertThrows(RuntimeException.class, () -> explodingMap.higherEntry(10));
        assertEquals("Comparator exploded", ex.getMessage());
    }

    @Test
    void higherEntryWithUnsupportedKeyTypeThrowsIllegalArgumentException() {
        // GIVEN a map with Object key type (to allow any object at compile time)
        ConcurrentNavigableMapNullSafe<Object, Integer> objMap = new ConcurrentNavigableMapNullSafe<>();
        // WHEN we pass a key of an unsupported type (e.g., a Map instance)
        assertThrows(IllegalArgumentException.class, () -> objMap.higherEntry(new HashMap<>()));
    }
}
