package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class Converter_convertToAtomicLong_40_SBDTest {

    @Test
    public void testConvertToAtomicLong() {
        // Null input should return null
        assertNull(Converter.convertToAtomicLong(null));

        // Convert from Long
        AtomicLong fromLong = Converter.convertToAtomicLong(Long.valueOf(123L));
        assertNotNull(fromLong);
        assertEquals(123L, fromLong.get());

        // Convert from Integer
        AtomicLong fromInt = Converter.convertToAtomicLong(Integer.valueOf(45));
        assertNotNull(fromInt);
        assertEquals(45L, fromInt.get());

        // Convert from numeric String
        AtomicLong fromString = Converter.convertToAtomicLong("6789");
        assertNotNull(fromString);
        assertEquals(6789L, fromString.get());

        // Passing an AtomicLong should return an equal value (instance identity is not guaranteed)
        AtomicLong original = new AtomicLong(999L);
        AtomicLong fromAtomic = Converter.convertToAtomicLong(original);
        assertNotNull(fromAtomic);
        assertEquals(original.get(), fromAtomic.get());

        // Non‑convertible type (e.g., Boolean) should result in null
        assertNull(Converter.convertToAtomicLong(Boolean.TRUE));
    }
}
