package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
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
        SealableList<String> list = new SealableList<>();
        assertEquals("[]", list.toString());

        // Populate the list with a mixture of normal values and a null.
        list.add("alpha");
        list.add(null);
        list.add("omega");

        // Expected string representation mirrors java.util.List's toString format.
        String expected = "[alpha, null, omega]";

        // Verify toString before sealing.
        assertEquals(expected, list.toString());
        assertThat(list.toString(), Matchers.equalTo(expected));

        // Seal the list – the string representation should remain unchanged.
        list.seal();
        assertEquals(expected, list.toString());
        assertThat(list.toString(), Matchers.equalTo(expected));
    }
}
