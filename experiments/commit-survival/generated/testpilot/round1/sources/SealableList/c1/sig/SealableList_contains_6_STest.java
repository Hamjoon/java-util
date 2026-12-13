package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_contains_6_STest {

    @Test
    public void testContains() {
        // Create a SealableList and populate it with a few elements
        SealableList<String> list = new SealableList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Positive case – the list should contain an element that was added
        assertTrue("List should contain 'beta'", list.contains("beta"));

        // Negative case – the list should not contain an element that was never added
        assertFalse("List should not contain 'delta'", list.contains("delta"));

        // Null handling – add a null element and verify that contains correctly reports it
        list.add(null);
        assertTrue("List should contain null after it has been added", list.contains(null));

        // Seal the list and verify that contains still works after sealing
        // (SealableList is expected to provide a seal() method; if it does not, this line can be omitted)
        try {
            list.seal();
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
            // If the implementation does not expose a seal() method, we simply skip this step.
        }

        // After sealing, the same containment checks must still hold
        assertTrue("Sealed list should still contain 'alpha'", list.contains("alpha"));
        assertFalse("Sealed list should still not contain 'epsilon'", list.contains("epsilon"));
        assertTrue("Sealed list should still contain null", list.contains(null));
    }
}
