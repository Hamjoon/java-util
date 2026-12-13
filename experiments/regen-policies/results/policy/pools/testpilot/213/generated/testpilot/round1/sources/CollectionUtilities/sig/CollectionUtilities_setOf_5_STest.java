package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class CollectionUtilities_setOf_5_STest {

    @Test
    public void testSetOf() {
        // Test with duplicate values and a null element
        String[] strings = {"alpha", "beta", "alpha", null};
        Set<String> stringSet = CollectionUtilities.setOf(strings);

        // The set should contain only the unique elements (including null)
        assertEquals("Set should contain 3 unique elements (alpha, beta, null)", 3, stringSet.size());
        assertTrue("Set should contain 'alpha'", stringSet.contains("alpha"));
        assertTrue("Set should contain 'beta'", stringSet.contains("beta"));
        assertTrue("Set should contain null", stringSet.contains(null));
        assertFalse("Set should not contain 'gamma'", stringSet.contains("gamma"));

        // Verify that changes to the original array do not affect the set
        strings[0] = "changed";
        assertTrue("Set should still contain original 'alpha' after array mutation", stringSet.contains("alpha"));

        // Test the var‑args overload with no arguments – should return an empty set
        Set<Integer> emptySet = CollectionUtilities.setOf();
        assertNotNull("Empty set should not be null", emptySet);
        assertTrue("Empty set should have size 0", emptySet.isEmpty());
    }
}
