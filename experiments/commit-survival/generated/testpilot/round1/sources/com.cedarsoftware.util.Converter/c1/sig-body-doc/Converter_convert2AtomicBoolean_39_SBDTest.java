package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_39_SBDTest {

    @Test
    public void testConvert2AtomicBoolean() {
        // null should produce an AtomicBoolean with value false
        AtomicBoolean fromNull = Converter.convert2AtomicBoolean(null);
        assertNotNull("Result should not be null for null input", fromNull);
        assertFalse("AtomicBoolean created from null must be false", fromNull.get());

        // Boolean true / false
        AtomicBoolean fromTrueBool = Converter.convert2AtomicBoolean(Boolean.TRUE);
        assertTrue("AtomicBoolean created from Boolean.TRUE must be true", fromTrueBool.get());

        AtomicBoolean fromFalseBool = Converter.convert2AtomicBoolean(Boolean.FALSE);
        assertFalse("AtomicBoolean created from Boolean.FALSE must be false", fromFalseBool.get());

        // String representations
        AtomicBoolean fromTrueString = Converter.convert2AtomicBoolean("true");
        assertTrue("AtomicBoolean created from \"true\" must be true", fromTrueString.get());

        AtomicBoolean fromFalseString = Converter.convert2AtomicBoolean("false");
        assertFalse("AtomicBoolean created from \"false\" must be false", fromFalseString.get());

        // Numeric values (1 -> true, 0 -> false)
        AtomicBoolean fromOne = Converter.convert2AtomicBoolean(1);
        assertTrue("AtomicBoolean created from numeric 1 must be true", fromOne.get());

        AtomicBoolean fromZero = Converter.convert2AtomicBoolean(0);
        assertFalse("AtomicBoolean created from numeric 0 must be false", fromZero.get());
    }
}
