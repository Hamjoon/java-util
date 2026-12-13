package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CollectionUtilities#size(Collection)}.
 */
public class CollectionUtilities_size_3_SBDUTest {

    @Test
    public void testSize() {
        // Null collection should be treated as empty.
        assertEquals("Null collection should return size 0", 0, CollectionUtilities.size(null));

        // Empty collection should return 0.
        List<String> emptyList = Collections.emptyList();
        assertEquals("Empty list should return size 0", 0, CollectionUtilities.size(emptyList));

        // Non‑empty immutable collection.
        List<Integer> immutableList = Arrays.asList(1, 2, 3, 4);
        assertEquals("Immutable list should return its actual size", 4, CollectionUtilities.size(immutableList));

        // Mutable collection with elements added dynamically.
        Collection<String> mutableCollection = new ArrayList<>();
        mutableCollection.add("alpha");
        mutableCollection.add("beta");
        assertEquals("Mutable collection should return its actual size", 2, CollectionUtilities.size(mutableCollection));
    }
}
