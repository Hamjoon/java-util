package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class CompactMap_keySet_Test {

    /**
     * The map under test – a {@code CompactMap} with a tiny {@code compactSize}.
     */
    private CompactMap<String, Integer> map;

    /**
     * A simple collection used by {@code retainAll}/{@code removeAll} tests.
     */
    private Collection<String> someKeys;

    @BeforeEach
    void setupBeforeEach() {
        // Create a CompactMap that uses a LinkedHashMap as its backing map.
        map = new CompactMap<String, Integer>() {

            @Override
            protected String getSingleValueKey() {
                // Not relevant for these tests – any non‑null value works.
                return "value";
            }

            @Override
            protected int compactSize() {
                // Force the map to stay in the compact array state for up to 3 entries.
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                // Use insertion order for deterministic iteration order.
                return new LinkedHashMap<>();
            }
        };
        // Populate the map with a few entries.
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        // Collection used in retainAll / removeAll tests.
        someKeys = new ArrayList<>(Arrays.asList("alpha", "delta"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the map to help the GC and to guarantee isolation.
        if (map != null) {
            map.clear();
        }
        map = null;
        someKeys = null;
    }

    static Stream<Arguments> sizeAfterClearProvider() {
        return Stream.of(Arguments.of(false, 3), Arguments.of(true, 0));
    }

    static Stream<Arguments> containsProvider() {
        return Stream.of(Arguments.of("alpha", true), Arguments.of("omega", false), Arguments.of(null, false));
    }

    static Stream<Arguments> removeProvider() {
        return Stream.of(Arguments.of("beta", true), // not present after previous test? reset by @BeforeEach
        Arguments.of("gamma", false), Arguments.of(null, false));
    }

    static Stream<Arguments> removeAllProvider() {
        return Stream.of(Arguments.of(Arrays.asList("alpha", "delta"), true), Arguments.of(Collections.emptyList(), false), Arguments.of(Arrays.asList("theta", "lambda"), false));
    }

    static Stream<Arguments> retainAllProvider() {
        return Stream.of(Arguments.of(Arrays.asList("alpha", "beta"), true), Arguments.of(Arrays.asList("alpha", "beta", "gamma"), false), Arguments.of(Collections.emptyList(), true));
    }

    @Test
    void keySetSizeReflectsMapSize() {
        Set<String> ks = map.keySet();
        assertEquals(3, ks.size(), "keySet size must match map size");
        assertFalse(ks.isEmpty(), "keySet should not be empty");
    }

    @Test
    void keySetContainsWorks() {
        Set<String> ks = map.keySet();
        assertTrue(ks.contains("beta"));
        assertFalse(ks.contains("delta"));
    }

    @Test
    void keySetClearEmptiesMap() {
        Set<String> ks = map.keySet();
        ks.clear();
        assertTrue(map.isEmpty(), "Map must be empty after keySet.clear()");
        assertTrue(ks.isEmpty(), "keySet must be empty after clear()");
    }

    @Test
    void keySetIteratorIteratesAllElements() {
        Set<String> ks = map.keySet();
        Iterator<String> it = ks.iterator();
        List<String> visited = new ArrayList<>();
        while (it.hasNext()) {
            visited.add(it.next());
        }
        // The map was populated in insertion order, and we used a LinkedHashMap.
        List<String> expected = Arrays.asList("alpha", "beta", "gamma");
        assertEquals(expected, visited, "Iterator must return keys in insertion order");
    }

    @Test
    void keySetIteratorRemoveWorks() {
        Set<String> ks = map.keySet();
        Iterator<String> it = ks.iterator();
        // Remove the first element via iterator.
        assertTrue(it.hasNext());
        String first = it.next();
        it.remove();
        // The map and the keySet must now be out of sync with the removed key.
        assertEquals(2, map.size());
        assertFalse(map.containsKey(first));
        assertEquals(2, ks.size());
        assertFalse(ks.contains(first));
    }

    @Test
    void keySetRemoveReturnsTrueWhenElementWasPresent() {
        Set<String> ks = map.keySet();
        boolean removed = ks.remove("beta");
        assertTrue(removed, "remove should return true for an existing key");
        assertFalse(map.containsKey("beta"));
        assertEquals(2, map.size());
    }

    @Test
    void keySetRemoveReturnsFalseWhenElementWasAbsent() {
        Set<String> ks = map.keySet();
        boolean removed = ks.remove("nonexistent");
        assertFalse(removed, "remove should return false when key is not present");
        assertEquals(3, map.size(), "Map size must stay unchanged");
    }

    @Test
    void keySetRemoveAllRemovesAllMatchingKeys() {
        Set<String> ks = map.keySet();
        Collection<String> toRemove = Arrays.asList("alpha", "gamma", "doesNotExist");
        boolean changed = ks.removeAll(toRemove);
        assertTrue(changed, "removeAll must report modification when at least one key is removed");
        assertFalse(map.containsKey("alpha"));
        assertFalse(map.containsKey("gamma"));
        assertTrue(map.containsKey("beta"));
        assertEquals(1, map.size());
    }

    @Test
    void keySetRemoveAllReturnsFalseWhenNoKeyMatches() {
        Set<String> ks = map.keySet();
        Collection<String> toRemove = Collections.singleton("zzz");
        boolean changed = ks.removeAll(toRemove);
        assertFalse(changed, "removeAll must return false when nothing is removed");
        assertEquals(3, map.size());
    }

    @Test
    void keySetRetainAllKeepsOnlySpecifiedKeys() {
        Set<String> ks = map.keySet();
        // Keep only "alpha" and a key that does not exist – the latter has no effect.
        Collection<String> toRetain = Arrays.asList("alpha", "doesNotExist");
        boolean changed = ks.retainAll(toRetain);
        assertTrue(changed, "retainAll must report modification when keys are removed");
        assertTrue(map.containsKey("alpha"));
        assertFalse(map.containsKey("beta"));
        assertFalse(map.containsKey("gamma"));
        assertEquals(1, map.size());
    }

    @Test
    void keySetRetainAllReturnsFalseWhenAllKeysAlreadyPresent() {
        Set<String> ks = map.keySet();
        // Retain exactly the current keys – nothing should change.
        Collection<String> toRetain = Arrays.asList("alpha", "beta", "gamma");
        boolean changed = ks.retainAll(toRetain);
        assertFalse(changed, "retainAll must return false when no modification occurs");
        assertEquals(3, map.size());
    }

    @Test
    void keySetRemoveNullIsHandledGracefully() {
        Set<String> ks = map.keySet();
        // According to Map contract, removing null should simply return false
        // (CompactMap does not allow null keys, but we test the view's behaviour).
        assertFalse(ks.remove(null));
    }

    @Test
    void iteratorNextThrowsNoSuchElementExceptionWhenEmpty() {
        // Clear the map first so the iterator is empty.
        map.clear();
        Iterator<String> it = map.keySet().iterator();
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void keySetContainsCaseInsensitive() {
        // Build a case‑insensitive map via the builder.
        CompactMap<String, Integer> ciMap = CompactMap.<String, Integer>builder().caseSensitive(false).build();
        ciMap.put("alpha", 10);
        Set<String> ks = ciMap.keySet();
        // The view must treat keys case‑insensitively.
        assertTrue(ks.contains("ALPHA"));
        assertTrue(ks.contains("Alpha"));
        assertFalse(ks.contains("beta"));
    }

    @Test
    void keySetRemoveWhenNullKeyIsPresent() {
        map.put(null, 99);
        Set<String> ks = map.keySet();
        // Removing the null key should succeed.
        assertTrue(ks.remove(null), "Removing existing null key must return true");
        assertFalse(map.containsKey(null));
        assertEquals(3, map.size(), "Only the null entry should be removed");
    }

    @Test
    void keySetRemoveAllWithDuplicateElements() {
        Set<String> ks = map.keySet();
        // duplicate entry
        Collection<String> dup = Arrays.asList("alpha", "alpha");
        boolean changed = ks.removeAll(dup);
        assertTrue(changed, "removeAll should behave as if the element appears once");
        assertFalse(map.containsKey("alpha"));
        assertEquals(2, map.size());
    }

    @Test
    void keySetRetainAllWithNullElement() {
        // Insert a null key alongside normal entries.
        map.put(null, 0);
        Set<String> ks = map.keySet();
        // Retain only the null key.
        Collection<String> retain = Collections.singletonList(null);
        boolean changed = ks.retainAll(retain);
        assertTrue(changed, "retainAll([null]) must remove all non‑null keys");
        assertTrue(map.containsKey(null));
        assertEquals(1, map.size());
    }

    @Test
    void keySetRemoveAllNullCollectionThrowsNPE() {
        Set<String> ks = map.keySet();
        assertThrows(NullPointerException.class, () -> ks.removeAll(null));
    }

    @Test
    void keySetRetainAllNullCollectionThrowsNPE() {
        Set<String> ks = map.keySet();
        assertThrows(NullPointerException.class, () -> ks.retainAll(null));
    }

    @Test
    void keySetRemoveAllWithIncompatibleElementTypeThrowsClassCastException() {
        Set<String> ks = map.keySet();
        List<Object> mixed = new ArrayList<>();
        mixed.add("alpha");
        // Integer is not a valid key type
        mixed.add(123);
        assertThrows(ClassCastException.class, () -> ks.removeAll(mixed));
    }

    @Test
    void keySetRetainAllWithIncompatibleElementTypeThrowsClassCastException() {
        Set<String> ks = map.keySet();
        List<Object> mixed = new ArrayList<>();
        mixed.add("beta");
        // Boolean is not a valid key type
        mixed.add(true);
        assertThrows(ClassCastException.class, () -> ks.retainAll(mixed));
    }

    @Test
    void iteratorRemoveWithoutPriorNextThrowsIllegalStateException() {
        Set<String> ks = map.keySet();
        Iterator<String> it = ks.iterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    @Test
    void iteratorRemoveCalledTwiceThrowsIllegalStateException() {
        Set<String> ks = map.keySet();
        Iterator<String> it = ks.iterator();
        assertTrue(it.hasNext());
        // first element
        it.next();
        // valid removal
        it.remove();
        // second remove without another next()
        assertThrows(IllegalStateException.class, it::remove);
    }

    @Test
    void iteratorConcurrentModificationDetected() {
        Set<String> ks = map.keySet();
        Iterator<String> it = ks.iterator();
        // Modify the map directly after iterator creation.
        map.put("delta", 4);
        assertThrows(ConcurrentModificationException.class, it::next);
    }

    @Test
    void iteratorNextAfterExhaustionThrowsNoSuchElementException() {
        Set<String> ks = map.keySet();
        Iterator<String> it = ks.iterator();
        while (it.hasNext()) {
            it.next();
        }
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void keySetClearOnAlreadyEmptyMap() {
        // make it empty first
        map.clear();
        Set<String> ks = map.keySet();
        // clear again
        ks.clear();
        assertTrue(map.isEmpty(), "Map should remain empty after clear()");
        assertEquals(0, ks.size(), "keySet size must be 0 after clear on empty map");
    }

    @Test
    void keySetRemoveAfterKeyAlreadyRemoved() {
        Set<String> ks = map.keySet();
        assertTrue(ks.remove("beta"));
        // Second removal attempt should return false.
        assertFalse(ks.remove("beta"));
        assertEquals(2, map.size());
    }

    @ParameterizedTest(name = "{index}: keySet().size() after clear = {1}")
    @MethodSource("sizeAfterClearProvider")
    void keySetSizeAfterClear(boolean clearFirst, int expectedSize) {
        if (clearFirst) {
            map.clear();
        }
        assertEquals(expectedSize, map.keySet().size(), "keySet size should reflect map state after optional clear");
    }

    @ParameterizedTest(name = "{index}: keySet().contains({0}) => {2}")
    @MethodSource("containsProvider")
    void keySetContains(Object key, boolean expected) {
        assertEquals(expected, map.keySet().contains(key), "contains should match expectation for key: " + key);
    }

    @ParameterizedTest(name = "{index}: keySet().remove({0}) returns {2}")
    @MethodSource("removeProvider")
    void keySetRemove(Object key, boolean expectedResult) {
        boolean result = map.keySet().remove(key);
        assertEquals(expectedResult, result, "remove should return " + expectedResult + " for key: " + key);
    }

    @ParameterizedTest(name = "{index}: keySet().removeAll({0}) => changed={2}")
    @MethodSource("removeAllProvider")
    void keySetRemoveAll(Collection<String> toRemove, boolean expectedChanged) {
        boolean changed = map.keySet().removeAll(toRemove);
        assertEquals(expectedChanged, changed, "removeAll should report " + expectedChanged + " for collection: " + toRemove);
    }

    @ParameterizedTest(name = "{index}: keySet().retainAll({0}) => changed={2}")
    @MethodSource("retainAllProvider")
    void keySetRetainAll(Collection<String> toRetain, boolean expectedChanged) {
        boolean changed = map.keySet().retainAll(toRetain);
        assertEquals(expectedChanged, changed, "retainAll should report " + expectedChanged + " for collection: " + toRetain);
    }
}