package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CompactSet_add_4_SBTest {

    @Test
    public void testAdd() {
        // Create an empty CompactSet
        CompactSet<String> set = new CompactSet<>();

        // Adding a new element should return true and increase the size
        boolean firstAddResult = set.add("alpha");
        assertTrue("First add of a new element must return true", firstAddResult);
        assertEquals("Size should be 1 after adding first element", 1, set.size());

        // Adding the same element again should return false and not change the size
        boolean secondAddResult = set.add("alpha");
        assertFalse("Second add of the same element must return false", secondAddResult);
        assertEquals("Size should remain 1 after attempting to add duplicate", 1, set.size());

        // Adding a different element should again return true and increase the size
        boolean thirdAddResult = set.add("beta");
        assertTrue("Adding a different new element must return true", thirdAddResult);
        assertEquals("Size should be 2 after adding a second distinct element", 2, set.size());

        // Verify that the set actually contains the expected elements
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertFalse("Set should not contain an unrelated element", set.contains("gamma"));
    }
}
