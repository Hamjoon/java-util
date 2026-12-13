package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_remove_Test {

    // Simple custom key that implements case‑insensitive equality.
    static final class CaseInsensitiveKey {

        private final String value;

        CaseInsensitiveKey(String v) {
            this.value = v;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof CaseInsensitiveKey && ((CaseInsensitiveKey) o).value.equalsIgnoreCase(this.value);
        }

        @Override
        public int hashCode() {
            return value.toLowerCase(Locale.ROOT).hashCode();
        }

        @Override
        public String toString() {
            return value;
        }
    }

    /**
     * ----------------------------------------------------------------------
     *  Global test fixtures
     *  ------------------------------------------------------------------- **
     */
    @BeforeAll
    static void setupBeforeAll() {
        // Ensure the global cache is in a known state for all tests.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the cache after each test to avoid cross‑test interference.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore defaults – mirrors the cleanup performed by other test classes.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    /**
     * ----------------------------------------------------------------------
     *  Parameterized tests for normal removal scenarios
     *  ------------------------------------------------------------------- **
     */
    private static Stream<Arguments> normalRemovalProvider() {
        return Stream.of(// exact case match
        Arguments.of(Map.of("Apple", "Red"), "Apple", "Red"), // case‑insensitive match
        Arguments.of(Map.of("Apple", "Red"), "apple", "Red"), // missing key
        Arguments.of(Map.of("Apple", "Red"), "Banana", null), // null key present
        Arguments.of(mapWithNullEntry(), null, "Zero"), // null key absent (non‑String key present)
        Arguments.of(Map.of("Apple", "Red"), null, null), // non‑String key present
        Arguments.of(Map.of(42, "Answer"), 42, "Answer"), // non‑String key absent
        Arguments.of(Map.of(42, "Answer"), 99, null));
    }

    private static Map<String, String> mapWithNullEntry() {
        Map<String, String> m = new HashMap<>();
        m.put(null, "Zero");
        return m;
    }

    /**
     * ----------------------------------------------------------------------
     *  Tests for {@code remove(Object)} – case‑insensitive handling of String keys
     *  ------------------------------------------------------------------- **
     */
    @Test
    void removeStringKeyIsCaseInsensitive() {
        // GIVEN
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("One", "First");
        map.put("Two", "Second");
        // WHEN
        // different case
        String removed = map.remove("ONE");
        // THEN
        assertEquals("First", removed, "remove should return the value associated with the key");
        assertNull(map.get("one"), "Key should no longer be present (any case)");
        assertNull(map.get("ONE"), "Key should no longer be present (any case)");
        assertEquals(1, map.size(), "Map size should be decremented");
        assertFalse(map.containsKey("ONE"), "containsKey should be false after removal");
    }

    /**
     * ----------------------------------------------------------------------
     *  Tests for {@code remove(Object)} – non‑String keys behave like a normal map
     *  ------------------------------------------------------------------- **
     */
    @Test
    void removeNonStringKeyBehavesLikeRegularMap() {
        // GIVEN
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(42, "Answer");
        map.put(7, "Lucky");
        // WHEN
        String removed = map.remove(42);
        // THEN
        assertEquals("Answer", removed);
        assertNull(map.get(42));
        assertEquals(1, map.size());
        assertFalse(map.containsKey(42));
    }

    /**
     * ----------------------------------------------------------------------
     *  Removing a key that does not exist should return {@code null}
     *  ------------------------------------------------------------------- **
     */
    @Test
    void removeMissingKeyReturnsNullAndLeavesMapUnchanged() {
        // GIVEN
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Alpha", "A");
        map.put("Beta", "B");
        int originalSize = map.size();
        // WHEN
        // not present
        String removed = map.remove("Gamma");
        // THEN
        assertNull(removed, "Removing a non‑existent key must return null");
        assertEquals(originalSize, map.size(), "Map size must stay unchanged");
        assertTrue(map.containsKey("Alpha"));
        assertTrue(map.containsKey("Beta"));
    }

    /**
     * ----------------------------------------------------------------------
     *  Null keys are supported – removal should behave like a normal map
     *  ------------------------------------------------------------------- **
     */
    @Test
    void removeNullKeyWorks() {
        // GIVEN
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put(null, "nullValue");
        map.put("Key", "value");
        // WHEN
        String removed = map.remove(null);
        // THEN
        assertEquals("nullValue", removed);
        assertNull(map.get(null));
        assertEquals(1, map.size());
        assertFalse(map.containsKey(null));
    }

    /**
     * ----------------------------------------------------------------------
     *  Verify that the overload {@code remove(Object, Object)} is *not* invoked
     *  when calling the single‑argument version.
     *  ------------------------------------------------------------------- **
     */
    @Test
    void removeCallsSingleArgumentVersionOnly() {
        // GIVEN
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "Value");
        // WHEN
        // case‑insensitive call
        String result = map.remove("key");
        // THEN
        assertEquals("Value", result);
        assertFalse(map.containsKey("Key"));
        // The two‑argument overload returns a boolean, so the only way to get a
        // String result is from the single‑argument method – this implicitly
        // confirms the correct overload was used.
    }

    @ParameterizedTest(name = "[{index}] remove({1}) on map {0} => {2}")
    @MethodSource("normalRemovalProvider")
    void removeVariousScenarios(Map<?, String> initial, Object key, String expected) {
        // Build a CaseInsensitiveMap that preserves the type of the backing map.
        @SuppressWarnings("unchecked")
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>((Map<Object, String>) initial);
        // Pre‑condition check – size before removal.
        int sizeBefore = map.size();
        // Act
        String removed = map.remove(key);
        // Assert return value.
        assertEquals(expected, removed, "Returned value does not match expectation");
        // Verify map state after removal.
        if (expected != null) {
            // An entry was removed.
            assertEquals(sizeBefore - 1, map.size(), "Map size should be decremented when a key is removed");
            assertNull(map.get(key), "Removed key must no longer be present");
        } else {
            // No entry removed – map unchanged.
            assertEquals(sizeBefore, map.size(), "Map size must stay unchanged when key is absent");
        }
    }

    /**
     * ----------------------------------------------------------------------
     *  Additional edge‑case tests
     *  ------------------------------------------------------------------- **
     */
    @Test
    void removeFromEmptyMapReturnsNull() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        assertNull(map.remove("anyKey"), "Removing from an empty map must return null");
        assertTrue(map.isEmpty(), "Map should remain empty");
    }

    @Test
    void removeLongKeyDoesNotMatchIntegerKey() {
        Map<Integer, String> source = new HashMap<>();
        source.put(42, "Answer");
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>(source);
        // 42L is a Long, not an Integer – should not match.
        assertNull(map.remove(42L), "Long key must not match Integer key");
        assertTrue(map.containsKey(42), "Original Integer key must still be present");
    }

    @Test
    void removeWithStringBuilderDoesNotMatchStringKey() {
        Map<String, String> source = new HashMap<>();
        source.put("Apple", "Red");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(source);
        StringBuilder sb = new StringBuilder("Apple");
        assertNull(map.remove(sb), "StringBuilder key should not be treated as String");
        assertTrue(map.containsKey("Apple"), "Original entry must remain");
    }

    @Test
    void removeCustomCaseInsensitiveKeyMatches() {
        Map<CaseInsensitiveKey, String> source = new HashMap<>();
        source.put(new CaseInsensitiveKey("Apple"), "Red");
        CaseInsensitiveMap<CaseInsensitiveKey, String> map = new CaseInsensitiveMap<>(source);
        String removed = map.remove(new CaseInsensitiveKey("apple"));
        assertEquals("Red", removed, "Custom case‑insensitive key should match");
        assertTrue(map.isEmpty(), "Map should be empty after removal");
    }

    @Test
    void removeNullKeyWhenMapHasNullAndOtherEntries() {
        Map<String, String> source = new LinkedHashMap<>();
        source.put(null, "Zero");
        source.put("Banana", "Yellow");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(source);
        String removed = map.remove(null);
        assertEquals("Zero", removed);
        assertNull(map.get(null));
        assertEquals(1, map.size());
        assertTrue(map.containsKey("Banana"));
    }

    @Test
    void removeKeyWithWhitespaceDoesNotMatch() {
        Map<String, String> source = new HashMap<>();
        source.put("Apple", "Red");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(source);
        assertNull(map.remove(" Apple "), "Key with surrounding whitespace must not match");
        assertTrue(map.containsKey("Apple"));
    }

    /**
     * ----------------------------------------------------------------------
     *  Exception‑propagation tests
     *  ------------------------------------------------------------------- **
     */
    @Test
    void removeFromUnmodifiableBackingMapThrowsUnsupportedOperationException() {
        // Prepare a mutable map, populate it, then wrap with Collections.unmodifiableMap.
        Map<String, String> mutable = new HashMap<>();
        mutable.put("Apple", "Red");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(mutable);
        // Construct the CaseInsensitiveMap using the unmodifiable map as the source.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(unmodifiable);
        // The underlying map does not support remove, so the exception must propagate.
        assertThrows(UnsupportedOperationException.class, () -> map.remove("Apple"), "Removing from an unmodifiable backing map should throw UnsupportedOperationException");
    }

    @Test
    void removeNullKeyFromConcurrentHashMapThrowsNullPointerException() {
        Map<String, String> concurrent = new ConcurrentHashMap<>();
        concurrent.put("Key", "Value");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(concurrent);
        assertThrows(NullPointerException.class, () -> map.remove(null), "ConcurrentHashMap does not allow null keys, so removal must throw NPE");
    }

    @Test
    void removeNonStringKeyFromTreeMapWithStringComparatorThrowsClassCastException() {
        // TreeMap with case‑insensitive String comparator.
        TreeMap<String, String> tree = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        tree.put("Apple", "Red");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(tree);
        // Removing an Integer forces TreeMap to compare Integer with String.
        assertThrows(ClassCastException.class, () -> map.remove(42), "Removing a non‑String key from a TreeMap with a String comparator must throw ClassCastException");
    }

    @Test
    void removeNonComparableKeyFromConcurrentSkipListMapThrowsClassCastException() {
        ConcurrentSkipListMap<String, String> skipList = new ConcurrentSkipListMap<>();
        skipList.put("Apple", "Red");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(skipList);
        Object nonComparable = new Object();
        assertThrows(ClassCastException.class, () -> map.remove(nonComparable), "ConcurrentSkipListMap requires mutually comparable keys; removal with non‑comparable should throw ClassCastException");
    }
}
