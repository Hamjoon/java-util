package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Arrays;
import java.lang.reflect.Method;

/**
 * Tests for {@link SealableNavigableSet#tailSet(Object, boolean)}.
 */
public class SealableNavigableSet_tailSet_25_STest {

    @Test
    public void testTailSet() throws Exception {
        // Create a SealableNavigableSet backed by a TreeSet and populate it.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Inclusive tailSet should contain the fromElement and all higher elements.
        NavigableSet<Integer> inclusive = set.tailSet(3, true);
        assertEquals(new TreeSet<Integer>(Arrays.asList(3, 4, 5)), inclusive);

        // Exclusive tailSet should start after the fromElement.
        NavigableSet<Integer> exclusive = set.tailSet(3, false);
        assertEquals(new TreeSet<Integer>(Arrays.asList(4, 5)), exclusive);

        // Verify that the view reflects changes made to the original set.
        set.add(6);
        assertTrue(inclusive.contains(6));
        assertTrue(exclusive.contains(6));

        // Verify that modifications through the view affect the original set.
        exclusive.remove(4);
        assertFalse(set.contains(4));
        assertFalse(exclusive.contains(4));
        assertTrue(set.contains(5)); // other elements remain

        // Ensure that sealing the original set also seals the view.
        // Use reflection to invoke the seal method (if present) to avoid compile‑time dependency.
        Method sealMethod = set.getClass().getMethod("seal");
        sealMethod.invoke(set);

        try {
            inclusive.add(7);
            fail("Expected UnsupportedOperationException after sealing");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            exclusive.remove(5);
            fail("Expected UnsupportedOperationException after sealing");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
