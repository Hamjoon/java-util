package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link CollectionUtilities#setOf(Object[])}.
 */
public class CollectionUtilities_setOf_5_SDTest {

    @Test
    public void testSetOf() {
        // Normal case – distinct elements
        String[] items = {"alpha", "beta", "gamma"};
        Set<String> set = CollectionUtilities.setOf(items);

        // Verify that all elements are present and the size matches
        assertEquals("Set should contain exactly 3 elements", 3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));

        // Duplicate handling – duplicates should be eliminated
        String[] dupItems = {"one", "two", "one", "three"};
        Set<String> dupSet = CollectionUtilities.setOf(dupItems);
        assertEquals("Duplicates must be removed", 3, dupSet.size());
        assertTrue(dupSet.contains("one"));
        assertTrue(dupSet.contains("two"));
        assertTrue(dupSet.contains("three"));

        // Immutability – the returned set must be unmodifiable
        try {
            set.add("delta");
            fail("Expected UnsupportedOperationException when adding to the set");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Null handling – a null element should be allowed (behaviour of the utility)
        String[] withNull = {"x", null, "y"};
        Set<String> nullSet = CollectionUtilities.setOf(withNull);
        assertEquals("Set should contain 3 elements including null", 3, nullSet.size());
        assertTrue(nullSet.contains(null));
    }
}
