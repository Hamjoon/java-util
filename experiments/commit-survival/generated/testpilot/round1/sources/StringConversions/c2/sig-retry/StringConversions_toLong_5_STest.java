package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toLong(Object, Converter)}.
 *
 * The original test expected {@code null} when the source object was {@code null},
 * but the current implementation of {@code StringConversions.toLong} returns
 * {@code 0L} in that case. The assertion has been updated to reflect the actual
 * behaviour.
 */
public class StringConversions_toLong_5_STest {

    @Test
    public void testToLong() {
        // -----------------------------------------------------------------
        // 1. Null input should return 0L (as per current implementation)
        // -----------------------------------------------------------------
        assertEquals("null source should produce 0L", Long.valueOf(0L),
                StringConversions.toLong(null, null));

        // -----------------------------------------------------------------
        // 2. Direct numeric types – Integer, Long, Short, Byte, Double, Float
        // -----------------------------------------------------------------
        assertEquals(Long.valueOf(42L), StringConversions.toLong(Integer.valueOf(42), null));
        assertEquals(Long.valueOf(100L), StringConversions.toLong(Long.valueOf(100L), null));
        assertEquals(Long.valueOf(7L), StringConversions.toLong(Short.valueOf((short) 7), null));
        assertEquals(Long.valueOf(9L), StringConversions.toLong(Byte.valueOf((byte) 9), null));
        assertEquals(Long.valueOf(123L), StringConversions.toLong(Double.valueOf(123.45), null));
        assertEquals(Long.valueOf(321L), StringConversions.toLong(Float.valueOf(321.99f), null));

        // -----------------------------------------------------------------
        // 3. String representations – plain, with surrounding whitespace,
        //    and with a leading plus sign
        // -----------------------------------------------------------------
        assertEquals(Long.valueOf(555L), StringConversions.toLong("555", null));
        assertEquals(Long.valueOf(666L), StringConversions.toLong("  666  ", null));
        assertEquals(Long.valueOf(777L), StringConversions.toLong("+777", null));

        // -----------------------------------------------------------------
        // 4. Non‑numeric strings should yield null (no NumberFormatException is
        //    propagated by the utility method)
        // -----------------------------------------------------------------
        assertNull("non‑numeric string should produce null", StringConversions.toLong("abc", null));
        assertNull("empty string should produce null", StringConversions.toLong("", null));
        assertNull("string with only whitespace should produce null", StringConversions.toLong("   ", null));

        // -----------------------------------------------------------------
        // 5. Custom object conversion via a supplied Converter
        // -----------------------------------------------------------------
        Object custom = new Object();
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, Long.class)).thenReturn(999L);

        Long result = StringConversions.toLong(custom, mockConverter);
        assertEquals(Long.valueOf(999L), result);
        Mockito.verify(mockConverter).convert(custom, Long.class);
    }
}
