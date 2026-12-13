package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_keySet_Test {

    private TestMap map;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure map is cleared between tests.
        map.clear();
    }

    private static Stream<Arguments> typeMismatchArguments() {
        return Stream.of(// Integer vs String
        Arguments.of(123), // Date vs String
        Arguments.of(new Date()));
    }

    @Test
    void keySetReflectsSizeIncludingNullKey() {
        map.put(null, "nullValue");
        map.put("a", "valueA");
        Set<String> ks = map.keySet();
        assertEquals(2, ks.size(), "keySet size should reflect both entries");
    }

    @Test
    void iteratorReturnsUnmaskedKeysIncludingNull() {
        map.put(null, "nullValue");
        map.put("a", "valueA");
        map.put("b", "valueB");
        Set<String> ks = map.keySet();
        List<String> collected = new ArrayList<>();
        for (String k : ks) {
            collected.add(k);
        }
        assertTrue(collected.contains(null), "Iterator should yield the null key");
        assertTrue(collected.containsAll(Arrays.asList("a", "b")), "Iterator should yield all non‑null keys");
        assertEquals(3, collected.size(), "Iterator should return exactly three keys");
    }

    @Test
    void containsHandlesNullAndNonNullKeys() {
        map.put(null, "nullValue");
        map.put("x", "valueX");
        Set<String> ks = map.keySet();
        assertTrue(ks.contains(null), "keySet should contain the null key");
        assertTrue(ks.contains("x"), "keySet should contain the key \"x\"");
        assertFalse(ks.contains("y"), "keySet should not contain an absent key");
    }

    @Test
    void removeViaKeySetWorksForNullAndNonNull() {
        map.put(null, "nullValue");
        map.put("k1", "v1");
        map.put("k2", "v2");
        Set<String> ks = map.keySet();
        assertTrue(ks.remove(null), "Removing null key via keySet should succeed");
        assertFalse(map.containsKey(null), "Map should no longer contain the null key");
        assertTrue(ks.remove("k1"), "Removing existing key via keySet should succeed");
        assertFalse(map.containsKey("k1"), "Map should no longer contain \"k1\"");
        assertFalse(ks.remove("nonexistent"), "Removing a missing key should return false");
    }

    @Test
    void clearViaKeySetEmptiesMap() {
        map.put(null, "nullValue");
        map.put("a", "valueA");
        Set<String> ks = map.keySet();
        ks.clear();
        assertTrue(map.isEmpty(), "Map should be empty after keySet.clear()");
        assertEquals(0, ks.size(), "keySet size should be zero after clear");
    }

    @Test
    void iteratorRemoveUpdatesUnderlyingMap() {
        map.put(null, "nullValue");
        map.put("c1", "v1");
        map.put("c2", "v2");
        Iterator<String> it = map.keySet().iterator();
        while (it.hasNext()) {
            String key = it.next();
            if (Objects.equals(key, "c1")) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("c1"), "Iterator.remove should have removed \"c1\"");
        assertTrue(map.containsKey(null), "Other entries must remain untouched");
        assertTrue(map.containsKey("c2"));
        assertEquals(2, map.size(), "Map size should reflect the removal");
    }

    @Test
    @DisplayName("keySet iterator returns all expected keys (order‑independent)")
    void keySetIteratorReturnsAllKeys() {
        // Populate map with three entries, including a null key.
        map.put("a", "1");
        map.put("b", "2");
        map.put(null, "3");
        // Collect iterator output.
        List<String> iterated = new ArrayList<>();
        for (String k : map.keySet()) {
            iterated.add(k);
        }
        // Verify that exactly the expected keys are present.
        assertEquals(3, iterated.size(), "Iterator should return three elements");
        assertTrue(iterated.containsAll(Arrays.asList("a", "b", null)), "Iterator must contain 'a', 'b' and null (order not required)");
    }

    @Test
    @DisplayName("Iterator.hasNext() returns false after all elements are consumed")
    void iteratorHasNextAfterExhaustion() {
        map.put("x", "10");
        map.put("y", "20");
        Iterator<String> it = map.keySet().iterator();
        // Exhaust the iterator.
        while (it.hasNext()) {
            it.next();
        }
        // Now hasNext must be false.
        assertFalse(it.hasNext(), "hasNext() should be false after iterator is exhausted");
    }

    @Test
    @DisplayName("keySet().size() reflects correct size for empty and populated maps")
    void keySetSizeVariations() {
        // Empty map
        assertEquals(0, map.keySet().size(), "Empty map should report size 0");
        // Populate with two entries
        map.put("x", "10");
        map.put("y", "20");
        assertEquals(2, map.keySet().size(), "Map with two entries should report size 2");
    }

    @Test
    @DisplayName("keySet().contains works for present, absent and null keys")
    void keySetContainsVariousScenarios() {
        map.put("a", "1");
        map.put(null, "nullVal");
        Set<String> ks = map.keySet();
        assertTrue(ks.contains("a"), "Should contain existing key 'a'");
        assertFalse(ks.contains("z"), "Should not contain absent key 'z'");
        assertTrue(ks.contains(null), "Should contain null key when present");
    }

    @Test
    @DisplayName("keySet().remove returns correct boolean and updates map")
    void keySetRemoveScenarios() {
        map.put("a", "1");
        map.put("b", "2");
        map.put(null, "nullVal");
        Set<String> ks = map.keySet();
        // Remove existing non‑null key
        assertTrue(ks.remove("b"), "Removing existing key should return true");
        assertFalse(map.containsKey("b"), "Map must no longer contain removed key");
        // Attempt to remove non‑existent key
        assertFalse(ks.remove("c"), "Removing missing key should return false");
        assertEquals(2, map.size(), "Map size should stay unchanged after failed remove");
        // Remove null key
        assertTrue(ks.remove(null), "Removing null key should return true");
        assertFalse(map.containsKey(null), "Null key must be removed from map");
    }

    @Test
    @DisplayName("keySet view updates when underlying map is modified after obtaining the view")
    void keySetViewReflectsMapModifications() {
        Set<String> ks = map.keySet();
        assertEquals(0, ks.size(), "Initially empty view should report size 0");
        map.put("newKey", "100");
        assertEquals(1, ks.size(), "View should reflect newly added entry");
        assertTrue(ks.contains("newKey"), "View should contain the newly added key");
    }

    @ParameterizedTest(name = "{index} => argument={0}")
    @MethodSource("typeMismatchArguments")
    @DisplayName("keySet().contains throws ClassCastException on type mismatch")
    void keySetContainsTypeMismatch(Object badKey) {
        map.put("valid", "1");
        Set<String> ks = map.keySet();
        assertThrows(ClassCastException.class, () -> ks.contains(badKey), "contains() should throw ClassCastException when argument type is incompatible");
    }

    @ParameterizedTest(name = "{index} => argument={0}")
    @MethodSource("typeMismatchArguments")
    @DisplayName("keySet().remove throws ClassCastException on type mismatch")
    void keySetRemoveTypeMismatch(Object badKey) {
        map.put("valid", "1");
        Set<String> ks = map.keySet();
        assertThrows(ClassCastException.class, () -> ks.remove(badKey), "remove() should throw ClassCastException when argument type is incompatible");
    }

    @Test
    @DisplayName("Iterator.next() on empty map throws NoSuchElementException")
    void iteratorNextOnEmptyMapThrows() {
        Iterator<String> it = map.keySet().iterator();
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    @Test
    @DisplayName("Iterator.next() throws NoSuchElementException after all elements consumed")
    void iteratorNextAfterExhaustionThrows() {
        map.put("only", "value");
        Iterator<String> it = map.keySet().iterator();
        // Consume the single element.
        assertTrue(it.hasNext());
        it.next();
        // Now iterator is exhausted.
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after exhaustion must throw NoSuchElementException");
    }

    @Test
    @DisplayName("Iterator.remove() before next() throws IllegalStateException")
    void iteratorRemoveBeforeNextThrows() {
        map.put("a", "1");
        Iterator<String> it = map.keySet().iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    @Test
    @DisplayName("Iterator.remove() called twice consecutively throws IllegalStateException")
    void iteratorRemoveTwiceThrows() {
        map.put("a", "1");
        map.put("b", "2");
        Iterator<String> it = map.keySet().iterator();
        // First element removal – valid.
        assertTrue(it.hasNext());
        it.next();
        it.remove();
        // Second remove without an intervening next().
        assertThrows(IllegalStateException.class, it::remove, "Second consecutive remove() must throw IllegalStateException");
    }
}
