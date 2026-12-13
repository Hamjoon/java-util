package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SealableList_toString_3_SBTest {

    @Test
    public void testToString() {
        // Prepare an underlying mutable list with known contents
        List<String> underlying = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        // Wrap it with SealableList
        SealableList<String> sealable = new SealableList<>(underlying);
        // Verify that toString() delegates to the underlying list's toString()
        assertEquals("SealableList should delegate to underlying list's toString()", 
                     underlying.toString(), sealable.toString());

        // Modify the underlying list after creation to ensure the view reflects changes
        underlying.add("delta");
        assertEquals("After modifying the underlying list, toString() should reflect the change",
                     underlying.toString(), sealable.toString());

        // If the SealableList can be sealed, ensure toString() still works after sealing
        try {
            sealable.seal(); // may throw if not supported; ignore if method absent
        } catch (Throwable ignored) {
        }
        assertEquals("toString() should remain consistent after sealing",
                     underlying.toString(), sealable.toString());
    }
}
