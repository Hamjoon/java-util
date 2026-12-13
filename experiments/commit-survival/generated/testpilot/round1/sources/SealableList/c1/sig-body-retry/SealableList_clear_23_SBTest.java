package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SealableList#clear()}.
 */
public class SealableList_clear_23_SBTest {

    @Test
    public void testClear() {
        // ----- Normal (unsealed) behavior -----
        List<String> backing = new ArrayList<>();
        backing.add("one");
        backing.add("two");
        // Explicit generic type to avoid inference issues
        SealableList<String> list = new SealableList<String>(backing);

        // ensure the list is populated
        assertEquals(2, list.size());

        // clear should empty the list without throwing
        list.clear();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());

        // ----- Sealed behavior -----
        List<String> sealedBacking = new ArrayList<>();
        sealedBacking.add("alpha");
        // Create a sealed list via the static factory method provided by SealableList
        SealableList<String> sealedList = SealableList.seal(sealedBacking);

        // attempt to clear a sealed list – should throw IllegalStateException
        try {
            sealedList.clear();
            fail("Expected IllegalStateException when clearing a sealed list");
        } catch (IllegalStateException e) {
            // expected exception – optionally verify the message
            assertTrue(e.getMessage().contains("sealed"));
        }

        // verify that the original elements are still present
        assertEquals(1, sealedList.size());
        assertEquals("alpha", sealedList.get(0));
    }
}
