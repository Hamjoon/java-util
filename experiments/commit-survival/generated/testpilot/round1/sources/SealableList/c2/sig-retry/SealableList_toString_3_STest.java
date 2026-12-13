package com.cedarsoftware.util;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class SealableList_toString_3_STest {

    @Test
    public void testToString() throws Exception {
        // Create an empty SealableList and verify its string representation
        // SealableList is not generic in this version, so we use the raw type.
        SealableList list = new SealableList();
        assertEquals("[]", list.toString());

        // Add a few elements and verify the updated representation
        list.add("alpha");
        list.add("beta");
        list.add(null);
        assertEquals("[alpha, beta, null]", list.toString());

        // Try to seal the list (if the API provides a seal method)
        boolean sealed = false;
        try {
            Method sealMethod = list.getClass().getMethod("seal");
            sealMethod.invoke(list);
            sealed = true;
        } catch (NoSuchMethodException ignored) {
            // sealing not supported – continue without it
        }

        // The string representation should remain the same after sealing (or after the no‑op)
        assertEquals("[alpha, beta, null]", list.toString());

        // If the list was actually sealed, attempting to modify it must throw
        // UnsupportedOperationException and the toString result must stay consistent.
        if (sealed) {
            try {
                list.add("gamma");
                fail("Expected UnsupportedOperationException when adding to a sealed list");
            } catch (UnsupportedOperationException expected) {
                // expected behavior
            }
            // Final verification of toString after the failed modification attempt
            assertEquals("[alpha, beta, null]", list.toString());
        } else {
            // List wasn't sealed; ensure we don't change its contents for this test.
            // No further modification is performed.
            assertEquals("[alpha, beta, null]", list.toString());
        }
    }
}
