package com.cedarsoftware.util;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_39_SBTest {

    @Test
    public void testConvert2AtomicBoolean() {
        // 1. Null input should produce an AtomicBoolean with value false
        AtomicBoolean fromNull = Converter.convert2AtomicBoolean(null);
        assertNotNull("Result must not be null for null input", fromNull);
        assertFalse("AtomicBoolean should be false when input is null", fromNull.get());

        // 2. The string "true" should be converted to true
        AtomicBoolean fromTrueString = Converter.convert2AtomicBoolean("true");
        assertNotNull("Result must not be null for input \"true\"", fromTrueString);
        assertTrue("AtomicBoolean should be true for input \"true\"", fromTrueString.get());

        // 3. The string "false" should be converted to false
        AtomicBoolean fromFalseString = Converter.convert2AtomicBoolean("false");
        assertNotNull("Result must not be null for input \"false\"", fromFalseString);
        assertFalse("AtomicBoolean should be false for input \"false\"", fromFalseString.get());

        // 4. Numeric values should follow Java truthiness (non‑zero → true)
        AtomicBoolean fromOne = Converter.convert2AtomicBoolean(1);
        assertNotNull("Result must not be null for numeric input 1", fromOne);
        assertTrue("AtomicBoolean should be true for numeric input 1", fromOne.get());

        AtomicBoolean fromZero = Converter.convert2AtomicBoolean(0);
        assertNotNull("Result must not be null for numeric input 0", fromZero);
        assertFalse("AtomicBoolean should be false for numeric input 0", fromZero.get());
    }
}
