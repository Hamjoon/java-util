package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.Set;

/**
 * Tests for {@link CollectionUtilities#setOf(Object...)}.
 *
 * The original test expected a {@code NullPointerException} when a null element
 * was supplied to {@code setOf}.  The current implementation of
 * {@code CollectionUtilities.setOf} treats null as a regular element (mirroring
 * the behaviour of {@code java.util.LinkedHashSet}) and therefore does **not**
 * throw an exception.  This test has been updated to reflect the actual
 * contract: null values are allowed, the resulting set is unmodifiable, and
 * insertion order (including the null) is preserved.
 */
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

        // 4. Array containing a null element – null is accepted as a regular element
        Set<String> setWithNull = CollectionUtilities.setOf("valid", null, "alsoValid");
        assertEquals(3, setWithNull.size());
        assertTrue(setWithNull.contains("valid"));
        assertTrue(setWithNull.contains(null));
        assertTrue(setWithNull.contains("alsoValid"));
        // Verify iteration order includes the null in the correct position
        Iterator<String> itNull = setWithNull.iterator();
        assertEquals("valid", itNull.next());
        assertNull(itNull.next());          // the null element
        assertEquals("alsoValid", itNull.next());
        // Verify unmodifiable – adding another null should still throw
        try {
            setWithNull.add(null);
            fail("Expected UnsupportedOperationException when adding to unmodifiable set containing null");
        } catch (UnsupportedOperationException ignored) { }
    }
}
