package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SealableList_set_24_SBTest {

    @Test
    public void testSet() {
        // Prepare a mutable backing list
        List<String> backing = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        SealableList<String> sealable = new SealableList<>(backing);

        // Verify normal set operation works and returns the previous element
        String previous = sealable.set(1, "delta");
        assertEquals("beta", previous);
        assertEquals("delta", sealable.get(1));
        assertEquals("delta", backing.get(1)); // underlying list is also updated

        // Seal the list
        sealable.seal();

        // After sealing, any attempt to modify via set() must throw IllegalStateException
        try {
            sealable.set(0, "epsilon");
            fail("Expected IllegalStateException when calling set on a sealed SealableList");
        } catch (IllegalStateException e) {
            // expected exception
        }

        // Ensure the list content has not changed after the failed set
        assertEquals("alpha", sealable.get(0));
        assertEquals("alpha", backing.get(0));
    }
}
