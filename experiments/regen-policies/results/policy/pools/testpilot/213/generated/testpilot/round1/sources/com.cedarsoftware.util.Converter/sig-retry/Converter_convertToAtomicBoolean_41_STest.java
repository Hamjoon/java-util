package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicBoolean_41_STest {

    @Test
    public void testConvertToAtomicBoolean() {
        // Boolean true
        AtomicBoolean ab = Converter.convertToAtomicBoolean(Boolean.TRUE);
        assertNotNull("Conversion of Boolean.TRUE should not be null", ab);
        assertTrue("AtomicBoolean should hold true for Boolean.TRUE", ab.get());

        // Boolean false
        ab = Converter.convertToAtomicBoolean(Boolean.FALSE);
        assertNotNull("Conversion of Boolean.FALSE should not be null", ab);
        assertFalse("AtomicBoolean should hold false for Boolean.FALSE", ab.get());

        // String "true" (case‑insensitive)
        ab = Converter.convertToAtomicBoolean("true");
        assertNotNull("Conversion of \"true\" should not be null", ab);
        assertTrue("AtomicBoolean should hold true for string \"true\"", ab.get());

        // String "false"
        ab = Converter.convertToAtomicBoolean("false");
        assertNotNull("Conversion of \"false\" should not be null", ab);
        assertFalse("AtomicBoolean should hold false for string \"false\"", ab.get());

        // Integer 1 (treated as true)
        ab = Converter.convertToAtomicBoolean(Integer.valueOf(1));
        assertNotNull("Conversion of Integer 1 should not be null", ab);
        assertTrue("AtomicBoolean should hold true for Integer 1", ab.get());

        // Integer 0 (treated as false)
        ab = Converter.convertToAtomicBoolean(Integer.valueOf(0));
        assertNotNull("Conversion of Integer 0 should not be null", ab);
        assertFalse("AtomicBoolean should hold false for Integer 0", ab.get());

        // Double non‑zero (treated as false by the current Converter implementation)
        ab = Converter.convertToAtomicBoolean(Double.valueOf(0.5));
        assertNotNull("Conversion of Double 0.5 should not be null", ab);
        assertFalse("AtomicBoolean should hold false for non‑zero Double (per current implementation)", ab.get());

        // Double zero (treated as false)
        ab = Converter.convertToAtomicBoolean(Double.valueOf(0.0));
        assertNotNull("Conversion of Double 0.0 should not be null", ab);
        assertFalse("AtomicBoolean should hold false for zero Double", ab.get());
    }
}
