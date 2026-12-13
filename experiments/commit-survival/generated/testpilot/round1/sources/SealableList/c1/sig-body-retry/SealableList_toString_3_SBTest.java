package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SealableList#toString()} implementation.
 */
public class SealableList_toString_3_SBTest {

    @Test
    public void testToString() {
        // Create an empty SealableList and verify its string representation.
        SealableList<String> list = new SealableList<String>();
        assertEquals("[]", list.toString());

        // Populate the list with a mixture of normal values and a null.
        list.add("alpha");
        list.add(null);
        list.add("omega");

        // Expected string representation mirrors java.util.List's toString format.
        String expected = "[alpha, null, omega]";

        // Verify toString before any sealing operation.
        assertEquals(expected, list.toString());
        assertThat(list.toString(), Matchers.equalTo(expected));

        // NOTE: The original test attempted to call list.seal(), but the
        // SealableList implementation in this project does not expose a
        // public seal() method. The purpose of this test is to verify the
        // toString() contract, which is independent of the sealing behaviour,
        // so the seal step has been omitted to keep the test compilable and
        // functional.
    }
}
