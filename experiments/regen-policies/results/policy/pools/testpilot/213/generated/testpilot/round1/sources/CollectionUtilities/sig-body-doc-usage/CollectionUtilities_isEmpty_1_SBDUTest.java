package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_isEmpty_1_SBDUTest {

    @Test
    public void testIsEmpty() {
        // null collection should be considered empty
        assertTrue(CollectionUtilities.isEmpty(null));

        // an explicitly empty collection should be considered empty
        List<String> emptyList = new ArrayList<>();
        assertTrue(CollectionUtilities.isEmpty(emptyList));

        // a non‑empty collection should not be considered empty
        List<Integer> populatedList = new ArrayList<>(Arrays.asList(1, 2, 3));
        assertFalse(CollectionUtilities.isEmpty(populatedList));

        // verify that a wrapped (unmodifiable) empty collection is still reported as empty
        Collection<String> wrappedEmpty = CollectionsWrappers.unmodifiableCollection(emptyList);
        assertTrue(CollectionUtilities.isEmpty(wrappedEmpty));

        // verify that a wrapped (unmodifiable) non‑empty collection is reported as non‑empty
        Collection<Integer> wrappedPopulated = CollectionsWrappers.unmodifiableCollection(populatedList);
        assertFalse(CollectionUtilities.isEmpty(wrappedPopulated));
    }
}
