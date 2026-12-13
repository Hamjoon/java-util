package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_40_SBDTest {

    @Test
    public void testConvert2AtomicBoolean() {
        // null should produce an AtomicBoolean with value false
        AtomicBoolean fromNull = Converter.convert2AtomicBoolean(null);
        assertNotNull("Result should not be null for null input", fromNull);
        assertFalse("AtomicBoolean from null should be false", fromNull.get());

        // Boolean true / false
        assertTrue("AtomicBoolean from Boolean.TRUE should be true",
                Converter.convert2AtomicBoolean(Boolean.TRUE).get());
        assertFalse("AtomicBoolean from Boolean.FALSE should be false",
                Converter.convert2AtomicBoolean(Boolean.FALSE).get());

        // String representations
        assertTrue("AtomicBoolean from \"true\" should be true",
                Converter.convert2AtomicBoolean("true").get());
        assertFalse("AtomicBoolean from \"false\" should be false",
                Converter.convert2AtomicBoolean("false").get());

        // Numeric representations (non‑zero => true, zero => false)
        assertTrue("AtomicBoolean from Integer 1 should be true",
                Converter.convert2AtomicBoolean(1).get());
        assertFalse("AtomicBoolean from Integer 0 should be false",
                Converter.convert2AtomicBoolean(0).get());

        // An object that cannot be converted should throw IllegalArgumentException
        try {
            Converter.convert2AtomicBoolean(new Object());
            fail("Expected IllegalArgumentException for unsupported source type");
        } catch (IllegalArgumentException ignored) {
            // expected behavior
        }
    }
}
