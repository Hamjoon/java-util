package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SealableList_contains_6_STest {

    @Test
    public void testContains() {
        // Create a mutable SealableList and verify basic contains behavior
        SealableList<String> list = new SealableList<>();
        assertFalse("Empty list should not contain any element", list.contains("any"));

        // Populate the list with a mix of values, including null
        list.add("alpha");
        list.add("beta");
        list.add(null);

        // Positive cases
        assertTrue("List should contain 'alpha'", list.contains("alpha"));
        assertTrue("List should contain 'beta'", list.contains("beta"));
        assertTrue("List should contain null", list.contains(null));

        // Negative cases
        assertFalse("List should not contain 'gamma'", list.contains("gamma"));
        assertFalse("List should not contain an object of a different type", list.contains(123));

        // Seal the list – after sealing, the list becomes immutable but contains should still work
        list.seal();

        // Verify that contains still reports correctly after sealing
        assertTrue("Sealed list should still contain 'alpha'", list.contains("alpha"));
        assertFalse("Sealed list should not contain 'delta'", list.contains("delta"));
        assertThat("Hamcrest matcher: sealed list contains 'beta'", list.contains("beta"), Matchers.is(true));
    }
}
