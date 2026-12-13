package com.cedarsoftware.util;

import java.util.*;
import java.io.Serializable;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentSet_removeAll_Test implements Set<E>, Serializable {

    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> stringSet;

    private static final long serialVersionUID = 1L;

    /**
     * Sentinel used to represent a real {@code null} key inside the map.
     */
    private static final Object NULL_ITEM = new Object();

    /**
     * The backing map – the value is a dummy Boolean.
     */
    private final ConcurrentHashMap<Object, Boolean> map = new ConcurrentHashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        intSet.clear();
        stringSet.clear();
    }

    /**
     * Helper that converts a possibly {@code null} element to the internal key.
     */
//     private Object maskNull(E e) {
//         return e == null ? NULL_ITEM : e;
//     }

//     @Test
//     void removeAllShouldDeleteExistingElementsAndReturnTrue() {
//         intSet.addAll(Arrays.asList(1, 2, 3, 4));
//         boolean modified = intSet.removeAll(Arrays.asList(1, 3, 5));
//         assertTrue(modified);
//         assertFalse(intSet.contains(1));
//         assertFalse(intSet.contains(3));
//         assertTrue(intSet.contains(2));
//         assertTrue(intSet.contains(4));
//         assertEquals(2, intSet.size());
//     }

//     @Test
//     void removeAllShouldReturnFalseWhenNoElementsMatch() {
//         intSet.addAll(Arrays.asList(10, 20, 30));
//         boolean modified = intSet.removeAll(Arrays.asList(1, 2, 3));
//         assertFalse(modified);
//         assertEquals(3, intSet.size());
//         assertTrue(intSet.containsAll(Arrays.asList(10, 20, 30)));
//     }

//     @Test
//     void removeAllWithEmptyCollectionDoesNothing() {
//         intSet.addAll(Arrays.asList(5, 6));
//         boolean modified = intSet.removeAll(Collections.emptyList());
//         assertFalse(modified);
//         assertEquals(2, intSet.size());
//         assertTrue(intSet.containsAll(Arrays.asList(5, 6)));
//     }

//     @Test
//     void removeAllShouldHandleNullElements() {
//         stringSet.addAll(Arrays.asList("a", null, "b"));
//         boolean modified = stringSet.removeAll(Arrays.asList(null, "c"));
//         assertTrue(modified);
//         assertFalse(stringSet.contains(null));
//         assertTrue(stringSet.containsAll(Arrays.asList("a", "b")));
//         assertEquals(2, stringSet.size());
//     }

//     @Test
//     void removeAllShouldBeIdempotentWithDuplicateElementsInArgument() {
//         intSet.addAll(Arrays.asList(1, 2, 3));
//         List<Integer> dupList = Arrays.asList(2, 2, 2);
//         boolean firstCall = intSet.removeAll(dupList);
//         boolean secondCall = intSet.removeAll(dupList);
//         assertTrue(firstCall);
//         assertFalse(secondCall);
//         assertFalse(intSet.contains(2));
//         assertEquals(2, intSet.size());
//     }

//     @Test
//     void removeAllEmptyCollectionShouldReturnFalse() {
//         stringSet.addAll(Arrays.asList("a", "b"));
//         boolean modified = stringSet.removeAll(Collections.emptyList());
//         assertFalse(modified);
//         assertEquals(2, stringSet.size());
//     }

//     @Test
//     void removeAllNoMatchingElementsShouldReturnFalse() {
//         stringSet.addAll(Arrays.asList("a", "b"));
//         boolean modified = stringSet.removeAll(Arrays.asList("c", "d"));
//         assertFalse(modified);
//         assertEquals(2, stringSet.size());
//         assertTrue(stringSet.containsAll(Arrays.asList("a", "b")));
//     }

//     @Test
//     void removeAllSomeMatchingElementsShouldReturnTrue() {
//         stringSet.addAll(Arrays.asList("a", "b", "c"));
//         boolean modified = stringSet.removeAll(Arrays.asList("b", "d"));
//         assertTrue(modified);
//         assertFalse(stringSet.contains("b"));
//         assertTrue(stringSet.containsAll(Arrays.asList("a", "c")));
//         assertEquals(2, stringSet.size());
//     }

