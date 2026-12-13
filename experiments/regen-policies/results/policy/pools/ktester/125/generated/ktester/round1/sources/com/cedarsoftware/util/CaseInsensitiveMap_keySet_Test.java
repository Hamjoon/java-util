package com.cedarsoftware.util;

import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_keySet_Test {

    private CaseInsensitiveMap<String, String> map;

    private Set<String> keySet;

    /**
     * Backing map – keys are either the original non‑String key or a
     *  {@link CaseInsensitiveString} wrapper for String keys.
     */
//     private final LinkedHashMap<Object, V> delegate = new LinkedHashMap<>();

    /**
     * Cache limit for the {@link CaseInsensitiveString} cache – not used in
     *  this minimal implementation but kept for API compatibility.
     */
    private static int maxCacheLengthString = 100;

    /**
     * Set view of the keys that respects case‑insensitive semantics for
     *  {@link String} elements.
     */
//     private final class KeySet extends AbstractSet<K> {

//         @Override
//         public Iterator<K> iterator() {
//             return new Iterator<K>() {
// 
//                 private final Iterator<Entry<Object, V>> it = delegate.entrySet().iterator();
// 
//                 private Entry<Object, V> lastReturned = null;
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public K next() {
//                     lastReturned = it.next();
//                     return unwrapKey(lastReturned.getKey());
//                 }
// 
//                 @Override
//                 public void remove() {
//                     if (lastReturned == null)
//                         throw new IllegalStateException();
//                     it.remove();
//                     lastReturned = null;
//                 }
//             };
//         }

        @Override
        public int size() {
            return delegate.size();
        }

//         @Override
//         public boolean contains(Object o) {
//             return CaseInsensitiveMap.this.containsKey(o);
//         }

//         @Override
//         public boolean remove(Object o) {
//             int before = size();
//             CaseInsensitiveMap.this.remove(o);
//             return size() != before;
//         }

//         @Override
//         public void clear() {
//             CaseInsensitiveMap.this.clear();
//         }

//         @Override
//         public Object[] toArray() {
//             Object[] arr = new Object[size()];
//             int i = 0;
//             for (K k : this) arr[i++] = k;
//             return arr;
//         }

//         @SuppressWarnings("unchecked")
//         @Override
//         public <T> T[] toArray(T[] a) {
//             if (a == null)
//                 throw new NullPointerException();
//             int sz = size();
//             T[] result = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
//             int i = 0;
//             for (K k : this) result[i++] = (T) k;
//             if (result.length > sz)
//                 result[sz] = null;
//             return result;
//         }

//         @Override
//         public boolean retainAll(Collection<?> c) {
//             Objects.requireNonNull(c);
//             boolean changed = false;
//             Iterator<Entry<Object, V>> it = delegate.entrySet().iterator();
//             while (it.hasNext()) {
//                 Entry<Object, V> e = it.next();
//                 Object originalKey = unwrapKey(e.getKey());
//                 boolean keep = false;
//                 for (Object o : c) {
//                     if (keysEqual(originalKey, o)) {
//                         keep = true;
//                         break;
//                     }
//                 }
//                 if (!keep) {
//                     it.remove();
//                     changed = true;
//                 }
//             }
//             return changed;
//         }

        /**
         * Equality that is case‑insensitive for String keys.
         */
        private boolean keysEqual(Object a, Object b) {
            if (a == b)
                return true;
            if (a == null || b == null)
                return false;
            if (a instanceof String && b instanceof String)
                return ((String) a).equalsIgnoreCase((String) b);
            return a.equals(b);
        }

//         @Override
//         public int hashCode() {
//             int h = 0;
//             for (K k : this) {
//                 if (k == null)
//                     continue;
//                 if (k instanceof String) {
//                     // case‑insensitive hash – use lower‑case string's hashCode
//                     h += ((String) k).toLowerCase(Locale.ROOT).hashCode();
//                 } else {
//                     h += k.hashCode();
//                 }
//             }
//             return h;
//         }
    }

    /**
     * Set view of the entries.  The entry's key is the original key (String
     *  with original case, otherwise the key itself).
     */
//     private final class EntrySet extends AbstractSet<Entry<K, V>> {

//         @Override
//         public Iterator<Entry<K, V>> iterator() {
//             return new Iterator<Entry<K, V>>() {
// 
//                 private final Iterator<Entry<Object, V>> it = delegate.entrySet().iterator();
// 
//                 private Entry<Object, V> last = null;
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public Entry<K, V> next() {
//                     last = it.next();
//                     K key = unwrapKey(last.getKey());
//                     V value = last.getValue();
//                     return new SimpleEntry<>(key, value);
//                 }
// 
//                 @Override
//                 public void remove() {
//                     if (last == null)
//                         throw new IllegalStateException();
//                     it.remove();
//                     last = null;
//                 }
//             };
//         }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public void clear() {
            delegate.clear();
        }

//         @Override
//         public boolean contains(Object o) {
//             if (!(o instanceof Map.Entry))
//                 return false;
//             Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//             V v = CaseInsensitiveMap.this.get(e.getKey());
//             return Objects.equals(v, e.getValue());
//         }

//         @Override
//         public boolean remove(Object o) {
//             if (contains(o)) {
//                 Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//                 return CaseInsensitiveMap.this.remove(e.getKey()) != null;
//             }
//             return false;
//         }
    }

    /**
     * Wrapper that provides case‑insensitive {@code equals} and {@code hashCode}
     * while preserving the original string for iteration.
     */
    private static final class CaseInsensitiveString {

        private final String original;

        private final String lowered;

        // cached case‑insensitive hash
        private final int hash;

        CaseInsensitiveString(String s) {
            this.original = s;
            this.lowered = s == null ? null : s.toLowerCase(Locale.ROOT);
            this.hash = lowered == null ? 0 : lowered.hashCode();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o instanceof CaseInsensitiveString) {
                return lowered.equals(((CaseInsensitiveString) o).lowered);
            }
            if (o instanceof String) {
                return lowered.equals(((String) o).toLowerCase(Locale.ROOT));
            }
            return false;
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public String toString() {
            return original;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Populate the map with a mixture of cases for the generic tests
        map = new CaseInsensitiveMap<>();
        map.put("One", "1");
        map.put("Two", "2");
        map.put("Three", "3");
        // upper‑case key
        map.put("FOUR", "4");
        // mixed case key
        map.put("fIvE", "5");
        // also add a non‑String key to ensure it does not interfere
        // raw cast to satisfy generics
        map.put((String) (Object) Integer.valueOf(99), "numeric");
        keySet = map.keySet();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the static cache to its default value so other tests are not affected
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    /**
     * Adjust the length at which {@link CaseInsensitiveString} stops being
     * cached.  The implementation does not actually cache, but the method is
     * kept for compatibility with the original library.
     */
    public static void setMaxCacheLengthString(int max) {
        maxCacheLengthString = max;
    }

    /**
     * Wraps a key if it is a {@link String}.  Non‑String keys (including null)
     *  are returned unchanged.
     */
    private static Object wrapKey(Object key) {
        if (key instanceof String) {
            return new CaseInsensitiveString((String) key);
        }
        return key;
    }

    @Test
    void keySetSizeMatchesMapSize() {
        assertEquals(map.size(), keySet.size(), "keySet().size() should delegate to the underlying map size");
    }

    @Test
    void keySetContainsIsCaseInsensitive() {
        assertTrue(keySet.contains("one"));
        assertTrue(keySet.contains("ONE"));
        assertTrue(keySet.contains("OnE"));
        assertTrue(keySet.contains("four"));
        assertTrue(keySet.contains("FOUR"));
        assertTrue(keySet.contains("FiVe"));
        // not present
        assertFalse(keySet.contains("six"));
    }

    @Test
    void iteratorReturnsOriginalKeyCasing() {
        List<String> iterated = new ArrayList<>();
        for (String k : keySet) {
            iterated.add(k);
        }
        // The original case strings must be present exactly as they were inserted
        assertTrue(iterated.contains("One"));
        assertTrue(iterated.contains("Two"));
        assertTrue(iterated.contains("Three"));
        assertTrue(iterated.contains("FOUR"));
        assertTrue(iterated.contains("fIvE"));
    }

    @Test
    void removeViaKeySetUpdatesUnderlyingMap() {
        // different case
        boolean removed = keySet.remove("tWo");
        assertTrue(removed, "remove should succeed for a present key (case‑insensitive)");
        assertNull(map.get("Two"), "Underlying map must no longer contain the removed key");
        assertEquals(4, map.size(), "Map size must decrease after removal");
    }

    @Test
    void toArrayReturnsOriginalKeysAndHandlesExtraSpace() {
        // larger than needed
        String[] a = new String[10];
        String[] result = keySet.toArray(a);
        // The returned array should be the same instance we passed in
        assertSame(a, result, "When the supplied array is large enough, it should be returned");
        // Verify that the first 'size' elements contain the original keys (order is map‑dependent)
        Set<String> expected = new HashSet<>(Arrays.asList("One", "Two", "Three", "FOUR", "fIvE"));
        Set<String> actual = new HashSet<>();
        for (int i = 0; i < map.size(); i++) {
            actual.add(result[i]);
        }
        assertEquals(expected, actual, "Array contents must match the original keys");
        // The element immediately after the last entry must be null
        assertNull(result[map.size()], "Element after the last entry should be null");
    }

    @Test
    void hashCodeIsSumOfUnderlyingKeyHashCodes() {
        int expected = 0;
        for (String k : map.keySet()) {
            expected += k.hashCode();
        }
        assertEquals(expected, keySet.hashCode(), "keySet().hashCode() must be the sum of the hash codes of the underlying keys");
    }

    @Test
    void retainAllKeepsOnlySpecifiedKeysCaseInsensitively() {
        // Retain only "ONE" and "four" (different cases)
        Collection<String> toKeep = Arrays.asList("ONE", "four");
        boolean changed = keySet.retainAll(toKeep);
        assertTrue(changed, "retainAll should report a change when elements are removed");
        // After retainAll, only the two keys should remain
        assertEquals(2, map.size());
        assertTrue(map.containsKey("One"));
        assertTrue(map.containsKey("FOUR"));
        assertFalse(map.containsKey("Two"));
        assertFalse(map.containsKey("Three"));
        assertFalse(map.containsKey("fIvE"));
    }

    @Test
    void iteratorPreservesOriginalStringCase() {
        CaseInsensitiveMap<String, Integer> stringMap = new CaseInsensitiveMap<>();
        stringMap.put("Apple", 1);
        stringMap.put("Banana", 2);
        Set<String> ks = stringMap.keySet();
        List<String> iterated = new ArrayList<>();
        for (String s : ks) {
            iterated.add(s);
        }
        assertEquals(2, iterated.size());
        assertTrue(iterated.containsAll(Arrays.asList("Apple", "Banana")), "Iterator must return the original strings preserving case");
    }

    @Test
    void iteratorReturnsNonStringKeysUnchanged() {
        CaseInsensitiveMap<Integer, String> intMap = new CaseInsensitiveMap<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        Set<Integer> ks = intMap.keySet();
        List<Integer> iterated = new ArrayList<>();
        for (Integer i : ks) {
            iterated.add(i);
        }
        assertEquals(2, iterated.size());
        assertTrue(iterated.containsAll(Arrays.asList(1, 2)), "Iterator must return non‑String keys unchanged");
    }

    @Test
    void hashCodeSkipsNullKey() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put(null, "nullVal");
        m.put("Apple", "red");
        Set<String> ks = m.keySet();
        // null key is ignored
        int expected = "Apple".hashCode();
        assertEquals(expected, ks.hashCode(), "hashCode should sum only non‑null key hash codes");
    }

    @Test
    void hashCodeWithIntegerKeys() {
        CaseInsensitiveMap<Integer, String> m = new CaseInsensitiveMap<>();
        m.put(10, "ten");
        m.put(20, "twenty");
        Set<Integer> ks = m.keySet();
        int expected = Integer.valueOf(10).hashCode() + Integer.valueOf(20).hashCode();
        assertEquals(expected, ks.hashCode(), "hashCode should be the sum of integer key hash codes");
    }

    @Test
    void sizeEmptyMap() {
        CaseInsensitiveMap<String, String> empty = new CaseInsensitiveMap<>();
        assertEquals(0, empty.keySet().size(), "Empty map should report size 0");
    }

    @Test
    void containsNullKeyWhenPresent() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put(null, "nullVal");
        assertTrue(m.keySet().contains(null), "keySet().contains(null) must be true when null key exists");
    }

    @Test
    void containsNullKeyWhenAbsent() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        assertFalse(m.keySet().contains(null), "keySet().contains(null) must be false when no null key");
    }

    @Test
    void removeNullKeyWhenPresent() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put(null, "nullVal");
        boolean removed = m.keySet().remove(null);
        assertTrue(removed, "Removing existing null key should return true");
        assertFalse(m.containsKey(null), "Map must no longer contain the null key");
    }

    @Test
    void removeNullKeyWhenAbsent() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        boolean removed = m.keySet().remove(null);
        assertFalse(removed, "Removing non‑existent null key should return false");
    }

    @Test
    void iteratorRemoveUpdatesUnderlyingMap() {
        CaseInsensitiveMap<String, Integer> m = new CaseInsensitiveMap<>();
        m.put("Apple", 1);
        m.put("Banana", 2);
        Set<String> ks = m.keySet();
        Iterator<String> it = ks.iterator();
        assertTrue(it.hasNext());
        // could be Apple or Banana
        String first = it.next();
        // remove the element we just visited
        it.remove();
        assertEquals(1, m.size(), "Map size must decrease after iterator.remove()");
        assertFalse(ks.contains(first), "Set must not contain the removed element");
        // The removed element should also be absent from the map
        assertNull(m.get(first));
    }

    @Test
    void toArrayExactSizeReturnsSuppliedArray() {
        CaseInsensitiveMap<String, Integer> m = new CaseInsensitiveMap<>();
        m.put("Apple", 1);
        m.put("Banana", 2);
        Set<String> ks = m.keySet();
        String[] a = new String[2];
        String[] result = ks.toArray(a);
        assertSame(a, result, "When array length equals set size, the same array must be returned");
        Set<String> expected = new HashSet<>(Arrays.asList("Apple", "Banana"));
        Set<String> actual = new HashSet<>(Arrays.asList(result));
        assertEquals(expected, actual, "Array contents must match the keys");
    }

    @Test
    void toArrayNullArgumentThrowsNPE() {
        CaseInsensitiveMap<String, Integer> m = new CaseInsensitiveMap<>();
        m.put("Apple", 1);
        assertThrows(NullPointerException.class, () -> m.keySet().toArray((String[]) null), "Passing null to toArray(T[]) must throw NullPointerException");
    }

    @Test
    void toArrayArrayStoreExceptionOnTypeMismatch() {
        CaseInsensitiveMap<String, Integer> m = new CaseInsensitiveMap<>();
        m.put("Apple", 1);
        m.put("Banana", 2);
        Integer[] a = new Integer[2];
        assertThrows(ArrayStoreException.class, () -> m.keySet().toArray(a), "ArrayStoreException expected when array component type does not match key type");
    }

    @Test
    void hashCodeEmptyMapIsZero() {
        CaseInsensitiveMap<String, String> empty = new CaseInsensitiveMap<>();
        assertEquals(0, empty.keySet().hashCode(), "hashCode of an empty keySet must be 0");
    }

    @Test
    void containsNonStringKey() {
        CaseInsensitiveMap<Object, String> m = new CaseInsensitiveMap<>();
        m.put(42, "answer");
        assertTrue(m.keySet().contains(42), "contains should work for non‑String keys");
        assertFalse(m.keySet().contains(99), "contains should return false for absent non‑String keys");
    }

    @Test
    void removeNonStringKey() {
        CaseInsensitiveMap<Object, String> m = new CaseInsensitiveMap<>();
        m.put(42, "answer");
        assertTrue(m.keySet().remove(42), "Removing existing non‑String key should return true");
        assertFalse(m.containsKey(42), "Key must be removed from the underlying map");
        assertFalse(m.keySet().remove(99), "Removing absent non‑String key should return false");
    }

    @Test
    void iteratorNextOnEmptySetThrowsException() {
        CaseInsensitiveMap<String, String> empty = new CaseInsensitiveMap<>();
        Iterator<String> it = empty.keySet().iterator();
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

//     @Override
//     public int size() {
//         return delegate.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return delegate.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return delegate.containsKey(wrapKey(key));
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return delegate.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         return delegate.get(wrapKey(key));
//     }

//     @Override
//     public V put(K key, V value) {
//         return delegate.put(wrapKey(key), value);
//     }

//     @Override
//     public V remove(Object key) {
//         return delegate.remove(wrapKey(key));
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public void clear() {
//         delegate.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         return new KeySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return delegate.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new EntrySet();
//     }

    /**
     * Unwraps a key stored in the delegate map – returns the original String
     *  for {@link CaseInsensitiveString} wrappers, otherwise the key itself.
     */
    @SuppressWarnings("unchecked")
    private static <T> T unwrapKey(Object storedKey) {
        if (storedKey instanceof CaseInsensitiveString) {
            return (T) ((CaseInsensitiveString) storedKey).original;
        }
        return (T) storedKey;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        return entrySet().equals(((Map<?, ?>) o).entrySet());
    }

//     @Override
//     public int hashCode() {
//         // Sum of entry hash codes – matches AbstractMap contract
//         int h = 0;
//         for (Entry<K, V> e : entrySet()) h += e.hashCode();
//         return h;
//     }

    @Override
    public String toString() {
        return entrySet().toString();
    }
}