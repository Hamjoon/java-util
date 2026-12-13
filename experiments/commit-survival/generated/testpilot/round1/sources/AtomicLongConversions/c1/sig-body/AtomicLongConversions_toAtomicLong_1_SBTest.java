package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;

public class AtomicLongConversions_toAtomicLong_1_SBTest {

    @Test
    public void testToAtomicLong() {
        // Normal case: convert an AtomicLong to a new AtomicLong with the same value
        AtomicLong original = new AtomicLong(123L);
        AtomicLong result = AtomicLongConversions.toAtomicLong(original, null);
        assertNotSame("Result should be a new instance, not the original", original, result);
        assertEquals("The value of the new AtomicLong should match the original", original.get(), result.get());

        // Error case: passing a non‑AtomicLong should result in a ClassCastException
        boolean threw = false;
        try {
            AtomicLongConversions.toAtomicLong("not an AtomicLong", null);
        } catch (ClassCastException e) {
            threw = true;
        }
        assertTrue("ClassCastException expected when input is not an AtomicLong", threw);
    }
}
