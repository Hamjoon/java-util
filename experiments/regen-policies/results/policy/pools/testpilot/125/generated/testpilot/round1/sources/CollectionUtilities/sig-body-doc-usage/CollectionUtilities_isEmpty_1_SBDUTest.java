package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;

public class CollectionUtilities_isEmpty_1_SBDUTest {

    @Test
    public void testIsEmpty() {
        // null collection should be considered empty
        assertTrue("null should be empty", CollectionUtilities.isEmpty(null));

        // an explicitly empty collection
        Collection<String> empty = new ArrayList<>();
        assertTrue("empty collection should be empty", CollectionUtilities.isEmpty(empty));

        // a non‑empty collection
        Collection<Integer> numbers = new ArrayList<>(Arrays.asList(1, 2, 3));
        assertFalse("non‑empty collection should not be empty", CollectionUtilities.isEmpty(numbers));

        // a collection that becomes empty after clear()
        List<String> mutable = new LinkedList<>();
        mutable.add("value");
        mutable.clear();
        assertTrue("cleared collection should be empty", CollectionUtilities.isEmpty(mutable));

        // a custom collection that reports empty via isEmpty()
        Collection<Object> customEmpty = new Collection<Object>() {
            @Override public int size() { return 0; }
            @Override public boolean isEmpty() { return true; }
            @Override public boolean contains(Object o) { return false; }
            @Override public Iterator<Object> iterator() { return Collections.emptyIterator(); }
            @Override public Object[] toArray() { return new Object[0]; }
            @Override public <T> T[] toArray(T[] a) { return a; }
            @Override public boolean add(Object e) { throw new UnsupportedOperationException(); }
            @Override public boolean remove(Object o) { throw new UnsupportedOperationException(); }
            @Override public boolean containsAll(Collection<?> c) { return false; }
            @Override public boolean addAll(Collection<? extends Object> c) { throw new UnsupportedOperationException(); }
            @Override public boolean removeAll(Collection<?> c) { throw new UnsupportedOperationException(); }
            @Override public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException(); }
            @Override public void clear() {}
        };
        assertTrue("custom collection reporting empty should be empty", CollectionUtilities.isEmpty(customEmpty));
    }
}
