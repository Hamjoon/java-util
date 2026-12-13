package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class Converter_convertToAtomicLong_38_SBDTest {

    @Test
    public void testConvertToAtomicLong() {
        // null input should return null
        assertNull(Converter.convertToAtomicLong(null));

        // Convert from a Long
        Long fromLong = 123L;
        AtomicLong atomicFromLong = Converter.convertToAtomicLong(fromLong);
        assertNotNull(atomicFromLong);
        assertEquals(fromLong.longValue(), atomicFromLong.get());

        // Convert from an Integer (numeric widening)
        Integer fromInt = 45;
        AtomicLong atomicFromInt = Converter.convertToAtomicLong(fromInt);
        assertNotNull(atomicFromInt);
        assertEquals(fromInt.longValue(), atomicFromInt.get());

        // Convert from a numeric String
        String fromString = "98765";
        AtomicLong atomicFromString = Converter.convertToAtomicLong(fromString);
        assertNotNull(atomicFromString);
        assertEquals(Long.parseLong(fromString), atomicFromString.get());

        // Convert from an existing AtomicLong – the method may return a new instance,
        // but the value must be preserved. Use value comparison instead of identity.
        AtomicLong original = new AtomicLong(555L);
        AtomicLong result = Converter.convertToAtomicLong(original);
        assertNotNull(result);
        assertEquals("When the source is already an AtomicLong, the returned value should be equal",
                original.get(), result.get());
    }
}
