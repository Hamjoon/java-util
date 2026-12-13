package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.AbstractSet;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class CompactSet_add_Test {

    private TestCompactSet<String> set;

    // threshold = 10 for bulk‑add tests
    private TestCompactSet<String> largeSet;

    /**
     *  sentinel used when the set is empty
     * import java.util.Set;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.lang.reflect.Field;
     * import java.util.Collections;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.*;
     * import java.util.AbstractSet;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import java.util.stream.Stream;
     * import static java.lang.Math.E;
     * import java.util.Iterator;
     * import java.util.HashSet;
     */
    private static final Set<?> EMPTY_SET = Collections.emptySet();

    /**
     * internal storage – may be EMPTY_SET, Object[] or Set<E>
     */
    private Object val;

    /**
     * A concrete subclass that lets us control the compactSize threshold.
     */
    private static class TestCompactSet<E> extends CompactSet<E> {

        private final int threshold;

        TestCompactSet(int threshold) {
            this.threshold = threshold;
        }

        @Override
        protected int compactSize() {
            return threshold;
        }

        @Override
        protected Set<E> getNewSet() {
            return new HashSet<>();
        }

        @Override
        protected Set<E> getNewSet(int size) {
            return new HashSet<>(size);
        }
    }

    /**
     * Sub‑class used for the “null Set from getNewSet(int)” scenario.
     */
    private static class NullSetCompactSet<E> extends TestCompactSet<E> {

        NullSetCompactSet(int threshold) {
            super(threshold);
        }

        @Override
        protected Set<E> getNewSet(int size) {
            // Force a null Set to trigger NPE during transition.
            return null;
        }
    }

    /**
     * Simple Set implementation that always throws UnsupportedOperationException on add().
     */
    private static class ExplodingSet<E> extends AbstractSet<E> {

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean add(E e) {
            throw new UnsupportedOperationException("boom");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Small threshold to test array‑to‑Set transition quickly.
        set = new TestCompactSet<>(2);
        // Larger threshold for tests that need many array inserts without transition.
        largeSet = new TestCompactSet<>(10);
    }

    @AfterEach
    void teardownAfterEach() {
        set = null;
        largeSet = null;
    }

    /**
     * Parameter source for the “Add elements until just before compactSize threshold” group.
     */
    private static Stream<String> arrayGrowthItems() {
        return Stream.of("e1", "e2", "e3", "e4");
    }

    /**
     * @return the size at which the implementation switches from array to Set
     */
    protected abstract int compactSize();

    /**
     * @return a new empty Set implementation for the {@code > compactSize()} state
     */
//     protected abstract Set<E> getNewSet();

    /**
     * @return a new empty Set implementation sized for the expected number of elements
     */
//     protected abstract Set<E> getNewSet(int size);

    private boolean usingSet() {
        return val instanceof Set;
    }

    private boolean usingArray() {
        return val instanceof Object[];
    }

    /**
     * Utility for tests – returns a shallow copy as a regular Set
     */
//     private Set<E> getCopy() {
//         Set<E> copy = getNewSet();
//         copy.addAll(this);
//         return copy;
//     }

    @Test
    void addToEmptyCreatesArrayAndReturnsTrue() {
        assertTrue(set.add("first"));
        assertEquals(1, set.size());
        assertTrue(set.contains("first"));
    }

    @Test
    void addDuplicateReturnsFalseAndDoesNotChangeSize() {
        assertTrue(set.add("dup"));
        assertFalse(set.add("dup"));
        assertEquals(1, set.size());
    }

    @Test
    void addWhenArrayBelowCompactSizeExpandsArray() {
        assertTrue(set.add("one"));
        // size == compactSize (2) but still array
        assertTrue(set.add("two"));
        assertEquals(2, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("two"));
    }

    @Test
    void addWhenArrayAtCompactSizeSwitchesToSet() {
        // Fill up to the compactSize (2) first.
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        // The third distinct element forces a switch to a Set.
        assertTrue(set.add("c"));
        assertEquals(3, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertTrue(set.contains("c"));
        // Adding a duplicate after the switch must still return false.
        assertFalse(set.add("b"));
        assertEquals(3, set.size());
    }

    @ParameterizedTest(name = "add ''{0}'' to array storage (threshold 10) – expect true")
    @MethodSource("arrayGrowthItems")
    void addMultipleElementsWhileStayingInArray(String item) {
        // Using largeSet with a high threshold ensures we stay in array storage.
        assertTrue(largeSet.add(item), "Adding " + item + " should succeed");
        assertTrue(largeSet.contains(item), "Set must contain " + item);
    }

    @Test
    void addElementCausingTransitionToSetStorage() {
        // Populate up to compactSize (2) using the default small‑threshold set.
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        // Adding the third distinct element triggers transition to a Set.
        assertTrue(set.add("c"));
        assertEquals(3, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertTrue(set.contains("c"));
    }

    @Test
    void addDuplicateWhenUsingSetStorage() {
        // Force transition first.
        assertTrue(set.add("x"));
        assertTrue(set.add("y"));
        // now internal val is a Set
        assertTrue(set.add("z"));
        // Duplicate add should be delegated to Set.add and return false.
        assertFalse(set.add("z"));
        assertEquals(3, set.size());
    }

    @Test
    void addNullElementHandling() {
        assertTrue(set.add(null), "First null insertion should succeed");
        assertFalse(set.add(null), "Second null insertion should be detected as duplicate");
        assertEquals(1, set.size());
        assertTrue(set.contains(null), "Set must contain null");
    }

    @Test
    void addAfterClearBehavesLikeEmpty() {
        assertTrue(set.add("temp"));
        assertEquals(1, set.size());
        // internal storage reset to EMPTY_SET
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear");
        assertTrue(set.add("new"));
        assertEquals(1, set.size());
        assertTrue(set.contains("new"));
    }

    @Test
    void addWithCorruptedInternalStorageThrowsClassCastException() throws Exception {
        // Force the private field 'val' to an illegal type (String).
        Field valField = CompactSet.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(set, "corrupted");
        // The next call to add() will attempt to treat 'val' as an Object[] and fail.
        assertThrows(ClassCastException.class, () -> set.add("any"));
    }

    @Test
    void addWhenUnderlyingSetThrowsExceptionPropagates() throws Exception {
        // Replace internal val with an ExplodingSet instance.
        Field valField = CompactSet.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(set, new ExplodingSet<>());
        // The exception should bubble up unchanged.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.add("trigger"));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void addTriggersTransitionToNullSetResultsInNullPointerException() {
        // Use the subclass that returns null from getNewSet(int).
        NullSetCompactSet<String> nullSet = new NullSetCompactSet<>(2);
        // Fill up to compactSize (2) – still array storage.
        assertTrue(nullSet.add("first"));
        assertTrue(nullSet.add("second"));
        // The next addition forces transition; getNewSet(int) returns null.
        assertThrows(NullPointerException.class, () -> nullSet.add("third"));
    }

//     @Override
//     public int size() {
//         if (val == EMPTY_SET)
//             return 0;
//         if (usingArray())
//             return ((Object[]) val).length;
//         // must be a Set
//         @SuppressWarnings("unchecked")
//         Set<E> s = (Set<E>) val;
//         return s.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean contains(Object o) {
//         if (val == EMPTY_SET)
//             return false;
//         if (usingArray()) {
//             Object[] a = (Object[]) val;
//             for (Object e : a) if (e == null ? o == null : e.equals(o))
//                 return true;
//             return false;
//         }
//         @SuppressWarnings("unchecked")
//         Set<E> s = (Set<E>) val;
//         return s.contains(o);
//     }

//     @Override
//     public Iterator<E> iterator() {
//         if (val == EMPTY_SET)
//             return Collections.emptyIterator();
//         if (usingArray()) {
//             Object[] a = (Object[]) val;
//             @SuppressWarnings("unchecked")
//             E[] copy = (E[]) new Object[a.length];
//             System.arraycopy(a, 0, copy, 0, a.length);
//             return java.util.Arrays.asList(copy).iterator();
//         }
//         @SuppressWarnings("unchecked")
//         Set<E> s = (Set<E>) val;
//         return s.iterator();
//     }

//     @Override
//     public Object[] toArray() {
//         if (val == EMPTY_SET)
//             return new Object[0];
//         if (usingArray())
//             return ((Object[]) val).clone();
//         @SuppressWarnings("unchecked")
//         Set<E> s = (Set<E>) val;
//         return s.toArray();
//     }

//     @Override
//     public <T> T[] toArray(T[] a) {
//         if (val == EMPTY_SET)
//             return java.util.Collections.emptyList().toArray(a);
//         if (usingArray())
//             return java.util.Arrays.copyOf((Object[]) val, ((Object[]) val).length, (Class<? extends T[]>) a.getClass());
//         @SuppressWarnings("unchecked")
//         Set<E> s = (Set<E>) val;
//         return s.toArray(a);
//     }

//     @Override
//     public boolean add(E e) {
//         // Validate compactSize() lazily – it must be at least 2 for the algorithm to work.
//         if (compactSize() < 2)
//             throw new IllegalStateException("compactSize() must be >= 2");
//         // Empty set – create a one‑element array.
//         if (val == EMPTY_SET) {
//             val = new Object[] { e };
//             return true;
//         }
//         // Array storage path
//         if (usingArray()) {
//             Object[] a = (Object[]) val;
//             // duplicate check
//             for (Object existing : a) if (existing == null ? e == null : existing.equals(e))
//                 return false;
//             // If we are still below the threshold, grow the array.
//             if (a.length < compactSize()) {
//                 Object[] newArray = new Object[a.length + 1];
//                 System.arraycopy(a, 0, newArray, 0, a.length);
//                 newArray[a.length] = e;
//                 val = newArray;
//                 return true;
//             }
//             // Threshold reached – transition to a Set.
//             Set<E> newSet = getNewSet(a.length + 1);
//             // If the subclass returns null we deliberately let the NPE propagate.
//             for (Object existing : a) newSet.add((E) existing);
//             newSet.add(e);
//             val = newSet;
//             return true;
//         }
//         // Set storage path – delegate directly.
//         @SuppressWarnings("unchecked")
//         Set<E> s = (Set<E>) val;
//         return s.add(e);
//     }

//     @Override
//     public boolean remove(Object o) {
//         if (val == EMPTY_SET)
//             return false;
//         if (usingArray()) {
//             Object[] a = (Object[]) val;
//             int idx = -1;
//             for (int i = 0; i < a.length; i++) {
//                 if (a[i] == null ? o == null : a[i].equals(o)) {
//                     idx = i;
//                     break;
//                 }
//             }
//             if (idx == -1)
//                 return false;
//             // shrink the array
//             Object[] newArray = new Object[a.length - 1];
//             System.arraycopy(a, 0, newArray, 0, idx);
//             System.arraycopy(a, idx + 1, newArray, idx, a.length - idx - 1);
//             val = newArray.length == 0 ? EMPTY_SET : newArray;
//             return true;
//         }
//         @SuppressWarnings("unchecked")
//         Set<E> s = (Set<E>) val;
//         boolean removed = s.remove(o);
//         if (removed && s.isEmpty())
//             val = EMPTY_SET;
//         return removed;
//     }

//     @Override
//     public boolean containsAll(java.util.Collection<?> c) {
//         for (Object o : c) if (!contains(o))
//             return false;
//         return true;
//     }

//     @Override
//     public boolean addAll(java.util.Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) if (add(e))
//             changed = true;
//         return changed;
//     }

//     @Override
//     public boolean retainAll(java.util.Collection<?> c) {
//         boolean changed = false;
//         Iterator<E> it = iterator();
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
//     public boolean removeAll(java.util.Collection<?> c) {
//         boolean changed = false;
//         for (Object o : c) if (remove(o))
//             changed = true;
//         return changed;
//     }

//     @Override
//     public void clear() {
//         val = EMPTY_SET;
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

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (E e : this) h += (e == null ? 0 : e.hashCode());
//         return h;
//     }

    @Override
    public String toString() {
        return getCopy().toString();
    }
}