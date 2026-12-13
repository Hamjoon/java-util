package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicBoolean_42_SBTest {

    @Test
    public void testConvertToAtomicBoolean() {
        // Boolean inputs
        AtomicBoolean fromTrueBool = Converter.convertToAtomicBoolean(Boolean.TRUE);
        assertNotNull("Conversion of Boolean.TRUE should not be null", fromTrueBool);
        assertTrue("AtomicBoolean should be true for Boolean.TRUE", fromTrueBool.get());

        AtomicBoolean fromFalseBool = Converter.convertToAtomicBoolean(Boolean.FALSE);
        assertNotNull("Conversion of Boolean.FALSE should not be null", fromFalseBool);
        assertFalse("AtomicBoolean should be false for Boolean.FALSE", fromFalseBool.get());

        // String inputs (case‑insensitive)
        AtomicBoolean fromTrueStr = Converter.convertToAtomicBoolean("true");
        assertNotNull("Conversion of \"true\" should not be null", fromTrueStr);
        assertTrue("AtomicBoolean should be true for \"true\"", fromTrueStr.get());

        AtomicBoolean fromFalseStr = Converter.convertToAtomicBoolean("false");
        assertNotNull("Conversion of \"false\" should not be null", fromFalseStr);
        assertFalse("AtomicBoolean should be false for \"false\"", fromFalseStr.get());

        // Numeric inputs (non‑zero => true, zero => false)
        AtomicBoolean fromOne = Converter.convertToAtomicBoolean(Integer.valueOf(1));
        assertNotNull("Conversion of Integer 1 should not be null", fromOne);
        assertTrue("AtomicBoolean should be true for non‑zero number", fromOne.get());

        AtomicBoolean fromZero = Converter.convertToAtomicBoolean(Integer.valueOf(0));
        assertNotNull("Conversion of Integer 0 should not be null", fromZero);
        assertFalse("AtomicBoolean should be false for zero", fromZero.get());

        // Null input should yield null (Converter returns null for null source)
        AtomicBoolean fromNull = Converter.convertToAtomicBoolean(null);
        assertNull("Conversion of null should return null", fromNull);
    }
}
