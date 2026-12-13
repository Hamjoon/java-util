package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.function.BiFunction;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_pollLastEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        map = null;
    }

    /* --------------------------------------------------------------------- */
    private static void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, Object newMap) throws Exception {
        Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        f.set(target, newMap);
    }

    @Test
    void pollLastEntry_ReturnsHighestKeyEntry_AndRemovesIt() {
        // given
        map.put("a", 1);
        map.put("b", 2);
        // highest key in natural order
        map.put("c", 3);
        // when
        Map.Entry<String, Integer> last = map.pollLastEntry();
        // then
        assertNotNull(last, "pollLastEntry should return the last entry");
        assertEquals("c", last.getKey(), "The key of the last entry should be the highest key");
        assertEquals(3, last.getValue(), "The value of the last entry should match the inserted value");
        assertFalse(map.containsKey("c"), "The entry should have been removed from the map");
        assertEquals(2, map.size(), "Map size should decrease by one");
    }

    @Test
    void pollLastEntry_ConsidersNullKeyAsLast_InAscendingView() {
        // given
        map.put("x", 10);
        // null key is considered last in the ascending view
        map.put(null, 99);
        map.put("y", 20);
        // when
        Map.Entry<String, Integer> last = map.pollLastEntry();
        // then
        assertNotNull(last, "pollLastEntry should return an entry when map contains a null key");
        assertNull(last.getKey(), "The last entry should be the one with a null key");
        assertEquals(99, last.getValue(), "Value associated with the null key should be returned");
        assertFalse(map.containsKey(null), "Null key entry should be removed");
        assertEquals(2, map.size(), "Map size should reflect removal of the null-key entry");
    }

    @Test
    void pollLastEntry_ReturnsNull_WhenMapIsEmpty() {
        // given: an empty map (already created in @BeforeEach)
        // when
        Map.Entry<String, Integer> last = map.pollLastEntry();
        // then
        assertNull(last, "pollLastEntry should return null for an empty map");
        assertEquals(0, map.size(), "Map should remain empty");
    }

    @Test
    void pollLastEntry_RemovesEntriesInCorrectOrder_WithMixedKeys() {
        // given
        map.put("a", 1);
        map.put(null, 100);
        map.put("b", 2);
        map.put("c", 3);
        // when & then: first poll should return null key (last in ascending order)
        Map.Entry<String, Integer> firstPoll = map.pollLastEntry();
        assertNotNull(firstPoll);
        assertNull(firstPoll.getKey());
        assertEquals(100, firstPoll.getValue());
        // next poll should return "c"
        Map.Entry<String, Integer> secondPoll = map.pollLastEntry();
        assertNotNull(secondPoll);
        assertEquals("c", secondPoll.getKey());
        assertEquals(3, secondPoll.getValue());
        // verify remaining keys
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
        assertFalse(map.containsKey("c"));
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size());
    }

    @Test
    void pollLastEntry_EmptyMap_ReturnsNull() {
        // map is already empty
        assertNull(map.pollLastEntry(), "Empty map must return null");
        assertEquals(0, map.size(), "Size must stay zero");
    }

    @Test
    void pollLastEntry_SingleEntry_ReturnsAndRemovesIt() {
        map.put("alpha", 1);
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        assertNotNull(entry);
        assertEquals("alpha", entry.getKey());
        assertEquals(1, entry.getValue());
        assertEquals(0, map.size(), "Map should be empty after removal");
    }

    @Test
    void pollLastEntry_MultipleEntries_NaturalOrdering() {
        map.put("alpha", 1);
        map.put("mid", 13);
        map.put("zeta", 26);
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        assertNotNull(entry);
        assertEquals("zeta", entry.getKey());
        assertEquals(26, entry.getValue());
        assertEquals(2, map.size());
        assertFalse(map.containsKey("zeta"));
    }

    @Test
    void pollLastEntry_MultipleEntries_CustomComparator_ReverseOrder() throws Exception {
        // Comparator that reverses natural order
        Comparator<String> reverse = Comparator.reverseOrder();
        // Use reflection to inject a ConcurrentSkipListMap with the custom comparator
        ConcurrentNavigableMapNullSafe<String, Integer> revMap = new ConcurrentNavigableMapNullSafe<>();
        setInternalMap(revMap, new ConcurrentSkipListMap<>(reverse));
        revMap.put("alpha", 1);
        revMap.put("mid", 13);
        revMap.put("zeta", 26);
        Map.Entry<String, Integer> entry = revMap.pollLastEntry();
        // In reverse order the "last" entry is the smallest natural key: "alpha"
        assertNotNull(entry);
        assertEquals("alpha", entry.getKey());
        assertEquals(1, entry.getValue());
        assertEquals(2, revMap.size());
    }

    @Test
    void pollLastEntry_NullValueHandling() {
        map.put("beta", null);
        map.put("gamma", 3);
        // First poll should get "gamma" (highest key)
        Map.Entry<String, Integer> first = map.pollLastEntry();
        assertNotNull(first);
        assertEquals("gamma", first.getKey());
        assertEquals(3, first.getValue());
        // Second poll should now return the entry with a null value
        Map.Entry<String, Integer> second = map.pollLastEntry();
        assertNotNull(second);
        assertEquals("beta", second.getKey());
        assertNull(second.getValue());
        assertEquals(0, map.size());
    }

    @Test
    void pollLastEntry_NullKeyOnly() {
        map.put(null, 42);
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        assertNotNull(entry);
        assertNull(entry.getKey());
        assertEquals(42, entry.getValue());
        assertEquals(0, map.size());
    }

    @Test
    void pollLastEntry_NullKeyWithOtherKeys_LastIsHighestNonNull() {
        map.put(null, 0);
        map.put("a", 1);
        map.put("m", 13);
        map.put("z", 26);
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        assertNotNull(entry);
        assertEquals("z", entry.getKey());
        assertEquals(26, entry.getValue());
        // null key should still be present
        assertTrue(map.containsKey(null));
        assertEquals(3, map.size());
    }

    @Test
    void pollLastEntry_CustomComparator_NullsLast() throws Exception {
        Comparator<String> nullsLast = Comparator.nullsLast(Comparator.naturalOrder());
        ConcurrentNavigableMapNullSafe<String, Integer> cmpMap = new ConcurrentNavigableMapNullSafe<>();
        setInternalMap(cmpMap, new ConcurrentSkipListMap<>(nullsLast));
        cmpMap.put("a", 1);
        cmpMap.put("b", 2);
        cmpMap.put(null, 99);
        Map.Entry<String, Integer> entry = cmpMap.pollLastEntry();
        assertNotNull(entry);
        assertNull(entry.getKey());
        assertEquals(99, entry.getValue());
        assertEquals(2, cmpMap.size());
    }

    @Test
    void pollLastEntry_IntegerKeys_NaturalOrdering() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(10, "ten");
        intMap.put(55, "fifty‑five");
        intMap.put(99, "ninety‑nine");
        Map.Entry<Integer, String> entry = intMap.pollLastEntry();
        assertNotNull(entry);
        assertEquals(99, entry.getKey());
        assertEquals("ninety‑nine", entry.getValue());
        assertEquals(2, intMap.size());
    }

    @Test
    void pollLastEntry_RepeatedCallsUntilEmpty() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        Map.Entry<String, Integer> e1 = map.pollLastEntry();
        assertEquals("c", e1.getKey());
        assertEquals(3, e1.getValue());
        Map.Entry<String, Integer> e2 = map.pollLastEntry();
        assertEquals("b", e2.getKey());
        assertEquals(2, e2.getValue());
        Map.Entry<String, Integer> e3 = map.pollLastEntry();
        assertEquals("a", e3.getKey());
        assertEquals(1, e3.getValue());
        assertNull(map.pollLastEntry(), "Map should be empty now");
        assertEquals(0, map.size());
    }

    @Test
    void pollLastEntry_InternalMapIsNull_ThrowsNPE() throws Exception {
        ConcurrentNavigableMapNullSafe<String, Integer> broken = new ConcurrentNavigableMapNullSafe<>();
        // Force internalMap to null via reflection
        setInternalMap(broken, null);
        assertThrows(NullPointerException.class, broken::pollLastEntry, "Calling pollLastEntry when internalMap is null must throw NPE");
    }

    @Test
    void pollLastEntry_InternalMapWrongType_ThrowsClassCastException() throws Exception {
        ConcurrentNavigableMapNullSafe<String, Integer> broken = new ConcurrentNavigableMapNullSafe<>();
        // Inject a plain HashMap (wrong type)
        setInternalMap(broken, new ConcurrentHashMap<>());
        assertThrows(ClassCastException.class, broken::pollLastEntry, "Calling pollLastEntry with a non‑ConcurrentSkipListMap internalMap must throw CCE");
    }

    @Test
    void pollLastEntry_ComparatorThrowsRuntimeException() throws Exception {
        Comparator<String> exploding = (o1, o2) -> {
            if ("badKey".equals(o1) || "badKey".equals(o2)) {
                throw new IllegalArgumentException("bad key encountered");
            }
            return o1.compareTo(o2);
        };
        ConcurrentNavigableMapNullSafe<String, Integer> cmpMap = new ConcurrentNavigableMapNullSafe<>();
        setInternalMap(cmpMap, new ConcurrentSkipListMap<>(exploding));
        cmpMap.put("good", 1);
        cmpMap.put("badKey", 2);
        // The internal map will need to compare the two keys to determine the last entry,
        // which triggers the IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, cmpMap::pollLastEntry, "Comparator exception should propagate as IllegalArgumentException");
    }

    @Test
    void pollLastEntry_WrapEntryCastFailure_ThrowsClassCastException() throws Exception {
        // Create a map whose generic type is String, but underlying map stores Integer keys.
        ConcurrentNavigableMapNullSafe<String, Integer> mismatched = new ConcurrentNavigableMapNullSafe<>();
        ConcurrentSkipListMap<Object, Object> rawMap = new ConcurrentSkipListMap<>();
        // Integer key, Integer value
        rawMap.put(123, 456);
        setInternalMap(mismatched, rawMap);
        // pollLastEntry will retrieve the raw entry and attempt to cast the key to String,
        // resulting in a ClassCastException.
        assertThrows(ClassCastException.class, mismatched::pollLastEntry, "wrapEntry should throw CCE when underlying key type mismatches generic type");
    }
}
