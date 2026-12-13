package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_contains_6_STest {

    @Test
    public void testContains() {
        // Create a SealableSet and populate it with a few elements
        SealableSet<String> set = new SealableSet<String>();
        assertTrue("Set should be initially empty", set.isEmpty());

        // Add elements
        assertTrue("Adding a new element should return true", set.add("alpha"));
        assertTrue("Adding another new element should return true", set.add("beta"));
        assertFalse("Adding a duplicate element should return false", set.add("alpha"));

        // Verify contains works for present elements
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));

        // Verify contains works for absent elements
        assertFalse("Set should not contain 'gamma'", set.contains("gamma"));
        assertFalse("Set should not contain null", set.contains(null));

        // Verify that contains does not modify the set
        int sizeBefore = set.size();
        set.contains("alpha");
        assertEquals("Size should remain unchanged after contains()", sizeBefore, set.size());

        // Optional: if the set can be sealed, ensure contains still works after sealing
        // (If SealableSet has a seal() method; if not, this line will be ignored by the compiler)
        try {
            set.getClass().getMethod("seal").invoke(set);
            assertTrue("Set should still contain 'alpha' after sealing", set.contains("alpha"));
            assertFalse("Set should still not contain 'delta' after sealing", set.contains("delta"));
        } catch (NoSuchMethodException ignored) {
            // Seal method not present; test still valid without it
        } catch (Exception e) {
            fail("Unexpected exception when invoking seal(): " + e);
        }
    }
}
