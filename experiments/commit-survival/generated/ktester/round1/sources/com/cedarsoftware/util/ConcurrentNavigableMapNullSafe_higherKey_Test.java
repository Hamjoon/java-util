package com.cedarsoftware.util;

import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import java.lang.reflect.Field;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_higherKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;
    private ConcurrentNavigableMapNullSafe<Integer, String> intMap;
    private ConcurrentNavigableMapNullSafe<String, Integer> stringMap;

    /* --------------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final String displayName;
        final Map<Integer, String> entries;
        final Integer queryKey;
        final Integer expectedResult;

        ArgumentsHolder(String displayName, Map<Integer, String> entries, Integer queryKey, Integer expectedResult) {
            this.displayName = displayName;
            this.entries = entries;
            this.queryKey = queryKey;
            this.expectedResult = expectedResult;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh maps for each test.
        map = new ConcurrentNavigableMapNullSafe<>();
        intMap = new ConcurrentNavigableMapNullSafe<>();
        stringMap = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the maps to help GC; not strictly required.
        map.clear();
        intMap.clear();
        stringMap.clear();
    }

    /* --------------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> simpleNumericCases() {
        return Stream.of(
                new ArgumentsHolder("empty map", Collections.emptyMap(), 1, null),
                new ArgumentsHolder("key present", Map.of(1, "a", 2, "b", 3, "c"), 2, 3),
                new ArgumentsHolder("key not present but lower than some keys", Map.of(1, "a", 2, "b", 3, "c"), 0, 1),
                new ArgumentsHolder("highest key", Map.of(1, "a", 2, "b", 3, "c"), 3, null),
                new ArgumentsHolder("key greater than all keys", Map.of(1, "a", 2, "b", 3, "c"), 99, null),
                new ArgumentsHolder("single element map (key present)", Map.of(10, "x"), 10, null),
                new ArgumentsHolder("single element map (key lower than element)", Map.of(10, "x"), 5, 10)
        );
    }

    @Test
    void higherKey_ofExistingKey_returnsNextKey() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals("b", map.higherKey("a"));
        assertEquals("c", map.higherKey("b"));
        // The highest existing key has no higher key.
        assertNull(map.higherKey("c"));
    }

    @Test
    void higherKey_ofNonExistingKey_returnsLeastGreaterKey() {
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);
        // "b" is not present; the next greater key is "c".
        assertEquals("c", map.higherKey("b"));
        // "d" is not present; the next greater key is "e".
        assertEquals("e", map.higherKey("d"));
        // Anything greater than the greatest key returns null.
        assertNull(map.higherKey("z"));
    }

    @Test
    void higherKey_withNullKeyWhenNullIsAbsent_returnsNull() {
        map.put("a", 1);
        map.put("b", 2);
        // Null is considered the greatest key; if it is not present,
        // there is no key higher than null.
        assertNull(map.higherKey(null));
    }

    @Test
    void higherKey_withNullKeyWhenNullIsPresent_returnsNull() {
        map.put("a", 1);
        map.put(null, 99);
        map.put("b", 2);
        // Null is the greatest key; nothing is higher than it.
        assertNull(map.higherKey(null));
    }

    @Test
    void higherKey_whenNullKeyIsPresentAndOtherKeyIsHighest_returnsNullKey() {
        map.put("x", 10);
        // null is considered after "x"
        map.put(null, 0);
        // The key after "x" should be the null key, which the public API returns as null.
        assertNull(map.higherKey("x"));
    }

    @Test
    void higherKey_whenMapIsEmpty_returnsNull() {
        assertNull(map.higherKey("any"));
        assertNull(map.higherKey(null));
    }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private <K, V> void replaceInternalMap(ConcurrentNavigableMapNullSafe<K, V> targetMap,
                                            Comparator<? super K> comparator) throws Exception {
        ConcurrentSkipListMap<Object, Object> newMap = new ConcurrentSkipListMap<>((Comparator<Object>) comparator);
        Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        f.set(targetMap, newMap);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("simpleNumericCases")
    void higherKey_simpleNumericScenarios(ArgumentsHolder holder) {
        holder.entries.forEach(intMap::put);
        Integer result = intMap.higherKey(holder.queryKey);
        assertEquals(holder.expectedResult, result,
                () -> "higherKey(" + holder.queryKey + ") expected " + holder.expectedResult + " but got " + result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void higherKey_nullKeyWhenNullAbsent_returnsNull() {
        intMap.put(1, "a");
        intMap.put(2, "b");
        // No explicit null entry – higherKey(null) should be null.
        assertNull(intMap.higherKey(null));
    }

    @Test
    void higherKey_nullKeyWhenNullPresent_returnsNextRealKey() {
        intMap.put(null, "nullVal");
        intMap.put(1, "a");
        intMap.put(2, "b");
        // According to the JSON spec, the next key after the null sentinel is the smallest real key.
        assertEquals(1, intMap.higherKey(null));
    }

    @Test
    void higherKey_onlyNullKeyPresent_returnsNull() {
        intMap.put(null, "onlyNull");
        assertNull(intMap.higherKey(null));
    }

    @Test
    void higherKey_onlyNullKeyPresent_queryNonNull_returnsNull() {
        intMap.put(null, "onlyNull");
        assertNull(intMap.higherKey(1));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void higherKey_stringKeysNaturalOrder() {
        stringMap.put("a", 1);
        stringMap.put("b", 2);
        stringMap.put("c", 3);
        assertEquals("c", stringMap.higherKey("b"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void higherKey_reverseComparator_naturalHigher() throws Exception {
        // Use a reverse order comparator for Integer keys.
        replaceInternalMap(intMap, Comparator.reverseOrder());
        // Populate map with natural order values.
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        // In reverse order, the key greater than 2 is 1.
        assertEquals(1, intMap.higherKey(2));
    }

    @Test
    void higherKey_nullKeyWithReverseComparator_returnsGreatestKey() throws Exception {
        replaceInternalMap(intMap, Comparator.reverseOrder());
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        // With reverse order, null sentinel is considered the lowest element,
        // so higherKey(null) should return the greatest natural key (3).
        assertEquals(3, intMap.higherKey(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void higherKey_comparatorThrowsNullPointerException() throws Exception {
        // Comparator that throws NPE for any non‑Integer argument (our null sentinel is not Integer)
        Comparator<Integer> badComparator = (o1, o2) -> {
            if (!(o1 instanceof Integer) || !(o2 instanceof Integer)) {
                throw new NullPointerException("Comparator cannot handle sentinel");
            }
            return Integer.compare(o1, o2);
        };
        replaceInternalMap(intMap, badComparator);
        intMap.put(1, "a");
        intMap.put(2, "b");
        // Expect NPE when higherKey(null) triggers the comparator with the sentinel.
        assertThrows(NullPointerException.class, () -> intMap.higherKey(null));
    }

    @Test
    void higherKey_comparatorThrowsClassCastException() throws Exception {
        // Comparator that blindly casts to Integer, causing ClassCastException for sentinel.
        Comparator<Integer> classCastComparator = (o1, o2) -> Integer.compare((Integer) o1, (Integer) o2);
        replaceInternalMap(intMap, classCastComparator);
        intMap.put(1, "a");
        intMap.put(2, "b");
        // Expect ClassCastException when higherKey(null) is evaluated.
        assertThrows(ClassCastException.class, () -> intMap.higherKey(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void higherKey_nonComparableKeyThrowsClassCastException() {
        // Map with Integer keys (natural ordering)
        intMap.put(1, "a");
        intMap.put(2, "b");
        // Pass a non‑Comparable key (new Object()) – should throw ClassCastException.
        // Use a raw reference to bypass compile‑time generic checks.
        assertThrows(ClassCastException.class,
                () -> ((ConcurrentNavigableMapNullSafe) intMap).higherKey(new Object()));
    }
}