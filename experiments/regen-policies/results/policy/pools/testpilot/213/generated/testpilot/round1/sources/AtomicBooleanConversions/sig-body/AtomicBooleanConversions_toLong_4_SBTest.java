package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toLong_4_SBTest {

    @Test
    public void testToLong() {
        // true should map to LONG_ONE (1L)
        AtomicBoolean trueAb = new AtomicBoolean(true);
        Long trueResult = AtomicBooleanConversions.toLong(trueAb, null);
        assertEquals(Long.valueOf(1L), trueResult);

        // false should map to LONG_ZERO (0L)
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Long falseResult = AtomicBooleanConversions.toLong(falseAb, null);
        assertEquals(Long.valueOf(0L), falseResult);

        // Passing a non‑AtomicBoolean should result in a ClassCastException
        try {
            AtomicBooleanConversions.toLong("not an AtomicBoolean", null);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
