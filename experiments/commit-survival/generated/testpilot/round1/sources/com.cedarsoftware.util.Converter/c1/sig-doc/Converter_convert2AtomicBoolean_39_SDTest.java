package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_39_SDTest {

    @Test
    public void testConvert2AtomicBoolean() {
        // null should produce an AtomicBoolean with value false
        AtomicBoolean abNull = Converter.convert2AtomicBoolean(null);
        assertNotNull("Result should never be null", abNull);
        assertFalse("Null input must yield false", abNull.get());

        // Boolean true
        AtomicBoolean abTrue = Converter.convert2AtomicBoolean(Boolean.TRUE);
        assertNotNull(abTrue);
        assertTrue("Boolean.TRUE must yield true", abTrue.get());

        // Boolean false
        AtomicBoolean abFalse = Converter.convert2AtomicBoolean(Boolean.FALSE);
        assertNotNull(abFalse);
        assertFalse("Boolean.FALSE must yield false", abFalse.get());

        // String "true" (case‑insensitive)
        AtomicBoolean abStrTrue = Converter.convert2AtomicBoolean("TrUe");
        assertNotNull(abStrTrue);
        assertTrue("String \"TrUe\" must yield true", abStrTrue.get());

        // String "false" (case‑insensitive)
        AtomicBoolean abStrFalse = Converter.convert2AtomicBoolean("fAlSe");
        assertNotNull(abStrFalse);
        assertFalse("String \"fAlSe\" must yield false", abStrFalse.get());

        // Numeric zero should be false, non‑zero true (as per typical conversion rules)
        AtomicBoolean abZero = Converter.convert2AtomicBoolean(0);
        assertNotNull(abZero);
        assertFalse("Number 0 must yield false", abZero.get());

        AtomicBoolean abOne = Converter.convert2AtomicBoolean(1);
        assertNotNull(abOne);
        assertTrue("Number 1 must yield true", abOne.get());

        // Already an AtomicBoolean should be returned unchanged (or at least with same value)
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean abCopy = Converter.convert2AtomicBoolean(original);
        assertNotNull(abCopy);
        assertEquals("AtomicBoolean input should preserve its value", original.get(), abCopy.get());
    }
}
