package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicBoolean_41_SBTest {

    @Test
    public void testConvertToAtomicBoolean() {
        // Boolean values
        AtomicBoolean fromTrueBool = Converter.convertToAtomicBoolean(Boolean.TRUE);
        assertNotNull("Conversion of Boolean.TRUE should not be null", fromTrueBool);
        assertTrue("AtomicBoolean should be true for Boolean.TRUE", fromTrueBool.get());

        AtomicBoolean fromFalseBool = Converter.convertToAtomicBoolean(Boolean.FALSE);
        assertNotNull("Conversion of Boolean.FALSE should not be null", fromFalseBool);
        assertFalse("AtomicBoolean should be false for Boolean.FALSE", fromFalseBool.get());

        // String values (case‑insensitive)
        AtomicBoolean fromTrueString = Converter.convertToAtomicBoolean("true");
        assertNotNull("Conversion of \"true\" should not be null", fromTrueString);
        assertTrue("AtomicBoolean should be true for string \"true\"", fromTrueString.get());

        AtomicBoolean fromFalseString = Converter.convertToAtomicBoolean("false");
        assertNotNull("Conversion of \"false\" should not be null", fromFalseString);
        assertFalse("AtomicBoolean should be false for string \"false\"", fromFalseString.get());

        // Numeric values (non‑zero => true, zero => false)
        AtomicBoolean fromOne = Converter.convertToAtomicBoolean(1);
        assertNotNull("Conversion of integer 1 should not be null", fromOne);
        assertTrue("AtomicBoolean should be true for numeric 1", fromOne.get());

        AtomicBoolean fromZero = Converter.convertToAtomicBoolean(0);
        assertNotNull("Conversion of integer 0 should not be null", fromZero);
        assertFalse("AtomicBoolean should be false for numeric 0", fromZero.get());

        // Null handling – should return null rather than throwing
        AtomicBoolean fromNull = Converter.convertToAtomicBoolean(null);
        assertNull("Conversion of null should return null", fromNull);
    }
}
