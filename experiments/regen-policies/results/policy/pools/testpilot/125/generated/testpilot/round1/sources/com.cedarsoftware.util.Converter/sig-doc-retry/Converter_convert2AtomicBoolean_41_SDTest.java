package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_41_SDTest {

    @Test
    public void testConvert2AtomicBoolean() {
        // null input should give a new AtomicBoolean(false)
        AtomicBoolean fromNull = Converter.convert2AtomicBoolean(null);
        assertNotNull("Result should not be null", fromNull);
        assertFalse("AtomicBoolean from null should be false", fromNull.get());

        // Boolean true
        AtomicBoolean fromTrue = Converter.convert2AtomicBoolean(Boolean.TRUE);
        assertTrue("AtomicBoolean from Boolean.TRUE should be true", fromTrue.get());

        // Boolean false
        AtomicBoolean fromFalse = Converter.convert2AtomicBoolean(Boolean.FALSE);
        assertFalse("AtomicBoolean from Boolean.FALSE should be false", fromFalse.get());

        // String "true" (case‑insensitive)
        AtomicBoolean fromStringTrue = Converter.convert2AtomicBoolean("true");
        assertTrue("AtomicBoolean from string \"true\" should be true", fromStringTrue.get());

        // String "false"
        AtomicBoolean fromStringFalse = Converter.convert2AtomicBoolean("false");
        assertFalse("AtomicBoolean from string \"false\" should be false", fromStringFalse.get());

        // Numeric 1 (non‑zero should be true)
        AtomicBoolean fromOne = Converter.convert2AtomicBoolean(1);
        assertTrue("AtomicBoolean from number 1 should be true", fromOne.get());

        // Numeric 0 (zero should be false)
        AtomicBoolean fromZero = Converter.convert2AtomicBoolean(0);
        assertFalse("AtomicBoolean from number 0 should be false", fromZero.get());

        // Already an AtomicBoolean should preserve its value (instance identity is not guaranteed)
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean fromAtomic = Converter.convert2AtomicBoolean(original);
        assertEquals("AtomicBoolean from existing instance should have the same value",
                     original.get(), fromAtomic.get());
    }
}
