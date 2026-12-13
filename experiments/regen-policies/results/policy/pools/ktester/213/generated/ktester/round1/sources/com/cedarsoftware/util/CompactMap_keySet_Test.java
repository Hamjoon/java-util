package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class CompactMap_keySet_Test {

    /**
     * Helper that creates a {@link CompactMap} with a very small {@code compactSize}
     * so that the internal storage transitions quickly (array → map) during the tests.
     */
    private static <K, V> CompactMap<K, V> newTestMap() {
        return new CompactMap<K, V>() {

            // make the compact size tiny to force the map‑backed state early
            @Override
            protected int compactSize() {
                return 3;
            }

            // use a LinkedHashMap for deterministic iteration order
            @Override
            protected Map<K, V> getNewMap() {
                return new LinkedHashMap<>();
            }

            // use the default single‑value key
            @Override
            protected K getSingleValueKey() {
                return (K) "id";
            }
        };
    }

    @Test
    void keySetSizeAndContainsReflectMapState() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        Set<String> ks = map.keySet();
        // size() should delegate to map.size()
        assertEquals(3, ks.size());
        // contains() should delegate to map.containsKey()
        assertTrue(ks.contains("b"));
        assertFalse(ks.contains("z"));
    }

    @Test
    void keySetIteratorRemovesElementsFromMap() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("x", 10);
        map.put("y", 20);
        map.put("z", 30);
        Iterator<String> it = map.keySet().iterator();
        while (it.hasNext()) {
            String key = it.next();
            if ("y".equals(key)) {
                // remove via iterator
                it.remove();
            }
        }
        assertEquals(2, map.size());
        assertFalse(map.containsKey("y"));
        assertTrue(map.containsKey("x"));
        assertTrue(map.containsKey("z"));
    }

    @Test
    void keySetClearEmptiesTheMap() {
        CompactMap<String, String> map = newTestMap();
        map.put("one", "1");
        map.put("two", "2");
        // clear via the keySet view
        map.keySet().clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertTrue(map.keySet().isEmpty());
    }

    @Test
    void keySetRemoveSingleKeyReturnsTrueWhenRemoved() {
        CompactMap<String, String> map = newTestMap();
        map.put("alpha", "A");
        map.put("beta", "B");
        Set<String> ks = map.keySet();
        assertTrue(ks.remove("alpha"));
        assertFalse(ks.contains("alpha"));
        assertEquals(1, map.size());
        // removing a non‑existent key returns false
        assertFalse(ks.remove("gamma"));
        assertEquals(1, map.size());
    }

    @Test
    void keySetRemoveAllRemovesAllSpecifiedKeys() {
        CompactMap<Integer, String> map = newTestMap();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");
        Collection<Integer> toRemove = Arrays.asList(2, 3, 99);
        boolean changed = map.keySet().removeAll(toRemove);
        assertTrue(changed);
        assertEquals(2, map.size());
        assertFalse(map.containsKey(2));
        assertFalse(map.containsKey(3));
        assertTrue(map.containsKey(1));
        assertTrue(map.containsKey(4));
    }

    @Test
    void keySetRetainAllKeepsOnlySpecifiedKeys() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("keep1", 1);
        map.put("keep2", 2);
        map.put("drop1", 3);
        map.put("drop2", 4);
        Collection<String> toRetain = Arrays.asList("keep1", "keep2", "missing");
        boolean changed = map.keySet().retainAll(toRetain);
        assertTrue(changed);
        assertEquals(2, map.size());
        assertTrue(map.containsKey("keep1"));
        assertTrue(map.containsKey("keep2"));
        assertFalse(map.containsKey("drop1"));
        assertFalse(map.containsKey("drop2"));
    }

    @Test
    void keySetIteratorThrowsNoSuchElementWhenExhausted() {
        CompactMap<String, String> map = newTestMap();
        map.put("only", "value");
        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        assertEquals("only", it.next());
        assertFalse(it.hasNext());
        // The contract of Iterator specifies that next() must throw NoSuchElementException
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void keySetIteratorConcurrentModificationException() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("a", 1);
        map.put("b", 2);
        Iterator<String> it = map.keySet().iterator();
        // modify the map directly while iterator is alive
        map.put("c", 3);
        // The iterator should detect the structural change
        assertThrows(ConcurrentModificationException.class, it::next);
    }

    @Test
    void keySetSizeAndIteration() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        Set<String> ks = map.keySet();
        // size should be 3
        assertEquals(3, ks.size());
        // collect iteration results
        Set<String> iterated = new HashSet<>();
        for (String k : ks) {
            iterated.add(k);
        }
        // order is not important – just verify the content
        assertEquals(Set.of("a", "b", "c"), iterated);
    }

    @Test
    void keySetLiveViewReflectsAdditions() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("x", 10);
        map.put("y", 20);
        Set<String> ks = map.keySet();
        assertEquals(2, ks.size());
        // add a new entry directly to the map
        map.put("z", 30);
        // the previously obtained view must reflect the change
        assertEquals(3, ks.size());
        assertTrue(ks.contains("z"));
    }

    @Test
    void keySetLiveViewReflectsRemovalsViaMap() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("p", 1);
        map.put("q", 2);
        Set<String> ks = map.keySet();
        assertTrue(ks.contains("p"));
        assertTrue(ks.contains("q"));
        // remove via map API
        map.remove("p");
        assertFalse(ks.contains("p"));
        assertTrue(ks.contains("q"));
    }

    @Test
    void keySetIteratorEndBehaviorHasNextStaysFalse() {
        CompactMap<String, String> map = newTestMap();
        map.put("solo", "value");
        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        assertEquals("solo", it.next());
        assertFalse(it.hasNext());
        // calling hasNext again must still return false
        assertFalse(it.hasNext());
    }

    @Test
    void keySetRemoveIfRemovesMatchingKey() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        // remove the key "beta"
        boolean changed = map.keySet().removeIf(k -> "beta".equals(k));
        assertTrue(changed);
        assertEquals(2, map.size());
        assertFalse(map.containsKey("beta"));
    }

    @Test
    void keySetRemoveIfNoMatchReturnsFalse() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        // predicate matches nothing
        boolean changed = map.keySet().removeIf(k -> k.startsWith("z"));
        assertFalse(changed);
        assertEquals(3, map.size());
    }

    @Test
    void keySetRemoveAllEmptyCollectionDoesNotChangeMap() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("a", 1);
        map.put("b", 2);
        boolean changed = map.keySet().removeAll(Collections.emptyList());
        assertFalse(changed);
        assertEquals(2, map.size());
    }

    @Test
    void keySetRetainAllEmptyCollectionClearsMap() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("a", 1);
        map.put("b", 2);
        boolean changed = map.keySet().retainAll(Collections.emptyList());
        assertTrue(changed);
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
    }

    @Test
    void keySetNullKeyHandlingContainsAndRemove() {
        CompactMap<String, String> map = newTestMap();
        map.put(null, "nil");
        // contains should recognise the null key
        assertTrue(map.keySet().contains(null));
        // removal of the null key should succeed
        assertTrue(map.keySet().remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(0, map.size());
        // subsequent removal attempt must return false
        assertFalse(map.keySet().remove(null));
    }

    @Test
    void keySetRemoveAllNullCollectionThrowsNPE() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("a", 1);
        assertThrows(NullPointerException.class, () -> map.keySet().removeAll(null));
    }

    @Test
    void keySetRetainAllNullCollectionThrowsNPE() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("a", 1);
        assertThrows(NullPointerException.class, () -> map.keySet().retainAll(null));
    }

    @Test
    void keySetRetainAllTypeMismatchThrowsClassCastException() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("a", 1);
        map.put("b", 2);
        // collection contains an Integer which cannot be cast to String
        Collection<?> mismatched = List.of(123);
        assertThrows(ClassCastException.class, () -> map.keySet().retainAll(mismatched));
    }

    @Test
    void keySetRemoveIfNullPredicateThrowsNPE() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("a", 1);
        assertThrows(NullPointerException.class, () -> map.keySet().removeIf(null));
    }

    @Test
    void keySetIteratorRemoveIllegalStateThrowsIllegalStateException() {
        CompactMap<String, Integer> map = newTestMap();
        map.put("x", 10);
        map.put("y", 20);
        Iterator<String> it = map.keySet().iterator();
        // calling remove before any next() should fail
        assertThrows(IllegalStateException.class, it::remove);
    }
}
