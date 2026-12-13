package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentSkipListMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_floorKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    private static Stream<Arguments> floorKeyFunctionalityProvider() {
        // 1. Empty map, query null → null
        ConcurrentNavigableMapNullSafe<Integer, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        // 2. Map [1,2,3], query 2 → 2
        ConcurrentNavigableMapNullSafe<Integer, Integer> map123 = new ConcurrentNavigableMapNullSafe<>();
        map123.put(1, 10);
        map123.put(2, 20);
        map123.put(3, 30);
        // 3. Map [1,3,5], query 4 → 3
        ConcurrentNavigableMapNullSafe<Integer, Integer> map135 = new ConcurrentNavigableMapNullSafe<>();
        map135.put(1, 10);
        map135.put(3, 30);
        map135.put(5, 50);
        // 4. Map with only a null key, query null → null
        ConcurrentNavigableMapNullSafe<Integer, Integer> nullOnlyMap = new ConcurrentNavigableMapNullSafe<>();
        nullOnlyMap.put(null, 99);
        // 5. Map [null,1], query 1 → 1
        ConcurrentNavigableMapNullSafe<Integer, Integer> nullAndOne = new ConcurrentNavigableMapNullSafe<>();
        nullAndOne.put(null, 99);
        nullAndOne.put(1, 10);
        // 6. Map [null,2], query 0 → null (null is considered the greatest key, thus also the floor of any lower key)
        ConcurrentNavigableMapNullSafe<Integer, Integer> nullAndTwo = new ConcurrentNavigableMapNullSafe<>();
        nullAndTwo.put(null, 99);
        nullAndTwo.put(2, 20);
        return Stream.of(Arguments.of(emptyMap, null, null, "When the map is empty, floorKey(null) should return null (no entries present)."), Arguments.of(map123, 2, 2, "Map contains keys [1,2,3]; floorKey(2) should return the exact matching key 2."), Arguments.of(map135, 4, 3, "Map contains keys [1,3,5]; floorKey(4) should return the greatest key less than or equal to 4, which is 3."), Arguments.of(nullOnlyMap, null, null, "Map contains a null key (masked internally). floorKey(null) should return the null key, which is unmasked to null."), Arguments.of(nullAndOne, 1, 1, "Map contains keys [null,1]; floorKey(1) should return 1, confirming that the presence of a masked null key does not affect normal key lookup."), Arguments.of(nullAndTwo, 0, null, "Map contains keys [null,2]; floorKey(0) should return the null key (the lowest key), which is unmasked to null."));
    }

    private static Stream<Arguments> floorKeyWithoutNullProvider() {
        ConcurrentNavigableMapNullSafe<Integer, Integer> map246 = new ConcurrentNavigableMapNullSafe<>();
        map246.put(2, 20);
        map246.put(4, 40);
        map246.put(6, 60);
        return Stream.of(Arguments.of(map246, 1, null, "Map contains keys [2,4,6]; floorKey(1) is lower than the smallest key, so it should return null."), Arguments.of(map246, 7, 6, "Map contains keys [2,4,6]; floorKey(7) is greater than the greatest key, so it should return the highest key 6."), Arguments.of(map246, 5, 4, "Map contains keys [2,4,6]; floorKey(5) falls between 4 and 6, therefore the greatest key ≤5 is 4."), Arguments.of(map246, 4, 4, "Map contains keys [2,4,6]; floorKey(4) matches an existing key, so it should return 4."));
    }

    private static Stream<Arguments> floorKeyWithNullPresentProvider() {
        ConcurrentNavigableMapNullSafe<Integer, Integer> mapWithNull = new ConcurrentNavigableMapNullSafe<>();
        mapWithNull.put(null, 99);
        mapWithNull.put(5, 50);
        mapWithNull.put(10, 100);
        return Stream.of(Arguments.of(mapWithNull, 3, null, "Map contains keys [null,5,10]; 3 is greater than the masked null key but less than the next real key (5), so floorKey(3) should return the null key (unmasked to null)."), Arguments.of(mapWithNull, 8, 5, "Map contains keys [null,5,10]; floorKey(8) should return the greatest key ≤8, which is 5."), Arguments.of(mapWithNull, 11, 10, "Map contains keys [null,5,10]; floorKey(11) exceeds all non‑null keys, so it should return the highest real key 10."));
    }

    private static Stream<Arguments> floorKeyDescendingComparatorProvider() {
        Comparator<Integer> descending = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, Integer> descendingMap = new ConcurrentNavigableMapNullSafe<>(descending);
        descendingMap.put(1, 10);
        descendingMap.put(3, 30);
        descendingMap.put(5, 50);
        return Stream.of(Arguments.of(descendingMap, 2, 3, "Map uses a descending Comparator and contains keys [1,3,5]; in descending order the floor of 2 is 3."), Arguments.of(descendingMap, 0, 1, "With the same descending map, floorKey(0) should return 1, the smallest natural key, because it is the greatest key ≤0 according to the reversed ordering."), Arguments.of(descendingMap, 6, null, "For the descending map, floorKey(6) has no key ≤6 in the reversed order, so it should return null."));
    }

    @Test
    void floorKey_normalKeys() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // Exact match
        assertEquals("b", map.floorKey("b"));
        // Between existing keys
        // "bb" > "b" but < "c"
        assertEquals("b", map.floorKey("bb"));
        // Lowest key
        assertEquals("a", map.floorKey("a"));
        // Below the smallest key – should be null
        assertNull(map.floorKey("0"));
    }

    @Test
    void floorKey_withNullKeyPresent() {
        map.put("a", 1);
        map.put("b", 2);
        // null is considered the greatest key
        map.put(null, 99);
        // Null key present – floorKey(null) should return null itself
        assertNull(map.floorKey(null));
        // Non‑null key – null should never be returned because it is after all normal keys
        // "z" > "b", null is after "z" so floor is "b"
        assertEquals("b", map.floorKey("z"));
        // Existing key lower than null
        assertEquals("a", map.floorKey("a"));
    }

    @Test
    void floorKey_withoutNullKey() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // No null key stored
        // floorKey(null) should return the greatest existing key because null is the logical maximum
        assertEquals("c", map.floorKey(null));
        // Normal behaviour unchanged
        assertEquals("b", map.floorKey("bb"));
    }

    @Test
    void floorKey_withCustomComparator() {
        // Comparator that orders strings in reverse (z…a).  Null is still treated as the greatest.
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        reverseMap.put("c", 3);
        // No null key yet
        // In reverse order, "b" > "a". floorKey should give the greatest key <= argument in reverse order.
        // exact match
        assertEquals("b", reverseMap.floorKey("b"));
        // "bb" (between "c" and "b") → floor is "c"
        assertEquals("c", reverseMap.floorKey("bb"));
        // Null key absent – floorKey(null) should return the greatest key according to reverse order,
        // i.e., the smallest natural key ("a").
        assertEquals("a", reverseMap.floorKey(null));
        // Add null key and verify it is still considered the greatest.
        reverseMap.put(null, 99);
        assertNull(reverseMap.floorKey(null));
        // For any non‑null argument, null is after it, so floorKey should never return null.
        assertEquals("c", reverseMap.floorKey("bb"));
    }

    /**
     * Group: floorKey functionality – covers empty map, exact matches,
     * floor with gaps, and interactions with a present null key.
     */
    @ParameterizedTest(name = "{3}")
    @MethodSource("floorKeyFunctionalityProvider")
    void floorKey_functionality(ConcurrentNavigableMapNullSafe<Integer, Integer> testMap, Integer queryKey, Integer expectedResult, String description) {
        assertEquals(expectedResult, testMap.floorKey(queryKey), description);
    }

    /**
     * Group: floorKey with custom descending comparator – uses {@code Comparator.reverseOrder()}
     * which orders keys in descending natural order.
     */
    @ParameterizedTest(name = "{3}")
    @MethodSource("floorKeyDescendingComparatorProvider")
    void floorKey_withDescendingComparator(ConcurrentNavigableMapNullSafe<Integer, Integer> testMap, Integer queryKey, Integer expectedResult, String description) {
        assertEquals(expectedResult, testMap.floorKey(queryKey), description);
    }

    /**
     * Group: floorKey_invalidKeyType – ensures that a {@link ClassCastException}
     * propagates when the supplied key type does not match the map's generic type.
     */
    @Test
    void floorKey_invalidKeyType() {
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, 10);
        intMap.put(2, 20);
        // The map expects Integer keys; passing a String should cause a ClassCastException.
        assertThrows(ClassCastException.class, () -> intMap.floorKey((Integer) (Object) "stringKey"));
    }
}
