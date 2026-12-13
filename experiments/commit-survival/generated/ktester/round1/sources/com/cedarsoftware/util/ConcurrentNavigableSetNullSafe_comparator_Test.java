package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import org.junit.jupiter.api.BeforeAll;
import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import java.io.Serializable;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.ByteArrayInputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import static java.lang.Math.E;
import org.junit.jupiter.params.provider.Arguments;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_comparator_Test<E> implements NavigableSet<E>, Serializable {

    // A reusable comparator for tests that need a non‑null comparator
    private static Comparator<String> lengthComparator;

    private static final long serialVersionUID = 1L;

    /**
     * The underlying concurrent set that holds all non‑null elements.
     */
    private final ConcurrentSkipListSet<E> delegate = new ConcurrentSkipListSet<>();

    /**
     * The comparator supplied at construction time (may be {@code null}).
     */
    private final Comparator<? super E> originalComparator = null;

    /**
     * Flag that records whether {@code null} is present in the set.
     */
    private boolean containsNull;

    /**
     * Iterator that yields {@code null} first (if present) and then
     *  delegates to the underlying iterator.
     */
    private static final class NullSafeIterator<E> implements Iterator<E> {

        private final Iterator<E> delegate;

        private boolean nullYielded;

        private final boolean hasNull;

        NullSafeIterator(Iterator<E> delegate, boolean hasNull) {
            this.delegate = delegate;
            this.hasNull = hasNull;
            // if there is no null we consider it already yielded
            this.nullYielded = !hasNull;
        }

        @Override
        public boolean hasNext() {
            return !nullYielded || delegate.hasNext();
        }

        @Override
        public E next() {
            if (!nullYielded) {
                nullYielded = true;
                @SuppressWarnings("unchecked")
                E n = (E) null;
                return n;
            }
            return delegate.next();
        }

        @Override
        public void remove() {
            if (!nullYielded && hasNull) {
                // removing null – nothing to delegate to
                throw new IllegalStateException("remove() called before next()");
            }
            delegate.remove();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Comparator that orders strings by their length, treating null as length 0
        lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static resources if any (none in this case)
        lengthComparator = null;
    }

    private static Stream<String> nullComparatorMutationProvider() {
        return Stream.of("add", "clear", "remove");
    }

    private static Stream<Arguments> comparatorConsistencyProvider() {
        Comparator<Integer> naturalInt = Comparator.naturalOrder();
        Comparator<String> reverseStr = Comparator.reverseOrder();
        Comparator<Long> naturalLong = Comparator.naturalOrder();
        return Stream.of(
                Arguments.of(ConcurrentNavigableSetNullSafe.class, "add", naturalInt),
                Arguments.of(ConcurrentNavigableSetNullSafe.class, "clear", reverseStr),
                Arguments.of(ConcurrentNavigableSetNullSafe.class, "remove", naturalLong));
    }

    /**
     * Helper that returns a small list of sample values appropriate for the
     * element type used in the parameterized test.
     */
    private static List<Object> sampleValuesFor(Class<?> type) {
        if (type == Integer.class) {
            return Arrays.asList(1, 2, 3);
        } else if (type == String.class) {
            return Arrays.asList("a", "bb", "ccc");
        } else if (type == Long.class) {
            return Arrays.asList(10L, 20L, 30L);
        } else if (type == Double.class) {
            return Arrays.asList(1.1, 2.2, 3.3);
        } else if (type == Character.class) {
            return Arrays.asList('x', 'y', 'z');
        }
        return Collections.emptyList();
    }

    private boolean withinBounds(E value, E from, boolean fromInc, E to, boolean toInc) {
        return (from == null || (fromInc ? compare(value, from) >= 0 : compare(value, from) > 0))
                && (to == null || (toInc ? compare(value, to) <= 0 : compare(value, to) < 0));
    }

    private boolean withinUpperBound(E value, E to, boolean inclusive) {
        return to == null || (inclusive ? compare(value, to) <= 0 : compare(value, to) < 0);
    }

    private boolean withinLowerBound(E value, E from, boolean inclusive) {
        return from == null || (inclusive ? compare(value, from) >= 0 : compare(value, from) > 0);
    }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        // write the presence of null explicitly (boolean is already serialized)
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        // No additional reconstruction needed – all fields are restored.
    }

    /**
     * Verify that the default (no‑arg) constructor returns a null comparator,
     * meaning natural ordering is used.
     */
    @Test
    void comparatorDefaultConstructor_returnsNull() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertNull(set.comparator(), "Comparator should be null when the default constructor is used (natural ordering).");
    }

    /**
     * Verify that the constructor receiving a comparator returns the same instance
     * via {@code comparator()}.
     */
    @Test
    void comparatorConstructor_returnsProvidedComparator() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        assertSame(lengthComparator, set.comparator(), "Comparator returned by comparator() should be the same instance supplied to the constructor.");
    }

    /**
     * Verify that a collection‑based constructor without an explicit comparator
     * still returns a null comparator.
     */
    @Test
    void comparatorCollectionConstructor_withoutComparator_returnsNull() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(java.util.Collections.emptyList());
        assertNull(set.comparator(), "Comparator should be null when collection constructor is used without an explicit comparator.");
    }

    /**
     * Verify that a collection‑based constructor with an explicit comparator
     * returns that comparator.
     */
    @Test
    void comparatorCollectionConstructor_withComparator_returnsProvidedComparator() {
        java.util.List<String> list = java.util.Arrays.asList("a", "bb", null);
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(list, lengthComparator);
        assertSame(lengthComparator, set.comparator(), "Comparator returned by comparator() should match the comparator supplied to the collection+comparator constructor.");
    }

    /**
     * Ensure that the comparator remains unchanged after mutating the set.
     */
    @Test
    void comparatorRemainsSameAfterModifications() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        assertSame(lengthComparator, set.comparator());
        // Mutate the set
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertTrue(set.add("kiwi"));
        // Comparator should still be the original one
        assertSame(lengthComparator, set.comparator(), "Comparator should not change after adding elements.");
    }

    /**
     * Custom comparator test – verifies that a user‑defined comparator is
     * returned unchanged.
     */
    @Test
    void comparatorCustomImplementation_returnsSameInstance() {
        Comparator<String> byLength = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(byLength);
        assertSame(byLength, set.comparator(), "The custom comparator supplied at construction must be returned unchanged.");
    }

    /**
     * Null comparator must stay null after various mutating operations.
     */
    @ParameterizedTest(name = "[{index}] operation={0}")
    @MethodSource("nullComparatorMutationProvider")
    void comparatorNullRemainsNullAfterOperations(String operation) {
        NavigableSet<Double> set = new ConcurrentNavigableSetNullSafe<>();
        assertNull(set.comparator(), "Comparator should initially be null.");
        // Perform the operation described by the test data
        switch (operation) {
            case "add":
                set.add(1.1);
                set.add(2.2);
                set.add(3.3);
                break;
            case "clear":
                set.add(4.4);
                set.add(5.5);
                set.clear();
                break;
            case "remove":
                set.add(6.6);
                set.add(7.7);
                set.remove(6.6);
                break;
            default:
                fail("Unsupported operation: " + operation);
        }
        assertNull(set.comparator(), "Comparator must remain null after operation '" + operation + "'.");
    }

    /**
     * Parameterized test that checks comparator consistency after a series of
     * mutating operations for several element types and comparators.
     */
    @ParameterizedTest(name = "[{index}] type={0}, operation={1}")
    @MethodSource("comparatorConsistencyProvider")
    void comparatorConsistencyAfterMutations(Class<?> type, String operation, Comparator<?> comparator) throws Exception {
        // Build a set instance with the supplied comparator (may be null)
        NavigableSet<?> set;
        if (comparator == null) {
            // Use the no‑arg constructor for null comparator
            set = (NavigableSet<?>) type.getDeclaredConstructor().newInstance();
        } else {
            // Use the (Comparator) constructor via reflection because the generic type is erased
            set = (NavigableSet<?>) type.getDeclaredConstructor(Comparator.class).newInstance(comparator);
        }
        // Verify initial comparator state
        assertEquals(comparator, set.comparator(), "Initial comparator does not match the one supplied at construction.");
        // Apply the mutating operation
        switch (operation) {
            case "add":
                // Add a few sample values (cast to raw type for simplicity)
                ((NavigableSet<Object>) set).addAll(sampleValuesFor(type));
                break;
            case "clear":
                ((NavigableSet<Object>) set).addAll(sampleValuesFor(type));
                ((NavigableSet<Object>) set).clear();
                break;
            case "remove":
                ((NavigableSet<Object>) set).addAll(sampleValuesFor(type));
                ((NavigableSet<Object>) set).remove(sampleValuesFor(type).get(0));
                break;
            default:
                fail("Unsupported operation: " + operation);
        }
        // After mutation the comparator must still be the original instance (or null)
        assertEquals(comparator, set.comparator(), "Comparator changed after operation '" + operation + "'.");
    }

    /**
     * Serialization round‑trip test – ensures that after serializing and
     * deserializing a set, {@code comparator()} still returns the original
     * comparator (or an equivalent one if the comparator is serializable).
     */
    @Test
    void comparatorAfterSerializationRoundTrip_returnsOriginalComparator() throws Exception {
        // Use a serializable comparator (natural order of String is serializable)
        Comparator<String> comparator = Comparator.naturalOrder();
        ConcurrentNavigableSetNullSafe<String> original = new ConcurrentNavigableSetNullSafe<>(comparator);
        original.add("alpha");
        original.add("beta");
        // Serialize
        byte[] serialized;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(original);
            oos.flush();
            serialized = baos.toByteArray();
        }
        // Deserialize
        ConcurrentNavigableSetNullSafe<String> deserialized;
        try (ByteArrayInputStream bais = new ByteArrayInputStream(serialized);
             ObjectInputStream ois = new ObjectInputStream(bais)) {
            deserialized = (ConcurrentNavigableSetNullSafe<String>) ois.readObject();
        }
        // Verify that the comparator after deserialization is the same (or equal)
        Comparator<?> after = deserialized.comparator();
        assertNotNull(after, "Comparator should not be null after deserialization.");
        assertEquals(comparator.getClass(), after.getClass(), "Comparator class should be preserved after serialization.");
        // For natural order, equals() is not overridden, so we compare class identity
        // and also ensure that ordering behaviour is unchanged.
        List<String> sorted = new ArrayList<>(deserialized);
        @SuppressWarnings("unchecked")
        Comparator<? super String> comp = (Comparator<? super String>) after;
        sorted.sort(comp);
        assertEquals(Arrays.asList("alpha", "beta"), sorted, "Comparator must correctly order elements after deserialization.");
    }

    /* ----------------------------------------------------------------------
     *  Implementation of NavigableSet<E> – required because the test class
     *  declares that it implements NavigableSet<E>.  The implementation is
     *  deliberately simple and delegates to an internal ConcurrentSkipListSet,
     *  while handling a possible {@code null} element separately.
     * ---------------------------------------------------------------------- */
    @Override
    public boolean add(E e) {
        if (e == null) {
            if (containsNull)
                return false;
            containsNull = true;
            return true;
        }
        return delegate.add(e);
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) {
            if (!containsNull)
                return false;
            containsNull = false;
            return true;
        }
        return delegate.remove(o);
    }

    @Override
    public void clear() {
        delegate.clear();
        containsNull = false;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null)
            return containsNull;
        return delegate.contains(o);
    }

    @Override
    public int size() {
        return delegate.size() + (containsNull ? 1 : 0);
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public Iterator<E> iterator() {
        return new NullSafeIterator<>(delegate.iterator(), containsNull);
    }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         // The descending view must also honour the presence of null.
//         ConcurrentNavigableSetNullSafe<E> descending = new ConcurrentNavigableSetNullSafe<>(originalComparator);
//         descending.containsNull = this.containsNull;
//         descending.delegate.addAll(this.delegate.descendingSet());
//         return descending;
//     }

    @Override
    public Iterator<E> descendingIterator() {
        return new NullSafeIterator<>(delegate.descendingIterator(), containsNull);
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E e : c) {
            if (add(e))
                modified = true;
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        // Handle null specially
        if (containsNull && !c.contains(null)) {
            containsNull = false;
            changed = true;
        }
        // Delegate the rest to the underlying set
        if (delegate.retainAll(c))
            changed = true;
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        if (containsNull && c.contains(null)) {
            containsNull = false;
            changed = true;
        }
        if (delegate.removeAll(c))
            changed = true;
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] array = new Object[size()];
        int idx = 0;
        if (containsNull)
            array[idx++] = null;
        for (E e : delegate) array[idx++] = e;
        return array;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        int sz = size();
        T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
        int idx = 0;
        if (containsNull)
            arr[idx++] = (T) null;
        for (E e : delegate) arr[idx++] = (T) e;
        if (arr.length > sz)
            arr[sz] = null;
        return arr;
    }

    @Override
    public Comparator<? super E> comparator() {
        return originalComparator;
    }

    @Override
    public E first() {
        if (containsNull)
            return null;
        return delegate.first();
    }

    @Override
    public E last() {
        if (delegate.isEmpty())
            return containsNull ? null : null;
        return delegate.last();
    }

    @Override
    public E lower(E e) {
        if (e == null)
            return null;
        if (containsNull) {
            if (originalComparator != null) {
                if (originalComparator.compare(null, e) < 0)
                    return null;
            } else {
                // No comparator – we cannot compare null, assume null is lower
                return null;
            }
        }
        return delegate.lower(e);
    }

    @Override
    public E floor(E e) {
        if (e == null)
            return containsNull ? null : null;
        if (containsNull) {
            if (originalComparator != null) {
                if (originalComparator.compare(null, e) <= 0)
                    return null;
            } else {
                return null;
            }
        }
        return delegate.floor(e);
    }

    @Override
    public E ceiling(E e) {
        if (containsNull) {
            if (e == null) {
                return null;
            }
            if (originalComparator != null) {
                if (originalComparator.compare(null, e) >= 0)
                    return null;
            } else {
                return null;
            }
        }
        return delegate.ceiling(e);
    }

    @Override
    public E higher(E e) {
        if (containsNull) {
            if (originalComparator != null) {
                if (originalComparator.compare(null, e) > 0)
                    return null;
            } else {
                return null;
            }
        }
        return delegate.higher(e);
    }

    @Override
    public E pollFirst() {
        if (containsNull) {
            containsNull = false;
            return null;
        }
        return delegate.pollFirst();
    }

    @Override
    public E pollLast() {
        if (!delegate.isEmpty())
            return delegate.pollLast();
        if (containsNull) {
            containsNull = false;
            return null;
        }
        return null;
    }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         NavigableSet<E> sub = delegate.subSet(fromElement, fromInclusive, toElement, toInclusive);
