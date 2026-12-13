package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_set_24_STest {

    @Test
    public void testSet() {
        // Create a mutable SealableList and populate it
        SealableList<String> list = new SealableList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Verify that set returns the previous element and replaces it
        String previous = list.set(1, "newBeta");
        assertEquals("beta", previous);
        assertEquals("newBeta", list.get(1));

        // Verify that setting an out‑of‑range index throws IndexOutOfBoundsException
        try {
            list.set(5, "outOfRange");
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Seal the list and verify that further modifications are prohibited
        list.seal(); // assuming seal() makes the list immutable

        try {
            list.set(0, "shouldFail");
            fail("Expected an exception when modifying a sealed list");
        } catch (Exception e) {
            // The implementation may throw IllegalStateException or UnsupportedOperationException
            assertTrue(e instanceof IllegalStateException || e instanceof UnsupportedOperationException);
        }
    }
}