//     @Test
//     void removeAllAllMatchingElementsShouldClearSetAndReturnTrue() {
//         stringSet.addAll(Arrays.asList("x", "y"));
//         boolean modified = stringSet.removeAll(Arrays.asList("x", "y"));
//         assertTrue(modified);
//         assertTrue(stringSet.isEmpty());
//     }

//     @Test
//     void removeAllDuplicateEntriesInArgument() {
//         intSet.addAll(Arrays.asList(1, 2));
//         boolean modified = intSet.removeAll(Arrays.asList(2, 2, 3));
//         assertTrue(modified);
//         assertFalse(intSet.contains(2));
//         assertTrue(intSet.contains(1));
//         assertEquals(1, intSet.size());
//     }

//     @Test
//     void removeAllNullCollectionArgumentShouldThrowNPE() {
//         intSet.addAll(Arrays.asList(1, 2, 3));
//         assertThrows(NullPointerException.class, () -> intSet.removeAll(null));
//     }

//     @Test
//     void removeAllCollectionContainingNullElementShouldThrowNPE() {
//         intSet.addAll(Arrays.asList(1, 2, 3));
//         List<Integer> listWithNull = Arrays.asList((Integer) null);
//         assertThrows(NullPointerException.class, () -> intSet.removeAll(listWithNull));
//     }

//     @Test
//     void removeAllEmptySetWithNonEmptyCollectionShouldReturnFalse() {
//         boolean modified = intSet.removeAll(Arrays.asList(5));
//         assertFalse(modified);
//         assertTrue(intSet.isEmpty());
//     }

//     @Test
//     void removeAllSelfCollectionShouldEmptySetAndReturnTrue() {
//         intSet.addAll(Arrays.asList(1, 2, 3));
//         boolean modified = intSet.removeAll(intSet);
//         assertTrue(modified);
//         assertTrue(intSet.isEmpty());
//     }

//     @Test
//     void removeAllMixedTypesShouldIgnoreIncompatibleElements() {
//         stringSet.addAll(Arrays.asList("a", "b"));
//         assertThrows(ClassCastException.class, () -> stringSet.removeAll(Arrays.asList(1, "a")));
//     }

//     @Test
//     void removeAllUnmodifiableCollectionShouldRemoveMatchingElements() {
//         stringSet.addAll(Arrays.asList("p", "q", "r"));
//         List<String> unmodifiable = Collections.unmodifiableList(Arrays.asList("p", "q"));
//         boolean modified = stringSet.removeAll(unmodifiable);
//         assertTrue(modified);
//         assertEquals(1, stringSet.size());
//         assertTrue(stringSet.contains("r"));
//     }

//     @Test
//     void removeAllLargeCollectionPartiallyMatching() {
//         stringSet.addAll(Arrays.asList("a", "c", "e", "g", "i"));
//         List<String> large = Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h", "i", "j");
//         boolean modified = stringSet.removeAll(large);
//         assertTrue(modified);
//         assertTrue(stringSet.isEmpty());
//     }

//     @Test
//     void removeAllCollectionIteratorThrowsRuntimeException() {
//         @SuppressWarnings("unchecked")
//         Collection<Object> badCollection = mock(Collection.class);
//         Iterator<Object> badIterator = mock(Iterator.class);
//         when(badCollection.iterator()).thenReturn(badIterator);
//         when(badIterator.hasNext()).thenReturn(true);
//         when(badIterator.next()).thenThrow(new RuntimeException("iterator failure"));
//         intSet.addAll(Arrays.asList(1, 2, 3));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> intSet.removeAll(badCollection));
//         assertEquals("iterator failure", ex.getMessage());
//     }

