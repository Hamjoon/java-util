package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicBoolean_40_SBDTest {

    @Test
    public void testConvertToAtomicBoolean() {
        // null input should return null
        assertNull(Converter.convertToAtomicBoolean(null));

        // Boolean inputs
        AtomicBoolean abTrue = Converter.convertToAtomicBoolean(Boolean.TRUE);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = Converter.convertToAtomicBoolean(Boolean.FALSE);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // String inputs (case‑insensitive)
        AtomicBoolean abStrTrue = Converter.convertToAtomicBoolean("true");
        assertNotNull(abStrTrue);
        assertTrue(abStrTrue.get());

        AtomicBoolean abStrFalse = Converter.convertToAtomicBoolean("FALSE");
        assertNotNull(abStrFalse);
        assertFalse(abStrFalse.get());

        // Numeric inputs (non‑zero = true, zero = false)
        AtomicBoolean abOne = Converter.convertToAtomicBoolean(Integer.valueOf(1));
        assertNotNull(abOne);
        assertTrue(abOne.get());

        AtomicBoolean abZero = Converter.convertToAtomicBoolean(Long.valueOf(0L));
        assertNotNull(abZero);
        assertFalse(abZero.get());

        // Verify that a new AtomicBoolean instance is returned each time (no caching)
        assertNotSame(abTrue, Converter.convertToAtomicBoolean(Boolean.TRUE));
    }
}
