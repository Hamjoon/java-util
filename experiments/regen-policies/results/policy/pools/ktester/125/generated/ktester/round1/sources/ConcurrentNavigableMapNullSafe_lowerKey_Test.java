package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_lowerKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private ConcurrentNavigableMapNullSafe<String, Integer> stringMap;

    private ConcurrentNavigableMapNullSafe<Integer, Integer> intMap;

    private ConcurrentNavigableMapNullSafe<Double, Integer> doubleMap;

    private ConcurrentNavigableMapNullSafe<String, Integer> reverseMap;

    /**
     * Create a fresh map before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        stringMap = new ConcurrentNavigableMapNullSafe<>();
        intMap = new ConcurrentNavigableMapNullSafe<>();
        doubleMap = new ConcurrentNavigableMapNullSafe<>();
        reverseMap = new ConcurrentNavigableMapNullSafe<>(Comparator.reverseOrder());
        intMap.put(1, 10);
        intMap.put(2, 20);
        intMap.put(3, 30);
        doubleMap.put(1.0, 10);
        doubleMap.put(2.0, 20);
        doubleMap.put(3.0, 30);
        reverseMap.put("1", 1);
        reverseMap.put("2", 2);
        reverseMap.put("3", 3);
        reverseMap.put(null, 99);
    }

    /**
     * Clear the reference after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        map = null;
        stringMap = null;
        intMap = null;
        doubleMap = null;
        reverseMap = null;
    }

    static Stream<Arguments> emptyMapProvider() {
        // Cast null to String to satisfy the generic type expected by the test method.
        return Stream.of(arguments((String) null), arguments("42"));
    }

    static Stream<Arguments> normalOrderingProvider() {
        return Stream.of(// immediate predecessor
        arguments(2, 1), // below smallest key
        arguments(0, null), // above largest key
        arguments(4, 3));
    }

    /**
     * Verify that {@code lowerKey} returns the immediate predecessor
     * of a given key in natural order.
     */
    @Test
    void lowerKeyReturnsImmediatePredecessor() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals("a", map.lowerKey("b"), "lowerKey should return the key directly before the supplied key");
        assertEquals("b", map.lowerKey("c"));
        assertNull(map.lowerKey("a"), "The smallest key has no lower key");
    }

    /**
     * Verify that {@code lowerKey(null)} returns the greatest non‑null key,
     * because null keys are treated as the highest possible value.
     */
    @Test
    void lowerKeyWithNullKeyReturnsGreatestNonNullKey() {
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);
        // null is considered last
        map.put(null, 999);
        // The greatest non‑null key is "gamma"
        assertEquals("gamma", map.lowerKey(null));
    }

    /**
     * Verify that {@code lowerKey} works correctly when the map contains only a null key.
     */
    @Test
    void lowerKeyWhenOnlyNullKeyPresent() {
        map.put(null, 42);
        // There is no non‑null key that is lower than null
        assertNull(map.lowerKey(null));
        // Any non‑null key is lower than null, but since there is no such key in the map,
        // lowerKey on a non‑null argument should also be null.
        assertNull(map.lowerKey("any"));
    }

    /**
     * Verify that a custom comparator is respected and that null keys are still
     * considered greater than any other key.
     */
    @Test
    void lowerKeyRespectsCustomComparator() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        reverseMap.put("one", 1);
        reverseMap.put("two", 2);
        reverseMap.put("three", 3);
        // null stays last even with reverse order
        reverseMap.put(null, 99);
        // In reverse order, the natural order is: "two" > "three" > "one"
        // lowerKey works on the ordering defined by the comparator.
        assertEquals("two", reverseMap.lowerKey("three"));
        assertEquals("one", reverseMap.lowerKey("two"));
        assertNull(reverseMap.lowerKey("one"));
        // null is still the greatest element, so lowerKey(null) gives the highest key per comparator
        assertEquals("one", reverseMap.lowerKey(null));
    }

