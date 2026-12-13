package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_39_STest {

    @Test
    public void testConvert2AtomicBoolean() {
        // null input should return null
        assertNull(Converter.convert2AtomicBoolean(null));

        // Boolean true/false
        AtomicBoolean fromTrue = Converter.convert2AtomicBoolean(Boolean.TRUE);
        assertNotNull(fromTrue);
        assertTrue(fromTrue.get());

        AtomicBoolean fromFalse = Converter.convert2AtomicBoolean(Boolean.FALSE);
        assertNotNull(fromFalse);
        assertFalse(fromFalse.get());

        // String representations
        AtomicBoolean fromStringTrue = Converter.convert2AtomicBoolean("true");
        assertNotNull(fromStringTrue);
        assertTrue(fromStringTrue.get());

        AtomicBoolean fromStringFalse = Converter.convert2AtomicBoolean("false");
        assertNotNull(fromStringFalse);
        assertFalse(fromStringFalse.get());

        // Numeric representations
        AtomicBoolean fromIntOne = Converter.convert2AtomicBoolean(1);
        assertNotNull(fromIntOne);
        assertTrue(fromIntOne.get());

        AtomicBoolean fromIntZero = Converter.convert2AtomicBoolean(0);
        assertNotNull(fromIntZero);
        assertFalse(fromIntZero.get());

        // Already an AtomicBoolean should be returned unchanged
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean returned = Converter.convert2AtomicBoolean(original);
        assertSame("Converter should return the same AtomicBoolean instance when given one", original, returned);
    }
}
