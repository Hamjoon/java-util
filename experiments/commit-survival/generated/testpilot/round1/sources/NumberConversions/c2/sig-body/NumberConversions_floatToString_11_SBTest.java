package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_floatToString_11_SBTest {

    @Test
    public void testFloatToString() {
        // Create a mock Converter – the method under test does not use it,
        // but we pass a non‑null instance to verify that no interaction occurs.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Zero should be converted to the literal "0"
        assertEquals("0", NumberConversions.floatToString(Float.valueOf(0f), mockConverter));

        // Non‑zero values should be delegated to Float.toString()
        Float pos = Float.valueOf(1.23f);
        assertEquals(pos.toString(), NumberConversions.floatToString(pos, mockConverter));

        Float neg = Float.valueOf(-5.0f);
        assertEquals(neg.toString(), NumberConversions.floatToString(neg, mockConverter));

        // Special float values (NaN, Infinity) are also handled by the fallback path
        Float nan = Float.valueOf(Float.NaN);
        assertEquals(nan.toString(), NumberConversions.floatToString(nan, mockConverter));

        Float inf = Float.valueOf(Float.POSITIVE_INFINITY);
        assertEquals(inf.toString(), NumberConversions.floatToString(inf, mockConverter));

        // Verify that the Converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
