package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableList_retainAll_22_SBTest {

    @Test
    public void testRetainAll() {
        // ----- Unsealed behavior -------------------------------------------------
        SealableList<String> list = new SealableList<>();
        list.addAll(Arrays.asList("alpha", "beta", "gamma", "delta"));

        // retain only "beta" and "delta"
        Collection<String> toRetain = Arrays.asList("beta", "delta", "epsilon");
        boolean changed = list.retainAll(toRetain);

        // retainAll should report that the list changed
        assertTrue("retainAll should return true when the list is modified", changed);
        // the resulting list must contain exactly the retained elements, in original order
        assertEquals("List content after retainAll is incorrect",
                Arrays.asList("beta", "delta"), new ArrayList<>(list));

        // calling retainAll with a collection that does not change the list should return false
        boolean notChanged = list.retainAll(toRetain);
        assertFalse("retainAll should return false when the list is not modified", notChanged);

        // ----- Sealed behavior ----------------------------------------------------
        // Seal the list – the concrete SealableList class provides a seal() method.
        // If the actual API differs, adjust the call accordingly.
        list.seal();

        // After sealing, any attempt to modify the list must throw an exception.
        try {
            list.retainAll(Collections.singleton("beta"));
            fail("Expected an IllegalStateException (or subclass) when calling retainAll on a sealed list");
        } catch (RuntimeException ex) {
            // The exact exception type is not documented in the stub; we accept any RuntimeException.
            // Verify that the exception is indeed caused by the sealed state.
            String msg = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
            assertTrue("Exception message should indicate a sealed list",
                    msg.contains("sealed") || msg.contains("sealed"));
        }
    }
}
