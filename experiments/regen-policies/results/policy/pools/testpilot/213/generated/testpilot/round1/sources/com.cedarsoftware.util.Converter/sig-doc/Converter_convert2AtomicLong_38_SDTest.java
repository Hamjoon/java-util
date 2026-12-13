package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class Converter_convert2AtomicLong_38_SDTest {

    @Test
    public void testConvert2AtomicLong() {
        // null should produce an AtomicLong with value 0
        AtomicLong alNull = Converter.convert2AtomicLong(null);
        assertNotNull("Result should not be null for null input", alNull);
        assertEquals("AtomicLong value for null input should be 0", 0L, alNull.get());

        // Long input
        AtomicLong alLong = Converter.convert2AtomicLong(Long.valueOf(123L));
        assertEquals("AtomicLong value for Long input should be 123", 123L, alLong.get());

        // Integer input
        AtomicLong alInt = Converter.convert2AtomicLong(Integer.valueOf(45));
        assertEquals("AtomicLong value for Integer input should be 45", 45L, alInt.get());

        // String input representing a number
        AtomicLong alStr = Converter.convert2AtomicLong("67");
        assertEquals("AtomicLong value for numeric String input should be 67", 67L, alStr.get());

        // AtomicLong input (should copy the value)
        AtomicLong source = new AtomicLong(89L);
        AtomicLong alAtomic = Converter.convert2AtomicLong(source);
        assertEquals("AtomicLong value for AtomicLong input should be 89", 89L, alAtomic.get());

        // Double input (should truncate toward zero)
        AtomicLong alDouble = Converter.convert2AtomicLong(Double.valueOf(12.34));
        assertEquals("AtomicLong value for Double input should be truncated to 12", 12L, alDouble.get());
    }
}