//         ConcurrentNavigableSetNullSafe<E> result = new ConcurrentNavigableSetNullSafe<>(originalComparator);
//         result.delegate.addAll(sub);
//         if (containsNull && withinBounds(null, fromElement, fromInclusive, toElement, toInclusive))
//             result.containsNull = true;
//         return result;
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         NavigableSet<E> head = delegate.headSet(toElement, inclusive);
//         ConcurrentNavigableSetNullSafe<E> result = new ConcurrentNavigableSetNullSafe<>(originalComparator);
//         result.delegate.addAll(head);
//         if (containsNull && withinUpperBound(null, toElement, inclusive))
//             result.containsNull = true;
//         return result;
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         NavigableSet<E> tail = delegate.tailSet(fromElement, inclusive);
//         ConcurrentNavigableSetNullSafe<E> result = new ConcurrentNavigableSetNullSafe<>(originalComparator);
//         result.delegate.addAll(tail);
//         if (containsNull && withinLowerBound(null, fromElement, inclusive))
//             result.containsNull = true;
//         return result;
//     }

    @Override
    public SortedSet<E> subSet(E fromElement, E toElement) {
        return subSet(fromElement, true, toElement, false);
    }

    @Override
    public SortedSet<E> headSet(E toElement) {
        return headSet(toElement, false);
    }

    @Override
    public SortedSet<E> tailSet(E fromElement) {
        return tailSet(fromElement, true);
    }

    @SuppressWarnings("unchecked")
    private int compare(E a, E b) {
        if (originalComparator != null)
            return originalComparator.compare(a, b);
        return ((Comparable<? super E>) a).compareTo(b);
    }
}