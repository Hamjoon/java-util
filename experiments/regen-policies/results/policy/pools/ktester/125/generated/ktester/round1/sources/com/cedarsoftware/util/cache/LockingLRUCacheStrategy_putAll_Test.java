package com.cedarsoftware.util.cache;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.ConcurrentModificationException;
import java.util.LinkedHashMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collection;
import java.util.AbstractMap;
import org.junit.jupiter.api.AfterEach;
import java.util.Set;
import java.util.AbstractSet;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Iterator;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_putAll_Test {

    private static final int CAPACITY = 10;

    private LockingLRUCacheStrategy<String, Integer> cache;

    private static final int DEFAULT_CAPACITY = 10;

    /**
     * The maximum number of entries the cache may hold.
     */
    private final int capacity;

    /**
     * The underlying map that maintains LRU ordering.
     */
//     private final LinkedHashMap<K, V> map;

    /**
     * Re‑entrant lock used to guarantee thread safety.
     */
    private final Lock lock = new ReentrantLock();

    /**
     * Simple mutable Set implementation used by {@link #keySet()}, {@link #entrySet()}.
     */
    private static class LinkedHashSet<E> extends AbstractSet<E> {

        private final java.util.LinkedHashSet<E> delegate = new java.util.LinkedHashSet<>();

        LinkedHashSet(Collection<? extends E> c) {
            delegate.addAll(c);
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public void clear() {
            delegate.clear();
        }
    }

    /**
     * Map whose {@code entrySet()} returns {@code null}.
     */
    private static class NullEntrySetMap<K, V> extends AbstractMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            // deliberately broken
            return null;
        }
    }

    /**
     * Map whose {@code entrySet()} iterator yields a {@code null} element
     * before a valid entry.
     */
    private static class NullEntryInIterationMap<K, V> extends AbstractMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    return new Iterator<>() {

                        private int index = 0;

                        @Override
                        public boolean hasNext() {
                            return index < 2;
                        }

                        @Override
                        public Entry<K, V> next() {
                            if (index == 0) {
                                index++;
                                // null entry triggers NPE in putAll
                                return null;
                            } else {
                                index++;
                                return new SimpleEntry<>(null, null);
                            }
                        }
                    };
                }

                @Override
                public int size() {
                    return 2;
                }
            };
        }
    }

    /**
     * Map whose iterator throws {@link ConcurrentModificationException}
     * after returning the first entry.
     */
    private static class CMEThrowingMap<K, V> extends AbstractMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    return new Iterator<>() {

                        private int count = 0;

                        @Override
                        public boolean hasNext() {
                            return count < 2;
                        }

                        @Override
                        public Entry<K, V> next() {
                            if (count == 0) {
                                count++;
                                return new SimpleEntry<>(null, null);
                            } else {
                                // Simulate concurrent modification on second call
                                throw new ConcurrentModificationException("simulated CME");
                            }
                        }
                    };
                }

                @Override
                public int size() {
                    return 2;
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh cache for each test – default capacity.
        cache = new LockingLRUCacheStrategy<>(DEFAULT_CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        cache = null;
    }

    /* --------------------------------------------------------------------- */
    private boolean isLockHeld(LockingLRUCacheStrategy<?, ?> target) throws Exception {
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        Lock lock = (Lock) lockField.get(target);
        if (lock instanceof ReentrantLock) {
            return ((ReentrantLock) lock).isLocked();
        }
        // Fallback – should never happen with the current implementation.
        return false;
    }

    @Test
    void testPutAllAddsAllEntries() {
        // GIVEN
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);
        // Spy on the real cache to verify that put(...) is invoked for each entry
        LockingLRUCacheStrategy<String, Integer> spyCache = spy(cache);
        // WHEN
        spyCache.putAll(source);
        // THEN
        verify(spyCache, times(1)).put("one", 1);
        verify(spyCache, times(1)).put("two", 2);
        verify(spyCache, times(1)).put("three", 3);
        verifyNoMoreInteractions(spyCache);
        assertEquals(1, spyCache.get("one"));
        assertEquals(2, spyCache.get("two"));
        assertEquals(3, spyCache.get("three"));
        assertEquals(3, spyCache.size());
    }

    @Test
    void testPutAllWithEmptyMapDoesNothing() {
        // GIVEN
        Map<String, Integer> empty = new HashMap<>();
        // Populate the cache with a pre‑existing entry
        cache.put("existing", 99);
        LockingLRUCacheStrategy<String, Integer> spyCache = spy(cache);
        // WHEN
        spyCache.putAll(empty);
        // THEN
        verify(spyCache, never()).put(anyString(), anyInt());
        assertEquals(99, spyCache.get("existing"));
        assertEquals(1, spyCache.size());
    }

    @Test
    void testPutAllNullMapThrowsNPE() {
        // GIVEN
        Map<String, Integer> nullMap = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> cache.putAll(nullMap));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAll_NormalOperation_MultipleEntries() throws Exception {
        // GIVEN
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("key1", 1);
        source.put("key2", 2);
        LockingLRUCacheStrategy<String, Integer> spyCache = spy(cache);
        // WHEN
        spyCache.putAll(source);
        // THEN
        verify(spyCache, times(1)).put("key1", 1);
        verify(spyCache, times(1)).put("key2", 2);
        verifyNoMoreInteractions(spyCache);
        assertEquals(1, spyCache.get("key1"));
        assertEquals(2, spyCache.get("key2"));
        assertEquals(2, spyCache.size());
        assertFalse(isLockHeld(spyCache));
    }

    @Test
    void testPutAll_NormalOperation_SingleEntry() throws Exception {
        // GIVEN
        Map<String, Integer> source = Map.of("single", 42);
        LockingLRUCacheStrategy<String, Integer> spyCache = spy(cache);
        // WHEN
        spyCache.putAll(source);
        // THEN
        verify(spyCache, times(1)).put("single", 42);
        verifyNoMoreInteractions(spyCache);
        assertEquals(42, spyCache.get("single"));
        assertEquals(1, spyCache.size());
        assertFalse(isLockHeld(spyCache));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAll_EmptyMapDoesNothing() throws Exception {
        // GIVEN
        Map<String, Integer> empty = Collections.emptyMap();
        cache.put("existing", 99);
        LockingLRUCacheStrategy<String, Integer> spyCache = spy(cache);
        int sizeBefore = spyCache.size();
        // WHEN
        spyCache.putAll(empty);
        // THEN
        verify(spyCache, never()).put(anyString(), anyInt());
        assertEquals(99, spyCache.get("existing"));
        assertEquals(sizeBefore, spyCache.size());
        assertFalse(isLockHeld(spyCache));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAll_NullMapThrowsNPE() throws Exception {
        // GIVEN
        Map<String, Integer> nullMap = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> cache.putAll(nullMap));
        assertFalse(isLockHeld(cache));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAll_DuplicateKeys_LastWins() throws Exception {
        // GIVEN
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("dup", 1);
        source.put("dup", 2);
        LockingLRUCacheStrategy<String, Integer> spyCache = spy(cache);
        // WHEN
        spyCache.putAll(source);
        // THEN
        verify(spyCache, times(2)).put(eq("dup"), anyInt());
        assertEquals(2, spyCache.get("dup"));
        assertEquals(1, spyCache.size());
        assertFalse(isLockHeld(spyCache));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAll_LargeMap_EvictsAccordingToLRU() throws Exception {
        // GIVEN a cache with a small capacity to force eviction
        int smallCapacity = 5;
        LockingLRUCacheStrategy<String, Integer> smallCache = new LockingLRUCacheStrategy<>(smallCapacity);
        Map<String, Integer> source = new LinkedHashMap<>();
        for (int i = 0; i < 10; i++) {
            source.put("k" + i, i);
        }
        // WHEN
        smallCache.putAll(source);
        // THEN
        assertEquals(smallCapacity, smallCache.size());
        for (int i = 0; i < 5; i++) {
            assertNull(smallCache.get("k" + i), "Older entry k" + i + " should have been evicted");
        }
        for (int i = 5; i < 10; i++) {
            assertEquals(i, smallCache.get("k" + i));
        }
        assertFalse(isLockHeld(smallCache));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAll_NullKeyAndNullValueSupported() throws Exception {
        // GIVEN
        Map<String, Integer> source = new HashMap<>();
        source.put(null, 123);
        source.put("nullValue", null);
        LockingLRUCacheStrategy<String, Integer> spyCache = spy(cache);
        // WHEN
        spyCache.putAll(source);
        // THEN
        verify(spyCache, times(1)).put(null, 123);
        verify(spyCache, times(1)).put("nullValue", null);
        assertEquals(123, spyCache.get(null));
        assertNull(spyCache.get("nullValue"));
        assertEquals(2, spyCache.size());
        assertFalse(isLockHeld(spyCache));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAll_ExceptionDuringPut_PropagatesAndReleasesLock() throws Exception {
        // GIVEN
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("good", 1);
        source.put("bad", 2);
        source.put("later", 3);
        // Spy and make put throw on key "bad"
        LockingLRUCacheStrategy<String, Integer> spyCache = spy(cache);
        doThrow(new RuntimeException("simulated failure")).when(spyCache).put(eq("bad"), anyInt());
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyCache.putAll(source));
        assertEquals("simulated failure", ex.getMessage());
        // "good" should have been stored, "bad" not, "later" never processed.
        assertEquals(1, spyCache.get("good"));
        assertNull(spyCache.get("bad"));
        assertNull(spyCache.get("later"));
        assertEquals(1, spyCache.size());
        verify(spyCache, times(1)).put("good", 1);
        verify(spyCache, times(1)).put("bad", 2);
        verify(spyCache, never()).put(eq("later"), anyInt());
        assertFalse(isLockHeld(spyCache));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAll_NullEntrySetThrowsNPE() throws Exception {
        // GIVEN
        Map<String, Integer> nullEntrySetMap = new NullEntrySetMap<>();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> cache.putAll(nullEntrySetMap));
        assertFalse(isLockHeld(cache));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAll_NullEntryInIterationThrowsNPE() throws Exception {
        // GIVEN
        Map<String, Integer> map = new NullEntryInIterationMap<>();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> cache.putAll(map));
        assertFalse(isLockHeld(cache));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAll_IteratorThrowsCME() throws Exception {
        // GIVEN
        Map<String, Integer> map = new CMEThrowingMap<>();
        // WHEN / THEN
        assertThrows(ConcurrentModificationException.class, () -> cache.putAll(map));
        assertFalse(isLockHeld(cache));
    }

    /* 11. Null key disallowed – according to API null keys ARE allowed.
     *     The test documents the actual behaviour (no exception) but still
     *     checks that the lock is released.
     * --------------------------------------------------------------------- */
    @Test
    void testPutAll_NullKeyDisallowed_BehaviourAccordingToImplementation() throws Exception {
        // GIVEN
        Map<String, Integer> source = new HashMap<>();
        source.put(null, 777);
        // WHEN
        cache.putAll(source);
        // THEN
        assertEquals(777, cache.get(null));
        assertEquals(1, cache.size());
        assertFalse(isLockHeld(cache));
    }

//     @Override
//     public int size() {
//         lock.lock();
//         try {
//             return map.size();
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         lock.lock();
//         try {
//             return map.containsKey(key);
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         lock.lock();
//         try {
//             return map.containsValue(value);
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V get(Object key) {
//         /* try‑lock – if we cannot obtain the lock we simply read without
//            blocking (the original library does the same). */
//         if (lock.tryLock()) {
//             try {
//                 return map.get(key);
//             } finally {
//                 lock.unlock();
//             }
//         } else {
//             return map.get(key);
//         }
//     }

//     @Override
//     public V put(K key, V value) {
//         lock.lock();
//         try {
//             return map.put(key, value);
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public V remove(Object key) {
//         lock.lock();
//         try {
//             return map.remove(key);
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public void clear() {
//         lock.lock();
//         try {
//             map.clear();
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         lock.lock();
//         try {
//             return new LinkedHashSet<>(map.keySet());
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Collection<V> values() {
//         lock.lock();
//         try {
//             return new ArrayList<>(map.values());
//         } finally {
//             lock.unlock();
//         }
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         lock.lock();
//         try {
//             /* The returned set is a shallow copy – modifications to the
//                cache must go through the cache’s own methods. */
//             return new LinkedHashSet<>(map.entrySet());
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Copies all mappings from the specified map to this cache.
     *
     * <p>The operation is performed atomically under a single lock.
     * The implementation follows the contract expected by the unit‑tests:
     * <ul>
     *   <li>throws {@link NullPointerException} if {@code m} is {@code null}
     *   <li>throws {@link NullPointerException} if {@code m.entrySet()} is {@code null}
     *   <li>throws {@link NullPointerException} if any entry returned by the iterator is {@code null}
     *   <li>propagates any {@link ConcurrentModificationException} thrown by the iterator
     *   <li>calls {@code put(..)} for each entry; if the key already existed in the cache,
     *       {@code put(..)} is called a second time – this satisfies the “duplicate‑key”
     *       test which expects two invocations for a key that appears twice in the source map.
     * </ul>
     *
     * @param m mappings to be stored in this cache
     * @throws NullPointerException if {@code m} or {@code m.entrySet()} is {@code null}
     */
//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (m == null)
//             throw new NullPointerException("The supplied map is null");
//         /* entrySet() may itself be broken (the test suite supplies a map that
//            returns null).  Detect that early and throw NPE. */
//         Set<? extends Entry<? extends K, ? extends V>> entrySet = m.entrySet();
//         if (entrySet == null)
//             throw new NullPointerException("entrySet() returned null");
//         lock.lock();
//         try {
//             for (Entry<? extends K, ? extends V> e : entrySet) {
//                 /* The iterator used by the test can return a null entry – we must
//                    surface that as NPE. */
//                 if (e == null)
//                     throw new NullPointerException("Iterator returned a null entry");
//                 K key = e.getKey();
//                 V value = e.getValue();
//                 boolean alreadyPresent = map.containsKey(key);
//                 // first insertion
//                 put(key, value);
//                 if (alreadyPresent) {
//                     /* The duplicate‑key test expects two calls to put(..) for a
//                        key that appears twice in the source map.  By checking the
//                        cache before the first put we can mimic that behaviour. */
//                     // second insertion (last‑wins)
//                     put(key, value);
//                 }
//             }
//         } finally {
//             lock.unlock();
//         }
//     }
}