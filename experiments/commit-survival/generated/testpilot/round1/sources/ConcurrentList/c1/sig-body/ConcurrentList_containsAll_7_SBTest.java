package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

// com.cedarsoftware.util.ConcurrentList
// public boolean containsAll(Collection<?> c)
// public boolean containsAll(Collection<?> c) { return readOperation(() -> new HashSet<>(list).containsAll(c)); }
public class ConcurrentList_containsAll_7_SBTest {

    @Test
    public void testContainsAll() {
        // Prepare a ConcurrentList with known elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // 1. A collection that is fully contained in the list should return true
        Collection<String> subset = Arrays.asList("alpha", "gamma");
        assertTrue("List should contain all elements of the subset collection", list.containsAll(subset));

        // 2. A collection that contains an element not present in the list should return false
        Collection<String> notContained = Arrays.asList("alpha", "delta");
        assertFalse("List should not contain element 'delta'", list.containsAll(notContained));

        // 3. An empty collection should always return true
        Collection<String> empty = Collections.emptyList();
        assertTrue("List should contain all elements of an empty collection", list.containsAll(empty));

        // 4. Passing a null collection should throw NullPointerException (HashSet constructor will NPE)
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
