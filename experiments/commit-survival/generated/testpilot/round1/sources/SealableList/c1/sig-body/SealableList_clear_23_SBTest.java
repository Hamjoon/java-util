package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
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
        SealableList<String> list = new SealableList<>(backing);

        // ensure the list is populated
        assertEquals(2, list.size());

        // clear should empty the list without throwing
        list.clear();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());

        // ----- Sealed behavior -----
        List<String> sealedBacking = new ArrayList<>();
        sealedBacking.add("alpha");
        SealableList<String> sealedList = new SealableList<>(sealedBacking);
        // seal the list – the concrete API uses the method name `seal()`
        sealedList.seal();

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
