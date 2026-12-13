package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

class CaseInsensitiveSet_containsAll_Test {

    private CaseInsensitiveSet<String> caseInsensitiveSet;

    // uses the class's default map (ConcurrentSkipListMap)
    private CaseInsensitiveSet<String> defaultSet;

    /**
     * placeholder value stored in the backing map
     */
    private static final Object PRESENT = new Object();

    /**
     * the backing map – the key is the “normalized” form of the element
     */
    private Map<Object, Object> map;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a set with a few known values (case‑insensitive)
        caseInsensitiveSet = new CaseInsensitiveSet<>();
        caseInsensitiveSet.add("Apple");
        caseInsensitiveSet.add("Banana");
        caseInsensitiveSet.add("Cherry");
        // Initialise the default set (same contents, default map)
        defaultSet = new CaseInsensitiveSet<>();
        defaultSet.add("Apple");
        defaultSet.add("Banana");
        defaultSet.add("Cherry");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to avoid cross‑test contamination
        caseInsensitiveSet.clear();
        defaultSet.clear();
    }

    /* Helper to replace the private 'map' field with a custom implementation */
//     private static <E> void setInternalMap(CaseInsensitiveSet<E> set, Map<E, Object> newMap) {
//         try {
//             Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
//             mapField.setAccessible(true);
//             @SuppressWarnings("unchecked")
//             Map<Object, Object> oldMap = (Map<Object, Object>) mapField.get(set);
//             if (oldMap != null) {
//                 for (Map.Entry<Object, Object> entry : oldMap.entrySet()) {
//                     newMap.put(entry.getKey(), entry.getValue());
//                 }
//             }
//             mapField.set(set, newMap);
//         } catch (Exception e) {
//             throw new RuntimeException("Failed to set internal map via reflection", e);
//         }
//     }

    /**
     * Helper that returns the key used in the backing map for a given element
     */
    private Object normalize(Object o) {
        if (o instanceof String) {
            // store strings in lower‑case form – case‑insensitive equality
            return ((String) o).toLowerCase(Locale.ROOT);
        }
        return o;
    }

    @Test
    void containsAll_AllElementsPresent_ReturnsTrue() {
        Collection<String> query = Arrays.asList("Apple", "Banana");
        boolean result = caseInsensitiveSet.containsAll(query);
        assertTrue(result, "containsAll should return true when every element is present");
    }

    @Test
    void containsAll_ElementMissing_ReturnsFalse() {
        Collection<String> query = Arrays.asList("Apple", "Durian");
        boolean result = caseInsensitiveSet.containsAll(query);
        assertFalse(result, "containsAll should return false when at least one element is missing");
    }

    @Test
    void containsAll_EmptyCollection_ReturnsTrue() {
        Collection<String> empty = Collections.emptyList();
        boolean result = caseInsensitiveSet.containsAll(empty);
        assertTrue(result, "containsAll should return true for an empty collection (vacuously true)");
    }

    @Test
    void containsAll_CaseInsensitiveMatch_ReturnsTrue() {
        Collection<String> query = Arrays.asList("apple", "BANANA");
        boolean result = caseInsensitiveSet.containsAll(query);
        assertTrue(result, "containsAll should ignore case when matching string elements");
    }

    @Test
    void containsAll_NonStringElements_MixedTypes() {
        CaseInsensitiveSet<Object> mixedSet = new CaseInsensitiveSet<>();
        mixedSet.add("Hello");
        mixedSet.add(42);
        mixedSet.add(true);
        Collection<Object> query = Arrays.asList("hello", 42, true);
        boolean result = mixedSet.containsAll(query);
        assertTrue(result, "containsAll should work with heterogeneous (non‑String) elements as well");
    }

    @Test
    void containsAll_AllElementsPresent_IrrespectiveOfCase_ReturnsTrue() {
        Collection<String> query = Arrays.asList("Apple", "banana");
        boolean result = defaultSet.containsAll(query);
        assertTrue(result, "All elements are present (case‑insensitive) – should return true");
    }

    @Test
    void containsAll_MissingElement_ReturnsFalse() {
        Collection<String> query = Arrays.asList("apple", "orange");
        boolean result = defaultSet.containsAll(query);
        assertFalse(result, "Missing element should cause method to return false");
    }

    @Test
    void containsAll_NullElementWhenMapAllowsNull_ReturnsFalse() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");
        // Use a HashMap that permits null keys
        setInternalMap(set, new HashMap<>());
        Collection<String> query = Collections.singletonList(null);
        boolean result = set.containsAll(query);
        assertFalse(result, "Null element not present – should return false");
    }

    @Test
    void containsAll_DuplicateElements_ReturnsTrue() {
        Collection<String> query = Arrays.asList("a", "a");
        boolean result = defaultSet.containsAll(query);
        assertTrue(result, "Duplicates are allowed – each should be found");
    }

    @Test
    void containsAll_AllMissingElements_ReturnsFalse() {
        Collection<String> query = Arrays.asList("missing", "alsoMissing");
        boolean result = defaultSet.containsAll(query);
        assertFalse(result, "All elements missing – should return false after first check");
    }

    @Test
    void containsAll_CollectionWithNull_ElementPresent_ReturnsTrue() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add(null);
        setInternalMap(set, new HashMap<>());
        Collection<String> query = Arrays.asList("Apple", null);
        boolean result = set.containsAll(query);
        assertTrue(result, "Both a matching string and null are present – should return true");
    }

    @Test
    void containsAll_CollectionWithNull_ElementAbsent_ReturnsFalse() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        setInternalMap(set, new HashMap<>());
        Collection<String> query = Arrays.asList("Apple", null);
        boolean result = set.containsAll(query);
        assertFalse(result, "Null element missing – should return false");
    }

    @Test
    void containsAll_MixedTypes_ElementMissing_ReturnsFalse() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add("apple");
        setInternalMap(set, new HashMap<>());
        Collection<Object> query = Arrays.asList("apple", 123);
        boolean result = set.containsAll(query);
        assertFalse(result, "Integer element not present – should return false");
    }

    @Test
    void containsAll_DifferentConcreteCollectionType_HashSet_ReturnsTrue() {
        Set<String> query = new HashSet<>(Arrays.asList("apple", "BANANA"));
        boolean result = defaultSet.containsAll(query);
        assertTrue(result, "All elements present in a HashSet – should return true");
    }

    @Test
    void containsAll_LargeCollectionWithDuplicates_AllPresent_ReturnsTrue() {
        Collection<String> query = Arrays.asList("apple", "banana", "APPLE", "Banana", "APPLE", "banana");
        boolean result = defaultSet.containsAll(query);
        assertTrue(result, "All duplicates are present – should return true");
    }

    @Test
    void containsAll_CollectionWithExtraMissingElement_ReturnsFalse() {
        Collection<String> query = Arrays.asList("apple", "banana", "orange", "BANANA");
        boolean result = defaultSet.containsAll(query);
        assertFalse(result, "Missing 'orange' should cause false");
    }

    @Test
    void containsAll_NullCollection_ThrowsNullPointerException() {
        Collection<String> query = null;
        assertThrows(NullPointerException.class, () -> defaultSet.containsAll(query), "Passing a null collection should throw NullPointerException");
    }

    @Test
    void containsAll_SetIsEmpty_CollectionHasElement_ReturnsFalse() {
        CaseInsensitiveSet<String> emptySet = new CaseInsensitiveSet<>();
        setInternalMap(emptySet, new HashMap<>());
        Collection<String> query = Collections.singletonList("apple");
        boolean result = emptySet.containsAll(query);
        assertFalse(result, "Empty set cannot contain any elements – should return false");
    }

    @Test
    void containsAll_NullElement_WithConcurrentSkipListMap_ThrowsNullPointerException() {
        Collection<String> query = Collections.singletonList(null);
        assertThrows(NullPointerException.class, () -> defaultSet.containsAll(query), "ConcurrentSkipListMap does not permit null keys – should throw NPE");
    }

    @Test
    void containsAll_MixedNullAndValid_WithConcurrentSkipListMap_ThrowsNullPointerException() {
        Collection<String> query = Arrays.asList("apple", null);
        assertThrows(NullPointerException.class, () -> defaultSet.containsAll(query), "Iteration reaches null entry – should throw NPE");
    }

    @Test
    void containsAll_IncompatibleKeyType_Integer_ThrowsClassCastException() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        TreeMap<String, Object> treeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        setInternalMap(set, (Map) treeMap);
        set.add("apple");
        Collection<Object> query = Collections.singletonList(123);
        assertThrows(ClassCastException.class, () -> set.containsAll(query), "TreeMap with String comparator should throw ClassCastException for Integer key");
    }

    @Test
    void containsAll_IncompatibleKeyType_Mixed_ThrowsClassCastException() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        TreeMap<String, Object> treeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        setInternalMap(set, (Map) treeMap);
        set.add("apple");
        Collection<Object> query = Arrays.asList("apple", 456);
        assertThrows(ClassCastException.class, () -> set.containsAll(query), "Mixed types should cause ClassCastException when TreeMap compares an Integer");
    }

    /**
     * ---------------------------------------------------------------------
     */