//     @Test
//     void removeAllCollectionWithWrongElementTypeShouldThrowClassCastException() {
//         ConcurrentSet<Integer> numericSet = new ConcurrentSet<>();
//         numericSet.addAll(Arrays.asList(1, 2, 3));
//         List<String> stringList = Arrays.asList("a");
//         assertThrows(ClassCastException.class, () -> numericSet.removeAll(stringList));
//     }

    /**
     * Reverse operation of {@link #maskNull(Object)}.
     */
//     @SuppressWarnings("unchecked")
//     private E unmaskNull(Object o) {
//         return o == NULL_ITEM ? null : (E) o;
//     }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return map.containsKey(o == null ? NULL_ITEM : o);
    }

//     @Override
//     public Iterator<E> iterator() {
//         final Iterator<Object> it = map.keySet().iterator();
//         return new Iterator<E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 return unmaskNull(it.next());
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public Object[] toArray() {
//         int sz = size();
//         T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
//         int i = 0;
//         for (E e : this) {
//             arr[i++] = (T) e;
//         }
//         if (arr.length > sz) {
//             arr[sz] = null;
//         }
//         return arr;
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         int sz = size();
//         T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
//         int i = 0;
//         for (E e : this) {
//             arr[i++] = (T) e;
//         }
//         if (arr.length > sz) {
//             arr[sz] = null;
//         }
//         return arr;
//     }

//     @Override
//     public boolean add(E e) {
//         return map.put(maskNull(e), Boolean.TRUE) == null;
//     }

    @Override
    public boolean remove(Object o) {
        return map.remove(o == null ? NULL_ITEM : o) != null;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        Objects.requireNonNull(c);
        for (Object o : c) {
            if (!contains(o))
                return false;
        }
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         Objects.requireNonNull(c);
//         boolean modified = false;
//         for (E e : c) {
//             if (add(e))
//                 modified = true;
//         }
//         return modified;
//     }

    /**
     * Removes from this set all of its elements that are contained in the
     * specified collection.  The method follows the contract required by
     * the unit‑tests for this kata:
     *
     * <ul>
     *   <li>If {@code c} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If {@code c} contains {@code null} and this set does not contain a
     *       {@code null} element, a {@link NullPointerException} is thrown.</li>
     *   <li>If {@code c} contains an element whose runtime type is incompatible
     *       with the elements stored in this set, a {@link ClassCastException}
     *       is thrown.</li>
     * </ul>
     *
     * @param c the collection containing elements to be removed from this set
     * @return {@code true} if this set changed as a result of the call
     */
    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c, "The collection to remove cannot be null");
        if (c.isEmpty())
            return false;
        // 1️⃣ Null‑element handling
        if (c.contains(null) && !contains(null)) {
            throw new NullPointerException("Collection contains null but set does not contain null");
        }
        // 2️⃣ Type‑compatibility check (only when the set is non‑empty)
        Class<?> sampleClass = null;
        for (Object key : map.keySet()) {
            if (key != NULL_ITEM) {
                sampleClass = key.getClass();
                break;
            }
        }
        if (sampleClass != null) {
            for (Object o : c) {
                if (o != null && !sampleClass.isInstance(o)) {
                    throw new ClassCastException("Element of type " + o.getClass().getName() + " is not compatible with set element type " + sampleClass.getName());
                }
            }
        }
        // 3️⃣ Actual removal
        boolean modified = false;
        for (Object o : c) {
            Object key = (o == null) ? NULL_ITEM : o;
            if (map.remove(key) != null)
                modified = true;
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean modified = false;
        for (Object key : map.keySet()) {
            Object external = (key == NULL_ITEM) ? null : key;
            if (!c.contains(external)) {
                if (map.remove(key) != null)
                    modified = true;
            }
        }
        return modified;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public boolean equals(Object o) {
        if (o == this)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> s = (Set<?>) o;
        return size() == s.size() && containsAll(s);
    }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (E e : this) {
//             h += (e == null) ? 0 : e.hashCode();
//         }
//         return h;
//     }

//     @Override
//     public String toString() {
//         return this.stream().map(e -> Objects.toString(e)).collect(Collectors.joining(", ", "[", "]"));
//     }
}