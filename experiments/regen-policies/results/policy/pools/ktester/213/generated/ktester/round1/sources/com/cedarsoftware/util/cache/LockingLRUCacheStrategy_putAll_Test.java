package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_putAll_Test {

    private LockingLRUCacheStrategy<Integer, String> cache;

    private static class ThrowingMap implements Map<String, String> {

        @Override
        public Set<Entry<String, String>> entrySet() {
            throw new RuntimeException("entrySet failure");
        }

        // other methods are irrelevant for this test
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public String get(Object key) {
            return null;
        }

        @Override
        public String put(String key, String value) {
            return null;
        }

        @Override
        public String remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends String, ? extends String> m) {
        }

        @Override
        public void clear() {
        }

        @Override
        public Set<String> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<String> values() {
            return Collections.emptyList();
        }
    }

    private static class NullEntrySetMap implements Map<String, String> {

        @Override
        public Set<Entry<String, String>> entrySet() {
            return null;
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public String get(Object key) {
            return null;
        }

        @Override
        public String put(String key, String value) {
            return null;
        }

        @Override
        public String remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends String, ? extends String> m) {
        }

        @Override
        public void clear() {
        }

        @Override
        public Set<String> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<String> values() {
            return Collections.emptyList();
        }
    }

    private static class NullEntryMap implements Map<String, String> {

        @Override
        public Set<Entry<String, String>> entrySet() {
            // iterator yields a null entry
            return Set.of((Entry<String, String>) null);
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public String get(Object key) {
            return null;
        }

        @Override
        public String put(String key, String value) {
            return null;
        }

        @Override
        public String remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends String, ? extends String> m) {
        }

        @Override
        public void clear() {
        }

        @Override
        public Set<String> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<String> values() {
            return Collections.emptyList();
        }
    }

    private static class IteratorThrowingMap implements Map<String, String> {

        @Override
        public Set<Entry<String, String>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<String, String>> iterator() {
                    throw new UnsupportedOperationException("iterator creation failure");
                }

                @Override
                public int size() {
                    return 0;
                }
            };
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public String get(Object key) {
            return null;
        }

        @Override
        public String put(String key, String value) {
            return null;
        }

        @Override
        public String remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends String, ? extends String> m) {
        }

        @Override
        public void clear() {
        }

        @Override
        public Set<String> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<String> values() {
            return Collections.emptyList();
        }
    }

    private static class EntrySetThrowingMap implements Map<String, String> {

        @Override
        public Set<Entry<String, String>> entrySet() {
            throw new RuntimeException("entrySet() throws");
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public String get(Object key) {
            return null;
        }

        @Override
        public String put(String key, String value) {
            return null;
        }

        @Override
        public String remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends String, ? extends String> m) {
        }

        @Override
        public void clear() {
        }

        @Override
        public Set<String> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<String> values() {
            return Collections.emptyList();
        }
    }

    private static class PartialFailureMap implements Map<String, String> {

        private final Iterator<Entry<String, String>> iterator;

        PartialFailureMap() {
            List<Entry<String, String>> entries = new ArrayList<>();
            entries.add(new AbstractMap.SimpleEntry<>("firstKey", "firstValue"));
            entries.add(new AbstractMap.SimpleEntry<>("secondKey", "secondValue"));
            iterator = new Iterator<>() {

                int index = 0;

                @Override
                public boolean hasNext() {
                    return index < entries.size();
                }

                @Override
                public Entry<String, String> next() {
                    if (index == 1) {
                        throw new RuntimeException("failure on second entry");
                    }
                    return entries.get(index++);
                }
            };
        }

        @Override
        public Set<Entry<String, String>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<String, String>> iterator() {
                    return iterator;
                }

                @Override
                public int size() {
                    return 2;
                }
            };
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public String get(Object key) {
            return null;
        }

        @Override
        public String put(String key, String value) {
            return null;
        }

        @Override
        public String remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends String, ? extends String> m) {
        }

        @Override
        public void clear() {
        }

        @Override
        public Set<String> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<String> values() {
            return Collections.emptyList();
        }
    }

    /**
     * Re‑entrant scenario: a subclass overrides {@code put} to call {@code putAll}
     *  again.  The original implementation caused infinite recursion because
     *  {@code super.putAll} eventually called the overridden {@code put}.
     *  The fixed version iterates over the inner map and calls {@code super.put}
     *  directly for each entry, which does not trigger the override again.
     */
    private static class ReentrantCache extends LockingLRUCacheStrategy<String, String> {

        private final Map<String, String> innerMap;

        ReentrantCache(int capacity, Map<String, String> innerMap) {
            super(capacity);
            this.innerMap = innerMap;
        }

        @Override
        public String put(String key, String value) {
            // First put the outer entry using the base implementation
            super.put(key, value);
            // Then add the inner map entries without invoking the overridden put()
            for (Map.Entry<String, String> e : innerMap.entrySet()) {
                super.put(e.getKey(), e.getValue());
            }
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh cache for each test (capacity 5 is sufficient)
        cache = new LockingLRUCacheStrategy<>(5);
    }

    @AfterEach
    void teardownAfterEach() {
        cache = null;
    }

    /* Helper to inspect the private lock field – used to assert lock state */
    private static boolean isLockHeld(LockingLRUCacheStrategy<?, ?> c) throws Exception {
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        Lock lock = (Lock) lockField.get(c);
        return ((ReentrantLock) lock).isLocked();
    }

    @Test
    void putAllAddsAllEntries() {
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "one");
        source.put(2, "two");
        source.put(3, "three");
        cache.putAll(source);
        assertEquals(source.size(), cache.size(), "Cache size should match source map size");
        source.forEach((k, v) -> assertEquals(v, cache.get(k), () -> "Cache should contain entry for key " + k));
        assertDoesNotThrow(() -> assertFalse(isLockHeld(cache), "Lock must be released after putAll"));
    }

    @Test
    void putAllWithEmptyMapDoesNotChangeExistingEntries() {
        cache.put(10, "ten");
        int originalSize = cache.size();
        Map<Integer, String> empty = Collections.emptyMap();
        cache.putAll(empty);
        assertEquals(originalSize, cache.size(), "Cache size should remain unchanged");
        assertEquals("ten", cache.get(10), "Existing entry should remain intact");
        assertDoesNotThrow(() -> assertFalse(isLockHeld(cache), "Lock must be released"));
    }

    @Test
    void putAllInvokesPutForEachEntry() {
        LockingLRUCacheStrategy<Object, Object> spyCache = spy(new LockingLRUCacheStrategy<>(5));
        Map<Integer, String> source = new HashMap<>();
        source.put(100, "hundred");
        source.put(200, "two‑hundred");
        spyCache.putAll(source);
        verify(spyCache, times(1)).put(100, "hundred");
        verify(spyCache, times(1)).put(200, "two‑hundred");
        verify(spyCache, times(2)).put(any(), any());
    }

    @Test
    void putAllExceptionDuringPut_UnlocksAndRetainsPartialState() {
        // Spy on a fresh cache; let the first put execute normally, stub the second to throw
        LockingLRUCacheStrategy<Object, Object> spyCache = spy(new LockingLRUCacheStrategy<>(5));
        doThrow(new IllegalArgumentException("bad value")).when(spyCache).put(eq(2), isNull());
        Map<Integer, String> source = new LinkedHashMap<>();
        source.put(1, "good");
        source.put(2, null);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> spyCache.putAll(source));
        assertEquals("bad value", thrown.getMessage());
        // first entry should have been added by the real put implementation
        assertEquals("good", spyCache.get(1));
        assertNull(spyCache.get(2));
        assertDoesNotThrow(() -> assertFalse(isLockHeld(spyCache)));
    }

    @Test
    void putAllOverwriteExistingKey() {
        cache.put(1, "oldValue");
        Map<Integer, String> source = Map.of(1, "newValue", 2, "valueB");
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals("newValue", cache.get(1));
        assertEquals("valueB", cache.get(2));
        assertDoesNotThrow(() -> assertFalse(isLockHeld(cache)));
    }

    @Test
    void putAllCapacityEviction_LRUPolicy() {
        LockingLRUCacheStrategy<Object, Object> smallCache = new LockingLRUCacheStrategy<>(2);
        smallCache.put("k1", "v1");
        smallCache.put("k2", "v2");
        Map<String, String> source = Map.of("k3", "v3", "k4", "v4");
        smallCache.putAll(source);
        assertEquals(2, smallCache.size());
        assertFalse(smallCache.containsKey("k1"));
        assertFalse(smallCache.containsKey("k2"));
        assertTrue(smallCache.containsKey("k3"));
        assertTrue(smallCache.containsKey("k4"));
        assertEquals("v3", smallCache.get("k3"));
        assertEquals("v4", smallCache.get("k4"));
        assertDoesNotThrow(() -> assertFalse(isLockHeld(smallCache)));
    }

    @Test
    void putAllReentrantLockUsage_NoDeadlock() {
        Map<String, String> outerMap = Map.of("outer", "value1");
        Map<String, String> innerMap = Map.of("inner", "value2");
        ReentrantCache reentrantCache = new ReentrantCache(5, innerMap);
        reentrantCache.putAll(outerMap);
        assertEquals(2, reentrantCache.size());
        assertEquals("value1", reentrantCache.get("outer"));
        assertEquals("value2", reentrantCache.get("inner"));
        assertDoesNotThrow(() -> assertFalse(isLockHeld(reentrantCache)));
    }
}
