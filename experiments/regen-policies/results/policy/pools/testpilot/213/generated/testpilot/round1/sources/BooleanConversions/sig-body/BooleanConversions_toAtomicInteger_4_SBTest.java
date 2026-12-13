package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class BooleanConversions_toAtomicInteger_4_SBTest {

    @Test
    public void testToAtomicInteger() {
        // true should become 1
        AtomicInteger aiTrue = BooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        assertEquals(1, aiTrue.get());

        // false should become 0
        AtomicInteger aiFalse = BooleanConversions.toAtomicInteger(Boolean.FALSE, null);
        assertEquals(0, aiFalse.get());

        // null input should throw NullPointerException
        try {
            BooleanConversions.toAtomicInteger(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // non‑Boolean input should throw ClassCastException
        try {
            BooleanConversions.toAtomicInteger("not a boolean", null);
            fail("Expected ClassCastException for non‑Boolean input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
