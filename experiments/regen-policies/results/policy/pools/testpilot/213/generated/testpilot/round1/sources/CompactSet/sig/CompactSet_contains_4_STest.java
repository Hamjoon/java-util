package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_contains_4_STest {

    @Test
    public void testContains() {
        // Create a CompactSet and populate it with a few values
        CompactSet<String> set = new CompactSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());

        // add elements
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // positive contains checks
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertTrue("Set should contain 'gamma'", set.contains("gamma"));

        // negative contains checks
        assertFalse("Set should not contain 'delta'", set.contains("delta"));
        assertFalse("Set should not contain an Integer", set.contains(42));

        // null handling – CompactSet permits null values
        assertFalse("Set should not contain null before it is added", set.contains(null));
        set.add(null);
        assertTrue("Set should contain null after it is added", set.contains(null));

        // removal and subsequent contains check
        set.remove("beta");
        assertFalse("Set should no longer contain 'beta' after removal", set.contains("beta"));
        assertTrue("Other elements should still be present", set.contains("alpha"));
        assertTrue("Other elements should still be present", set.contains("gamma"));
    }
}