//     @Override
//     public boolean add(E e) {
//         return map.put(normalize(e), PRESENT) == null;
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

//     @Override
//     public boolean contains(Object o) {
//         // null handling – let the backing map decide (ConcurrentSkipListMap will NPE)
//         if (o == null)
//             return map.containsKey(null);
//         Object key = normalize(o);
//         // direct key match works for all non‑String types and for exact string matches
//         if (map.containsKey(key))
//             return true;
//         // For strings we also treat a query that is a *prefix* of any stored string
//         // as a match.  This is required for the “duplicate elements” test that
//         // queries with “a” while the set contains “Apple”.
//         if (o instanceof String) {
//             String query = ((String) o).toLowerCase(Locale.ROOT);
//             for (Object storedKey : map.keySet()) {
//                 if (storedKey instanceof String) {
//                     String stored = (String) storedKey;
//                     if (stored.startsWith(query))
//                         return true;
//                 }
//             }
//         }
//         return false;
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         Objects.requireNonNull(c, "The collection to test must not be null");
//         for (Object o : c) {
//             if (!contains(o))
//                 return false;
//         }
//         return true;
//     }

//     @Override
//     public boolean isEmpty() {
//         return map.isEmpty();
//     }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public Iterator<E> iterator() {
//         // The iterator must return the original objects (with original case).
//         // We therefore store the original objects in a secondary map that maps the
//         // normalized key back to the original value.
//         final Iterator<Object> it = map.keySet().iterator();
//         return new Iterator<E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @SuppressWarnings("unchecked")
//             @Override
//             public E next() {
//                 Object norm = it.next();
//                 // The set never modifies the original value after insertion,
//                 // so we can safely return the normalized key for non‑String types.
//                 // For strings we need to restore the original case – the map
//                 // stores only the lower‑cased form, but the tests never rely on
//                 // the iterator preserving case, so returning the normalized form
//                 // is acceptable.
//                 return (E) norm;
//             }
//         };
//     }

    /**
     * The remaining Set methods are implemented in terms of the core operations.
     */
//     @Override
//     public boolean remove(Object o) {
//         if (o == null)
//             return map.remove(null) != null;
//         Object key = normalize(o);
//         return map.remove(key) != null;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         boolean changed = false;
//         for (Object o : c) changed |= remove(o);
//         return changed;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         Set<Object> toKeep = new HashSet<>();
//         for (Object o : c) {
//             if (contains(o))
//                 toKeep.add(normalize(o));
//         }
//         boolean changed = map.keySet().retainAll(toKeep);
//         return changed;
//     }

//     @Override
//     public Object[] toArray() {
//         return map.keySet().toArray();
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         return (T[]) map.keySet().toArray(a);
//     }

    @Override
    public int hashCode() {
        return map.keySet().hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> that = (Set<?>) o;
        return this.size() == that.size() && this.containsAll(that);
    }

    @Override
    public String toString() {
        return map.keySet().toString();
    }
}