package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map.Entry;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_floorEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /* -------------------------------------------------------------
     * Helper class to make expected values readable in parameterised tests.
     * ------------------------------------------------------------- */
    private static final class ExpectedEntry<K, V> {

        final K key;

        final V value;

        ExpectedEntry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public String toString() {
            return "ExpectedEntry{key=" + key + ", value=" + value + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to guarantee isolation.
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering.
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);
        // Note: we deliberately do NOT add a null key here – some tests
        // will add it explicitly to verify the null‑key handling.
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – helps GC when many tests run.
        map = null;
    }

    /**
     * Provides arguments for the normal‑behaviour groups that use {@code Integer} keys.
     */
    private static Stream<Arguments> normalBehaviourProvider() {
        return Stream.of(// Normal behavior – exact match
        arguments(5, new ExpectedEntry<>(5, "five")), // Key absent but lower key exists
        arguments(7, new ExpectedEntry<>(5, "five")), // Key less than smallest key
        arguments(-3, null), // Key greater than greatest key
        arguments(20, new ExpectedEntry<>(10, "ten")));
    }

    @Test
    void floorEntry_exactMatch_returnsSameEntry() {
        // GIVEN a map containing key "c"
        // WHEN requesting floorEntry for the exact key
        Entry<String, Integer> entry = map.floorEntry("c");
        // THEN the entry should be non‑null and match the stored key/value
        assertNotNull(entry, "floorEntry should return an entry for an existing key");
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void floorEntry_keyBetweenExisting_returnsLowerEntry() {
        // GIVEN keys "a", "c", "e"
        // WHEN requesting floorEntry for "d" (between "c" and "e")
        Entry<String, Integer> entry = map.floorEntry("d");
        // THEN the entry should be the greatest key less than or equal to "d"
        assertNotNull(entry);
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void floorEntry_keySmallerThanAll_returnsNull() {
        // GIVEN the smallest key is "a"
        // WHEN requesting floorEntry for "0"
        Entry<String, Integer> entry = map.floorEntry("0");
        // THEN there is no key ≤ "0", so null is expected
        assertNull(entry, "floorEntry should return null when no key is less than or equal to the argument");
    }

    @Test
    void floorEntry_nullKeyWhenNullKeyPresent_returnsNullKeyEntry() {
        // GIVEN a null key is present
        map.put(null, 42);
        // WHEN requesting floorEntry(null)
        Entry<String, Integer> entry = map.floorEntry(null);
        // THEN the null key is considered the greatest key, so we get its entry
        assertNotNull(entry);
        assertNull(entry.getKey());
        assertEquals(42, entry.getValue());
    }

    @Test
    void floorEntry_nullKeyWhenNullKeyAbsent_returnsHighestNonNullEntry() {
        // GIVEN no null key in the map
        // WHEN requesting floorEntry(null)
        Entry<String, Integer> entry = map.floorEntry(null);
        // THEN null is treated as greater than any real key, so the highest key ("e") is returned
        assertNotNull(entry);
        assertEquals("e", entry.getKey());
        assertEquals(5, entry.getValue());
    }

    @Test
    void floorEntry_modifyingReturnedEntryDoesNotAffectMap() {
        // GIVEN an entry for key "a"
        Entry<String, Integer> entry = map.floorEntry("a");
        assertNotNull(entry);
        assertEquals(1, entry.getValue());
        // WHEN we change the value on the returned entry
        entry.setValue(99);
        // THEN the underlying map must remain unchanged (the wrapper is a copy)
        assertEquals(1, map.get("a"), "Changing the value of the Entry returned by floorEntry should not mutate the map");
    }

    @ParameterizedTest(name = "floorEntry({0}) → {1}")
    @MethodSource("normalBehaviourProvider")
    void floorEntry_normalBehaviour(Integer key, ExpectedEntry<Integer, String> expected) {
        // Build a fresh map with deterministic integer keys.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(5, "five");
        intMap.put(10, "ten");
        Entry<Integer, String> result = intMap.floorEntry(key);
        if (expected == null) {
            assertNull(result, "Expected null for floorEntry(" + key + ")");
        } else {
            assertNotNull(result, "Expected a non‑null entry for floorEntry(" + key + ")");
            assertEquals(expected.key, result.getKey());
            assertEquals(expected.value, result.getValue());
        }
    }

    @Test
    void floorEntry_nullKeyPresent_IntegerMap() {
        // Map with Integer keys that also contains a null key.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(null, "nullValue");
        intMap.put(10, "ten");
        Entry<Integer, String> entry = intMap.floorEntry(null);
        assertNotNull(entry);
        assertNull(entry.getKey());
        assertEquals("nullValue", entry.getValue());
    }

    @Test
    void floorEntry_nullKeyAbsent_IntegerMap() {
        // No null key – according to the spec null is considered greater than any real key,
        // therefore floorEntry(null) should return the highest real entry.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(5, "five");
        intMap.put(10, "ten");
        Entry<Integer, String> entry = intMap.floorEntry(null);
        assertNotNull(entry);
        assertEquals(10, entry.getKey());
        assertEquals("ten", entry.getValue());
    }

    @Test
    void floorEntry_emptyMap_returnsNull() {
        ConcurrentNavigableMapNullSafe<Integer, String> empty = new ConcurrentNavigableMapNullSafe<>();
        assertNull(empty.floorEntry(5), "floorEntry on an empty map must return null");
    }

    @Test
    void floorEntry_nonComparableKey_throwsClassCastException() {
        // Map ordered by natural Integer ordering.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(5, "five");
        // Supplying a plain Object that does not implement Comparable should trigger ClassCastException.
        Object badKey = new Object();
        assertThrows(ClassCastException.class, () -> intMap.floorEntry((Integer) badKey), "Providing a non‑comparable key must result in ClassCastException");
    }

    @Test
    void floorEntry_internalMapIsNull_throwsNullPointerException() throws Exception {
        // Use reflection to force the inherited internalMap field to null.
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        assertThrows(NullPointerException.class, () -> map.floorEntry("anyKey"), "When the internal map reference is null, floorEntry should throw NullPointerException");
    }

    @Test
    void floorEntry_comparatorThrowsIllegalArgumentException() {
        // Comparator that throws IllegalArgumentException for the value 13.
        Comparator<Integer> badComparator = (a, b) -> {
            if (a == 13 || b == 13) {
                throw new IllegalArgumentException("13 is not allowed");
            }
            return Integer.compare(a, b);
        };
        ConcurrentNavigableMapNullSafe<Integer, String> mapWithComparator = new ConcurrentNavigableMapNullSafe<>(badComparator);
        mapWithComparator.put(10, "ten");
        mapWithComparator.put(20, "twenty");
        assertThrows(IllegalArgumentException.class, () -> mapWithComparator.floorEntry(13), "Comparator‑induced IllegalArgumentException must propagate");
    }

    @Test
    void floorEntry_comparatorThrowsClassCastExceptionForIncompatibleKey() {
        // Comparator that expects Integer keys and casts blindly.
        Comparator<Integer> castingComparator = (a, b) -> {
            // Force a ClassCastException when a non‑Integer is supplied.
            // will throw if a is not Integer
            Integer ia = (Integer) a;
            Integer ib = (Integer) b;
            return ia.compareTo(ib);
        };
        ConcurrentNavigableMapNullSafe<Integer, String> mapWithComparator = new ConcurrentNavigableMapNullSafe<>(castingComparator);
        mapWithComparator.put(1, "one");
        mapWithComparator.put(2, "two");
        // The key is a plain Object, not an Integer.
        Object badKey = new Object();
        assertThrows(ClassCastException.class, () -> mapWithComparator.floorEntry((Integer) badKey), "Comparator should propagate ClassCastException for incompatible key types");
    }
}
