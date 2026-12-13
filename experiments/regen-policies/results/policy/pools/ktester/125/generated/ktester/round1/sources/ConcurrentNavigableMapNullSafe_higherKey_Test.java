package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Modifier;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_higherKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test to guarantee isolation.
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        map = null;
    }

    private static Stream<Arguments> basicNavigationProvider() {
        return Stream.of(// null key – map contains null,1,2,3 → higherKey(null) should be null (null is last)
        Arguments.of(null, null, list(null, 1, 2, 3), "null key returns null when null is present"), // key 2 → 3
        Arguments.of(2, "3", list(1, 2, 3, 4), "key 2 returns 3"), // key 3 → 4 (max key returns next higher key)
        Arguments.of(3, "4", list(1, 2, 3, 4), "max key returns next higher key"), // key 1 → 2
        Arguments.of(1, "2", list(1, 2, 3, 4), "key 1 returns 2"), // key 0 (not present) → 1
        Arguments.of(0, "1", list(1, 2, 3, 4), "key below smallest returns first key"), // key "b" on Integer map → ClassCastException
        Arguments.of("b", "ClassCastException", list(1, 2, 3), "wrong key type propagates ClassCastException"), // empty map, null key → null
        Arguments.of(null, null, Collections.emptyList(), "empty map returns null even for null key"), // key 5 (greater than any) → null
        Arguments.of(5, null, list(1, 2, 3, 4), "key beyond max returns null"));
    }

    /**
     * Uses reflection to replace the {@code internalMap} field of a
     * {@link ConcurrentNavigableMapNullSafe} instance.
     *
     * @param target   the map whose internal map should be replaced
     * @param newMap   the map to set as the internal implementation
     */
    private static void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, Map<?, ?> newMap) throws Exception {
        Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        // No need to modify the 'modifiers' field on modern JDKs – setting accessible is enough.
        field.set(target, newMap);
    }

    /**
     * Creates a fresh instance of {@code ConcurrentNavigableMapNullSafe}
     * solely for the purpose of extracting the null‑sentinel via reflection.
     *
     * @return a new map instance
     */
    private static ConcurrentNavigableMapNullSafe<Integer, Integer> badMapInstance() {
        return new ConcurrentNavigableMapNullSafe<>();
    }

    /**
     * Helper that creates a {@link List} that may contain {@code null} elements.
     * {@code List.of(...)} does not allow {@code null} values, so we use an
     * {@code ArrayList} instead.
     */
    private static List<Integer> list(Integer... elements) {
        return new ArrayList<>(Arrays.asList(elements));
    }

    @Test
    void higherKey_normalOrder() {
        // given
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // when / then
        assertEquals("b", map.higherKey("a"), "higherKey should return the next key in natural order");
        assertEquals("c", map.higherKey("b"));
        assertNull(map.higherKey("c"), "highest key has no higher key");
    }

    @Test
    void higherKey_withNullKeyPresent() {
        // given
        map.put("alpha", 10);
        // null keys are considered last
        map.put(null, 99);
        // when / then
        assertNull(map.higherKey(null), "null is the last key, so higherKey(null) must be null");
        assertNull(map.higherKey("alpha"), "null key follows any non‑null key, therefore higherKey('alpha') is null");
    }

    @Test
    void higherKey_whenMapIsEmpty() {
        // given an empty map – nothing to put
        // when / then
        assertNull(map.higherKey("anyKey"), "empty map must return null for any higherKey request");
    }

    @Test
    void higherKey_withCustomComparator() {
        // given a map that orders strings in reverse (descending) order
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(Comparator.reverseOrder());
        reverseMap.put("x", 1);
        reverseMap.put("y", 2);
        reverseMap.put("z", 3);
        // In reverse order, the “higher” key is actually the previous key alphabetically.
        // For key "z" the higher key should be "y".
        assertEquals("y", reverseMap.higherKey("z"));
        assertEquals("x", reverseMap.higherKey("y"));
        assertNull(reverseMap.higherKey("x"));
    }

    @ParameterizedTest(name = "[{index}] higherKey({0}) → {1}")
    @MethodSource("basicNavigationProvider")
    void higherKey_basicNavigation(Object key, String expected, List<Integer> initialKeys, String description) throws Exception {
        // Build a map with Integer keys (or String for the ClassCastException case)
        if ("ClassCastException".equals(expected)) {
            // Map typed as Integer, but we will invoke with a String key later.
            ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>();
            for (Integer k : initialKeys) {
                intMap.put(k, k);
            }
            // The call must throw ClassCastException
            assertThrows(ClassCastException.class, () -> intMap.higherKey((Integer) key));
            return;
        }
        // Normal Integer map
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>();
        for (Integer k : initialKeys) {
            intMap.put(k, k);
        }
        // Act
        Integer result = intMap.higherKey((Integer) key);
        // Assert
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertEquals(Integer.valueOf(expected), result, description);
        }
    }

    @Test
    void higherKey_onlyNullEntry() {
        // map contains only a null key
        map.put(null, 0);
        assertNull(map.higherKey(null), "Only null key present → higherKey(null) must be null");
    }

    @Test
    void higherKey_reverseComparator_cases() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, Integer> revMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        revMap.put(5, 5);
        revMap.put(3, 3);
        revMap.put(1, 1);
        assertEquals(1, revMap.higherKey(3), "In reverse order higherKey(3) should be 1");
        assertEquals(3, revMap.higherKey(5), "5 is greatest in reverse order → next higher key is 3");
        // For a key smaller than any stored key, there is no key greater according to the reverse ordering
        assertNull(revMap.higherKey(0), "0 is less than any stored key → null");
    }

    @Test
    void higherKey_comparatorThrowsOnSpecificKey() {
        Comparator<Integer> throwingComparator = (a, b) -> {
            if (Objects.equals(a, 42) || Objects.equals(b, 42)) {
                throw new IllegalArgumentException("42 is not allowed");
            }
            return Integer.compare(a, b);
        };
        ConcurrentNavigableMapNullSafe<Integer, Integer> mapWithThrow = new ConcurrentNavigableMapNullSafe<>(throwingComparator);
        mapWithThrow.put(10, 10);
        mapWithThrow.put(20, 20);
        mapWithThrow.put(30, 30);
        // normal case
        assertEquals(30, mapWithThrow.higherKey(20), "higherKey(20) should be 30");
        // key that triggers exception
        assertThrows(IllegalArgumentException.class, () -> mapWithThrow.higherKey(42), "higherKey(42) must propagate IllegalArgumentException");
    }

    @Test
    void higherKey_stringKeysIncludingEmpty() {
        map.put("", 0);
        map.put("a", 1);
        map.put("b", 2);
        assertEquals("a", map.higherKey(""), "empty string → next is \"a\"");
        // According to the library contract, null keys are considered last, therefore
        // higherKey(null) must return null when any real keys are present.
        assertNull(map.higherKey(null), "null key should resolve to null because it is the last key");
    }

    @Test
    void higherKey_numberSupertypeMixedTypes() {
        // The map works with Number keys only when a comparator that can handle mixed Number types is supplied.
        // Use a comparator based on double values.
        ConcurrentNavigableMapNullSafe<Number, String> numMap = new ConcurrentNavigableMapNullSafe<>(Comparator.comparingDouble(Number::doubleValue));
        numMap.put(1, "one");
        numMap.put(2.5, "two point five");
        assertEquals(2.5, numMap.higherKey(1), "higherKey(1) should be 2.5");
        assertNull(numMap.higherKey(2.5), "2.5 is greatest → null");
    }

    @Test
    void higherKey_allKeysEqualComparator() {
        // everything is equal
        Comparator<Integer> allEqual = (a, b) -> 0;
        ConcurrentNavigableMapNullSafe<Integer, Integer> mapAllEqual = new ConcurrentNavigableMapNullSafe<>(allEqual);
        mapAllEqual.put(10, 10);
        mapAllEqual.put(20, 20);
        assertNull(mapAllEqual.higherKey(10), "When all keys are equal, higherKey must return null");
    }

    @Test
    void higherKey_internalMapTypeMismatch() throws Exception {
        // Force internalMap to be a plain HashMap (not a ConcurrentSkipListMap)
        ConcurrentNavigableMapNullSafe<Integer, Integer> badMap = new ConcurrentNavigableMapNullSafe<>();
        setInternalMap(badMap, new HashMap<>());
        assertThrows(ClassCastException.class, () -> badMap.higherKey(1), "Casting internalMap to ConcurrentSkipListMap should throw ClassCastException");
    }

    @Test
    void higherKey_comparatorRejectsNullSentinel() throws Exception {
        // Comparator that unconditionally throws NPE to simulate rejection of the internal null‑sentinel.
        Comparator<Object> sentinelRejecting = (a, b) -> {
            throw new NullPointerException("Null sentinel not allowed");
        };
        ConcurrentNavigableMapNullSafe<Integer, Integer> mapWithSentinelReject = new ConcurrentNavigableMapNullSafe<>(sentinelRejecting);
        mapWithSentinelReject.put(1, 1);
        mapWithSentinelReject.put(2, 2);
        // higherKey(null) will invoke the comparator, which throws NPE
        assertThrows(NullPointerException.class, () -> mapWithSentinelReject.higherKey(null), "Comparator should propagate NullPointerException when encountering null sentinel");
    }

    @Test
    void higherKey_comparatorThrowsNPEForSpecificKey() {
        Comparator<Integer> npeOnMinusOne = (a, b) -> {
            if (Objects.equals(a, -1) || Objects.equals(b, -1)) {
                throw new NullPointerException("Key -1 not allowed");
            }
            return Integer.compare(a, b);
        };
        ConcurrentNavigableMapNullSafe<Integer, Integer> map = new ConcurrentNavigableMapNullSafe<>(npeOnMinusOne);
        map.put(-2, -2);
        map.put(0, 0);
        map.put(1, 1);
        assertThrows(NullPointerException.class, () -> map.higherKey(-1), "higherKey(-1) must propagate NullPointerException from comparator");
    }
}
