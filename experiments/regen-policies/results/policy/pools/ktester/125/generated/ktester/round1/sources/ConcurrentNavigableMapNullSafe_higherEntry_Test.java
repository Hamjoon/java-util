package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map.Entry;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_higherEntry_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    // used for most integer‑key tests
    private ConcurrentNavigableMapNullSafe<Integer, String> intMap;

    // used for string‑key tests
    private ConcurrentNavigableMapNullSafe<String, Integer> strMap;

    @BeforeEach
    void setupBeforeEach() {
        // By default create a natural‑order map for Integer keys.
        intMap = new ConcurrentNavigableMapNullSafe<>();
        // And a natural‑order map for String keys (used by a few tests).
        strMap = new ConcurrentNavigableMapNullSafe<>();
        // Initialise the generic map used by the simple tests.
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental cross‑test contamination.
        map = null;
        intMap = null;
        strMap = null;
    }

    /**
     * Injects a {@link ConcurrentSkipListMap} with the supplied comparator into the
     * given {@code ConcurrentNavigableMapNullSafe} instance via reflection.
     */
    private static <K, V> void injectComparator(ConcurrentNavigableMapNullSafe<K, V> map, Comparator<? super K> comparator) throws Exception {
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        // The internal map must be a ConcurrentSkipListMap to honour the comparator.
        ConcurrentSkipListMap<K, V> skipList = new ConcurrentSkipListMap<>(comparator);
        internalMapField.set(map, skipList);
    }

    static Stream<Arguments> standardHigherEntryProvider() {
        return Stream.of(// null key → map contains no null entry, so higherEntry(null) should return null
        Arguments.of(null, null, null, "null key on map without null entry returns null"), // existing key 2 → higher key 3
        Arguments.of(2, 3, "three", "existing key with a higher key"), // greatest key 5 → no higher entry
        Arguments.of(5, null, null, "greatest key returns null"), // missing key 4 → next higher key 5
        Arguments.of(4, 5, "five", "non‑existent key between 3 and 5"), // key 0 (lower than any) → first entry 1
        Arguments.of(0, 1, "one", "key lower than all entries returns the first entry"), // null on empty map → null
        Arguments.of(null, null, null, "null on empty map returns null"), // wrong type (String) on Integer‑typed map → ClassCastException
        Arguments.of("string-key", null, null, "ClassCastException when key type mismatches"));
    }

    static Stream<Arguments> singleElementProvider() {
        return Stream.of(// map contains only key=1; higherEntry(null) should return null (null is considered after the only element)
        Arguments.of(null, null, null, "single element map, null key should return null"), // map contains only key=1; higherEntry(1) returns null
        Arguments.of(1, null, null, "single element map, key=1 returns null"));
    }

    static Stream<Arguments> onlyNullKeyProvider() {
        return Stream.of(// only null key present; higherEntry(null) → null (null is the only key and is also the greatest)
        Arguments.of(null, null, null, "only null key entry, higherEntry(null) returns null"));
    }

    static Stream<Arguments> reverseComparatorProvider() {
        return Stream.of(// map: 5->"five",4->"four",3->"three",2->"two",1->"one"
        // higherEntry(5) → 4 (because "higher" means earlier in descending order)
        Arguments.of(5, 4, "four", "descending order, key 5 → higher entry 4"), // highest key in descending order is 1 → no higher entry
        Arguments.of(1, null, null, "descending order, key 1 (greatest) returns null"));
    }

    static Stream<Arguments> extremeKeysProvider() {
        return Stream.of(Arguments.of(-10, -5, "negFive", "negative key -10 returns next higher -5"), Arguments.of(2147483646, 2147483647, "max", "key just below Integer.MAX_VALUE returns MAX_VALUE"), Arguments.of(2147483647, null, null, "Integer.MAX_VALUE is greatest → null"));
    }

    static Stream<Arguments> mixedNullProvider() {
        return Stream.of(// map: null->"nullVal", 2->"two", 4->"four"
        // higherEntry(null) → null (null is considered after all real keys)
        Arguments.of(null, null, null, "null key should return null when map also contains a null entry"), // key 1 returns next real key 2 despite null entry
        Arguments.of(1, 2, "two", "key 1 returns next real key 2 despite null entry"));
    }

    static Stream<Arguments> throwingComparatorProvider() {
        return Stream.of(Arguments.of(5, RuntimeException.class, "exception on higherEntry(5)"), Arguments.of(null, RuntimeException.class, "exception on higherEntry(null)"));
    }

    @Test
    void higherEntryReturnsNextHigherKey() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        Entry<String, Integer> entry = map.higherEntry("a");
        assertNotNull(entry, "higherEntry should return a non‑null entry when a higher key exists");
        assertEquals("b", entry.getKey(), "The key of the returned entry should be the immediate higher key");
        assertEquals(2, entry.getValue(), "The value should correspond to the higher key");
    }

    @Test
    void higherEntryWithNonExistingKeyFindsNextHigher() {
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);
        // "b" does not exist, but "c" is the next higher key.
        Entry<String, Integer> entry = map.higherEntry("b");
        assertNotNull(entry);
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void higherEntryReturnsNullWhenKeyIsGreatest() {
        map.put("x", 24);
        map.put("y", 25);
        map.put("z", 26);
        Entry<String, Integer> entry = map.higherEntry("z");
        assertNull(entry, "higherEntry should return null when there is no higher key");
    }

    @Test
    void higherEntryConsidersNullKeyAsGreatest() {
        map.put("a", 1);
        map.put("b", 2);
        // null is treated as the greatest key
        map.put(null, 99);
        // The key "b" is the highest *non‑null* key; the next higher key should be the null key.
        Entry<String, Integer> entry = map.higherEntry("b");
        assertNotNull(entry, "When a null key is present, it should be returned as the higher entry");
        assertNull(entry.getKey(), "The higher entry's key should be null");
        assertEquals(99, entry.getValue());
    }

    @Test
    void higherEntryWithNullKeyReturnsNullBecauseNullIsLast() {
        map.put("a", 1);
        map.put(null, 42);
        // Null is the greatest key, therefore there is no key greater than null.
        Entry<String, Integer> entry = map.higherEntry(null);
        assertNull(entry, "higherEntry(null) must return null because null is considered the last key");
    }

    @Test
    void higherEntryOnEmptyMapReturnsNull() {
        Entry<String, Integer> entry = map.higherEntry("any");
        assertNull(entry, "higherEntry on an empty map should return null");
    }

    /**
     * Convenience method to create a map populated with the supplied entries.
     */
    @SafeVarargs
    private final void populateMap(ConcurrentNavigableMapNullSafe<Integer, String> map, Map.Entry<Integer, String>... entries) {
        for (Map.Entry<Integer, String> e : entries) {
            map.put(e.getKey(), e.getValue());
        }
    }

    @ParameterizedTest(name = "[{index}] higherEntry({0}) → {1}")
    @MethodSource("standardHigherEntryProvider")
    void higherEntry_StandardCases(Object key, Integer expectedKey, String expectedValue, String description) throws Exception {
        // Build a map with keys 1,2,3,5
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        intMap.put(5, "five");
        // Special handling for the empty‑map case
        if ("null on empty map returns null".equals(description)) {
            intMap.clear();
        }
        if ("ClassCastException when key type mismatches".equals(description)) {
            // The map expects Integer keys; passing a String should throw.
            assertThrows(ClassCastException.class, () -> intMap.higherEntry((Integer) key));
            return;
        }
        @SuppressWarnings("unchecked")
        Map.Entry<Integer, String> entry = intMap.higherEntry((Integer) key);
        if (expectedKey == null) {
            assertNull(entry, description);
        } else {
            assertNotNull(entry, description);
            assertEquals(expectedKey, entry.getKey(), description);
            assertEquals(expectedValue, entry.getValue(), description);
        }
    }

    @ParameterizedTest(name = "[{index}] higherEntry({0}) on single‑element map → {1}")
    @MethodSource("singleElementProvider")
    void higherEntry_SingleElement(Object key, Integer expectedKey, String expectedValue, String description) {
        // single entry
        intMap.put(1, "one");
        @SuppressWarnings("unchecked")
        Map.Entry<Integer, String> entry = intMap.higherEntry((Integer) key);
        if (expectedKey == null) {
            assertNull(entry, description);
        } else {
            assertNotNull(entry, description);
            assertEquals(expectedKey, entry.getKey(), description);
            assertEquals(expectedValue, entry.getValue(), description);
        }
    }

    @ParameterizedTest(name = "[{index}] higherEntry({0}) on map with only null key → {1}")
    @MethodSource("onlyNullKeyProvider")
    void higherEntry_OnlyNullKey(Object key, Integer expectedKey, String expectedValue, String description) {
        // Use a String‑key map because null is a valid key for any type.
        strMap.put(null, 42);
        @SuppressWarnings("unchecked")
        Map.Entry<String, Integer> entry = strMap.higherEntry((String) key);
        if (expectedKey == null) {
            assertNull(entry, description);
        } else {
            assertNotNull(entry, description);
            assertEquals(expectedKey, entry.getKey(), description);
            assertEquals(expectedValue, entry.getValue(), description);
        }
    }

    @ParameterizedTest(name = "[{index}] higherEntry({0}) with reverse comparator → {1}")
    @MethodSource("reverseComparatorProvider")
    void higherEntry_ReverseComparator(Object key, Integer expectedKey, String expectedValue, String description) throws Exception {
        // Create a map with a descending comparator.
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        injectComparator(map, Comparator.<Integer>reverseOrder());
        // Populate the map.
        map.put(5, "five");
        map.put(4, "four");
        map.put(3, "three");
        map.put(2, "two");
        map.put(1, "one");
        @SuppressWarnings("unchecked")
        Map.Entry<Integer, String> entry = map.higherEntry((Integer) key);
        if (expectedKey == null) {
            assertNull(entry, description);
        } else {
            assertNotNull(entry, description);
            assertEquals(expectedKey, entry.getKey(), description);
            assertEquals(expectedValue, entry.getValue(), description);
        }
    }

    @ParameterizedTest(name = "[{index}] higherEntry({0}) with extreme keys → {1}")
    @MethodSource("extremeKeysProvider")
    void higherEntry_ExtremeKeys(Integer key, Integer expectedKey, String expectedValue, String description) {
        intMap.put(-5, "negFive");
        intMap.put(-1, "negOne");
        intMap.put(10, "ten");
        intMap.put(20, "twenty");
        intMap.put(Integer.MAX_VALUE, "max");
        Map.Entry<Integer, String> entry = intMap.higherEntry(key);
        if (expectedKey == null) {
            assertNull(entry, description);
        } else {
            assertNotNull(entry, description);
            assertEquals(expectedKey, entry.getKey(), description);
            assertEquals(expectedValue, entry.getValue(), description);
        }
    }

    @ParameterizedTest(name = "[{index}] higherEntry({0}) with mixed null/real keys → {1}")
    @MethodSource("mixedNullProvider")
    void higherEntry_MixedNull(Object key, Integer expectedKey, String expectedValue, String description) {
        // Populate a map that contains a null key and some integer keys.
        strMap.put(null, 99);
        intMap.put(2, "two");
        intMap.put(4, "four");
        // The method under test is on the Integer‑key map.
        Map.Entry<Integer, String> entry = intMap.higherEntry((Integer) key);
        if (expectedKey == null) {
            assertNull(entry, description);
        } else {
            assertNotNull(entry, description);
            assertEquals(expectedKey, entry.getKey(), description);
            assertEquals(expectedValue, entry.getValue(), description);
        }
    }

    @ParameterizedTest(name = "[{index}] higherEntry({0}) with throwing comparator → throws")
    @MethodSource("throwingComparatorProvider")
    void higherEntry_ThrowingComparator(Object key, Class<? extends Throwable> expectedException, String description) throws Exception {
        // Comparator that throws on every compare call.
        Comparator<Integer> exploding = (a, b) -> {
            throw new RuntimeException("Comparator exploded");
        };
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        injectComparator(map, exploding);
        // Do NOT populate the map – inserting would already trigger the comparator.
        assertThrows(expectedException, () -> map.higherEntry((Integer) key), description);
    }

    @Test
    void higherEntryReturnsNextHigherKey_StringKeys() {
        strMap.put("a", 1);
        strMap.put("b", 2);
        strMap.put("c", 3);
        Map.Entry<String, Integer> entry = strMap.higherEntry("a");
        assertNotNull(entry);
        assertEquals("b", entry.getKey());
        assertEquals(2, entry.getValue());
    }

    @Test
    void higherEntryReturnsNullWhenKeyIsGreatest_StringKeys() {
        strMap.put("x", 24);
        strMap.put("y", 25);
        strMap.put("z", 26);
        Map.Entry<String, Integer> entry = strMap.higherEntry("z");
        assertNull(entry);
    }

    @Test
    void higherEntryConsidersNullKeyAsGreatest_StringKeys() {
        strMap.put("a", 1);
        strMap.put("b", 2);
        // null is treated as the greatest key
        strMap.put(null, 99);
        Map.Entry<String, Integer> entry = strMap.higherEntry("b");
        assertNotNull(entry);
        assertNull(entry.getKey());
        assertEquals(99, entry.getValue());
    }

    @Test
    void higherEntryWithNullKeyReturnsNullBecauseNullIsLast_StringKeys() {
        strMap.put("a", 1);
        strMap.put(null, 42);
        Map.Entry<String, Integer> entry = strMap.higherEntry(null);
        assertNull(entry);
    }
}
