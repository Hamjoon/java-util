package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_higherKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to guarantee isolation.
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        map = null;
    }

    static Stream<Arguments> emptyMapArguments() {
        return Stream.of(Arguments.of((Object) null), Arguments.of((Object) "any"));
    }

    static Stream<Arguments> singleElementMapArguments() {
        return Stream.of(// key equals the only entry → no higher key
        Arguments.of("A", "A", null), // a lower key should yield the only entry
        Arguments.of("0", "A", "A"));
    }

    static Stream<Arguments> multipleOrderedStringArguments() {
        return Stream.of(Arguments.of("B", "C"), Arguments.of("C", "D"), Arguments.of("D", null), // B2 lies between B and C
        Arguments.of("B2", "C"));
    }

    static Stream<Arguments> numericKeyArguments() {
        return Stream.of(Arguments.of(5, 10), Arguments.of(15, 20), Arguments.of(20, null));
    }

    static Stream<Arguments> uuidKeyArguments() {
        return Stream.of(Arguments.of(UUID.fromString("00000000-0000-0000-0000-000000000001"), UUID.fromString("00000000-0000-0000-0000-000000000002")), Arguments.of(UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff"), null));
    }

    @Test
    void higherKeyReturnsNextKeyInNaturalOrder() {
        // given
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null is considered last
        map.put(null, 99);
        // when / then
        assertEquals("b", map.higherKey("a"), "higherKey('a') should be 'b'");
        assertEquals("c", map.higherKey("b"), "higherKey('b') should be 'c'");
        assertNull(map.higherKey("c"), "higherKey('c') should be null because null is the greatest key");
    }

    @Test
    void higherKeyWithNullKeyReturnsNull() {
        // given
        map.put("x", 10);
        map.put(null, 100);
        // when / then
        assertNull(map.higherKey(null), "higherKey(null) must be null because null is already the greatest key");
    }

    @Test
    void higherKeyWhenKeyIsAbsentFindsNextHigherExistingKey() {
        // given
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);
        map.put(null, 0);
        // when / then
        assertEquals("c", map.higherKey("b"), "higherKey('b') should be 'c' (the next existing key)");
        assertEquals("e", map.higherKey("d"), "higherKey('d') should be 'e'");
        assertNull(map.higherKey("f"), "higherKey('f') should be null (no key greater than 'f')");
    }

    @Test
    void higherKeyOnEmptyMapAlwaysReturnsNull() {
        // map is empty because setUp created a fresh instance
        assertNull(map.higherKey("any"), "higherKey on an empty map must return null");
        assertNull(map.higherKey(null), "higherKey(null) on an empty map must return null");
    }

    @Test
    void higherKeyRespectsCustomComparator() {
        // Comparator that orders strings by length, then natural order.
        Comparator<String> byLength = (s1, s2) -> {
            int cmp = Integer.compare(s1.length(), s2.length());
            return (cmp != 0) ? cmp : s1.compareTo(s2);
        };
        map = new ConcurrentNavigableMapNullSafe<>(byLength);
        // given
        // length 2
        map.put("aa", 1);
        // length 3
        map.put("bbb", 2);
        // length 1
        map.put("c", 3);
        // null is still considered last
        map.put(null, 99);
        // when / then
        assertEquals("aa", map.higherKey("c"), "higherKey('c') should be the next longer key 'aa'");
        assertEquals("bbb", map.higherKey("aa"), "higherKey('aa') should be 'bbb'");
        assertNull(map.higherKey("bbb"), "higherKey('bbb') should be null because null is the greatest key");
    }

    /* --------------------------------------------------------------
     *  1. Empty‑map scenarios
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] higherKey({0}) on empty map → null")
    @MethodSource("emptyMapArguments")
    void higherKeyEmptyMap(Object key) {
        ConcurrentNavigableMapNullSafe<Object, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull(map.higherKey(key), () -> "higherKey(" + key + ") on an empty map should return null");
    }

    /* --------------------------------------------------------------
     *  2. Single‑element map (non‑null key)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] higherKey({0}) on map[{1}] → {2}")
    @MethodSource("singleElementMapArguments")
    void higherKeySingleElement(String key, String presentKey, String expected) {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        // only entry
        map.put(presentKey, 1);
        assertEquals(expected, map.higherKey(key), () -> "higherKey(" + key + ") should return " + expected);
    }

    /* --------------------------------------------------------------
     *  3. Multiple ordered keys (String)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] higherKey({0}) → {1}")
    @MethodSource("multipleOrderedStringArguments")
    void higherKeyMultipleOrderedStrings(String key, String expected) {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        // Populate the map with the ordered keys A‑D
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put("D", 4);
        // null is considered greater than any non‑null key, but we do not add it here
        assertEquals(expected, map.higherKey(key), () -> "higherKey(" + key + ") should be " + expected);
    }

    /* --------------------------------------------------------------
     *  4. Null‑key handling – map contains a null key + other keys
     * -------------------------------------------------------------- */
    @Test
    void higherKeyWhenMapContainsNullKey() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        // null is the greatest key
        map.put(null, 99);
        map.put("A", 1);
        // According to the library contract null is the highest key → no higher key
        assertNull(map.higherKey(null), "higherKey(null) must return null because null is the greatest key");
        // The smallest non‑null key is the successor of any key that is lower than it
        // empty string is lower than "A"
        assertEquals(// empty string is lower than "A"
        "A", // empty string is lower than "A"
        map.higherKey(""), "higherKey('') should return the first real key 'A'");
    }

    /* --------------------------------------------------------------
     *  5. Null‑key only map
     * -------------------------------------------------------------- */
    @Test
    void higherKeyNullKeyOnlyMap() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, 42);
        assertNull(map.higherKey(null), "With only a null key, higherKey(null) must be null");
        assertNull(map.higherKey("any"), "With only a null key, higherKey('any') must be null because null is greater");
    }

    /* --------------------------------------------------------------
     *  6. Numeric keys (Integer)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] higherKey({0}) → {1}")
    @MethodSource("numericKeyArguments")
    void higherKeyNumeric(Integer key, Integer expected) {
        ConcurrentNavigableMapNullSafe<Integer, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, 1);
        map.put(5, 5);
        map.put(10, 10);
        map.put(20, 20);
        // null key not used for Integer map
        assertEquals(expected, map.higherKey(key), () -> "higherKey(" + key + ") should be " + expected);
    }

    /* --------------------------------------------------------------
     *  7. Custom comparator – reverse order
     * -------------------------------------------------------------- */
    @Test
    void higherKeyWithReverseComparator() {
        // Z…A
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(reverse);
        // Insert keys in natural order; the map will store them according to reverse order
        map.put("D", 4);
        map.put("C", 3);
        map.put("B", 2);
        map.put("A", 1);
        // null is still considered greatest
        map.put(null, 99);
        // In reverse order the successor of "B" is "A"
        assertEquals("A", map.higherKey("B"), "higherKey('B') with reverse comparator should be 'A'");
        // "A" is the greatest key in reverse order → null
        assertNull(map.higherKey("A"), "higherKey('A') with reverse comparator should be null");
    }

    /* --------------------------------------------------------------
     *  8. Incompatible key type – expect ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void higherKeyIncompatibleKeyType() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("one", 1);
        map.put("two", 2);
        // force a Boolean into String slot
        Executable call = () -> map.higherKey((String) (Object) Boolean.TRUE);
        assertThrows(ClassCastException.class, call, "Calling higherKey with a Boolean when the map expects Strings must throw ClassCastException");
    }

    /* --------------------------------------------------------------
     *  9. UUID keys – natural ordering of UUIDs
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] higherKey({0}) → {1}")
    @MethodSource("uuidKeyArguments")
    void higherKeyUuid(UUID key, UUID expected) {
        ConcurrentNavigableMapNullSafe<UUID, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        // Populate a few ordered UUIDs
        UUID u1 = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID u2 = UUID.fromString("00000000-0000-0000-0000-000000000002");
        UUID u3 = UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff");
        map.put(u1, 1);
        map.put(u2, 2);
        map.put(u3, 3);
        assertEquals(expected, map.higherKey(key), () -> "higherKey(" + key + ") should be " + expected);
    }
}