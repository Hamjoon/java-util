package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_40_SBTest {

    @Test
    public void testConvert2AtomicBoolean() {
        // Test null input – should return an AtomicBoolean with value false
        AtomicBoolean fromNull = Converter.convert2AtomicBoolean(null);
        assertNotNull("Result should never be null", fromNull);
        assertFalse("AtomicBoolean created from null must be false", fromNull.get());

        // Test a Boolean true – should be converted to an AtomicBoolean with value true
        AtomicBoolean fromTrue = Converter.convert2AtomicBoolean(Boolean.TRUE);
        assertNotNull("Result should never be null", fromTrue);
        assertTrue("AtomicBoolean created from Boolean.TRUE must be true", fromTrue.get());

        // Test a Boolean false – should be converted to an AtomicBoolean with value false
        AtomicBoolean fromFalse = Converter.convert2AtomicBoolean(Boolean.FALSE);
        assertNotNull("Result should never be null", fromFalse);
        assertFalse("AtomicBoolean created from Boolean.FALSE must be false", fromFalse.get());
    }
}
