package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_41_SBTest {

    @Test
    public void testConvert2AtomicBoolean() {
        // 1. Null input should produce an AtomicBoolean with value false
        AtomicBoolean fromNull = Converter.convert2AtomicBoolean(null);
        assertNotNull("Result must not be null for null input", fromNull);
        assertFalse("AtomicBoolean created from null must be false", fromNull.get());

        // 2. Boolean true should be converted to true
        AtomicBoolean fromTrue = Converter.convert2AtomicBoolean(Boolean.TRUE);
        assertNotNull("Result must not be null for Boolean.TRUE", fromTrue);
        assertTrue("AtomicBoolean created from Boolean.TRUE must be true", fromTrue.get());

        // 3. Boolean false should be converted to false
        AtomicBoolean fromFalse = Converter.convert2AtomicBoolean(Boolean.FALSE);
        assertNotNull("Result must not be null for Boolean.FALSE", fromFalse);
        assertFalse("AtomicBoolean created from Boolean.FALSE must be false", fromFalse.get());

        // 4. String "true" (case‑insensitive) should be converted to true
        AtomicBoolean fromStringTrue = Converter.convert2AtomicBoolean("true");
        assertNotNull("Result must not be null for string \"true\"", fromStringTrue);
        assertTrue("AtomicBoolean created from string \"true\" must be true", fromStringTrue.get());

        // 5. String "false" should be converted to false
        AtomicBoolean fromStringFalse = Converter.convert2AtomicBoolean("false");
        assertNotNull("Result must not be null for string \"false\"", fromStringFalse);
        assertFalse("AtomicBoolean created from string \"false\" must be false", fromStringFalse.get());

        // 6. Numeric 1 should be converted to true
        AtomicBoolean fromOne = Converter.convert2AtomicBoolean(1);
        assertNotNull("Result must not be null for integer 1", fromOne);
        assertTrue("AtomicBoolean created from integer 1 must be true", fromOne.get());

        // 7. Numeric 0 should be converted to false
        AtomicBoolean fromZero = Converter.convert2AtomicBoolean(0);
        assertNotNull("Result must not be null for integer 0", fromZero);
        assertFalse("AtomicBoolean created from integer 0 must be false", fromZero.get());
    }
}
