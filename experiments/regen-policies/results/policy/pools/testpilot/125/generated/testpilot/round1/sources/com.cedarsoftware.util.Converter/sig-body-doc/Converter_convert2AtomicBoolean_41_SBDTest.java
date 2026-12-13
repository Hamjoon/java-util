package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_41_SBDTest {

    @Test
    public void testConvert2AtomicBoolean() {
        // null should produce an AtomicBoolean with false
        AtomicBoolean fromNull = Converter.convert2AtomicBoolean(null);
        assertNotNull("Result should not be null for null input", fromNull);
        assertFalse("AtomicBoolean created from null must be false", fromNull.get());

        // Boolean values
        assertTrue("Boolean.TRUE should convert to true",
                Converter.convert2AtomicBoolean(Boolean.TRUE).get());
        assertFalse("Boolean.FALSE should convert to false",
                Converter.convert2AtomicBoolean(Boolean.FALSE).get());

        // String values (case‑insensitive)
        assertTrue("String \"true\" should convert to true",
                Converter.convert2AtomicBoolean("true").get());
        assertFalse("String \"false\" should convert to false",
                Converter.convert2AtomicBoolean("false").get());

        // Numeric values (0 → false, non‑zero → true)
        assertTrue("Integer 1 should convert to true",
                Converter.convert2AtomicBoolean(1).get());
        assertFalse("Integer 0 should convert to false",
                Converter.convert2AtomicBoolean(0).get());

        // Already an AtomicBoolean – should preserve its value
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean fromAtomic = Converter.convert2AtomicBoolean(original);
        assertTrue("AtomicBoolean true should remain true after conversion", fromAtomic.get());

        original = new AtomicBoolean(false);
        fromAtomic = Converter.convert2AtomicBoolean(original);
        assertFalse("AtomicBoolean false should remain false after conversion", fromAtomic.get());
    }
}
