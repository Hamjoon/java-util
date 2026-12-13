package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_getEmptyCollection_9_STest {

    @Test
    public void testGetEmptyCollection() {
        // ----- Test with a List -----
        List<String> sourceList = new ArrayList<>(Arrays.asList("alpha", "beta"));
        Collection<String> emptyFromList = CollectionUtilities.getEmptyCollection(sourceList);

        // The result must be non‑null, empty and a List
        assertNotNull(emptyFromList);
        assertTrue(emptyFromList.isEmpty());
        assertTrue(emptyFromList instanceof List);

        // The returned collection should be immutable – attempts to modify must fail
        try {
            emptyFromList.add("gamma");
            fail("Expected UnsupportedOperationException when adding to the empty List");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // ----- Test with a Set -----
        Set<Integer> sourceSet = new HashSet<>(Arrays.asList(1, 2, 3));
        Collection<Integer> emptyFromSet = CollectionUtilities.getEmptyCollection(sourceSet);

        // The result must be non‑null, empty and a Set
        assertNotNull(emptyFromSet);
        assertTrue(emptyFromSet.isEmpty());
        assertTrue(emptyFromSet instanceof Set);

        // The returned collection should be immutable – attempts to modify must fail
        try {
            emptyFromSet.add(4);
            fail("Expected UnsupportedOperationException when adding to the empty Set");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // ----- Ensure the same empty instance is returned each time (singleton behavior) -----
        Collection<String> secondEmptyFromList = CollectionUtilities.getEmptyCollection(sourceList);
        assertSame("Expected the same empty collection instance to be returned", emptyFromList, secondEmptyFromList);
    }
}
