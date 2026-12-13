package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NumberConversions_toLongZero_8_STest {

    @Test
    public void testToLongZero() {
        // 1. null input should yield 0L (no converter needed)
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(null, null));

        // 2. Direct Number instances are converted correctly
        assertEquals(Long.valueOf(42L), NumberConversions.toLongZero(Long.valueOf(42L), null));
        assertEquals(Long.valueOf(7L), NumberConversions.toLongZero(Integer.valueOf(7), null));
        assertEquals(Long.valueOf(3L), NumberConversions.toLongZero(Short.valueOf((short)3), null));

        // 3. Numeric strings are parsed
        assertEquals(Long.valueOf(12345L), NumberConversions.toLongZero("12345", null));

        // 4. Non‑numeric strings fall back to zero
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero("not-a-number", null));

        // 5. Custom conversion via a supplied Converter
        Object customObj = new Object();
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(customObj), eq(Long.class))).thenReturn(999L);

        assertEquals(Long.valueOf(999L), NumberConversions.toLongZero(customObj, mockConverter));

        // Verify that the mock was actually invoked
        verify(mockConverter, times(1)).convert(eq(customObj), eq(Long.class));
    }
}
