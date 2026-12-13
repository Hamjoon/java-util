package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_size_3_SBTest {

    @Test
    public void testSize() {
        // Null collection should be treated as empty.
        assertEquals(0, CollectionUtilities.size(null));

        // Empty collection returns 0.
        Collection<String> empty = Collections.emptyList();
        assertEquals(0, CollectionUtilities.size(empty));

        // Non‑empty collection returns its actual size.
        List<Integer> numbers = new ArrayList<>(Arrays.asList(1, 2, 3, 4));
        assertEquals(4, CollectionUtilities.size(numbers));

        // Changing the collection updates the reported size.
        numbers.remove(Integer.valueOf(2));
        assertEquals(3, CollectionUtilities.size(numbers));
    }
}
