package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;

public class SealableList_set_24_SBTest {

    @Test
    public void testSet() {
        // create a SealableList with initial elements
        SealableList<String> list = new SealableList<>(new ArrayList<>(Arrays.asList("alpha", "beta", "gamma")));

        // verify normal set operation before sealing
        String previous = list.set(1, "delta");
        assertEquals("beta", previous);                 // the old value should be returned
        assertEquals("delta", list.get(1));              // the new value should be stored
        assertEquals(3, list.size());                   // size should remain unchanged

        // seal the list and verify that further modifications are prohibited
        list.seal();

        try {
            list.set(0, "epsilon");
            fail("Expected an exception when calling set on a sealed list");
        } catch (RuntimeException ex) {
            // The exact exception type is implementation‑specific; we only require that a RuntimeException is thrown.
            // Optionally, you could check the message if you know the exact type, e.g. IllegalStateException.
            assertTrue("Exception message should indicate sealed state",
                       ex.getMessage() != null && ex.getMessage().toLowerCase().contains("sealed"));
        }
    }
}
