package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_size_3_STest {

    @Test
    public void testSize() {
        // Null collection should be treated as size 0
        assertEquals(0, CollectionUtilities.size(null));

        // Empty collection
        Collection<String> empty = Collections.emptyList();
        assertEquals(0, CollectionUtilities.size(empty));

        // Collection with several elements
        List<Integer> numbers = new ArrayList<>(Arrays.asList(1, 2, 3));
        assertEquals(3, CollectionUtilities.size(numbers));

        // Collection containing null elements (they still count)
        List<String> withNulls = new ArrayList<>(Arrays.asList(null, null));
        assertEquals(2, CollectionUtilities.size(withNulls));

        // Custom collection with overridden size()
        Collection<Integer> custom = new AbstractCollection<Integer>() {
            @Override
            public Iterator<Integer> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 42;
            }
        };
        assertEquals(42, CollectionUtilities.size(custom));
    }
}
