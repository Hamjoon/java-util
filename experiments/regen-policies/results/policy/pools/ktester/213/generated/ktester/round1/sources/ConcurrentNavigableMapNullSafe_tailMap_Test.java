package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentNavigableMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_tailMap_Test {

    /**
     * The map under test – a fresh instance for each test method.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a map with a known ordering and a null key (treated as the greatest key).
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null key is treated as the greatest key.
        map.put(null, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help the GC; not strictly required.
        map.clear();
    }

    /**
     * Asserts that the supplied map contains exactly the expected keys (in any order).
     */
    private static void assertContainsKeys(ConcurrentNavigableMap<String, Integer> actual, List<String> expected) {
        assertEquals(expected.size(), actual.size(), "Unexpected size – expected keys: " + expected + ", actual keys: " + actual.keySet());
        for (String k : expected) {
            assertTrue(actual.containsKey(k), "Expected key missing: " + k);
        }
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// fromKey = "b", inclusive = true → ["b","c",null]
        Arguments.of("b", true, Arrays.asList("b", "c", null)), // fromKey = "b", inclusive = false → ["c",null]
        Arguments.of("b", false, Arrays.asList("c", null)), // fromKey = "x" (greater than any key) → empty
        Arguments.of("x", true, Collections.emptyList()), // fromKey = null, inclusive = true → only the null entry
        Arguments.of(null, true, Collections.singletonList(null)), // fromKey = null, inclusive = false → empty (nothing after the greatest key)
        Arguments.of(null, false, Collections.emptyList()));
    }

    private static Stream<Arguments> boundaryAndEmptyProvider() {
        return Stream.of(// fromKey lower than smallest key → full map
        Arguments.of("0", true, Arrays.asList("a", "b", "c", null)), Arguments.of("0", false, Arrays.asList("a", "b", "c", null)), // empty underlying map → always empty
        Arguments.of("any", true, Collections.emptyList()), // map with explicit null key, inclusive true → whole map (null is lowest in this test's view)
        Arguments.of(null, true, Arrays.asList(null, "a", "b", "c")), // map with explicit null key, inclusive false → whole map
        Arguments.of(null, false, Arrays.asList(null, "a", "b", "c")));
    }

    @Test
    void tailMap_InclusiveTrue_ReturnsFromKeyAndHigher() {
        // fromKey = "b", inclusive = true → should contain "b", "c", null
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
        assertEquals(3, tail.size(), "Tail map should contain three entries");
        assertTrue(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertTrue(tail.containsKey(null));
        assertEquals(2, tail.get("b"));
        assertEquals(3, tail.get("c"));
        assertEquals(100, tail.get(null));
    }

    @Test
    void tailMap_InclusiveFalse_ReturnsHigherThanKey() {
        // fromKey = "b", inclusive = false → should contain "c", null
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", false);
        assertEquals(2, tail.size(), "Tail map should contain two entries");
        assertFalse(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertTrue(tail.containsKey(null));
        assertEquals(3, tail.get("c"));
        assertEquals(100, tail.get(null));
    }

    @Test
    void tailMap_FromNullKey_InclusiveTrue_ReturnsOnlyNullKey() {
        // Null is the greatest key, inclusive true → only the null entry.
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, true);
        assertEquals(1, tail.size(), "Tail map from null (inclusive) should contain only the null key");
        assertTrue(tail.containsKey(null));
        assertEquals(100, tail.get(null));
    }

    @Test
    void tailMap_FromNullKey_InclusiveFalse_ReturnsEmptyMap() {
        // Null is the greatest key, inclusive false → nothing after null.
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, false);
        assertTrue(tail.isEmpty(), "Tail map from null (exclusive) should be empty");
    }

    @Test
    void tailMap_ReturnedMapIsLiveView_ModificationsReflectInOriginal() {
        // Obtain a tail view and modify it.
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
        // Add a new entry via the view.
        tail.put("d", 4);
        // The original map must now contain the new entry.
        assertEquals(4, map.get("d"));
        // Remove an entry via the view.
        tail.remove("c");
        assertNull(map.get("c"));
        // Verify size consistency.
        assertEquals(map.size(), tail.size());
    }

    @Test
    void tailMap_NullKeyWhenMapDoesNotContainNull_ReturnsEmptyOrFullBasedOnInclusive() {
        // Build a map without a null key.
        map.clear();
        map.put("x", 10);
        map.put("y", 20);
        // fromKey = null, inclusive = true → only null key would be returned, but none exists.
        ConcurrentNavigableMap<String, Integer> tailInclusive = map.tailMap(null, true);
        assertTrue(tailInclusive.isEmpty(), "Tail map inclusive of null should be empty when null key absent");
        // fromKey = null, inclusive = false → also empty.
        ConcurrentNavigableMap<String, Integer> tailExclusive = map.tailMap(null, false);
        assertTrue(tailExclusive.isEmpty(), "Tail map exclusive of null should be empty when null key absent");
    }

    @ParameterizedTest(name = "tailMap({0}, {1}) should contain keys {2}")
    @MethodSource("basicFunctionalityProvider")
    void tailMap_BasicFunctionality(String fromKey, boolean inclusive, List<String> expectedKeys) {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(fromKey, inclusive);
        assertContainsKeys(tail, expectedKeys);
    }

    @ParameterizedTest(name = "boundary case tailMap({0}, {1})")
    @MethodSource("boundaryAndEmptyProvider")
    void tailMap_BoundaryAndEmptyScenarios(String fromKey, boolean inclusive, List<String> expectedKeys) {
        // For the “empty map” case we need a fresh empty map.
        if ("any".equals(fromKey)) {
            // make it empty
            map.clear();
        }
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(fromKey, inclusive);
        assertContainsKeys(tail, expectedKeys);
    }

