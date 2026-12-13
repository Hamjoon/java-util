package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Iterator;
import java.util.Set;

public class CollectionUtilities_setOf_5_SBDTest {

    @Test
    public void testSetOf() {
        // 1. Normal usage – non‑null, non‑empty array
        String[] items = {"alpha", "beta", "gamma"};
        Set<String> set = CollectionUtilities.setOf(items);
        // Verify size and contents
        assertEquals(3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));
        // Verify iteration order (LinkedHashSet preserves insertion order)
        Iterator<String> it = set.iterator();
        assertEquals("alpha", it.next());
        assertEquals("beta", it.next());
        assertEquals("gamma", it.next());
        // Verify unmodifiable – adding should throw UnsupportedOperationException
        try {
            set.add("delta");
            fail("Expected UnsupportedOperationException when adding to unmodifiable set");
        } catch (UnsupportedOperationException ignored) { }

        // 2. Null input – should return an empty unmodifiable set
        Set<Object> nullSet = CollectionUtilities.setOf((Object[]) null);
        assertTrue(nullSet.isEmpty());
        try {
            nullSet.add(new Object());
            fail("Expected UnsupportedOperationException when adding to empty unmodifiable set");
        } catch (UnsupportedOperationException ignored) { }

        // 3. Empty array – should also return an empty unmodifiable set
        Set<Integer> emptySet = CollectionUtilities.setOf(new Integer[0]);
        assertTrue(emptySet.isEmpty());
        try {
            emptySet.add(1);
            fail("Expected UnsupportedOperationException when adding to empty unmodifiable set");
        } catch (UnsupportedOperationException ignored) { }

        // 4. Array containing a null element – should throw NullPointerException
        try {
            CollectionUtilities.setOf("valid", null, "alsoValid");
            fail("Expected NullPointerException when array contains null element");
        } catch (NullPointerException ignored) { }
    }
}
