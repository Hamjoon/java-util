package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_isEmpty_1_SDUTest {

    @Test
    public void testIsEmpty() {
        // null collection should be considered empty
        assertTrue("null collection must be reported as empty", CollectionUtilities.isEmpty(null));

        // an explicitly empty collection should be reported as empty
        List<String> emptyList = new ArrayList<>();
        assertTrue("empty list must be reported as empty", CollectionUtilities.isEmpty(emptyList));

        // a non‑empty collection must be reported as not empty
        List<Integer> numbers = new ArrayList<>(Arrays.asList(1, 2, 3));
        assertFalse("non‑empty list must be reported as not empty", CollectionUtilities.isEmpty(numbers));

        // verify that a wrapped collection (via CollectionsWrappers) behaves the same
        Collection<String> wrappedEmpty = CollectionsWrappers.wrap(emptyList);
        assertTrue("wrapped empty collection must be reported as empty", CollectionUtilities.isEmpty(wrappedEmpty));

        Collection<Integer> wrappedNonEmpty = CollectionsWrappers.wrap(numbers);
        assertFalse("wrapped non‑empty collection must be reported as not empty", CollectionUtilities.isEmpty(wrappedNonEmpty));
    }
}
