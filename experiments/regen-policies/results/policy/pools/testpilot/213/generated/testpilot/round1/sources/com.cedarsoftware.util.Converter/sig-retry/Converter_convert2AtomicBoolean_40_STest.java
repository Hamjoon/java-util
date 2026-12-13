package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_40_STest {

    @Test
    public void testConvert2AtomicBoolean() {
        // Boolean true -> true
        AtomicBoolean abTrue = Converter.convert2AtomicBoolean(Boolean.TRUE);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        // Boolean false -> false
        AtomicBoolean abFalse = Converter.convert2AtomicBoolean(Boolean.FALSE);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // String "true" (case‑insensitive) -> true
        AtomicBoolean abFromStringTrue = Converter.convert2AtomicBoolean("TrUe");
        assertNotNull(abFromStringTrue);
        assertTrue(abFromStringTrue.get());

        // String "false" (case‑insensitive) -> false
        AtomicBoolean abFromStringFalse = Converter.convert2AtomicBoolean("false");
        assertNotNull(abFromStringFalse);
        assertFalse(abFromStringFalse.get());

        // Numeric 1 -> true
        AtomicBoolean abFromOne = Converter.convert2AtomicBoolean(1);
        assertNotNull(abFromOne);
        assertTrue(abFromOne.get());

        // Numeric 0 -> false
        AtomicBoolean abFromZero = Converter.convert2AtomicBoolean(0);
        assertNotNull(abFromZero);
        assertFalse(abFromZero.get());

        // Null input should return an AtomicBoolean with value false (as per current implementation)
        AtomicBoolean abFromNull = Converter.convert2AtomicBoolean(null);
        assertNotNull(abFromNull);
        assertFalse(abFromNull.get());
    }
}
