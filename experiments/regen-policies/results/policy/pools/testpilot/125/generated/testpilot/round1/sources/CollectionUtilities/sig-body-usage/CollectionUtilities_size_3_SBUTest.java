package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class CollectionUtilities_size_3_SBUTest {

    @Test
    public void testSize() {
        // 1. Null collection should be reported as size 0
        assertEquals("Null collection should return 0", 0, CollectionUtilities.size(null));

        // 2. Empty collection should be reported as size 0
        Collection<String> empty = Collections.emptyList();
        assertEquals("Empty collection should return 0", 0, CollectionUtilities.size(empty));

        // 3. Non‑empty collection should return its actual size
        List<Integer> numbers = new ArrayList<>(Arrays.asList(1, 2, 3, 4));
        assertEquals("List with 4 elements should return 4", 4, CollectionUtilities.size(numbers));

        // 4. After mutation the size should reflect the new count
        numbers.remove(Integer.valueOf(2));
        assertEquals("List after removing one element should return 3", 3, CollectionUtilities.size(numbers));

        // 5. Custom collection implementation that reports a fixed size
        Collection<Double> custom = new AbstractCollection<Double>() {
            @Override
            public Iterator<Double> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 7;
            }
        };
        assertEquals("Custom collection should return its overridden size of 7", 7, CollectionUtilities.size(custom));
    }
}
