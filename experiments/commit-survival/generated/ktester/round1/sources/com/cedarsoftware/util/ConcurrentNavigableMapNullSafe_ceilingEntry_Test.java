package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.Comparator;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_ceilingEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test to guarantee isolation.
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering.
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);
        // Null key is allowed and is considered the greatest key.
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map reference – not strictly required but keeps the pattern clear.
        map = null;
    }

    private static Stream<Arguments> normalKeyProvider() {
        // Expected entry for key 5 (exact match)
        Map.Entry<Integer, String> exact = new AbstractMap.SimpleEntry<>(5, "five");
        // Expected entry for key 3 (higher key is 5)
        Map.Entry<Integer, String> higher = new AbstractMap.SimpleEntry<>(5, "five");
        return Stream.of(Arguments.of(5, exact), Arguments.of(3, higher));
    }

    @Test
    void ceilingEntry_exactMatch() {
        // When the key exists, the entry for that key should be returned.
        Map.Entry<String, Integer> entry = map.ceilingEntry("c");
        assertNotNull(entry, "Ceiling entry for an existing key must not be null");
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void ceilingEntry_higherKey() {
        // For a key that does not exist, the smallest key greater than it should be returned.
        Map.Entry<String, Integer> entry = map.ceilingEntry("b");
        assertNotNull(entry, "Ceiling entry for a non‑existent key with a higher key should not be null");
        assertEquals("c", entry.getKey(), "The ceiling of \"b\" should be \"c\"");
        assertEquals(3, entry.getValue());
    }

    @Test
    void ceilingEntry_noHigherKey() {
        // Key greater than any present (except null) should yield null because null is considered last.
        Map.Entry<String, Integer> entry = map.ceilingEntry("z");
        // The only key that could be higher is the null key, but null is treated as the greatest,
        // and the contract of ceilingEntry for a key greater than all non‑null keys returns null.
        assertNull(entry, "Ceiling entry for a key beyond the highest non‑null key should be null");
    }

    @Test
    void ceilingEntry_nullKeyPresent() {
        // Null is the greatest key; ceilingEntry(null) should return the entry for null if it exists.
        Map.Entry<String, Integer> entry = map.ceilingEntry(null);
        assertNotNull(entry, "Ceiling entry for null key must be the null‑key entry when present");
        assertNull(entry.getKey(), "Key of the entry should be null");
        assertEquals(99, entry.getValue());
    }

    @Test
    void ceilingEntry_nullKeyAbsent() {
        // Remove the null key and verify that ceilingEntry(null) now returns null.
        map.remove(null);
        Map.Entry<String, Integer> entry = map.ceilingEntry(null);
        assertNull(entry, "Ceiling entry for null key should be null when the map does not contain a null key");
    }

    @Test
    void ceilingEntry_onEmptyMap() {
        // An empty map should always return null for any key.
        ConcurrentNavigableMapNullSafe<String, Integer> empty = new ConcurrentNavigableMapNullSafe<>();
        assertNull(empty.ceilingEntry("any"), "Ceiling entry on an empty map must be null");
        assertNull(empty.ceilingEntry(null), "Ceiling entry for null on an empty map must be null");
    }

    @Test
    void ceilingEntry_withComparator() {
        // Verify that a custom comparator does not break ceilingEntry logic.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>(Comparator.reverseOrder());
        intMap.put(10, "ten");
        intMap.put(20, "twenty");
        intMap.put(30, "thirty");
        // In reverse order, the ceiling of 15 is 10 (the smallest key >= 15 in reverse order).
        Map.Entry<Integer, String> entry = intMap.ceilingEntry(15);
        assertNotNull(entry);
        assertEquals(10, entry.getKey());
        assertEquals("ten", entry.getValue());
    }

    /**
     * Parameterized test for the normal‑key scenarios (existing key and higher‑key case).
     */
    @ParameterizedTest(name = "{index}: ceilingEntry({0}) → {1}")
    @MethodSource("normalKeyProvider")
    void ceilingEntry_normalKeys(Object key, Map.Entry<Integer, String> expected) {
        // Build a map with Integer keys and String values.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "two");
        intMap.put(5, "five");
        intMap.put(8, "eight");
        Map.Entry<Integer, String> result = intMap.ceilingEntry((Integer) key);
        if (expected == null) {
            assertNull(result, "Expected null ceiling entry for key: " + key);
        } else {
            assertNotNull(result, "Expected a non‑null entry for key: " + key);
            assertEquals(expected.getKey(), result.getKey(), "Key mismatch");
            assertEquals(expected.getValue(), result.getValue(), "Value mismatch");
        }
    }

    /**
     * Test that a null key is correctly masked/unmasked and returns the associated entry.
     */
    @Test
    void ceilingEntry_nullKeyHandling() {
        ConcurrentNavigableMapNullSafe<String, String> nullMap = new ConcurrentNavigableMapNullSafe<>();
        nullMap.put(null, "nullValue");
        nullMap.put("a", "aValue");
        Map.Entry<String, String> entry = nullMap.ceilingEntry(null);
        assertNotNull(entry, "Entry for null key must not be null");
        assertNull(entry.getKey(), "Returned entry key should be null");
        assertEquals("nullValue", entry.getValue(), "Returned entry value mismatch");
    }

    /**
     * When the supplied key is greater than any key in the map (excluding the null‑key sentinel),
     * the method must return {@code null}.
     */
    @Test
    void ceilingEntry_noCeilingEntry() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(10, "ten");
        intMap.put(20, "twenty");
        assertNull(intMap.ceilingEntry(100), "Ceiling entry for a key larger than any present key must be null");
    }

    /**
     * Empty map scenario – any key (including {@code null}) should yield {@code null}.
     */
    @Test
    void ceilingEntry_emptyMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> empty = new ConcurrentNavigableMapNullSafe<>();
        assertNull(empty.ceilingEntry(1), "Empty map must return null for any non‑null key");
        assertNull(empty.ceilingEntry(null), "Empty map must return null for null key");
    }

    /**
     * When the supplied key is lower than the smallest key, the smallest key's entry is returned.
     */
    @Test
    void ceilingEntry_keyLowerThanSmallest() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "two");
        intMap.put(5, "five");
        Map.Entry<Integer, String> entry = intMap.ceilingEntry(1);
        assertNotNull(entry, "Ceiling entry should not be null when key is lower than the smallest key");
        assertEquals(2, entry.getKey(), "Returned key should be the smallest key in the map");
        assertEquals("two", entry.getValue());
    }

    /**
     * Incompatible key type – the underlying {@link java.util.concurrent.ConcurrentSkipListMap}
     * throws {@link ClassCastException}. The wrapper should not swallow it.
     */
    @Test
    void ceilingEntry_incompatibleKeyType() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        assertThrows(ClassCastException.class, () -> intMap.ceilingEntry((Integer) (Object) "stringKey"), "Supplying a key of an incompatible type must result in ClassCastException");
    }

    /**
     * Non‑comparable key object – also results in {@link ClassCastException}.
     */
    @Test
    void ceilingEntry_nonComparableKeyObject() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        Object nonComparable = new Object();
        assertThrows(ClassCastException.class, () -> intMap.ceilingEntry((Integer) nonComparable), "Supplying a non‑comparable key object must result in ClassCastException");
    }

    /**
     * Simulate a broken construction where the internal {@code ConcurrentSkipListMap}
     * reference is {@code null}. The method should throw {@link NullPointerException}.
     */
    @Test
    void ceilingEntry_internalMapIsNull() throws Exception {
        // Create a normal map first.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(5, "five");
        // Use reflection to null out the protected 'internalMap' field declared in the superclass.
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(intMap, null);
        assertThrows(NullPointerException.class, () -> intMap.ceilingEntry(5), "When internalMap is null, ceilingEntry should throw NullPointerException");
    }
}
