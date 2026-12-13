package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_add_5_SBTest {

    @Test
    public void testAdd() {
        // Create a new CompactSet of Strings
        CompactSet<String> set = new CompactSet<>();

        // Adding a new element should return true and increase the size
        boolean firstAddResult = set.add("alpha");
        assertTrue("Adding a new element must return true", firstAddResult);
        assertEquals("Set size should be 1 after first addition", 1, set.size());

        // Adding the same element again should return false and not change the size
        boolean secondAddResult = set.add("alpha");
        assertFalse("Adding a duplicate element must return false", secondAddResult);
        assertEquals("Set size should remain 1 after duplicate addition", 1, set.size());

        // Adding a different element should again return true and increase the size
        boolean thirdAddResult = set.add("beta");
        assertTrue("Adding another new element must return true", thirdAddResult);
        assertEquals("Set size should be 2 after adding a second distinct element", 2, set.size());

        // Verify that both elements are indeed present in the set
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
    }
}
