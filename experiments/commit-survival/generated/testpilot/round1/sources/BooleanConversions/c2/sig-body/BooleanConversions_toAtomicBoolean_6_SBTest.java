package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class BooleanConversions_toAtomicBoolean_6_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Normal true conversion
        AtomicBoolean abTrue = BooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertTrue("AtomicBoolean should be true for Boolean.TRUE", abTrue.get());

        // Normal false conversion
        AtomicBoolean abFalse = BooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertFalse("AtomicBoolean should be false for Boolean.FALSE", abFalse.get());

        // Null input should result in NullPointerException due to unboxing
        try {
            BooleanConversions.toAtomicBoolean(null, null);
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException expected) {
            // expected behavior
        }

        // Non‑Boolean input should cause a ClassCastException
        try {
            BooleanConversions.toAtomicBoolean("true", null);
            fail("Expected ClassCastException when converting non‑Boolean");
        } catch (ClassCastException expected) {
            // expected behavior
        }
    }
}
