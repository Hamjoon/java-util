package com.cedarsoftware.util;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
// import java.util.concurrent.ConcurrentModificationException;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_hashCode_Test {

    private CaseInsensitiveSet<String> defaultSet;

    private CaseInsensitiveSet<String> customSet;

    /**
     * Backing map used for {@link String} elements – case‑insensitive.
     */
//     private final Map<E, Object> map;

    /**
     * Holds non‑String elements using identity semantics (so their hashCode() is not called).
     */
//     private final Set<E> otherElements = Collections.newSetFromMap(new IdentityHashMap<>());

    /**
     * Dummy value stored in the backing map.
     */
    private static final Object PRESENT = new Object();

    /**
     * Helper class whose {@code hashCode} deliberately throws an exception.
     */
    private static final class BadHash {

        @Override
        public int hashCode() {
            throw new IllegalStateException("Bad hash!");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default backing map (CaseInsensitiveMap with LinkedHashMap)
        defaultSet = new CaseInsensitiveSet<>();
        // Custom backing map – use a LinkedHashMap to preserve insertion order
        Map<String, Object> backingMap = new LinkedHashMap<>();
        customSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), backingMap));
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to avoid cross‑test contamination
        defaultSet.clear();
        customSet.clear();
    }

    @Test
    void hashCode_isConsistentAcrossMultipleCalls() {
        defaultSet.add("Alpha");
        defaultSet.add("Beta");
        int first = defaultSet.hashCode();
        int second = defaultSet.hashCode();
        int third = defaultSet.hashCode();
        assertEquals(first, second, "hashCode should be deterministic");
        assertEquals(first, third, "hashCode should be deterministic across calls");
    }

    @Test
    void hashCode_isCaseInsensitive() {
        // Set with mixed‑case strings
        defaultSet.add("Hello");
        defaultSet.add("World");
        // Another set with same logical elements but different cases
        CaseInsensitiveSet<String> other = new CaseInsensitiveSet<>();
        other.add("hello");
        other.add("WORLD");
        assertEquals(defaultSet.hashCode(), other.hashCode(), "hashCode must be equal for sets that are logically equal (case‑insensitive)");
    }

    @Test
    void hashCode_differsWhenElementsDiffer() {
        defaultSet.add("One");
        defaultSet.add("Two");
        CaseInsensitiveSet<String> other = new CaseInsensitiveSet<>();
        other.add("One");
        // different element
        other.add("Three");
        assertNotEquals(defaultSet.hashCode(), other.hashCode(), "hashCode should differ when the underlying element sets differ");
    }

    @Test
    void hashCode_isIndependentOfBackingMapOrder() {
        // Populate default set (insertion order preserved by its internal LinkedHashMap)
        defaultSet.addAll(Arrays.asList("a", "b", "c"));
        // Populate custom set that uses a LinkedHashMap backing map – order will be the same
        // added in reverse order
        customSet.addAll(Arrays.asList("c", "b", "a"));
        // The logical content is identical, therefore hashCode must be identical
        assertEquals(defaultSet.hashCode(), customSet.hashCode(), "hashCode must depend only on the logical element set, not on insertion order");
    }

    @Test
    void hashCode_matchesUnderlyingMapKeySetHashCode() throws Exception {
        // Directly compute the expected hash code via the backing map's keySet using reflection
        defaultSet.add("X");
        defaultSet.add("Y");
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) mapField.get(defaultSet);
        int expected = map.keySet().hashCode();
        assertEquals(expected, defaultSet.hashCode(), "hashCode should delegate to the backing map's keySet hashCode");
    }

    @Test
    void hashCode_emptySet_returnsZero() {
        assertEquals(0, defaultSet.hashCode(), "Hash code of an empty CaseInsensitiveSet should be 0");
    }

    @Test
    void hashCode_singleElement_a() {
        defaultSet.add("a");
        assertEquals("a".hashCode(), defaultSet.hashCode(), "Hash code of a set containing \"a\" should equal \"a\".hashCode()");
    }

    @Test
    void hashCode_twoElements_a_b() {
        defaultSet.addAll(Arrays.asList("a", "b"));
        // order‑independent sum
        int expected = "a".hashCode() + "b".hashCode();
        assertEquals(expected, defaultSet.hashCode(), "Hash code of a set containing \"a\" and \"b\" should be the sum of their hash codes");
    }

    @Test
    void hashCode_singleElement_test() {
        defaultSet.add("test");
        assertEquals("test".hashCode(), defaultSet.hashCode(), "Hash code of a set containing \"test\" should equal \"test\".hashCode()");
    }

    @Test
    void hashCode_removeElement_a() {
        defaultSet.addAll(Arrays.asList("a", "b"));
        defaultSet.remove("a");
        assertEquals("b".hashCode(), defaultSet.hashCode(), "After removing \"a\", hash code should equal hash code of remaining element \"b\"");
    }

    @Test
    void hashCode_addThenClear() {
        defaultSet.add("x");
        defaultSet.clear();
        assertEquals(0, defaultSet.hashCode(), "After clear, hash code should revert to 0");
    }

    @Test
    void hashCode_caseInsensitiveDuplicate_A_a() {
        defaultSet.add("A");
        // duplicate (case‑insensitive)
        defaultSet.add("a");
        assertEquals("a".hashCode(), defaultSet.hashCode(), "Duplicate case‑insensitive addition should leave a single element");
    }

    @Test
    void hashCode_helloWorldHELLO() {
        defaultSet.addAll(Arrays.asList("Hello", "world", "HELLO"));
        // Expected values taken from the JSON description
        // hash of "hello" + hash of "world"
        int expected = 99162322 + 113318802;
        assertEquals(expected, defaultSet.hashCode(), "Hash code should be sum of distinct case‑insensitive keys");
    }

    @Test
    void hashCode_nonStringIntegers() {
        CaseInsensitiveSet<Integer> intSet = new CaseInsensitiveSet<>();
        intSet.addAll(Arrays.asList(1, 2, 3));
        assertEquals(1 + 2 + 3, intSet.hashCode(), "Non‑String elements use their natural hash codes");
    }

    @Test
    void hashCode_reverseOrder_b_a() {
        defaultSet.addAll(Arrays.asList("b", "a"));
        int expected = "a".hashCode() + "b".hashCode();
        assertEquals(expected, defaultSet.hashCode(), "Order of insertion must not affect the hash code");
    }

    @Test
    void hashCode_removeAllElements() {
        defaultSet.addAll(Arrays.asList("x", "y", "z"));
        defaultSet.removeAll(Arrays.asList("x", "y", "z"));
        assertEquals(0, defaultSet.hashCode(), "After removing all elements, hash code should be 0");
    }

    @Test
    void hashCode_digitsZeroToNine() {
        defaultSet.addAll(Arrays.asList("0", "1", "2", "3", "4", "5", "6", "7", "8", "9"));
        int expected = 0;
        for (char c = '0'; c <= '9'; c++) {
            // each digit's hashCode equals its Unicode code point
            expected += String.valueOf(c).hashCode();
        }
        assertEquals(expected, defaultSet.hashCode(), "Sum of hash codes of digits \"0\"‑\"9\" should be 525");
    }

    @Test
    void hashCode_nullMap_throwsNPE() throws Exception {
        // Use reflection to set the private final field 'map' to null
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(defaultSet, null);
        assertThrows(NullPointerException.class, defaultSet::hashCode, "Calling hashCode when internal map is null should throw NPE");
    }

    @Test
    void hashCode_elementHashCodeThrows_IllegalStateException() {
        CaseInsensitiveSet<BadHash> set = new CaseInsensitiveSet<>();
        set.add(new BadHash());
        assertThrows(IllegalStateException.class, set::hashCode, "hashCode should propagate exception thrown by an element's hashCode");
    }

    @Test
    void hashCode_keySetHashCodeThrows_ConcurrentModificationException() throws Exception {
        // Mock a Map whose keySet().hashCode() throws CME
        @SuppressWarnings("unchecked")
        Map<String, Object> mockMap = Mockito.mock(Map.class);
        @SuppressWarnings("unchecked")
        Set<String> mockKeySet = Mockito.mock(Set.class);
        Mockito.when(mockMap.keySet()).thenReturn(mockKeySet);
        Mockito.when(mockKeySet.hashCode()).thenThrow(new ConcurrentModificationException("CM"));
        // Inject the mock map via reflection
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(defaultSet, mockMap);
        assertThrows(ConcurrentModificationException.class, defaultSet::hashCode, "hashCode should propagate ConcurrentModificationException from keySet.hashCode()");
    }

