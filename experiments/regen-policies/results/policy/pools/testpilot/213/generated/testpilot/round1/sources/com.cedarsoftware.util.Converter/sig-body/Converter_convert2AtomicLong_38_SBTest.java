package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class Converter_convert2AtomicLong_38_SBTest {

    @Test
    public void testConvert2AtomicLong() {
        // 1. Null input should yield an AtomicLong with value 0
        AtomicLong fromNull = Converter.convert2AtomicLong(null);
        assertNotNull("Result must not be null for null input", fromNull);
        assertEquals("AtomicLong value for null input should be 0", 0L, fromNull.get());

        // 2. Converting a Long instance should preserve the numeric value
        Long sourceLong = 123L;
        AtomicLong fromLong = Converter.convert2AtomicLong(sourceLong);
        assertNotNull("Result must not be null for Long input", fromLong);
        assertEquals("AtomicLong value should match the Long source", sourceLong.longValue(), fromLong.get());

        // 3. Converting a numeric String should produce the corresponding AtomicLong
        String sourceString = "456";
        AtomicLong fromString = Converter.convert2AtomicLong(sourceString);
        assertNotNull("Result must not be null for String input", fromString);
        assertEquals("AtomicLong value should match the numeric String source", Long.parseLong(sourceString), fromString.get());

        // 4. Converting an existing AtomicLong should return an equivalent AtomicLong (value preserved)
        AtomicLong original = new AtomicLong(789L);
        AtomicLong fromAtomic = Converter.convert2AtomicLong(original);
        assertNotNull("Result must not be null for AtomicLong input", fromAtomic);
        assertEquals("AtomicLong value should be preserved when converting an AtomicLong", original.get(), fromAtomic.get());
    }
}
