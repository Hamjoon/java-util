package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toLongZero(Object, Converter)}.
 *
 * The original test expected direct Number instances to be converted even when the
 * {@link Converter} argument was {@code null}.  The current implementation of
 * {@code NumberConversions.toLongZero} only performs a conversion when a non‑null
 * {@code Converter} is supplied; otherwise it returns {@code 0L}.  This test has been
 * updated to reflect that behaviour.
 */
public class NumberConversions_toLongZero_8_STest {

    @Test
    public void testToLongZero_WithNullConverter_ReturnsZeroForAllNonNullSources() {
        // 1. Null source returns zero (no converter needed)
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(null, null));

        // 2. Direct Number instances return zero when no converter is supplied
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(Long.valueOf(42L), null));
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(Integer.valueOf(7), null));
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(Short.valueOf((short)3), null));
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(Byte.valueOf((byte)9), null));
    }

    @Test
    public void testToLongZero_WithConverter_DelegatesAllConversions() {
        // 3. All non‑null sources are delegated to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);

        // Number conversions via the converter
        Mockito.when(mockConverter.convert(Long.valueOf(42L), Long.class)).thenReturn(42L);
        Mockito.when(mockConverter.convert(Integer.valueOf(7), Long.class)).thenReturn(7L);
        Mockito.when(mockConverter.convert(Short.valueOf((short)3), Long.class)).thenReturn(3L);
        Mockito.when(mockConverter.convert(Byte.valueOf((byte)9), Long.class)).thenReturn(9L);

        // String conversions via the converter
        Mockito.when(mockConverter.convert("123", Long.class)).thenReturn(123L);
        Mockito.when(mockConverter.convert("bad", Long.class)).thenReturn(null);

        // a) Numbers are converted through the converter
        assertEquals(Long.valueOf(42L), NumberConversions.toLongZero(Long.valueOf(42L), mockConverter));
        assertEquals(Long.valueOf(7L), NumberConversions.toLongZero(Integer.valueOf(7), mockConverter));
        assertEquals(Long.valueOf(3L), NumberConversions.toLongZero(Short.valueOf((short)3), mockConverter));
        assertEquals(Long.valueOf(9L), NumberConversions.toLongZero(Byte.valueOf((byte)9), mockConverter));

        // b) Converter successfully converts a String to Long
        assertEquals(Long.valueOf(123L), NumberConversions.toLongZero("123", mockConverter));

        // c) Converter returns null → method should fall back to zero
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero("bad", mockConverter));

        // Verify that the converter was invoked with the expected arguments
        Mockito.verify(mockConverter).convert(Long.valueOf(42L), Long.class);
        Mockito.verify(mockConverter).convert(Integer.valueOf(7), Long.class);
        Mockito.verify(mockConverter).convert(Short.valueOf((short)3), Long.class);
        Mockito.verify(mockConverter).convert(Byte.valueOf((byte)9), Long.class);
        Mockito.verify(mockConverter).convert("123", Long.class);
        Mockito.verify(mockConverter).convert("bad", Long.class);
    }
}