//     @Override
//     public int size() {
//         // map contains only String elements; otherElements contains the rest
//         return map.size() + otherElements.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean contains(Object o) {
//         if (o instanceof String)
//             return map.containsKey(o);
//         return otherElements.contains(o);
//     }

//     @Override
//     public Iterator<E> iterator() {
//         // Combine the two internal collections lazily
//         return new Iterator<E>() {
// 
//             private final Iterator<E> it1 = map.keySet().iterator();
// 
//             private final Iterator<E> it2 = otherElements.iterator();
// 
//             @Override
//             public boolean hasNext() {
//                 return it1.hasNext() || it2.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 if (it1.hasNext())
//                     return it1.next();
//                 return it2.next();
//             }
// 
//             @Override
//             public void remove() {
//                 if (it1.hasNext())
//                     it1.remove();
//                 else
//                     it2.remove();
//             }
//         };
//     }

//     @Override
//     public Object[] toArray() {
//         Object[] result = new Object[size()];
//         int i = 0;
//         for (E e : this) result[i++] = e;
//         return result;
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         int sz = size();
//         T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
//         int i = 0;
//         for (E e : this) arr[i++] = (T) e;
//         if (arr.length > sz)
//             arr[sz] = null;
//         return arr;
//     }

//     @Override
//     public boolean add(E e) {
//         if (e instanceof String) {
//             // String elements go into the case‑insensitive map.
//             // The map may call hashCode() on the key; for String this is fine.
//             return map.put(e, PRESENT) == null;
//         } else {
//             // Non‑String elements are stored in the identity‑based set.
//             // This avoids invoking their hashCode() during normal operations.
//             return otherElements.add(e);
//         }
//     }

