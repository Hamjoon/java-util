package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicBoolean_42_SDTest {

    @Test
    public void testConvertToAtomicBoolean() {
        // null input should return null
        assertNull(Converter.convertToAtomicBoolean(null));

        // Boolean true
        AtomicBoolean abTrue = Converter.convertToAtomicBoolean(Boolean.TRUE);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        // Boolean false
        AtomicBoolean abFalse = Converter.convertToAtomicBoolean(Boolean.FALSE);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // String "true" (case‑insensitive)
        AtomicBoolean abStrTrue = Converter.convertToAtomicBoolean("true");
        assertNotNull(abStrTrue);
        assertTrue(abStrTrue.get());

        // String "false" (case‑insensitive)
        AtomicBoolean abStrFalse = Converter.convertToAtomicBoolean("false");
        assertNotNull(abStrFalse);
        assertFalse(abStrFalse.get());

        // Numeric 1 should be true
        AtomicBoolean abNumOne = Converter.convertToAtomicBoolean(1);
        assertNotNull(abNumOne);
        assertTrue(abNumOne.get());

        // Numeric 0 should be false
        AtomicBoolean abNumZero = Converter.convertToAtomicBoolean(0);
        assertNotNull(abNumZero);
        assertFalse(abNumZero.get());
    }
}
