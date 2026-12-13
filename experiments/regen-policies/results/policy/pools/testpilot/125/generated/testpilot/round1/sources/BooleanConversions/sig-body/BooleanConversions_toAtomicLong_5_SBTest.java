package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;

public class BooleanConversions_toAtomicLong_5_SBTest {

    @Test
    public void testToAtomicLong() {
        // true should become 1
        AtomicLong trueResult = BooleanConversions.toAtomicLong(Boolean.TRUE, null);
        assertEquals(1L, trueResult.get());

        // false should become 0
        AtomicLong falseResult = BooleanConversions.toAtomicLong(Boolean.FALSE, null);
        assertEquals(0L, falseResult.get());

        // non‑Boolean input should throw ClassCastException
        try {
            BooleanConversions.toAtomicLong("not a boolean", null);
            fail("Expected ClassCastException for non‑Boolean input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