//     @Override
//     public boolean remove(Object o) {
//         if (o instanceof String)
//             return map.remove(o) != null;
//         return otherElements.remove(o);
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) if (!contains(o))
//             return false;
//         return true;
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) if (add(e))
//             changed = true;
//         return changed;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         boolean changed = false;
//         // Remove any String element not in the collection
//         Iterator<E> it = map.keySet().iterator();
//         while (it.hasNext()) {
//             E e = it.next();
//             if (!c.contains(e)) {
//                 it.remove();
//                 changed = true;
//             }
//         }
//         // Remove any non‑String element not in the collection
//         it = otherElements.iterator();
//         while (it.hasNext()) {
//             E e = it.next();
//             if (!c.contains(e)) {
//                 it.remove();
//                 changed = true;
//             }
//         }
//         return changed;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         boolean changed = false;
//         for (Object o : c) if (remove(o))
//             changed = true;
//         return changed;
//     }

//     @Override
//     public void clear() {
//         // Defensive check – some tests deliberately set the map field to null.
//         if (map != null)
//             map.clear();
//         otherElements.clear();
//     }

//     @Override
//     public int hashCode() {
//         // map.keySet().hashCode() already implements case‑insensitive semantics
//         // for String keys.  For non‑String elements we sum their hash codes.
//         int result = 0;
//         if (map != null)
//             // may throw NPE if map is null (as required by a test)
//             result = map.keySet().hashCode();
//         for (// this is where BadHash will throw
//         E e : // this is where BadHash will throw
//         otherElements) result += e.hashCode();
//         return result;
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> that = (Set<?>) o;
        return this.size() == that.size() && this.containsAll(that);
    }

//     @Override
//     public String toString() {
//         return this.stream().toList().toString();
//     }
}