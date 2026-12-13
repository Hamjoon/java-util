package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Collections;
import java.util.Iterator;

public class CollectionUtilities_setOf_5_SBTest {

    @Test
    public void testSetOf() {
        // 1. null argument -> unmodifiable empty set
        Set<String> nullSet = CollectionUtilities.setOf((String[]) null);
        assertNotNull("Result should not be null", nullSet);
        assertTrue("Set should be empty for null input", nullSet.isEmpty());
        try {
            nullSet.add("x");
            fail("Expected UnsupportedOperationException when adding to nullSet");
        } catch (UnsupportedOperationException ignored) { }

        // 2. empty var‑args -> unmodifiable empty set
        Set<Integer> emptySet = CollectionUtilities.setOf();
        assertNotNull("Result should not be null", emptySet);
        assertTrue("Set should be empty for empty input", emptySet.isEmpty());
        try {
            emptySet.add(1);
            fail("Expected UnsupportedOperationException when adding to emptySet");
        } catch (UnsupportedOperationException ignored) { }

        // 3. non‑empty input, check contents, order, duplicates, and immutability
        Set<String> set = CollectionUtilities.setOf("alpha", "beta", "alpha", "gamma");
        assertEquals("Set should contain 3 distinct elements", 3, set.size());

        // Verify iteration order matches insertion order (LinkedHashSet semantics)
        Iterator<String> it = set.iterator();
        assertEquals("First element should be 'alpha'", "alpha", it.next());
        assertEquals("Second element should be 'beta'", "beta", it.next());
        assertEquals("Third element should be 'gamma'", "gamma", it.next());

        // Verify the set is unmodifiable
        try {
            set.add("delta");
            fail("Expected UnsupportedOperationException when adding to immutable set");
        } catch (UnsupportedOperationException ignored) { }

        // Verify that the set returned is indeed the unmodifiable view provided by Collections
        // (i.e., attempts to remove also fail)
        try {
            set.remove("alpha");
            fail("Expected UnsupportedOperationException when removing from immutable set");
        } catch (UnsupportedOperationException ignored) { }

        // 4. Ensure that the returned set is not the same instance as the internal empty set
        // (they are both empty but should be distinct objects)
        assertNotSame("Empty set instances should be distinct", emptySet, Collections.emptySet());
    }
}
