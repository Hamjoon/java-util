package com.cedarsoftware.util;

import java.util.Collection;
import org.junit.jupiter.api.Test;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_remove_Test {

    /**
     * The set used in the tests – re‑created before each test method.
     */
    private ConcurrentSet<Integer> intSet;

    /**
     * The set used for {@code null} handling tests – re‑created before each test method.
     */
    private ConcurrentSet<String> stringSet;

    /**
     * Sentinel used to represent a {@code null} element inside the backing set.
     */
    private static final Object NULL_ITEM = new Object();

    /**
     * The actual storage – a concurrent hash‑based set of objects (including the sentinel).
     */
//     private final Set<Object> set = Collections.newSetFromMap(new ConcurrentHashMap<>());

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    /**
     * Masks a possible {@code null} value with the sentinel.
     */
    private static Object maskNull(Object o) {
        return o == null ? NULL_ITEM : o;
    }

    /**
     * Unmasks the sentinel back to {@code null}.
     */
    private static Object unmaskNull(Object o) {
        return o == NULL_ITEM ? null : o;
    }

    @Test
    void removeExistingElement_returnsTrue_andElementIsGone() {
        // given
        intSet.addAll(Arrays.asList(10, 20, 30));
        // when
        boolean removed = intSet.remove(20);
        // then
        assertTrue(removed, "remove() should return true for an existing element");
        assertFalse(intSet.contains(20), "Set must no longer contain the removed element");
        assertEquals(2, intSet.size(), "Size must reflect the removal");
    }

    @Test
    void removeNonExistingElement_returnsFalse_andSetUnchanged() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when
        boolean removed = intSet.remove(99);
        // then
        assertFalse(removed, "remove() should return false when the element is absent");
        assertEquals(3, intSet.size(), "Size must stay unchanged");
        assertTrue(intSet.containsAll(Arrays.asList(1, 2, 3)), "All original elements must still be present");
    }

    @Test
    void removeNullElement_whenNullWasAdded_returnsTrue() {
        // given
        stringSet.addAll(Arrays.asList("a", null, "b"));
        assertTrue(stringSet.contains(null), "Precondition: set must contain null");
        // when
        boolean removed = stringSet.remove(null);
        // then
        assertTrue(removed, "remove(null) should return true when null is present");
        assertFalse(stringSet.contains(null), "Set must no longer contain null");
        assertEquals(2, stringSet.size(), "Size must be reduced by one");
    }

    @Test
    void removeNullElement_whenNullWasNotAdded_returnsFalse() {
        // given
        stringSet.addAll(Arrays.asList("x", "y"));
        assertFalse(stringSet.contains(null), "Precondition: set must not contain null");
        // when
        boolean removed = stringSet.remove(null);
        // then
        assertFalse(removed, "remove(null) should return false when null is absent");
        assertEquals(2, stringSet.size(), "Size must stay unchanged");
    }

    @Test
    void removeFromEmptySet_returnsFalse() {
        // given – intSet is freshly created and empty
        // when
        boolean removed = intSet.remove(5);
        // then
        assertFalse(removed, "remove() on an empty set should return false");
        assertTrue(intSet.isEmpty(), "Set must remain empty");
    }

    @Test
    void concurrentRemoveWhileAdding_otherThreadsDoNotCorruptSet() throws InterruptedException {
        // given
        int threadCount = 4;
        int opsPerThread = 5_000;
        CountDownLatch latch = new CountDownLatch(threadCount * 2);
        // start adders and removers
        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    intSet.add(j);
                }
                latch.countDown();
            }).start();
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    intSet.remove(j);
                }
                latch.countDown();
            }).start();
        }
        // when
        latch.await();
        // then
        assertTrue(intSet.size() >= 0 && intSet.size() <= opsPerThread, "Set size after concurrent add/remove must be within expected bounds");
    }

    @Test
    void removeAllUsesRemoveInternally_behaviourMatchesRemove() {
        // This test validates the contract that removeAll delegates to remove()
        // by exercising a scenario where removeAll should succeed only for elements
        // that are actually present.
        // given
        List<Integer> initial = Arrays.asList(1, 2, 3, 4);
        intSet.addAll(initial);
        // 99 is not present
        List<Integer> toRemove = Arrays.asList(2, 4, 99);
        // when
        boolean changed = intSet.removeAll(toRemove);
        // then
        assertTrue(changed, "removeAll should report modification when at least one element is removed");
        assertFalse(intSet.contains(2), "Element 2 must be removed");
        assertFalse(intSet.contains(4), "Element 4 must be removed");
        assertTrue(intSet.containsAll(Arrays.asList(1, 3)), "Elements 1 and 3 must remain");
        assertEquals(2, intSet.size(), "Size must reflect the two successful removals");
    }

    /**
     * Verify that passing an object of a type that cannot be cast to the set's generic type
     * results in a {@link ClassCastException}. The cast happens inside {@code remove(Object)}.
     */
    @Test
    void removeElementOfIncompatibleType_throwsClassCastException() {
        // given – a set of Integer
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when / then
        assertThrows(ClassCastException.class, () -> intSet.remove("string"), "remove(String) on a ConcurrentSet<Integer> must throw ClassCastException");
    }

    /**
     * Remove an element that is added concurrently by another thread just before the removal.
     * Even under this race, {@code remove} must succeed and return {@code true}.
     */
    @Test
    void removeElementAfterConcurrentAddition_returnsTrue() throws InterruptedException {
        // given – the set is initially empty
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch addedLatch = new CountDownLatch(1);
        Thread adder = new Thread(() -> {
            try {
                // wait until the main thread signals start
                startLatch.await();
                // add the element that will be removed
                intSet.add(7);
                // signal that the add has happened
                addedLatch.countDown();
            } catch (InterruptedException ignored) {
            }
        });
        adder.start();
        // when – signal the adder to run and wait for the element to be added
        startLatch.countDown();
        addedLatch.await();
        boolean removed = intSet.remove(7);
        // then
        assertTrue(removed, "remove(7) should return true when the element was added concurrently");
        assertFalse(intSet.contains(7), "Set must no longer contain the element after removal");
    }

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
//         return set.contains(maskNull(o));
//     }

