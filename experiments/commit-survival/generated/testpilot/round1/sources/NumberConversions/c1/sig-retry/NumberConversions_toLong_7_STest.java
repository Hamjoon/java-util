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
        // direct numeric conversion (no converter needed)
        assertEquals(42L, NumberConversions.toLong(Integer.valueOf(42), null));
        assertEquals(-7L, NumberConversions.toLong(Long.valueOf(-7L), null));

        // boolean conversion (true → 1, false → 0) – also handled directly
        assertEquals(1L, NumberConversions.toLong(Boolean.TRUE, null));
        assertEquals(0L, NumberConversions.toLong(Boolean.FALSE, null));

        // null input should yield 0 (primitive default)
        assertEquals(0L, NumberConversions.toLong(null, null));

        // conversion from a numeric String – must be delegated to a Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123", Long.class)).thenReturn(123L);
        Mockito.when(mockConverter.convert("-456", Long.class)).thenReturn(-456L);
        Mockito.when(mockConverter.convert(new Object(), Long.class)).thenReturn(999L);

        assertEquals(123L, NumberConversions.toLong("123", mockConverter));
        assertEquals(-456L, NumberConversions.toLong("-456", mockConverter));
        Mockito.verify(mockConverter).convert("123", Long.class);
        Mockito.verify(mockConverter).convert("-456", Long.class);

        // when the value cannot be handled directly, the supplied Converter must be used
        Object customObject = new Object();
        long converted = NumberConversions.toLong(customObject, mockConverter);
        assertEquals(999L, converted);
        Mockito.verify(mockConverter).convert(customObject, Long.class);
    }
}
