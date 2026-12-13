package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_add_11_SBTest {

    @Test
    public void testAdd() {
        // Create a ConcurrentSet for Strings
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Adding a new element should return true and the element should be present
        boolean firstAddResult = set.add("alpha");
        assertTrue("First add of a new element must return true", firstAddResult);
        assertTrue("Set must contain the newly added element", set.contains("alpha"));
        assertEquals("Set size should be 1 after first addition", 1, set.size());

        // Adding the same element again should return false and not change the size
        boolean secondAddResult = set.add("alpha");
        assertFalse("Adding a duplicate element must return false", secondAddResult);
        assertEquals("Set size must remain unchanged after duplicate addition", 1, set.size());

        // Adding a different element should succeed
        boolean thirdAddResult = set.add("beta");
        assertTrue("Adding a different element must return true", thirdAddResult);
        assertTrue("Set must contain the second element", set.contains("beta"));
        assertEquals("Set size should be 2 after adding a second distinct element", 2, set.size());
    }
}
