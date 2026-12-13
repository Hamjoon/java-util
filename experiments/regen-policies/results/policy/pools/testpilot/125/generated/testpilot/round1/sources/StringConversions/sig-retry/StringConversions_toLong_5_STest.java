package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toLong(Object, Converter)}.
 */
public class StringConversions_toLong_5_STest {

    @Test
    public void testToLong() {
        // 1. null input should return 0 (the default value used by StringConversions)
        assertEquals(Long.valueOf(0L), StringConversions.toLong(null, null));

        // 2. Long instance should be returned unchanged
        Long originalLong = 42L;
        assertEquals(originalLong, StringConversions.toLong(originalLong, null));

        // 3. Integer should be converted to Long preserving the numeric value
        Integer intValue = 7;
        assertEquals(Long.valueOf(7L), StringConversions.toLong(intValue, null));

        // 4. Numeric String should be parsed to Long
        assertEquals(Long.valueOf(123L), StringConversions.toLong("123", null));

        // 5. String with surrounding whitespace should be trimmed and parsed
        assertEquals(Long.valueOf(456L), StringConversions.toLong("  456  ", null));

        // 6. Non‑numeric String cannot be parsed and should yield 0 (default)
        assertEquals(Long.valueOf(0L), StringConversions.toLong("abc", null));

        // 7. When the source object is not directly convertible, the supplied Converter must be used
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObject, Long.class)).thenReturn(999L);

        Long converted = StringConversions.toLong(customObject, mockConverter);
        assertEquals(Long.valueOf(999L), converted);
        Mockito.verify(mockConverter).convert(customObject, Long.class);
    }
}
