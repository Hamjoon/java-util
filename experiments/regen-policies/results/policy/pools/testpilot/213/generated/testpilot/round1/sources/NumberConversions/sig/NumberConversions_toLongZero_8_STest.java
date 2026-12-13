package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toLongZero(Object, Converter)}.
 */
public class NumberConversions_toLongZero_8_STest {

    @Test
    public void testToLongZero() {
        // 1. Null source returns zero (no converter needed)
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(null, null));

        // 2. Direct Number instances are converted without using the Converter
        assertEquals(Long.valueOf(42L), NumberConversions.toLongZero(Long.valueOf(42L), null));
        assertEquals(Long.valueOf(7L), NumberConversions.toLongZero(Integer.valueOf(7), null));
        assertEquals(Long.valueOf(3L), NumberConversions.toLongZero(Short.valueOf((short)3), null));
        assertEquals(Long.valueOf(9L), NumberConversions.toLongZero(Byte.valueOf((byte)9), null));

        // 3. Non‑Number objects are delegated to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123", Long.class)).thenReturn(123L);
        Mockito.when(mockConverter.convert("bad", Long.class)).thenReturn(null);

        // a) Converter successfully converts a String to Long
        assertEquals(Long.valueOf(123L), NumberConversions.toLongZero("123", mockConverter));

        // b) Converter returns null → method should fall back to zero
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero("bad", mockConverter));

        // Verify that the converter was invoked with the expected arguments
        Mockito.verify(mockConverter).convert("123", Long.class);
        Mockito.verify(mockConverter).convert("bad", Long.class);
    }
}
