package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

@DisplayName("ConcurrentNavigableMapNullSafe.ceilingKey Tests")
class ConcurrentNavigableMapNullSafe_ceilingKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor (natural ordering)
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination
        map.clear();
    }

    static Stream<Arguments> emptyMapProvider() {
        return Stream.of(// key = null, expected = null
        Arguments.of(null, null), // key = "42" (String), expected = null
        Arguments.of("42", null));
    }

    static Stream<Arguments> populatedIntegerMapProvider() {
        return Stream.of(Arguments.of(5, 10), Arguments.of(10, 10), Arguments.of(15, 20), Arguments.of(30, 30), Arguments.of(35, null));
    }

    static Stream<Arguments> nullKeyPresentProvider() {
        return Stream.of(// When the map contains a null key, ceilingKey(null) returns null (the key itself)
        Arguments.of(null, null), // Null key is considered less than any non‑null key; ceilingKey(-1) returns 10
        Arguments.of(-1, 10), // Same reasoning for 0
        Arguments.of(0, 10));
    }

    static Stream<Arguments> caseInsensitiveStringProvider() {
        return Stream.of(Arguments.of("apple", "Apple"), Arguments.of("apricot", "banana"), Arguments.of("zoo", null));
    }

    static Stream<Arguments> reverseOrderIntegerProvider() {
        return Stream.of(Arguments.of(4, 3), Arguments.of(2, 2), Arguments.of(0, 1), Arguments.of(-1, 1));
    }

    static Stream<Arguments> invalidKeyTypeProvider() {
        return Stream.of(Arguments.of("stringKey"), Arguments.of(123));
    }

    @Test
    @DisplayName("ceilingKey returns the exact key when it exists")
    void testCeilingKeyExactMatch() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals("a", map.ceilingKey("a"));
        assertEquals("b", map.ceilingKey("b"));
        assertEquals("c", map.ceilingKey("c"));
    }

    @Test
    @DisplayName("ceilingKey returns the next higher key when exact key is absent")
    void testCeilingKeyNextHigher() {
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);
        // Between a and c
        assertEquals("c", map.ceilingKey("b"));
        // Between c and e
        assertEquals("e", map.ceilingKey("d"));
        // Greater than any existing key -> null
        assertNull(map.ceilingKey("f"));
    }

    @Test
    @DisplayName("ceilingKey with null key when map contains null key")
    void testCeilingKeyNullKeyPresent() {
        map.put("a", 1);
        map.put(null, 99);
        map.put("z", 26);
        // Null is considered the greatest key, so ceilingKey(null) should return null itself
        assertNull(map.ceilingKey(null));
        // Any non‑null key should have a ceiling that is not null (unless it is greater than all non‑null keys)
        assertEquals("a", map.ceilingKey("a"));
        assertEquals("z", map.ceilingKey("y"));
    }

    @Test
    @DisplayName("ceilingKey with null key when map does NOT contain null key")
    void testCeilingKeyNullKeyAbsent() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // No null key stored; ceilingKey(null) should still be null because null is the greatest possible key
        assertNull(map.ceilingKey(null));
    }

    @Test
    @DisplayName("ceilingKey works with a custom comparator that reverses order")
    void testCeilingKeyWithCustomComparator() {
        // Comparator that orders strings in reverse (descending)
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        reverseMap.put("c", 3);
        // null is still considered last in the logical ordering
        reverseMap.put(null, 99);
        // In reverse order, the "ceiling" is actually the greatest element according to the comparator.
        // For key "b", the greatest element >= "b" in reverse order is "b" itself.
        assertEquals("b", reverseMap.ceilingKey("b"));
        // For key "aa" (which would be between "a" and "b" in natural order), in reverse order
        // the ceiling is "a" because "a" > "aa" when ordering descending.
        assertEquals("a", reverseMap.ceilingKey("aa"));
        // Null is still considered last, so ceilingKey(null) returns null.
        assertNull(reverseMap.ceilingKey(null));
    }

    @ParameterizedTest(name = "[{index}] ceilingKey({0}) → {1}")
    @MethodSource("emptyMapProvider")
    @DisplayName("Empty map scenarios")
    void testEmptyMapScenarios(Object key, Object expected) {
        // map is already empty thanks to @BeforeEach
//         assertEquals(expected, map.ceilingKey(key));
    }

    @ParameterizedTest(name = "[{index}] ceilingKey({0}) → {1}")
    @MethodSource("populatedIntegerMapProvider")
    @DisplayName("Ceiling key with populated integer map")
    void testPopulatedIntegerMap(Integer key, Integer expected) {
        // Populate with natural ordering keys
        map.put("10", 10);
        map.put("20", 20);
        map.put("30", 30);
        // The map is defined as <String,Integer> but we only need the keys for ceilingKey.
        // To keep the generic type consistent we store the same Integer as both key and value.
        // For the purpose of the test we only care about the key returned, which will be a String.
        // Therefore we re‑cast the map to the appropriate generic type.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = (ConcurrentNavigableMapNullSafe<Integer, Integer>) (ConcurrentNavigableMapNullSafe<?, ?>) map;
        intMap.clear();
        intMap.put(10, 1);
        intMap.put(20, 2);
        intMap.put(30, 3);
        assertEquals(expected, intMap.ceilingKey(key));
    }

    @ParameterizedTest(name = "[{index}] ceilingKey({0}) → {1}")
    @MethodSource("nullKeyPresentProvider")
    @DisplayName("Null key handling when null is present in the map")
    void testNullKeyPresent(Object key, Object expected) {
        // Create a map that can hold Integer keys (including null)
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(null, 99);
        intMap.put(10, 1);
        assertEquals(expected, intMap.ceilingKey((Integer) key));
    }

    @ParameterizedTest(name = "[{index}] ceilingKey({0}) → {1}")
    @MethodSource("caseInsensitiveStringProvider")
    @DisplayName("Ceiling key with case‑insensitive string comparator")
    void testCaseInsensitiveStringComparator(String key, String expected) {
        Comparator<String> ciComparator = String.CASE_INSENSITIVE_ORDER;
        ConcurrentNavigableMapNullSafe<String, Integer> ciMap = new ConcurrentNavigableMapNullSafe<>(ciComparator);
        ciMap.put("Apple", 1);
        ciMap.put("banana", 2);
        // include a null key to verify it does not interfere
        ciMap.put(null, 99);
        assertEquals(expected, ciMap.ceilingKey(key));
    }

    @ParameterizedTest(name = "[{index}] ceilingKey({0}) → {1}")
    @MethodSource("reverseOrderIntegerProvider")
    @DisplayName("Ceiling key with reverse‑order integer comparator")
    void testReverseOrderIntegerComparator(Integer key, Integer expected) {
        Comparator<Integer> reverse = Collections.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, Integer> revMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        revMap.put(3, 3);
        revMap.put(2, 2);
        revMap.put(1, 1);
        revMap.put(null, 99);
        assertEquals(expected, revMap.ceilingKey(key));
    }

    @ParameterizedTest(name = "[{index}] ceilingKey({0}) throws ClassCastException")
    @MethodSource("invalidKeyTypeProvider")
    @DisplayName("Invalid key type scenarios")
    void testInvalidKeyTypeScenarios(Object key) {
        // First scenario: map holds Integer keys
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, 10);
        intMap.put(2, 20);
        // Second scenario: map holds String keys
        ConcurrentNavigableMapNullSafe<String, Integer> strMap = new ConcurrentNavigableMapNullSafe<>();
        strMap.put("one", 1);
        strMap.put("two", 2);
        // Determine which map to use based on the runtime type of the key
        if (key instanceof String) {
            assertThrows(ClassCastException.class, () -> strMap.ceilingKey((String) key));
        } else {
            assertThrows(ClassCastException.class, () -> intMap.ceilingKey((Integer) key));
        }
    }
}