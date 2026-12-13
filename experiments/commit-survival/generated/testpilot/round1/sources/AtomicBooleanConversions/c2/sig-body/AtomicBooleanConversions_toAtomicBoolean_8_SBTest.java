package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // ----- copy true value -----
        AtomicBoolean srcTrue = new AtomicBoolean(true);
        AtomicBoolean resultTrue = AtomicBooleanConversions.toAtomicBoolean(srcTrue, null);
        assertNotSame("Result should be a new instance", srcTrue, resultTrue);
        assertTrue("Result should contain true", resultTrue.get());

        // ----- copy false value -----
        AtomicBoolean srcFalse = new AtomicBoolean(false);
        AtomicBoolean resultFalse = AtomicBooleanConversions.toAtomicBoolean(srcFalse, null);
        assertNotSame("Result should be a new instance", srcFalse, resultFalse);
        assertFalse("Result should contain false", resultFalse.get());

        // ----- invalid type should throw ClassCastException -----
        try {
            AtomicBooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
            fail("Expected ClassCastException when source is not an AtomicBoolean");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
