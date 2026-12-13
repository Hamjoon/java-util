package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link CollectionUtilities#isEmpty(Collection)}.
 */
public class CollectionUtilities_isEmpty_1_STest {

    @Test
    public void testIsEmpty() {
        // null collection should be considered empty
        assertTrue("null should be reported as empty", CollectionUtilities.isEmpty(null));

        // an explicitly empty collection
        List<String> emptyList = new ArrayList<>();
        assertTrue("empty list should be reported as empty", CollectionUtilities.isEmpty(emptyList));

        // a non‑empty collection
        List<Integer> nonEmpty = new ArrayList<>();
        nonEmpty.add(42);
        assertFalse("list with elements should not be reported as empty", CollectionUtilities.isEmpty(nonEmpty));

        // wrapper around an empty collection – the utility must still recognise it as empty
        Collection<String> wrappedEmpty = CollectionsWrappers.wrap(emptyList);
        assertTrue("wrapped empty collection should be reported as empty", CollectionUtilities.isEmpty(wrappedEmpty));

        // wrapper around a non‑empty collection – should be reported as non‑empty
        Collection<Integer> wrappedNonEmpty = CollectionsWrappers.wrap(nonEmpty);
        assertFalse("wrapped non‑empty collection should not be reported as empty", CollectionUtilities.isEmpty(wrappedNonEmpty));

        // ensure the original collection was not altered by the wrapper
        assertEquals("original collection size must remain unchanged", 1, nonEmpty.size());
    }
}
