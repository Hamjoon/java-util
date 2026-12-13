package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_containsAll_10_STest {

    @Test
    public void testContainsAll() {
        // Create a ConcurrentSet and populate it with some values
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // 1. containsAll with an empty collection should be true
        Collection<String> empty = Collections.emptyList();
        assertTrue("Empty collection should be considered contained", set.containsAll(empty));

        // 2. containsAll with a collection that is a subset of the set
        List<String> subset = Arrays.asList("alpha", "beta");
        assertTrue("Set should contain all elements of its subset", set.containsAll(subset));

        // 3. containsAll with a collection that exactly matches the set
        List<String> exact = Arrays.asList("alpha", "beta", "gamma");
        assertTrue("Set should contain all elements when collection matches exactly", set.containsAll(exact));

        // 4. containsAll with a collection that has an element not present in the set
        List<String> superset = Arrays.asList("alpha", "beta", "delta");
        assertFalse("Set should not contain all elements when a foreign element is present", set.containsAll(superset));

        // 5. containsAll with duplicate elements in the collection (duplicates should not affect the result)
        List<String> duplicates = Arrays.asList("alpha", "alpha", "beta");
        assertTrue("Duplicates in the collection should not affect containment", set.containsAll(duplicates));

        // 6. containsAll with null element (ConcurrentSet does not allow null, so collection containing null should return false)
        List<String> withNull = Arrays.asList("alpha", null);
        try {
            boolean result = set.containsAll(withNull);
            // If the implementation simply returns false for nulls, we accept that.
            assertFalse("Collection containing null should not be fully contained", result);
        } catch (NullPointerException e) {
            // Some implementations may throw NPE; both behaviours are acceptable for this test.
        }
    }
}
