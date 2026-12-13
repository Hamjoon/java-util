package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_contains_6_STest {

    @Test
    public void testContains() {
        // Create a SealableList and populate it with a few elements
        SealableList list = new SealableList();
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

        // Attempt to seal the list if a seal() method is present.
        // Using reflection avoids a compile‑time dependency on the method.
        try {
            java.lang.reflect.Method sealMethod = list.getClass().getMethod("seal");
            sealMethod.invoke(list);
        } catch (NoSuchMethodException ignored) {
            // seal() not available – nothing to do
        } catch (Exception ignored) {
            // Any other reflection exception – also ignored for the purpose of this test
        }

        // After sealing (or if sealing is not supported), the same containment checks must still hold
        assertTrue("Sealed list should still contain 'alpha'", list.contains("alpha"));
        assertFalse("Sealed list should still not contain 'epsilon'", list.contains("epsilon"));
        assertTrue("Sealed list should still contain null", list.contains(null));
    }
}
