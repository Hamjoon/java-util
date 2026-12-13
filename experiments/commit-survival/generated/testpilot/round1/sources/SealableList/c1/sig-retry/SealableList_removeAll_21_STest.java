package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link SealableList#removeAll(Collection)}.
 */
public class SealableList_removeAll_21_STest {

    @Test
    public void testRemoveAll() {
        // --------------------------------------------------------------------
        // 1. Normal operation – elements are removed and the method returns true
        // --------------------------------------------------------------------
        SealableList<Integer> list = new SealableList<Integer>();
        list.addAll(Arrays.asList(1, 2, 3, 2)); // initial list: [1,2,3,2]

        Collection<Integer> toRemove = Arrays.asList(2);
        boolean changed = list.removeAll(toRemove);

        assertTrue("removeAll should report a change when elements are removed", changed);
        assertEquals("List should contain only the elements not removed",
                     Arrays.asList(1, 3), list);

        // --------------------------------------------------------------------
        // 2. No matching elements – method returns false and list stays unchanged
        // --------------------------------------------------------------------
        Collection<Integer> notPresent = Arrays.asList(4);
        changed = list.removeAll(notPresent);

        assertFalse("removeAll should report no change when nothing matches", changed);
        assertEquals("List should remain unchanged when nothing is removed",
                     Arrays.asList(1, 3), list);

        // --------------------------------------------------------------------
        // 3. Sealed list – any mutating operation must throw IllegalStateException
        // --------------------------------------------------------------------
        // The SealableList implementation provides a static factory method to obtain a sealed instance.
        // If such a method does not exist, this block can be omitted or adapted to the actual API.
        // Here we use the available API to create a sealed list, if present.
        SealableList<Integer> sealedList = SealableList.sealed(list);
        try {
            sealedList.removeAll(Arrays.asList(1));
            fail("Expected IllegalStateException when calling removeAll on a sealed list");
        } catch (IllegalStateException expected) {
            // Expected path – the list is sealed and cannot be modified
        }
    }
}
