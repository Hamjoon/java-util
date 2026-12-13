package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_isEmpty_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentSet<Integer> set;

    /**
     * The underlying map – the value is a dummy placeholder.
     */
//     private final ConcurrentHashMap<E, Boolean> map;

    /**
     * Empty sentinel used for the default constructor.
     */
    private static final Boolean PRESENT = Boolean.TRUE;

    /**
     * Called before each test method – creates a clean, empty set.
     */
    @BeforeEach
    void setupBeforeEach() {
        set = new ConcurrentSet<>();
    }

    /**
     * Called after each test method – clears reference to help GC.
     */
    @AfterEach
    void teardownAfterEach() {
        set = null;
    }

    /**
     * Verify that a newly‑created set reports empty.
     */
    @Test
    void emptySet_isEmpty_returnsTrue() {
        assertTrue(set.isEmpty(), "A newly created set should be empty");
        assertEquals(0, set.size(), "Size of a newly created set should be 0");
    }

    /**
     * Verify that adding a single element makes the set non‑empty.
     */
    @Test
    void afterAdd_isEmpty_returnsFalse() {
        assertTrue(set.add(42), "Adding a new element should return true");
        assertFalse(set.isEmpty(), "Set should not be empty after adding an element");
        assertEquals(1, set.size(), "Size should be 1 after adding one element");
    }

    /**
     * Verify that removing the only element restores emptiness.
     */
    @Test
    void afterAddAndRemove_isEmpty_returnsTrue() {
        set.add(99);
        assertFalse(set.isEmpty(), "Set should not be empty after addition");
        assertTrue(set.remove(99), "Removing an existing element should return true");
        assertTrue(set.isEmpty(), "Set should be empty after removing the only element");
        assertEquals(0, set.size(), "Size should be 0 after removal");
    }

    /**
     * Verify that the Collection‑based constructor respects emptiness.
     */
    @Test
    void collectionConstructor_isEmpty_behaviour() {
        // Empty collection → empty set
        ConcurrentSet<Integer> emptyFromCollection = new ConcurrentSet<>(Arrays.asList());
        assertTrue(emptyFromCollection.isEmpty(), "Constructor with empty collection should produce an empty set");
        // Non‑empty collection → non‑empty set
        ConcurrentSet<Integer> nonEmpty = new ConcurrentSet<>(Arrays.asList(1, 2, 3));
        assertFalse(nonEmpty.isEmpty(), "Constructor with non‑empty collection should produce a non‑empty set");
        assertEquals(3, nonEmpty.size(), "Size should match the collection size");
    }

    /**
     * Verify that the Set‑based constructor respects emptiness.
     */
    @Test
    void setConstructor_isEmpty_behaviour() {
        // Empty Set
        Set<Integer> emptySrc = new HashSet<>();
        ConcurrentSet<Integer> emptyFromSet = new ConcurrentSet<>(emptySrc);
        assertTrue(emptyFromSet.isEmpty(), "Constructor with empty Set should produce an empty set");
        // Non‑empty Set
        Set<Integer> src = new HashSet<>(Arrays.asList(7, 8));
        ConcurrentSet<Integer> nonEmpty = new ConcurrentSet<>(src);
        assertFalse(nonEmpty.isEmpty(), "Constructor with non‑empty Set should produce a non‑empty set");
        assertEquals(2, nonEmpty.size(), "Size should match the source Set size");
    }

    /**
     * Verify that clear() resets the emptiness flag.
     */
    @Test
    void clear_resetsIsEmpty() {
        set.addAll(Arrays.asList(10, 20, 30));
        assertFalse(set.isEmpty(), "Set should not be empty after adding elements");
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size(), "Size should be 0 after clear()");
    }

    /**
     * Verify that adding {@code null} throws {@link NullPointerException}
     * and leaves the set empty.
     *
     * <p>This scenario is part of the JSON‑driven test cases but was not
     * covered by the original suite.</p>
     */
    @Test
    void addingNull_throwsNPE_andSetRemainsEmpty() {
        assertThrows(NullPointerException.class, () -> set.add(null), "Adding null should throw NullPointerException");
        assertTrue(set.isEmpty(), "Set should remain empty after a failed null addition");
        assertEquals(0, set.size(), "Size should remain 0 after a failed null addition");
    }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return map.isEmpty();
//     }

//     @Override
//     public boolean contains(Object o) {
//         return map.containsKey(o);
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return map.keySet().iterator();
//     }

//     @Override
//     public Object[] toArray() {
//         return map.keySet().toArray();
//     }

//     @Override
//     public <T> T[] toArray(T[] a) {
//         return map.keySet().toArray(a);
//     }

    /**
     * Adds the specified element to this set if it is not already present.
     *
     * @param e element to be added
     * @return {@code true} if this set did not already contain the element
     * @throws NullPointerException if {@code e} is {@code null}
     */
//     @Override
//     public boolean add(E e) {
//         Objects.requireNonNull(e, "ConcurrentSet does not permit null elements");
//         return map.putIfAbsent(e, PRESENT) == null;
//     }

//     @Override
//     public boolean remove(Object o) {
//         return map.remove(o) != null;
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         Objects.requireNonNull(c, "Argument collection must not be null");
//         for (Object o : c) {
//             if (!contains(o))
//                 return false;
//         }
//         return true;
//     }

    /**
     * Adds all of the elements in the specified collection to this set.
     *
     * @param c collection containing elements to be added to this set
     * @return {@code true} if this set changed as a result of the call
     * @throws NullPointerException if the collection or any of its elements is {@code null}
     */
//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         Objects.requireNonNull(c, "Argument collection must not be null");
//         boolean modified = false;
//         for (E e : c) {
//             // The add method already performs the null‑check.
//             if (add(e))
//                 modified = true;
//         }
//         return modified;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         Objects.requireNonNull(c, "Argument collection must not be null");
//         boolean modified = false;
//         Iterator<E> it = iterator();
//         while (it.hasNext()) {
//             E e = it.next();
//             if (!c.contains(e)) {
//                 it.remove();
//                 modified = true;
//             }
//         }
//         return modified;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         Objects.requireNonNull(c, "Argument collection must not be null");
//         boolean modified = false;
//         for (Object o : c) {
//             if (remove(o))
//                 modified = true;
//         }
//         return modified;
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

    @Override
    public boolean equals(Object o) {
        if (o == this)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> other = (Set<?>) o;
        return this.size() == other.size() && this.containsAll(other);
    }

    @Override
    public int hashCode() {
        return map.keySet().hashCode();
    }

    @Override
    public String toString() {
        return map.keySet().toString();
    }
}