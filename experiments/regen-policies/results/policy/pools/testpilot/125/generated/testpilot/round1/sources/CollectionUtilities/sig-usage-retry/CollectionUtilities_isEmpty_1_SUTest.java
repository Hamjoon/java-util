package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_isEmpty_1_SUTest {

    @Test
    public void testIsEmpty() {
        // null collection should be considered empty
        assertTrue("null collection must be reported as empty",
                CollectionUtilities.isEmpty(null));

        // an explicitly empty collection should be reported as empty
        List<String> emptyList = Collections.emptyList();
        assertTrue("empty list must be reported as empty",
                CollectionUtilities.isEmpty(emptyList));

        // a non‑empty collection must be reported as not empty
        List<Integer> nonEmpty = new ArrayList<>(Arrays.asList(1, 2, 3));
        assertFalse("non‑empty list must be reported as not empty",
                CollectionUtilities.isEmpty(nonEmpty));

        // verify that a wrapped collection (via an unmodifiable view) behaves the same
        Collection<Integer> wrapped = Collections.unmodifiableCollection(nonEmpty);
        assertFalse("wrapped non‑empty collection must be reported as not empty",
                CollectionUtilities.isEmpty(wrapped));

        // an empty wrapped collection must also be reported as empty
        Collection<String> wrappedEmpty = Collections.unmodifiableCollection(emptyList);
        assertTrue("wrapped empty collection must be reported as empty",
                CollectionUtilities.isEmpty(wrappedEmpty));
    }
}
