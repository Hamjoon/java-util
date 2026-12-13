package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

public class Converter_convertToAtomicBoolean_40_SBDTest {

    @Test
    public void testConvertToAtomicBoolean() {
        // null input should return null
        assertNull(Converter.convertToAtomicBoolean(null));

        // Boolean inputs
        AtomicBoolean fromTrue = Converter.convertToAtomicBoolean(Boolean.TRUE);
        assertNotNull(fromTrue);
        assertTrue(fromTrue.get());

        AtomicBoolean fromFalse = Converter.convertToAtomicBoolean(Boolean.FALSE);
        assertNotNull(fromFalse);
        assertFalse(fromFalse.get());

        // String inputs (case‑insensitive)
        AtomicBoolean fromStringTrue = Converter.convertToAtomicBoolean("true");
        assertNotNull(fromStringTrue);
        assertTrue(fromStringTrue.get());

        AtomicBoolean fromStringFalse = Converter.convertToAtomicBoolean("FALSE");
        assertNotNull(fromStringFalse);
        assertFalse(fromStringFalse.get());

        // Numeric inputs (non‑zero => true, zero => false)
        AtomicBoolean fromOne = Converter.convertToAtomicBoolean(1);
        assertNotNull(fromOne);
        assertTrue(fromOne.get());

        AtomicBoolean fromZero = Converter.convertToAtomicBoolean(0);
        assertNotNull(fromZero);
        assertFalse(fromZero.get());

        // CharSequence that is not a boolean literal should be treated as false
        AtomicBoolean fromRandom = Converter.convertToAtomicBoolean("random");
        assertNotNull(fromRandom);
        assertFalse(fromRandom.get());
    }
}
