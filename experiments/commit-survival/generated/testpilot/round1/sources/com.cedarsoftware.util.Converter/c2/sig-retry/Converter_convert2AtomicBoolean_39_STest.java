package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_39_STest {

    @Test
    public void testConvert2AtomicBoolean() {
        // true values
        AtomicBoolean abTrue1 = Converter.convert2AtomicBoolean(Boolean.TRUE);
        assertNotNull(abTrue1);
        assertTrue(abTrue1.get());

        AtomicBoolean abTrue2 = Converter.convert2AtomicBoolean("true");
        assertNotNull(abTrue2);
        assertTrue(abTrue2.get());

        AtomicBoolean abTrue3 = Converter.convert2AtomicBoolean("TrUe"); // case‑insensitive
        assertNotNull(abTrue3);
        assertTrue(abTrue3.get());

        AtomicBoolean abTrue4 = Converter.convert2AtomicBoolean(1);
        assertNotNull(abTrue4);
        assertTrue(abTrue4.get());

        // false values
        AtomicBoolean abFalse1 = Converter.convert2AtomicBoolean(Boolean.FALSE);
        assertNotNull(abFalse1);
        assertFalse(abFalse1.get());

        AtomicBoolean abFalse2 = Converter.convert2AtomicBoolean("false");
        assertNotNull(abFalse2);
        assertFalse(abFalse2.get());

        AtomicBoolean abFalse3 = Converter.convert2AtomicBoolean("FaLsE"); // case‑insensitive
        assertNotNull(abFalse3);
        assertFalse(abFalse3.get());

        AtomicBoolean abFalse4 = Converter.convert2AtomicBoolean(0);
        assertNotNull(abFalse4);
        assertFalse(abFalse4.get());

        // null handling – Converter.convert2AtomicBoolean returns an AtomicBoolean with value false for null input
        AtomicBoolean abNull = Converter.convert2AtomicBoolean(null);
        assertNotNull(abNull);
        assertFalse(abNull.get());
    }
}
