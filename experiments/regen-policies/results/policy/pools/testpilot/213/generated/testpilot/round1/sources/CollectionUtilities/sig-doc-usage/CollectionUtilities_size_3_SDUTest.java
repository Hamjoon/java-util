package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_size_3_SDUTest {

    @Test
    public void testSize() {
        // Null collection should be treated as empty.
        assertEquals("null collection should return size 0", 0, CollectionUtilities.size(null));

        // Empty collection should return 0.
        Collection<String> empty = Collections.emptyList();
        assertEquals("empty collection should return size 0", 0, CollectionUtilities.size(empty));

        // Non‑empty collection should return its actual size.
        List<Integer> numbers = new ArrayList<>(Arrays.asList(10, 20, 30, 40, 50));
        assertEquals("collection with 5 elements should return size 5", 5, CollectionUtilities.size(numbers));

        // Verify that the method works with a different collection implementation.
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        assertEquals("set with 2 elements should return size 2", 2, CollectionUtilities.size(set));
    }
}
