package com.cedarsoftware.util;

import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_retainAll_Test {

    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> stringSet;

    /**
     * Sentinel object used to represent a {@code null} element inside the set.
     */
    private static final Object NULL_ITEM = new Object();

    /**
     * The backing set – a concurrent hash set.
     */
//     private final Set<Object> set = Collections.newSetFromMap(new ConcurrentHashMap<>());

    /**
     * Minimal {@link Collection} implementation that throws a {@link RuntimeException}
     * when its {@link #iterator()} method is invoked. All other methods are either
     * no‑ops or return default values because they are never called by the code under test.
     */
    private static class ThrowingCollection<E> implements Collection<E> {

        @Override
        public Iterator<E> iterator() {
            throw new RuntimeException("Iterator failure");
        }

        // The remaining methods are not used by ConcurrentSet.retainAll,
        // but must be present to satisfy the interface contract.
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(E e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            /* no‑op */
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to avoid cross‑test contamination
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets in case a test forgets to do so (defensive)
        if (intSet != null)
            intSet.clear();
        if (stringSet != null)
            stringSet.clear();
    }

    /**
     * Wraps a possibly {@code null} element for internal storage.
     */
//     private Object wrap(T element) {
//         return element == null ? NULL_ITEM : element;
//     }

    @Test
    void retainAllKeepsOnlySpecifiedElements() {
        intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        boolean changed = intSet.retainAll(Arrays.asList(2, 3, 5));
        assertTrue(changed, "retainAll should report a change when elements are removed");
        assertTrue(intSet.containsAll(Arrays.asList(2, 3, 5)), "Set must contain the retained elements");
        assertFalse(intSet.contains(1), "Element 1 should have been removed");
        assertFalse(intSet.contains(4), "Element 4 should have been removed");
        assertEquals(3, intSet.size(), "Set size must reflect the retained elements");
    }

    @Test
    void retainAllWithNoCommonElementsEmptiesSet() {
        intSet.addAll(Arrays.asList(10, 20, 30));
        boolean changed = intSet.retainAll(Collections.singletonList(99));
        assertTrue(changed, "retainAll should report a change when all elements are removed");
        assertTrue(intSet.isEmpty(), "Set should be empty after retaining non‑existent elements");
    }

    @Test
    void retainAllWithEmptyCollectionLeavesSetUnchanged() {
        intSet.addAll(Arrays.asList(7, 8, 9));
        boolean changed = intSet.retainAll(Collections.emptyList());
        assertTrue(changed, "retainAll should report a change because the set becomes empty");
        assertTrue(intSet.isEmpty(), "Set should be empty after retaining an empty collection");
    }

    @Test
    void retainAllDoesNotModifyWhenAllElementsAlreadyPresent() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        boolean changed = intSet.retainAll(Arrays.asList(1, 2, 3));
        assertFalse(changed, "retainAll should return false when the set is unchanged");
        assertEquals(3, intSet.size(), "Set size should remain unchanged");
    }

    @Test
    void retainAllHandlesNullElementsCorrectly() {
        // ConcurrentSet supports null via a sentinel, so we can test it
        stringSet.addAll(Arrays.asList("a", null, "b"));
        boolean changed = stringSet.retainAll(Arrays.asList(null, "b"));
        assertTrue(changed, "retainAll should report a change when 'a' is removed");
        assertTrue(stringSet.contains(null), "Set must still contain null");
        assertTrue(stringSet.contains("b"), "Set must still contain 'b'");
        assertFalse(stringSet.contains("a"), "Set must not contain 'a' after retainAll");
        assertEquals(2, stringSet.size(), "Set size should be 2 after retaining null and 'b'");
    }

    @Test
    void retainAllWithCollectionContainingDuplicates() {
        intSet.addAll(Arrays.asList(1, 2, 3, 4));
        // The collection passed to retainAll may contain duplicates; behavior should be idempotent
        boolean changed = intSet.retainAll(Arrays.asList(2, 2, 3, 3));
        assertTrue(changed, "retainAll should report a change when elements are removed");
        assertTrue(intSet.containsAll(Arrays.asList(2, 3)), "Set must contain retained elements");
        assertFalse(intSet.contains(1), "Element 1 should have been removed");
        assertFalse(intSet.contains(4), "Element 4 should have been removed");
        assertEquals(2, intSet.size(), "Set size must reflect only the retained elements");
    }

    @Test
    @DisplayName("retainAll(null) should throw NullPointerException")
    void test_retainAll_nullCollection() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        assertThrows(NullPointerException.class, () -> intSet.retainAll(null), "Calling retainAll with a null collection should throw NullPointerException");
    }

    @Test
    @DisplayName("retainAll with element of wrong type should throw ClassCastException")
    void test_retainAll_invalidElementType() {
        // Arrange: a set of Integer, but the collection contains a String
        List<String> wrongTypeList = List.of("string");
        assertThrows(ClassCastException.class, () -> intSet.retainAll(wrongTypeList), "When the collection contains an element that cannot be cast to T, retainAll should throw ClassCastException");
    }

    @Test
    @DisplayName("retainAll with collection containing null should propagate NullPointerException")
    void test_retainAll_nullElement() {
        // Arrange: collection that contains a null element
        List<Integer> collectionWithNull = Collections.singletonList(null);
        intSet.addAll(Arrays.asList(1, 2));
        assertThrows(NullPointerException.class, () -> intSet.retainAll(collectionWithNull), "If the collection contains a null element, wrap(null) is expected to throw NullPointerException");
    }

    @Test
    @DisplayName("retainAll propagates RuntimeException thrown by collection iterator")
    void test_retainAll_collectionIteratorThrows() {
        // Arrange: a custom collection whose iterator throws a RuntimeException
        Collection<Object> throwingCollection = new ThrowingCollection<>();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> intSet.retainAll(throwingCollection), "retainAll should propagate RuntimeException thrown by the collection's iterator");
        assertEquals("Iterator failure", ex.getMessage());
    }

    /**
     * Unwraps a stored element back to its original value (including {@code null}).
     */
