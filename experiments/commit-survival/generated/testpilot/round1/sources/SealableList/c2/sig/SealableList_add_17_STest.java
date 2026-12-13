package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_add_17_STest {

    @Test
    public void testAdd() {
        // Create a fresh SealableList and verify normal add behavior
        SealableList<String> list = new SealableList<>();
        assertTrue("add should return true for a new element", list.add("first"));
        assertEquals("list size should be 1 after one add", 1, list.size());
        assertEquals("element should be stored correctly", "first", list.get(0));

        // Seal the list – after this point modifications are prohibited
        list.seal();

        // Verify that the list is indeed sealed (size unchanged)
        assertEquals("list size should remain 1 after sealing", 1, list.size());

        // Attempt to add another element and expect an IllegalStateException
        try {
            list.add("second");
            fail("Expected IllegalStateException when adding to a sealed list");
        } catch (IllegalStateException expected) {
            // expected exception – test passes
        }

        // Ensure the list content has not changed
        assertEquals("list should still contain only the original element", "first", list.get(0));
        assertEquals("list size should still be 1", 1, list.size());
    }
}