//     @ParameterizedTest(name = "[{index}] lowerKey({0}) on empty map → null")
//     @MethodSource("emptyMapProvider")
//     void lowerKeyOnEmptyMap(Object key) {
//         // The map is freshly created and contains no entries.
//         assertNull(stringMap.lowerKey(key), "lowerKey on an empty map must return null");
//     }

    @ParameterizedTest(name = "[{index}] lowerKey({0}) → {1}")
    @MethodSource("normalOrderingProvider")
    void lowerKeyNormalOrdering(Integer key, Integer expected) {
        assertEquals(expected, intMap.lowerKey(key), () -> "lowerKey(" + key + ") should return " + expected);
    }

    @Test
    void lowerKeyWithNonExistingDoubleKey() {
        // 2.5 is not present; the greatest key less than 2.5 is 2.0
        assertEquals(2.0, doubleMap.lowerKey(2.5), "lowerKey(2.5) should return the greatest key less than 2.5, i.e., 2.0");
    }

    @Test
    void lowerKeyNullWhenMapContainsOnlyNonNullKeys() {
        // Map with only non‑null keys.
        intMap.put(10, 100);
        intMap.put(20, 200);
        // According to the library contract, null is considered the greatest key,
        // therefore lowerKey(null) should return the greatest existing key.
        assertEquals(20, intMap.lowerKey(null), "When only non‑null keys exist, lowerKey(null) must return the greatest key");
    }

    @Test
    void lowerKeyNullWhenOnlyNullKeyPresent() {
        stringMap.put(null, 999);
        assertNull(stringMap.lowerKey(null), "With only a null key present, lowerKey(null) should be null");
        assertNull(stringMap.lowerKey("any"), "Any non‑null key has no predecessor when only null exists");
    }

    @Test
    void lowerKeyWithMixedNullAndNonNullKeys() {
        stringMap.put("alpha", 1);
        stringMap.put(null, 2);
        // lowerKey(null) → greatest non‑null key ("alpha")
        assertEquals("alpha", stringMap.lowerKey(null), "null is greatest, so its lowerKey should be the highest non‑null key");
        // lowerKey("alpha") → null because null is greater than "alpha"
        assertNull(stringMap.lowerKey("alpha"), "The predecessor of the smallest non‑null key is null (which is stored internally)");
    }

    @Test
    void lowerKeyAtExactBoundaries() {
        intMap.put(1, 10);
        intMap.put(2, 20);
        intMap.put(3, 30);
        assertNull(intMap.lowerKey(1), "The smallest key has no lower key");
        assertEquals(2, intMap.lowerKey(3), "lowerKey(3) should return its immediate predecessor 2");
    }

    @Test
    void lowerKeyWhenNullKeyAndAnotherKeyExist() {
        stringMap.put(null, 0);
        stringMap.put("5", 5);
        // Since null is considered greater than any non‑null key,
        // lowerKey("5") must be null (the sentinel representing the null key).
        assertNull(stringMap.lowerKey("5"), "When a null key exists, it is considered greater; therefore lowerKey on a normal key returns null");
    }

    @Test
    void lowerKeyRespectsReverseComparator() {
        // In reverse order the logical sequence is 3 > 2 > 1
        assertEquals("3", reverseMap.lowerKey("2"), "With a descending comparator, lowerKey(2) should return 3");
        assertNull(reverseMap.lowerKey("3"), "The greatest element in reverse order has no lower key");
        // null is still the greatest element, so its predecessor is the highest key per comparator
        assertEquals("1", reverseMap.lowerKey(null), "lowerKey(null) should return the highest key according to the comparator");
    }

    @Test
    void lowerKeyIncompatibleKeyTypeThrows() {
        intMap.put(1, 10);
        intMap.put(2, 20);
        // Passing a String where Integer keys are expected
        assertThrows(ClassCastException.class, () -> intMap.lowerKey((Integer) (Object) "string"), "Providing an incompatible key type must throw ClassCastException");
    }

    @Test
    void lowerKeyMixedNumericTypesThrows() {
        intMap.put(1, 10);
        intMap.put(2, 20);
        // Long is not mutually comparable with Integer in natural ordering
        assertThrows(ClassCastException.class, () -> intMap.lowerKey((Integer) (Object) 2L), "Passing a Long key to an Integer‑keyed map must throw ClassCastException");
    }

    @Test
    void lowerKeyWhenInternalMapIsNotConcurrentSkipListMap() throws Exception {
        // Populate the map normally first.
        intMap.put(1, 100);
        intMap.put(2, 200);
        // Replace the internalMap (declared in AbstractConcurrentNullSafeMap) with a plain HashMap.
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(intMap, new HashMap<>());
        // The cast inside lowerKey to ConcurrentSkipListMap now fails.
        assertThrows(ClassCastException.class, () -> intMap.lowerKey(2), "If internalMap is not a ConcurrentSkipListMap, lowerKey must throw ClassCastException");
    }
}