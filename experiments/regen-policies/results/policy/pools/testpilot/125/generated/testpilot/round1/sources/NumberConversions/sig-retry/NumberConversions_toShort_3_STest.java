package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toShort(Object, Converter)}.
 */
public class NumberConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // -----------------------------------------------------------------
        // 1. null input – the Converter must be invoked and return the
        //    default short value (0).  The original test called the method
        //    with a null Converter which caused a NPE inside the
        //    implementation.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the source object is null we expect the converter to return 0.
        Mockito.when(mockConverter.convert(Mockito.isNull(), Mockito.eq(Short.class)))
               .thenReturn(Short.valueOf((short) 0));

        assertEquals((short) 0, NumberConversions.toShort(null, mockConverter));
        Mockito.verify(mockConverter).convert(null, Short.class);

        // -----------------------------------------------------------------
        // 2. Direct Number conversion – Integer to short (no converter needed)
        // -----------------------------------------------------------------
        assertEquals((short) 123, NumberConversions.toShort(Integer.valueOf(123), null));

        // -----------------------------------------------------------------
        // 3. String conversion – valid numeric string
        // -----------------------------------------------------------------
        assertEquals((short) -45, NumberConversions.toShort("-45", null));

        // -----------------------------------------------------------------
        // 4. String conversion – whitespace‑trimmed numeric string
        // -----------------------------------------------------------------
        assertEquals((short) 7, NumberConversions.toShort("  7  ", null));

        // -----------------------------------------------------------------
        // 5. Non‑numeric object – the supplied Converter must be invoked.
        // -----------------------------------------------------------------
        Object custom = new Object();
        Mockito.when(mockConverter.convert(custom, Short.class))
               .thenReturn(Short.valueOf((short) 77));

        short result = NumberConversions.toShort(custom, mockConverter);
        assertEquals((short) 77, result);
        // Verify that the converter was actually called with the expected arguments.
        Mockito.verify(mockConverter).convert(custom, Short.class);
    }
}
