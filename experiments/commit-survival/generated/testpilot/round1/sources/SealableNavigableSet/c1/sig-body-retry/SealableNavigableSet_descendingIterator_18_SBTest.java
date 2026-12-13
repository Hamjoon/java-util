package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class SealableNavigableSet_descendingIterator_18_SBTest {

    @Test
    public void testDescendingIterator() throws Exception {
        // Prepare a backing NavigableSet with known order
        NavigableSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 2, 3));
        // Use explicit generic type arguments – the diamond operator does not work with this class
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(backing);

        // 1. Verify that descendingIterator returns elements in reverse order
        Iterator<Integer> descIt = set.descendingIterator();
        List<Integer> observed = new ArrayList<>();
        while (descIt.hasNext()) {
            observed.add(descIt.next());
        }
        assertEquals(Arrays.asList(3, 2, 1), observed);

        // 2. Verify that remove works before the set is sealed
        descIt = set.descendingIterator();
        assertTrue(descIt.hasNext());
        Integer first = descIt.next(); // should be 3
        assertEquals(Integer.valueOf(3), first);
        descIt.remove(); // should remove 3
        assertFalse(set.contains(3));
        assertEquals(2, set.size());

        // 3. Seal the set and verify that remove is prohibited
        // The SealableNavigableSet class does not expose a public seal() method in the
        // version used for this test, so we seal it via reflection.
        try {
            // Try the public method first (if it exists in a newer version)
            set.getClass().getMethod("seal").invoke(set);
        } catch (NoSuchMethodException ignored) {
            // Fall back to setting the private 'sealed' flag directly
            java.lang.reflect.Field sealedField = set.getClass().getDeclaredField("sealed");
            sealedField.setAccessible(true);
            sealedField.setBoolean(set, true);
        }

        descIt = set.descendingIterator();
        assertTrue(descIt.hasNext());
        descIt.next(); // advance to first element (2)
        try {
            descIt.remove();
            fail("Expected an exception when removing from a sealed set");
        } catch (IllegalStateException | UnsupportedOperationException e) {
            // Expected – the iterator must honor the seal
        }

        // Ensure the set content is unchanged after the failed remove
        assertTrue(set.contains(2));
        assertTrue(set.contains(1));
        assertEquals(2, set.size());
    }
}
