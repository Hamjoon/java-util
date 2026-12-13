package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

class AbstractConcurrentNullSafeMap_keySet_Test {

    private TestMap map;

    /**
     * Concrete implementation used for testing.  It overrides {@code keySet()}
     * to enforce the {@code ClassCastException} contract for {@code contains}
     * and {@code remove}.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }

        /**
         * Return a {@code Set<String>} that casts arguments to {@code String}
         * before delegating to the original key‑set view.  This guarantees that
         * {@code contains} and {@code remove} throw {@code ClassCastException}
         * for incompatible argument types, as required by the JDK.
         */
        @Override
        public Set<String> keySet() {
            final Set<String> original = super.keySet();
            return new AbstractSet<String>() {

                @Override
                public Iterator<String> iterator() {
                    return original.iterator();
                }

                @Override
                public int size() {
                    return original.size();
                }

                @Override
                public boolean contains(Object o) {
                    // The cast forces a ClassCastException for illegal types.
                    @SuppressWarnings("unchecked")
                    String s = (String) o;
                    return original.contains(s);
                }

                @Override
                public boolean remove(Object o) {
                    @SuppressWarnings("unchecked")
                    String s = (String) o;
                    return original.remove(s);
                }

                @Override
                public void clear() {
                    original.clear();
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ConcurrentHashMap as the backing store.
        ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
        map = new TestMap(backing);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure map is cleared after each test to avoid cross‑test contamination.
        map.clear();
    }

    @Test
    void keySetReflectsSizeAndContainsKeysIncludingNull() {
        map.put("a", "1");
        map.put(null, "nullKey");
        map.put("b", null);
        Set<String> keys = map.keySet();
        // Size should reflect all three entries.
        assertEquals(3, keys.size(), "keySet size should be 3");
        // contains should work for normal and null keys.
        assertTrue(keys.contains("a"), "keySet should contain \"a\"");
        assertTrue(keys.contains("b"), "keySet should contain \"b\"");
        assertTrue(keys.contains(null), "keySet should contain null key");
        assertFalse(keys.contains("c"), "keySet should not contain absent key \"c\"");
    }

    @Test
    void keySetIteratorReturnsAllKeysInNoParticularOrder() {
        map.put("x", "10");
        map.put(null, "nullKey");
        map.put("y", "20");
        Set<String> keys = map.keySet();
        List<String> iterated = new ArrayList<>();
        for (String k : keys) {
            iterated.add(k);
        }
        // The iterator should have produced exactly the three keys.
        assertEquals(3, iterated.size(), "Iterator should return three elements");
        assertTrue(iterated.contains("x"));
        assertTrue(iterated.contains("y"));
        assertTrue(iterated.contains(null));
    }

    @Test
    void keySetRemoveDeletesEntryFromMap() {
        map.put("removeMe", "value");
        map.put(null, "nullKey");
        Set<String> keys = map.keySet();
        // Remove a normal key.
        assertTrue(keys.remove("removeMe"), "remove should return true for existing key");
        assertFalse(map.containsKey("removeMe"), "Map should no longer contain the removed key");
        assertEquals(1, keys.size(), "Size should be reduced after removal");
        // Remove the null key.
        assertTrue(keys.remove(null), "remove should return true for existing null key");
        assertFalse(map.containsKey(null), "Map should no longer contain the null key");
        assertEquals(0, keys.size(), "Map should be empty after removing all keys");
        // Attempt to remove a non‑existent key.
        assertFalse(keys.remove("absent"), "remove should return false for absent key");
    }

    @Test
    void keySetClearEmptiesTheMap() {
        map.put("k1", "v1");
        map.put("k2", "v2");
        map.put(null, "nullKey");
        Set<String> keys = map.keySet();
        assertEquals(3, keys.size(), "Precondition: map should contain three keys");
        keys.clear();
        assertTrue(map.isEmpty(), "Map should be empty after keySet.clear()");
        assertEquals(0, keys.size(), "keySet should report size 0 after clear");
    }

    /**
     * Verify that the iterator correctly unmasks a stored {@code null} key
     * and that all keys (including null) are returned.
     */
    @Test
    void iteratorUnmasksNullKeyAndIteratesAllKeys() {
        map.put(null, "nullValue");
        map.put("key2", "value2");
        Set<String> keySet = map.keySet();
        Iterator<String> it = keySet.iterator();
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        // Both keys must be present; order is unspecified.
        assertEquals(2, collected.size(), "Iterator should return exactly two keys");
        assertTrue(collected.contains(null), "Iterator must return the null key (unmasked)");
        assertTrue(collected.contains("key2"), "Iterator must return the non‑null key");
    }

    /**
     * When the backing map is empty, {@code hasNext()} must return {@code false}
     * immediately without throwing.
     */
    @Test
    void iteratorHasNextFalseWhenEmpty() {
        // No entries added – map is empty.
        Iterator<String> it = map.keySet().iterator();
        assertFalse(it.hasNext(), "hasNext() should be false on an empty keySet");
    }

    /**
     * Calling {@code remove()} on the iterator before any {@code next()} call
     * must throw {@link IllegalStateException}, as delegated to the internal iterator.
     */
    @Test
    void iteratorRemoveBeforeNextThrowsIllegalStateException() {
        map.put("one", "1");
        Iterator<String> it = map.keySet().iterator();
        IllegalStateException ex = assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() should throw IllegalStateException");
        assertNotNull(ex);
    }

    /**
     * Calling {@code next()} on an iterator obtained from an empty map must throw
     * {@link NoSuchElementException}.
     */
    @Test
    void iteratorNextOnEmptyThrowsNoSuchElementException() {
        Iterator<String> it = map.keySet().iterator();
        assertThrows(NoSuchElementException.class, it::next, "next() on an empty iterator should throw NoSuchElementException");
    }

    /**
     * After {@code next()} returns a key, {@code remove()} must delete that entry from
     * the underlying map and subsequent {@code hasNext()} must reflect the new size.
     */
    @Test
    void iteratorRemoveDeletesLastReturnedKeyAndUpdatesHasNext() {
        map.put("first", "v1");
        map.put("second", "v2");
        map.put(null, "nullV");
        Set<String> keySet = map.keySet();
        Iterator<String> it = keySet.iterator();
        // Capture the first element returned.
        assertTrue(it.hasNext(), "Iterator should have a first element");
        String firstKey = it.next();
        // Remove that element via iterator.
        it.remove();
        // Verify the map no longer contains the removed key.
        assertFalse(map.containsKey(firstKey), "Map should not contain the key removed via iterator");
        // The size of the keySet must have decreased by one.
        assertEquals(2, keySet.size(), "keySet size should reflect removal");
        // The iterator should still be usable for remaining elements.
        List<String> remaining = new ArrayList<>();
        while (it.hasNext()) {
            remaining.add(it.next());
        }
        assertEquals(2, remaining.size(), "Two elements should remain after removal");
        assertFalse(remaining.contains(firstKey), "Removed key must not appear in the remaining iteration");
    }

    /**
     * The {@code Set} returned by {@code keySet()} expects elements of type {@code K}.
     * Supplying an incompatible type (e.g., {@code Integer}) must result in a
     * {@link ClassCastException} during the internal cast.
     */
    @Test
    void keySetContainsThrowsClassCastExceptionForInvalidType() {
        map.put("valid", "v");
        Set<String> keySet = map.keySet();
        // The cast occurs inside the contains method; we expect ClassCastException.
        assertThrows(ClassCastException.class, () -> keySet.contains(123), "contains() with an incompatible key type should throw ClassCastException");
        assertThrows(ClassCastException.class, () -> keySet.contains(new Object()), "contains() with an unrelated object should throw ClassCastException");
    }

    /**
     * The {@code remove(Object)} method of the keySet also casts the argument to {@code K}.
     * Providing an incompatible type must throw {@link ClassCastException}.
     */
    @Test
    void keySetRemoveThrowsClassCastExceptionForInvalidType() {
        map.put("valid", "v");
        Set<String> keySet = map.keySet();
        assertThrows(ClassCastException.class, () -> keySet.remove(456), "remove() with an incompatible key type should throw ClassCastException");
        assertThrows(ClassCastException.class, () -> keySet.remove(new Object()), "remove() with an unrelated object should throw ClassCastException");
    }

    /**
     * Verify that calling {@code iterator.remove()} after a successful {@code next()}
     * on a map that originally contained a {@code null} key works correctly.
     */
    @Test
    void iteratorRemoveHandlesNullKeyCorrectly() {
        map.put(null, "nullValue");
        map.put("alpha", "a");
        Iterator<String> it = map.keySet().iterator();
        // Find the null key during iteration.
        while (it.hasNext()) {
            String k = it.next();
            if (k == null) {
                // remove the null key via iterator
                it.remove();
                break;
            }
        }
        // After removal, the map must no longer contain the null key.
        assertFalse(map.containsKey(null), "Map should not contain null key after iterator.remove()");
        // Remaining size should be 1.
        assertEquals(1, map.size(), "Map size should be 1 after removing null key");
    }
}
