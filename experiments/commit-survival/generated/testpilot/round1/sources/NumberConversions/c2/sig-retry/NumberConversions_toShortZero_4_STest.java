package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toShortZero_4_STest {

    @Test
    public void testToShortZero() {
        // Create a mock Converter that will be used for non‑numeric conversions
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should yield a Short zero
        assertEquals(Short.valueOf((short) 0), NumberConversions.toShortZero(null, converter));

        // 2. Direct numeric conversion (Integer) – stub the converter because the
        //    implementation under test delegates to the Converter even for Numbers.
        Mockito.when(converter.convert(Integer.valueOf(123), Short.class))
               .thenReturn(Short.valueOf((short) 123));
        assertEquals(Short.valueOf((short) 123), NumberConversions.toShortZero(Integer.valueOf(123), converter));

        // 3. Already a Short instance – also stub the converter for completeness.
        Mockito.when(converter.convert(Short.valueOf((short) -5), Short.class))
               .thenReturn(Short.valueOf((short) -5));
        assertEquals(Short.valueOf((short) -5), NumberConversions.toShortZero(Short.valueOf((short) -5), converter));

        // 4. String that can be converted via the Converter should return the converted Short
        Mockito.when(converter.convert("45", Short.class)).thenReturn(Short.valueOf((short) 45));
        assertEquals(Short.valueOf((short) 45), NumberConversions.toShortZero("45", converter));

        // 5. String that the Converter cannot convert (returns null) should fall back to zero
        Mockito.when(converter.convert("abc", Short.class)).thenReturn(null);
        assertEquals(Short.valueOf((short) 0), NumberConversions.toShortZero("abc", converter));
    }
}