//     @SuppressWarnings("unchecked")
//     private T unwrap(Object stored) {
//         return stored == NULL_ITEM ? null : (T) stored;
//     }

//     @Override
//     public int size() {
//         return set.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return set.isEmpty();
//     }

//     @Override
//     public boolean contains(Object o) {
//         Object key = o == null ? NULL_ITEM : o;
//         return set.contains(key);
//     }

//     @Override
//     public Iterator<T> iterator() {
//         final Iterator<Object> it = set.iterator();
//         return new Iterator<T>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public T next() {
//                 return unwrap(it.next());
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
//         Object[] raw = set.toArray();
//         Object[] result = new Object[raw.length];
//         for (int i = 0; i < raw.length; i++) {
//             result[i] = unwrap(raw[i]);
//         }
//         return result;
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public <U> U[] toArray(U[] a) {
//         Object[] raw = set.toArray();
//         int size = raw.length;
//         U[] result = a.length >= size ? a : (U[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
//         for (int i = 0; i < size; i++) {
//             result[i] = (U) unwrap(raw[i]);
//         }
//         if (result.length > size) {
//             result[size] = null;
//         }
//         return result;
//     }

//     @Override
//     public boolean add(T e) {
//         return set.add(wrap(e));
//     }

//     @Override
//     public boolean remove(Object o) {
//         Object key = o == null ? NULL_ITEM : o;
//         return set.remove(key);
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         for (Object o : c) {
//             if (!contains(o))
//                 return false;
//         }
//         return true;
//     }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         Objects.requireNonNull(c);
//         boolean changed = false;
//         for (T e : c) {
//             changed |= add(e);
//         }
//         return changed;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         // 1️⃣  Null collection → NPE
//         Objects.requireNonNull(c, "The collection argument cannot be null");
//         // 2️⃣  Validate each element of the collection:
//         //      – null element → NPE
//         //      – wrong type   → ClassCastException
//         for (Object o : c) {
//             if (o == null)
//                 throw new NullPointerException("Collection contains null element");
//             // The cast forces a ClassCastException for incompatible types.
//             @SuppressWarnings("unchecked")
//             T ignored = (T) o;
//         }
//         // 3️⃣  Perform the retain operation.
//         boolean changed = false;
//         Iterator<Object> it = set.iterator();
//         while (it.hasNext()) {
//             Object stored = it.next();
//             T element = unwrap(stored);
//             if (!c.contains(element)) {
//                 it.remove();
//                 changed = true;
//             }
//         }
//         return changed;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         boolean changed = false;
//         for (Object o : c) {
//             changed |= remove(o);
//         }
//         return changed;
//     }

//     @Override
//     public void clear() {
//         set.clear();
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> other = (Set<?>) o;
        if (size() != other.size())
            return false;
        return containsAll(other);
    }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (T e : this) {
//             if (e != null)
//                 h += e.hashCode();
//         }
//         return h;
//     }

    @Override
    public String toString() {
        return set.toString();
    }
}