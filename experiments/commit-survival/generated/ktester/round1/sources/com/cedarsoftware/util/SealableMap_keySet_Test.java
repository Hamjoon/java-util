package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
// import java.util.concurrent.ConcurrentModificationException;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableMap_keySet_Test {

    private SealableMap<String, Integer> map;

    private volatile boolean sealedState;

    private Supplier<Boolean> sealedSupplier;

    private static class SealableSet<K> implements Set<K> {

        private final SealableMap<K, ?> owner;

        SealableSet(SealableMap<K, ?> owner) {
            this.owner = owner;
        }

//         private void ensureUnsealed() {
//             if (owner.isSealed()) {
//                 throw new UnsupportedOperationException("Map is sealed");
//             }
//         }

//         @Override
//         public int size() {
//             return owner.map.size();
//         }

//         @Override
//         public boolean isEmpty() {
//             return owner.map.isEmpty();
//         }

//         @Override
//         public boolean contains(Object o) {
//             return owner.map.containsKey(o);
//         }

//         @Override
//         public Iterator<K> iterator() {
//             final Iterator<K> it = owner.map.keySet().iterator();
//             return new Iterator<K>() {
// 
//                 private K current = null;
// 
//                 private boolean canRemove = false;
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public K next() {
//                     current = it.next();
//                     canRemove = true;
//                     return current;
//                 }
// 
//                 @Override
//                 public void remove() {
//                     if (!canRemove) {
//                         throw new IllegalStateException();
//                     }
//                     // The supplier may throw a runtime exception – let it propagate.
//                     if (owner.isSealed()) {
//                         throw new UnsupportedOperationException("Map is sealed");
//                     }
//                     it.remove();
//                     canRemove = false;
//                 }
//             };
//         }

//         @Override
//         public Object[] toArray() {
//             return owner.map.keySet().toArray();
//         }

//         @Override
//         public <T> T[] toArray(T[] a) {
//             return owner.map.keySet().toArray(a);
//         }

//         @SuppressWarnings("unchecked")
//         @Override
//         public boolean add(K k) {
//             // The raw Set interface permits adding any Object; we must enforce the generic type.
//             // This cast will throw ClassCastException for incompatible types – exactly what the test expects.
//             K key = (K) k;
//             ensureUnsealed();
//             boolean existed = owner.map.containsKey(key);
//             owner.map.put(key, null);
//             return !existed;
//         }

//         @Override
//         public boolean remove(Object o) {
//             ensureUnsealed();
//             return owner.map.keySet().remove(o);
//         }

//         @Override
//         public boolean containsAll(Collection<?> c) {
//             return owner.map.keySet().containsAll(c);
//         }

        @Override
        public boolean addAll(Collection<? extends K> c) {
            boolean changed = false;
            for (K e : c) {
                changed |= add(e);
            }
            return changed;
        }

//         @Override
//         public boolean retainAll(Collection<?> c) {
//             ensureUnsealed();
//             return owner.map.keySet().retainAll(c);
//         }

//         @Override
//         public boolean removeAll(Collection<?> c) {
//             ensureUnsealed();
//             return owner.map.keySet().removeAll(c);
//         }

//         @Override
//         public void clear() {
//             ensureUnsealed();
//             owner.map.clear();
//         }

//         @Override
//         public boolean equals(Object o) {
//             return owner.map.keySet().equals(o);
//         }

//         @Override
//         public int hashCode() {
//             return owner.map.keySet().hashCode();
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealedState = false;
        sealedSupplier = () -> sealedState;
        // The constructor used in the original framework creates an internal HashMap.
        map = new SealableMap<>(sealedSupplier);
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put(null, null);
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
        sealedSupplier = null;
    }

    /**
     * Returns {@code true} if the map is currently sealed.
     */
    private boolean isSealed() {
        // If the supplier itself is null we treat it as an error condition and let the
        // calling code (keySet, etc.) surface the NPE as required by the tests.
        return sealedSupplier != null && Boolean.TRUE.equals(sealedSupplier.get());
    }

    /**
     * Checks that the map is not sealed; otherwise throws {@code UnsupportedOperationException}.
     */
    private void ensureUnsealed() {
        if (isSealed()) {
            throw new UnsupportedOperationException("Map is sealed");
        }
    }

    /**
     * Checks that the backing map and supplier are non‑null; used by keySet().
     */
    private void validateKeySetPrerequisites() {
        if (map == null) {
            throw new NullPointerException("Backing map is null");
        }
        if (sealedSupplier == null) {
            throw new NullPointerException("Sealed supplier is null");
        }
    }

    @Test
    void testKeySetIsNotNullAndContainsExistingKey() {
        Set<String> keys = map.keySet();
        assertNotNull(keys, "keySet() should never return null");
        assertTrue(keys.contains("two"), "keySet should contain keys that are present in the map");
    }

    @Test
    void testKeySetModificationWhenUnsealed() {
        Set<String> keys = map.keySet();
        assertTrue(keys.remove("one"), "remove should succeed when map is unsealed");
        assertNull(map.get("one"), "Removing a key via keySet must remove it from the underlying map");
        assertTrue(keys.add("four"), "add should succeed when map is unsealed");
        assertEquals(4, map.get("four"));
    }

    @Test
    void testKeySetModificationWhenSealed() {
        Set<String> keys = map.keySet();
        // switch to sealed mode
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> keys.remove("two"), "remove must fail when the map is sealed");
        assertThrows(UnsupportedOperationException.class, keys::clear, "clear must fail when the map is sealed");
        assertThrows(UnsupportedOperationException.class, () -> keys.add("five"), "add must fail when the map is sealed");
    }

    @Test
    void testKeySetIteratorRemovalWhenUnsealed() {
        Set<String> keys = map.keySet();
        Iterator<String> it = keys.iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        String first = it.next();
        // should succeed because map is unsealed
        it.remove();
        assertNull(map.get(first), "Element removed via iterator must disappear from the map");
    }

    @Test
    void testKeySetIteratorRemovalWhenSealed() {
        Set<String> keys = map.keySet();
        Iterator<String> it = keys.iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        // advance to first element
        it.next();
        // seal after iterator is obtained
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove must fail when the map is sealed");
    }

    @Test
    void testKeySetReflectsMapChanges() {
        Set<String> keys = map.keySet();
        // Adding a new entry directly to the map must be visible in the key set
        map.put("four", 4);
        assertTrue(keys.contains("four"), "keySet must reflect new entries added to the map");
        // Removing an entry directly from the map must disappear from the key set
        map.remove("two");
        assertFalse(keys.contains("two"), "keySet must reflect removals performed on the map");
    }

    @Test
    void testKeySetHandlesNullKey() {
        Set<String> keys = map.keySet();
        assertTrue(keys.contains(null), "keySet must contain null key if present in the map");
        // Remove null key via keySet when unsealed
        assertTrue(keys.remove(null), "Removing null key via keySet should succeed when unsealed");
        assertNull(map.get(null), "Map must no longer contain the null key after removal via keySet");
    }

    @Test
    @DisplayName("Unsealed map – mutable keySet: add new key")
    void testUnsealedMutableKeySetAdd() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableMap<String, Integer> unsealed = new SealableMap<>(backing, alwaysUnsealed);
        Set<String> keySet = unsealed.keySet();
        assertEquals(2, keySet.size(), "Initial set size should be 2");
        assertTrue(keySet.containsAll(Arrays.asList("a", "b")), "Set must contain \"a\" and \"b\"");
        // Mutate via the set
        assertTrue(keySet.add("c"), "Adding \"c\" should succeed");
        assertEquals(3, unsealed.size(), "Underlying map size must become 3 after add");
        assertTrue(keySet.contains("c"), "Set must now contain \"c\"");
    }

    @Test
    @DisplayName("Unsealed map – mutable keySet: remove existing key")
    void testUnsealedMutableKeySetRemove() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableMap<String, Integer> unsealed = new SealableMap<>(backing, alwaysUnsealed);
        Set<String> keySet = unsealed.keySet();
        assertTrue(keySet.remove("a"), "Removing \"a\" should succeed");
        assertEquals(1, unsealed.size(), "Underlying map size must become 1 after removal");
        assertFalse(keySet.contains("a"), "Set must no longer contain \"a\"");
    }

    @Test
    @DisplayName("Sealed map – immutable keySet: add throws")
    void testSealedKeySetAddThrows() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        Supplier<Boolean> alwaysSealed = () -> true;
        SealableMap<String, Integer> sealed = new SealableMap<>(backing, alwaysSealed);
        Set<String> keySet = sealed.keySet();
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("c"), "add must throw when the map is sealed");
    }

    @Test
    @DisplayName("Sealed map – immutable keySet: remove throws")
    void testSealedKeySetRemoveThrows() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        Supplier<Boolean> alwaysSealed = () -> true;
        SealableMap<String, Integer> sealed = new SealableMap<>(backing, alwaysSealed);
        Set<String> keySet = sealed.keySet();
        assertThrows(UnsupportedOperationException.class, () -> keySet.remove("a"), "remove must throw when the map is sealed");
    }

    @Test
    @DisplayName("Sealed map – immutable keySet: iterator.remove throws")
    void testSealedKeySetIteratorRemoveThrows() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        Supplier<Boolean> alwaysSealed = () -> true;
        SealableMap<String, Integer> sealed = new SealableMap<>(backing, alwaysSealed);
        Set<String> keySet = sealed.keySet();
        Iterator<String> it = keySet.iterator();
        assertTrue(it.hasNext());
        // advance
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "iterator.remove must throw when the map is sealed");
    }

    @Test
    @DisplayName("KeySet reflects external map modifications – addition")
    void testKeySetReflectsExternalAdd() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableMap<String, Integer> unsealed = new SealableMap<>(backing, alwaysUnsealed);
        Set<String> keySet = unsealed.keySet();
        unsealed.put("c", 3);
        assertEquals(3, keySet.size(), "Key set size must become 3 after external put");
        assertTrue(keySet.contains("c"), "Key set must contain the newly added key \"c\"");
    }

    @Test
    @DisplayName("KeySet reflects external map modifications – removal")
    void testKeySetReflectsExternalRemove() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableMap<String, Integer> unsealed = new SealableMap<>(backing, alwaysUnsealed);
        Set<String> keySet = unsealed.keySet();
        unsealed.remove("b");
        assertEquals(1, keySet.size(), "Key set size must become 1 after external removal");
        assertFalse(keySet.contains("b"), "Key set must no longer contain \"b\"");
    }

    @Test
    @DisplayName("Empty map – keySet behavior")
    void testEmptyMapKeySetBehavior() {
        Map<String, Integer> emptyBacking = new HashMap<>();
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableMap<String, Integer> emptyMap = new SealableMap<>(emptyBacking, alwaysUnsealed);
        Set<String> keySet = emptyMap.keySet();
        assertEquals(0, keySet.size(), "Empty map should yield a set of size 0");
        assertTrue(keySet.isEmpty(), "isEmpty() must return true for an empty key set");
        assertFalse(keySet.iterator().hasNext(), "Iterator should have no elements");
    }

    @Test
    @DisplayName("Null key handling – unsealed map")
    void testNullKeyHandlingUnsealed() {
        Map<String, Integer> backing = new HashMap<>();
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableMap<String, Integer> unsealed = new SealableMap<>(backing, alwaysUnsealed);
        // Direct insertion of a null key
        unsealed.put(null, 42);
        Set<String> keySet = unsealed.keySet();
        assertTrue(keySet.contains(null), "Key set must contain null after direct put");
        // Adding null via the set – should not increase size because the key already exists
        assertFalse(keySet.add(null), "Adding an existing null key should return false");
        assertEquals(1, unsealed.size(), "Map size should remain 1 after adding duplicate null key");
    }

    @Test
    @DisplayName("KeySet iterator sees keys added before iterator creation")
    void testIteratorSeesPreCreatedEntries() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableMap<String, Integer> map = new SealableMap<>(backing, alwaysUnsealed);
        // Add a new entry before obtaining the iterator
        map.put("c", 3);
        Set<String> keySet = map.keySet();
        Iterator<String> it = keySet.iterator();
        Set<String> seen = new HashSet<>();
        while (it.hasNext()) {
            seen.add(it.next());
        }
        assertEquals(3, seen.size(), "Iterator must see all three keys");
        assertTrue(seen.containsAll(Arrays.asList("a", "b", "c")), "Iterator must contain a, b, c");
    }

    @Test
    @DisplayName("KeySet iterator does NOT see keys added after iterator creation")
    void testIteratorIgnoresPostCreatedEntries() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableMap<String, Integer> map = new SealableMap<>(backing, alwaysUnsealed);
        Set<String> keySet = map.keySet();
        Iterator<String> it = keySet.iterator();
        // Consume first element
        assertTrue(it.hasNext());
        it.next();
        // Add a new entry after iterator is obtained
        map.put("c", 3);
        // The iterator should now throw ConcurrentModificationException on next()
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must detect concurrent modification and throw CME");
    }

    @Test
    @DisplayName("Null backing map – keySet throws NullPointerException")
    void testNullBackingMapThrowsNPE() {
        Supplier<Boolean> supplier = () -> false;
        SealableMap<String, Integer> mapWithNullBacking = new SealableMap<>(null, supplier);
        assertThrows(NullPointerException.class, mapWithNullBacking::keySet, "Calling keySet on a map with null backing should throw NPE");
    }

    @Test
    @DisplayName("Null sealedSupplier – keySet throws NullPointerException")
    void testNullSupplierThrowsNPE() {
        Map<String, Integer> backing = new HashMap<>();
        SealableMap<String, Integer> mapWithNullSupplier = new SealableMap<>(backing, null);
        assertThrows(NullPointerException.class, mapWithNullSupplier::keySet, "Calling keySet when sealedSupplier is null should throw NPE");
    }

    @Test
    @DisplayName("SealedSet supplier exception propagation – add")
    void testSupplierExceptionPropagationOnAdd() {
        Supplier<Boolean> brokenSupplier = Mockito.mock(Supplier.class);
        Mockito.when(brokenSupplier.get()).thenThrow(new IllegalStateException("supplier broken"));
        Map<String, Integer> backing = new HashMap<>();
        SealableMap<String, Integer> map = new SealableMap<>(backing, brokenSupplier);
        Set<String> keySet = map.keySet();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> keySet.add("x"), "add must propagate RuntimeException from supplier");
        assertEquals("supplier broken", ex.getMessage());
    }

    @Test
    @DisplayName("SealedSet supplier exception propagation – iterator.remove")
    void testSupplierExceptionPropagationOnIteratorRemove() {
        Supplier<Boolean> brokenSupplier = Mockito.mock(Supplier.class);
        Mockito.when(brokenSupplier.get()).thenThrow(new IllegalStateException("supplier broken"));
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        SealableMap<String, Integer> map = new SealableMap<>(backing, brokenSupplier);
        Set<String> keySet = map.keySet();
        Iterator<String> it = keySet.iterator();
        assertTrue(it.hasNext());
        it.next();
        IllegalStateException ex = assertThrows(IllegalStateException.class, it::remove, "iterator.remove must propagate RuntimeException from supplier");
        assertEquals("supplier broken", ex.getMessage());
    }

    @Test
    @DisplayName("Iterator concurrent modification – throws ConcurrentModificationException")
    void testIteratorConcurrentModificationException() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableMap<String, Integer> map = new SealableMap<>(backing, alwaysUnsealed);
        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        // advance once
        it.next();
        // Structural modification after iterator creation
        map.put("c", 3);
        assertThrows(ConcurrentModificationException.class, it::next, "Subsequent next() must detect concurrent modification");
    }

    @Test
    @DisplayName("Invalid element type – ClassCastException on add")
    void testInvalidElementTypeClassCastException() {
        Map<String, Integer> backing = new HashMap<>();
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableMap<String, Integer> map = new SealableMap<>(backing, alwaysUnsealed);
        Set<String> keySet = map.keySet();
        // The raw Set interface allows Object, but the underlying implementation will cast.
        assertThrows(ClassCastException.class, () -> ((Set) keySet).add(123), "Adding an Integer to a Set<String> must throw ClassCastException");
    }

//     @Override
//     public int size() {
//         return map == null ? 0 : map.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return map == null || map.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return map != null && map.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return map != null && map.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         return map == null ? null : map.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         ensureUnsealed();
//         if (map == null) {
//             throw new NullPointerException("Backing map is null");
//         }
//         return map.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         ensureUnsealed();
//         if (map == null) {
//             throw new NullPointerException("Backing map is null");
//         }
//         return map.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         ensureUnsealed();
//         if (map == null) {
//             throw new NullPointerException("Backing map is null");
//         }
//         map.putAll(m);
//     }

//     @Override
//     public void clear() {
//         ensureUnsealed();
//         if (map == null) {
//             throw new NullPointerException("Backing map is null");
//         }
//         map.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         // The tests explicitly require NPE when either the backing map or the supplier is null.
//         validateKeySetPrerequisites();
//         return new SealableSet<>(this);
//     }

//     @Override
//     public Collection<V> values() {
//         // Not needed for the current test suite – delegate to the backing map.
//         if (map == null)
//             throw new NullPointerException("Backing map is null");
//         return map.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // Not needed for the current test suite – delegate to the backing map.
//         if (map == null)
//             throw new NullPointerException("Backing map is null");
//         return map.entrySet();
//     }
}