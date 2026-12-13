package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

public class AtomicBooleanConversions_toBoolean_7_STest {

    @Test
    public void testToBoolean() {
        // AtomicBoolean with true value should convert to true
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        assertTrue(AtomicBooleanConversions.toBoolean(trueAtomic, null));

        // AtomicBoolean with false value should convert to false
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        assertFalse(AtomicBooleanConversions.toBoolean(falseAtomic, null));
    }
}