//     @Test
//     void tailMap_WithReverseOrderComparator_InclusiveTrue() {
//         // Build a map that uses a reverse‑order comparator.
//         Comparator<String> reverse = Comparator.reverseOrder();
//         ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<String, Integer>(new ConcurrentSkipListMap<String, Integer>(reverse), reverse);
//         reverseMap.put("a", 1);
//         reverseMap.put("b", 2);
//         reverseMap.put("c", 3);
//         // null is still considered the greatest key (last in natural order)
//         reverseMap.put(null, 100);
//         // In reverse order, "c" is the *lowest* key, so tailMap("c", true) should return ["c","b","a"]
//         ConcurrentNavigableMap<String, Integer> tail = reverseMap.tailMap("c", true);
//         List<String> expected = Arrays.asList("c", "b", "a");
//         assertContainsKeys(tail, expected);
//     }

//     @Test
//     void tailMap_WithReverseOrderComparator_InclusiveFalse() {
//         Comparator<String> reverse = Comparator.reverseOrder();
//         ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<String, Integer>(new ConcurrentSkipListMap<String, Integer>(reverse), reverse);
//         reverseMap.put("a", 1);
//         reverseMap.put("b", 2);
//         reverseMap.put("c", 3);
//         reverseMap.put(null, 100);
//         // exclusive should start *after* "c", i.e. at the next lower key ("b")
//         ConcurrentNavigableMap<String, Integer> tail = reverseMap.tailMap("c", false);
//         List<String> expected = Arrays.asList("b", "a");
//         assertContainsKeys(tail, expected);
//     }

    @Test
    void tailMap_ChangesInOriginalAreVisibleInView() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
        // remove directly from original
        map.remove("c");
        assertFalse(tail.containsKey("c"), "View must reflect removal from the backing map");
    }

    @Test
    void tailMap_ReturnedMapPreservesWrapperType() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
        assertTrue(tail instanceof ConcurrentNavigableMapNullSafe, "tailMap should return a ConcurrentNavigableMapNullSafe instance");
    }

    @Test
    void tailMap_InternalMapIsNull_ThrowsNullPointerException() throws Exception {
        // Create a fresh map and then null‑out its internalMap via reflection.
        ConcurrentNavigableMapNullSafe<String, Integer> faultyMap = new ConcurrentNavigableMapNullSafe<>();
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        // simulate corrupted state
        internalMapField.set(faultyMap, null);
        assertThrows(NullPointerException.class, () -> faultyMap.tailMap("a", true), "When internalMap is null, tailMap should throw NPE");
    }

//     @Test
//     void tailMap_ComparatorRejectsNull_ThrowsNullPointerException() throws Exception {
//         // Use a comparator that simply calls compareTo on the first argument – this will NPE for null.
//         Comparator<String> natural = Comparator.naturalOrder();
//         ConcurrentNavigableMapNullSafe<String, Integer> nsMap = new ConcurrentNavigableMapNullSafe<String, Integer>(new ConcurrentSkipListMap<String, Integer>(natural), natural);
//         nsMap.put("a", 1);
//         nsMap.put("b", 2);
//         // No null key is added – we are testing the NPE thrown by the comparator when it receives the sentinel.
//         assertThrows(NullPointerException.class, () -> nsMap.tailMap(null, true), "Comparator that does not accept null should cause NPE");
//     }

//     @Test
//     void tailMap_ComparatorCastsToString_ThrowsClassCastException() throws Exception {
//         // Comparator that blindly casts keys to String – the sentinel (Object) will break it.
//         Comparator<String> unsafe = (s1, s2) -> ((String) s1).compareTo((String) s2);
//         ConcurrentNavigableMapNullSafe<String, Integer> unsafeMap = new ConcurrentNavigableMapNullSafe<String, Integer>(new ConcurrentSkipListMap<String, Integer>(unsafe), unsafe);
//         unsafeMap.put("a", 1);
//         unsafeMap.put("b", 2);
//         // The sentinel for null is not a String → ClassCastException.
//         assertThrows(ClassCastException.class, () -> unsafeMap.tailMap(null, true), "Comparator that casts to String should throw CCE when encountering the null sentinel");
//     }

    @Test
    void tailMap_IncompatibleKeyType_ThrowsClassCastException() {
        // Use a raw map to bypass compile‑time generic checks.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe rawMap = new ConcurrentNavigableMapNullSafe();
        rawMap.put("a", 1);
        rawMap.put("b", 2);
        // Supplying an Integer where String keys are stored triggers ClassCastException inside the underlying SkipListMap.
        assertThrows(ClassCastException.class, () -> rawMap.tailMap(123, true), "Providing a key of an incompatible type must result in ClassCastException");
    }
}