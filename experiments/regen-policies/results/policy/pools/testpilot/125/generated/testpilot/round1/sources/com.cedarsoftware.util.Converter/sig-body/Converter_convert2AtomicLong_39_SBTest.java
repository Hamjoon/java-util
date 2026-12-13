package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class Converter_convert2AtomicLong_39_SBTest {

    @Test
    public void testConvert2AtomicLong() {
        // 1. Null input should yield an AtomicLong with value 0
        AtomicLong fromNull = Converter.convert2AtomicLong(null);
        assertNotNull("Result should never be null", fromNull);
        assertEquals("Null input must produce AtomicLong(0)", 0L, fromNull.get());

        // 2. Direct Long conversion
        Long longValue = 123L;
        AtomicLong fromLong = Converter.convert2AtomicLong(longValue);
        assertNotNull("Result should not be null for Long input", fromLong);
        assertEquals("Long value should be preserved in AtomicLong", 123L, fromLong.get());

        // 3. String numeric conversion
        String numericString = "456";
        AtomicLong fromString = Converter.convert2AtomicLong(numericString);
        assertNotNull("Result should not be null for numeric String input", fromString);
        assertEquals("String numeric value should be parsed into AtomicLong", 456L, fromString.get());

        // 4. Already an AtomicLong – should retain the same numeric value
        AtomicLong original = new AtomicLong(789L);
        AtomicLong fromAtomic = Converter.convert2AtomicLong(original);
        assertNotNull("Result should not be null for AtomicLong input", fromAtomic);
        assertEquals("AtomicLong value should be retained", 789L, fromAtomic.get());
    }
}