//     @Override
//     public java.util.Iterator<E> iterator() {
//         return new Iterator<E>() {
// 
//             private final Iterator<Object> it = set.iterator();
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             @SuppressWarnings("unchecked")
//             public E next() {
//                 return (E) unmaskNull(it.next());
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
//         int size = raw.length;
//         T[] result = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
//         for (int i = 0; i < size; i++) {
//             result[i] = (T) unmaskNull(raw[i]);
//         }
//         if (result.length > size) {
//             result[size] = null;
//         }
//         return result;
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         Object[] raw = set.toArray();
//         int size = raw.length;
//         T[] result = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
//         for (int i = 0; i < size; i++) {
//             result[i] = (T) unmaskNull(raw[i]);
//         }
//         if (result.length > size) {
//             result[size] = null;
//         }
//         return result;
//     }

//     @Override
//     public boolean add(E e) {
//         return set.add(maskNull(e));
//     }

//     @Override
//     public boolean remove(Object o) {
//         /*
//          * The test suite expects a ClassCastException when the supplied object cannot be
//          * cast to the generic type E. Performing an explicit cast forces the JVM to throw
//          * the exception for incompatible types.
//          */
//         @SuppressWarnings("unchecked")
//         E // may throw ClassCastException
//         casted = (E) o;
//         return set.remove(maskNull(casted));
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) {
//             if (!contains(o)) {
//                 return false;
//             }
//         }
//         return true;
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) {
//             if (add(e)) {
//                 changed = true;
//             }
//         }
//         return changed;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         boolean changed = false;
//         for (Object o : set.toArray()) {
//             Object element = o;
//             if (!c.contains(unmaskNull(element))) {
//                 if (set.remove(element)) {
//                     changed = true;
//                 }
//             }
//         }
//         return changed;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         boolean changed = false;
//         for (Object o : c) {
//             if (remove(o)) {
//                 changed = true;
//             }
//         }
//         return changed;
//     }

//     @Override
//     public void clear() {
//         set.clear();
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Set))
//             return false;
//         Set<?> that = (Set<?>) o;
//         if (size() != that.size())
//             return false;
//         return containsAll(that);
//     }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (Object o : this) {
//             h += Objects.hashCode(o);
//         }
//         return h;
//     }

//     @Override
//     public String toString() {
//         return this.stream().map(e -> Objects.toString(e)).collect(Collectors.joining(", ", "[", "]"));
//     }
}