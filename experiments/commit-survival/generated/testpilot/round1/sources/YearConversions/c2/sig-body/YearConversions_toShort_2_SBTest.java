package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toShort(Object, Converter)}.
 */
public class YearConversions_toShort_2_SBTest {

    @Test
    public void testToShort() {
        // 1. Direct numeric conversion – no Converter needed.
        short fromInt = YearConversions.toShort(Integer.valueOf(2022), null);
        assertEquals((short) 2022, fromInt);

        // 2. String that can be parsed as a number – no Converter needed.
        short fromString = YearConversions.toShort("1999", null);
        assertEquals((short) 1999, fromString);

        // 3. Null input should be treated as 0 (the implementation of toInt does this).
        short fromNull = YearConversions.toShort(null, null);
        assertEquals((short) 0, fromNull);

        // 4. Non‑numeric object – the supplied Converter must be invoked.
        Object custom = new Object();
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // The YearConversions implementation ultimately asks the Converter for an Integer.
        Mockito.when(mockConverter.convert(custom, Integer.class)).thenReturn(1980);

        short fromCustom = YearConversions.toShort(custom, mockConverter);
        assertEquals((short) 1980, fromCustom);
        // Verify that the mock was actually called with the expected arguments.
        Mockito.verify(mockConverter).convert(custom, Integer.class);
    }
}
