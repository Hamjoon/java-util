package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toLong(Object, Converter)}.
 */
public class NumberConversions_toLong_7_STest {

    @Test
    public void testToLong() {
        // direct numeric conversion
        assertEquals(42L, NumberConversions.toLong(Integer.valueOf(42), null));
        assertEquals(-7L, NumberConversions.toLong(Long.valueOf(-7L), null));

        // conversion from a numeric String
        assertEquals(123L, NumberConversions.toLong("123", null));
        assertEquals(-456L, NumberConversions.toLong("-456", null));

        // boolean conversion (true → 1, false → 0)
        assertEquals(1L, NumberConversions.toLong(Boolean.TRUE, null));
        assertEquals(0L, NumberConversions.toLong(Boolean.FALSE, null));

        // null input should yield 0 (primitive default)
        assertEquals(0L, NumberConversions.toLong(null, null));

        // when the value cannot be handled directly, the supplied Converter must be used
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();
        Mockito.when(mockConverter.convert(customObject, Long.class)).thenReturn(999L);

        long converted = NumberConversions.toLong(customObject, mockConverter);
        assertEquals(999L, converted);
        Mockito.verify(mockConverter).convert(customObject, Long.class);
    }
}
