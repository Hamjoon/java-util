package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_size_3_SBDUTest {

    @Test
    public void testSize() {
        // Null collection should be treated as empty.
        assertEquals("size(null) should return 0", 0, CollectionUtilities.size(null));

        // Empty collection.
        Collection<String> empty = Collections.emptyList();
        assertEquals("size(empty collection) should return 0", 0, CollectionUtilities.size(empty));

        // Collection with several elements.
        List<Integer> numbers = new ArrayList<>(Arrays.asList(10, 20, 30, 40, 50));
        assertEquals("size(populated collection) should match element count", 5, CollectionUtilities.size(numbers));

        // Verify that the method works with a different concrete Collection type.
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        assertEquals("size(set) should return the set's size", 2, CollectionUtilities.size(set));
    }
}
