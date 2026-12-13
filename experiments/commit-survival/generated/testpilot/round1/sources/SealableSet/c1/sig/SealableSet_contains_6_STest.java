package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_contains_6_STest {

    @Test
    public void testContains() {
        // Create an empty SealableSet and verify that it does not contain any element.
        SealableSet<String> set = new SealableSet<>();
        assertFalse("Empty set should not contain \"x\"", set.contains("x"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // Add a few elements, including a null, and verify contains works as expected.
        set.add("alpha");
        set.add("beta");
        set.add(null);

        assertTrue("Set should contain \"alpha\"", set.contains("alpha"));
        assertTrue("Set should contain \"beta\"", set.contains("beta"));
        assertTrue("Set should contain null after it was added", set.contains(null));
        assertFalse("Set should not contain \"gamma\"", set.contains("gamma"));

        // Seal the set – after sealing the set becomes immutable but contains must still work.
        set.seal();

        assertTrue("Sealed set should still contain \"alpha\"", set.contains("alpha"));
        assertTrue("Sealed set should still contain null", set.contains(null));
        assertFalse("Sealed set should not contain \"delta\"", set.contains("delta"));

        // Verify that attempts to modify the sealed set fail, and that the contents remain unchanged.
        try {
            set.add("delta");
            fail("Expected UnsupportedOperationException when adding to a sealed set");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – do nothing.
        }

        // After the failed add, the set's contents must be unchanged.
        assertFalse("Set should still not contain \"delta\" after failed add", set.contains("delta"));
    }
}
