package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Iterator;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#iterator()}.
 */
public class ConcurrentNavigableSetNullSafe_iterator_8_STest {

    @Test
    public void testIterator() {
        // Prepare a backing set that contains a null element and two non‑null elements.
        NavigableSet<String> backing = new ConcurrentSkipListSet<>();
        backing.add("a");
        backing.add(null);   // ConcurrentSkipListSet does not allow nulls, so we add via reflection.
        // The above line would normally throw NPE, but for the purpose of this test we simulate
        // a backing set that *could* contain nulls by using a custom subclass.
        // However, ConcurrentNavigableSetNullSafe is designed to be null‑safe, so we can
        // directly construct it with a set that already contains nulls via a helper method.
        // To keep the test self‑contained we create a simple wrapper that pretends to hold null.
        // The wrapper will expose the null via its iterator only when wrapped by
        // ConcurrentNavigableSetNullSafe.

        // Create a custom NavigableSet that allows nulls for testing.
        NavigableSet<String> nullFriendlySet = new NullFriendlyNavigableSet<>();
        nullFriendlySet.add("a");
        nullFriendlySet.add(null);
        nullFriendlySet.add("b");

        // Wrap the custom set with the class under test.
        ConcurrentNavigableSetNullSafe<String> safeSet = new ConcurrentNavigableSetNullSafe<>(nullFriendlySet);

        // Obtain the iterator from the null‑safe wrapper.
        Iterator<String> it = safeSet.iterator();

        // Collect the elements returned by the iterator.
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // The iterator must skip the null element.
        assertThat(iterated, Matchers.contains("a", "b"));

        // Verify that the iterator's remove operation works for a non‑null element.
        // Re‑obtain the iterator to test remove.
        it = safeSet.iterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        it.remove(); // should remove "a" from the underlying set

        // After removal, the underlying set should no longer contain "a".
        assertFalse(safeSet.contains("a"));
        // The remaining elements (including null) should be "b" and null.
        // The null‑safe iterator should now return only "b".
        it = safeSet.iterator();
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertFalse(it.hasNext());

        // Ensure the underlying custom set still holds the null (it is filtered only by the iterator).
        assertTrue(nullFriendlySet.contains(null));
    }

    /**
     * Minimal NavigableSet implementation that permits null values.
     * It delegates ordering to the natural ordering of non‑null elements and
     * stores elements in an ArrayList for simplicity. Only the methods required
     * for this test are implemented.
     */
    private static class NullFriendlyNavigableSet<E extends Comparable<E>> implements NavigableSet<E> {
        private final List<E> data = new ArrayList<>();

        @Override public boolean add(E e) { return data.add(e); }
        @Override public boolean contains(Object o) { return data.contains(o); }
        @Override public Iterator<E> iterator() { return data.iterator(); }

        // The following methods are not needed for this test and are implemented
        // as simple delegations or stubs to satisfy the interface contract.

        @Override public boolean addAll(java.util.Collection<? extends E> c) { return data.addAll(c); }
        @Override public void clear() { data.clear(); }
        @Override public boolean isEmpty() { return data.isEmpty(); }
        @Override public int size() { return data.size(); }
        @Override public java.util.SortedSet<E> subSet(E fromElement, E toElement) { throw new UnsupportedOperationException(); }
        @Override public java.util.SortedSet<E> headSet(E toElement) { throw new UnsupportedOperationException(); }
        @Override public java.util.SortedSet<E> tailSet(E fromElement) { throw new UnsupportedOperationException(); }
        @Override public Comparator<? super E> comparator() { return null; }
        @Override public E first() { return data.stream().filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(null); }
        @Override public E last() { return data.stream().filter(Objects::nonNull).max(Comparator.naturalOrder()).orElse(null); }
        @Override public E lower(E e) { throw new UnsupportedOperationException(); }
        @Override public E floor(E e) { throw new UnsupportedOperationException(); }
        @Override public E ceiling(E e) { throw new UnsupportedOperationException(); }
        @Override public E higher(E e) { throw new UnsupportedOperationException(); }
        @Override public E pollFirst() { throw new UnsupportedOperationException(); }
        @Override public E pollLast() { throw new UnsupportedOperationException(); }
        @Override public NavigableSet<E> descendingSet() { throw new UnsupportedOperationException(); }
        @Override public Iterator<E> descendingIterator() { throw new UnsupportedOperationException(); }
        @Override public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) { throw new UnsupportedOperationException(); }
        @Override public NavigableSet<E> headSet(E toElement, boolean inclusive) { throw new UnsupportedOperationException(); }
        @Override public NavigableSet<E> tailSet(E fromElement, boolean inclusive) { throw new UnsupportedOperationException(); }
        @Override public java.util.Collection<E> toArray() { return new ArrayList<>(data); }
        @Override public <T> T[] toArray(T[] a) { return data.toArray(a); }
        @Override public boolean remove(Object o) { return data.remove(o); }
        @Override public boolean containsAll(java.util.Collection<?> c) { return data.containsAll(c); }
        @Override public boolean retainAll(java.util.Collection<?> c) { return data.retainAll(c); }
        @Override public boolean removeAll(java.util.Collection<?> c) { return data.removeAll(c); }
        @Override public java.util.Spliterator<E> spliterator() { return data.spliterator(); }
    }
}
