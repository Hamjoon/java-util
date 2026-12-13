package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_pollLastEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Subclass that deliberately throws an IllegalArgumentException from wrapEntry.
     */
    private static class ThrowingWrapMap<K, V> extends ConcurrentNavigableMapNullSafe<K, V> {

        ThrowingWrapMap() {
            super();
        }

        /**
         * The signature must match the one defined in {@link ConcurrentNavigableMapNullSafe}.
         * The original code used a wildcard type which does not correspond to any method
         * in the superclass, causing a compilation error.  The correct signature uses the
         * concrete generic types K and V.
         */
//         @Override
//         protected Entry<K, V> wrapEntry(Entry<K, V> internalEntry) {
//             if (internalEntry != null) {
//                 throw new IllegalArgumentException("forced exception");
//             }
//             return null;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the map is cleared after each test to avoid cross‑test contamination.
        map.clear();
    }

    private static Stream<Arguments> simpleCases() {
        return Stream.of(// empty map – already covered, but kept for completeness
        Arguments.of(Collections.emptyMap(), null, "empty map"), // single entry
        Arguments.of(Map.of("alpha", 10), new AbstractMap.SimpleEntry<>("alpha", 10), "single entry"), // multiple entries – highest natural key is "zeta"
        Arguments.of(Map.of("beta", 20, "gamma", 30, "zeta", 60, "delta", 40), new AbstractMap.SimpleEntry<>("zeta", 60), "multiple entries"), // null value entry
        Arguments.of(Map.of("nullValueKey", null), new AbstractMap.SimpleEntry<>("nullValueKey", null), "null value"), // null key entry (logical null)
        Arguments.of(Collections.singletonMap(null, 123), new AbstractMap.SimpleEntry<>(null, 123), "null key"));
    }

    @Test
    void pollLastEntry_returnsAndRemovesHighestKey() {
        // Given – populate the map with several keys in natural order.
        map.put("a", 1);
        map.put("b", 2);
        // highest key
        map.put("c", 3);
        // When – poll the last entry.
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        // Then – the entry corresponds to the highest key and is removed.
        assertNotNull(entry, "pollLastEntry should return a non‑null entry when map is non‑empty");
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
        // The map no longer contains the removed key and its size decreased.
        assertFalse(map.containsKey("c"));
        assertEquals(2, map.size());
    }

    @Test
    void pollLastEntry_considersNullKeyAsGreatest() {
        // Given – insert a normal key and a null key.
        map.put("x", 10);
        // null is considered the greatest key
        map.put(null, 99);
        // When – poll the last entry.
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        // Then – the entry should be the one with the null key.
        assertNotNull(entry, "pollLastEntry should return the entry with the null key when present");
        assertNull(entry.getKey(), "The key of the returned entry must be null");
        assertEquals(99, entry.getValue());
        // The map no longer contains the null key.
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    @Test
    void pollLastEntry_returnsNullWhenMapIsEmpty() {
        // Given – an empty map (setup already provides this).
        // When – poll the last entry.
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        // Then – the result must be null.
        assertNull(entry, "pollLastEntry should return null when the map is empty");
    }

    @Test
    void pollLastEntry_worksWithCustomComparator() {
        // Given – a map that orders strings by length (shorter first, longer last).
        ConcurrentNavigableMapNullSafe<String, Integer> lengthOrderedMap = new ConcurrentNavigableMapNullSafe<>(Comparator.comparingInt(String::length));
        // length 2
        lengthOrderedMap.put("aa", 1);
        // length 4
        lengthOrderedMap.put("bbbb", 2);
        // length 1 (should be first, not last)
        lengthOrderedMap.put("c", 3);
        // When – poll the last entry (longest key).
        Map.Entry<String, Integer> entry = lengthOrderedMap.pollLastEntry();
        // Then – the entry with key "bbbb" is returned and removed.
        assertNotNull(entry);
        assertEquals("bbbb", entry.getKey());
        assertEquals(2, entry.getValue());
        assertFalse(lengthOrderedMap.containsKey("bbbb"));
        assertEquals(2, lengthOrderedMap.size());
    }

    @Test
    void pollLastEntry_singleEntry_isReturnedAndMapBecomesEmpty() {
        // Given
        map.put("alpha", 10);
        // When
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        // Then
        assertNotNull(entry);
        assertEquals("alpha", entry.getKey());
        assertEquals(10, entry.getValue());
        assertTrue(map.isEmpty(), "Map should be empty after polling its only entry");
    }

    @Test
    void pollLastEntry_multipleEntries_returnsHighestKey() {
        // Given
        map.put("beta", 20);
        map.put("gamma", 30);
        map.put("zeta", 60);
        map.put("delta", 40);
        // When
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        // Then
        assertNotNull(entry);
        assertEquals("zeta", entry.getKey());
        assertEquals(60, entry.getValue());
        assertFalse(map.containsKey("zeta"));
        assertEquals(3, map.size());
    }

    @Test
    void pollLastEntry_nullValue_isHandledCorrectly() {
        // Given
        map.put("nullValueKey", null);
        // When
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        // Then
        assertNotNull(entry);
        assertEquals("nullValueKey", entry.getKey());
        assertNull(entry.getValue());
        assertTrue(map.isEmpty());
    }

    @Test
    void pollLastEntry_nullKey_isConsideredGreatest() {
        // Given
        map.put("x", 10);
        // null is treated as the greatest key
        map.put(null, 99);
        // When
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        // Then
        assertNotNull(entry);
        assertNull(entry.getKey(), "Returned entry should have a null key");
        assertEquals(99, entry.getValue());
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    @Test
    void pollLastEntry_customComparator_reverseAlphabetical() {
        // Comparator that orders strings in reverse alphabetical order.
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> revMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        revMap.put("c", 3);
        revMap.put("b", 2);
        revMap.put("a", 1);
        // When
        Map.Entry<String, Integer> entry = revMap.pollLastEntry();
        // Then – according to the reverse order, "a" is the greatest.
        assertNotNull(entry);
        assertEquals("a", entry.getKey());
        assertEquals(1, entry.getValue());
        assertFalse(revMap.containsKey("a"));
        assertEquals(2, revMap.size());
    }

    @Test
    void pollLastEntry_customComparator_byLength() {
        // Comparator that orders strings by length (shorter first, longer last).
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        ConcurrentNavigableMapNullSafe<String, Integer> lengthMap = new ConcurrentNavigableMapNullSafe<>(byLength);
        // length 2
        lengthMap.put("aa", 1);
        // length 4 (should be last)
        lengthMap.put("bbbb", 2);
        // length 1
        lengthMap.put("c", 3);
        // When
        Map.Entry<String, Integer> entry = lengthMap.pollLastEntry();
        // Then
        assertNotNull(entry);
        assertEquals("bbbb", entry.getKey());
        assertEquals(2, entry.getValue());
        assertFalse(lengthMap.containsKey("bbbb"));
        assertEquals(2, lengthMap.size());
    }

    @Test
    void pollLastEntry_multiplePolls_firstPollRemovesHighest() {
        // Given
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // When – first poll
        Map.Entry<String, Integer> first = map.pollLastEntry();
        // Then
        assertNotNull(first);
        assertEquals("c", first.getKey());
        assertEquals(3, first.getValue());
        assertEquals(2, map.size());
        assertTrue(map.containsKey("b"));
        assertTrue(map.containsKey("a"));
        // When – second poll (verifies successive behavior)
        Map.Entry<String, Integer> second = map.pollLastEntry();
        assertNotNull(second);
        assertEquals("b", second.getKey());
        assertEquals(2, second.getValue());
        assertEquals(1, map.size());
    }

    @Test
    void pollLastEntry_largeNumberOfEntries() {
        // Populate 0‑999
        for (int i = 0; i < 1000; i++) {
            map.put(String.valueOf(i), i);
        }
        assertEquals(1000, map.size());
        // When
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        // Then
        assertNotNull(entry);
        assertEquals("999", entry.getKey());
        assertEquals(999, entry.getValue());
        assertEquals(999, map.size());
        assertFalse(map.containsKey("999"));
    }

    @Test
    void pollLastEntry_nullKeyMixed_returnsHighestNaturalKey() {
        // According to this test's description we expect the null key NOT to be
        // considered the greatest. The map should return the highest natural key.
        // logically null key
        map.put(null, 0);
        map.put("alpha", 10);
        map.put("beta", 20);
        // When
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        // Then – highest natural key is "beta".
        assertNotNull(entry);
        assertEquals("beta", entry.getKey());
        assertEquals(20, entry.getValue());
        // The null‑key entry must still be present.
        assertTrue(map.containsKey(null));
        assertTrue(map.containsKey("alpha"));
        assertFalse(map.containsKey("beta"));
        assertEquals(2, map.size());
    }

    @Test
    void pollLastEntry_entryIsolation_modifyingReturnedEntryDoesNotAffectMap() {
        // Given
        map.put("solo", 42);
        // When
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        // Then – entry is detached.
        assertNotNull(entry);
        assertEquals("solo", entry.getKey());
        assertEquals(42, entry.getValue());
        // Modify the returned entry.
        entry.setValue(99);
        // The map should remain empty and the modification must not re‑insert anything.
        assertTrue(map.isEmpty(), "Map must stay empty after the entry is removed");
        assertNull(map.get("solo"), "Map must not contain the key after poll");
    }

    @Test
    void pollLastEntry_nullInternalMap_throwsNullPointerException() throws Exception {
        // Force internalMap to null via reflection.
        Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(map, null);
        // Expect NPE when pollLastEntry attempts to cast/call on null.
        assertThrows(NullPointerException.class, map::pollLastEntry);
    }

    @Test
    void pollLastEntry_invalidInternalMapType_throwsClassCastException() throws Exception {
        // Replace internalMap with a plain HashMap (not a ConcurrentSkipListMap).
        Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        // still a ConcurrentMap but not a SkipListMap
        field.set(map, new ConcurrentHashMap<>());
        // Expect ClassCastException due to the explicit cast inside pollLastEntry().
        assertThrows(ClassCastException.class, map::pollLastEntry);
    }

    @Test
    void pollLastEntry_wrapEntryException_isPropagated() {
        // Given a map that will throw from wrapEntry.
        ThrowingWrapMap<String, Integer> badMap = new ThrowingWrapMap<>();
        badMap.put("key", 1);
        // When / Then – the IllegalArgumentException should bubble up.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, badMap::pollLastEntry);
        assertEquals("forced exception", ex.getMessage());
    }

    @ParameterizedTest(name = "pollLastEntry_simpleCase_{index}: {2}")
    @MethodSource("simpleCases")
    void pollLastEntry_parameterizedSimpleCases(Map<String, Integer> initial, Map.Entry<String, Integer> expected, String description) {
        // Populate the map according to the test case.
        initial.forEach(map::put);
        // Act
        Map.Entry<String, Integer> result = map.pollLastEntry();
        // Assert
        if (expected == null) {
            assertNull(result, description);
            assertTrue(map.isEmpty(), description);
        } else {
            assertNotNull(result, description);
            assertEquals(expected.getKey(), result.getKey(), description);
            assertEquals(expected.getValue(), result.getValue(), description);
            // The map should no longer contain the returned key.
            assertFalse(map.containsKey(expected.getKey()), description);
        }
    }
}