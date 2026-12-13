package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class Converter_convert2AtomicLong_38_STest {

    @Test
    public void testConvert2AtomicLong() {
        // null input should return an AtomicLong with value 0 (as per current implementation)
        AtomicLong fromNull = Converter.convert2AtomicLong(null);
        assertNotNull("Converter.convert2AtomicLong(null) should not return null", fromNull);
        assertEquals("AtomicLong created from null should have value 0", 0L, fromNull.get());

        // Long input
        AtomicLong fromLong = Converter.convert2AtomicLong(Long.valueOf(123L));
        assertNotNull(fromLong);
        assertEquals(123L, fromLong.get());

        // Integer input
        AtomicLong fromInt = Converter.convert2AtomicLong(Integer.valueOf(45));
        assertNotNull(fromInt);
        assertEquals(45L, fromInt.get());

        // String numeric input
        AtomicLong fromString = Converter.convert2AtomicLong("67");
        assertNotNull(fromString);
        assertEquals(67L, fromString.get());

        // AtomicLong input should be returned unchanged (same instance)
        AtomicLong original = new AtomicLong(99L);
        AtomicLong fromAtomic = Converter.convert2AtomicLong(original);
        assertSame("AtomicLong instance should be returned unchanged", original, fromAtomic);

        // Unsupported type should return null (as per current implementation)
        assertNull("Unsupported conversion should return null",
                Converter.convert2AtomicLong(new Object()));
    }
}
