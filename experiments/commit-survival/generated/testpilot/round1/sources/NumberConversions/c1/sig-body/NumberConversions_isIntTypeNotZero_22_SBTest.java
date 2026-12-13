package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_isIntTypeNotZero_22_SBTest {

    @Test
    public void testIsIntTypeNotZero() {
        // Create a mock Converter to control conversion of String inputs
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define behavior for the mock: convert String "5" and "0" to their long equivalents
        Mockito.when(mockConverter.convert(Mockito.eq("5"), Mockito.eq(Long.class))).thenReturn(5L);
        Mockito.when(mockConverter.convert(Mockito.eq("0"), Mockito.eq(Long.class))).thenReturn(0L);

        // 1. Non‑zero String should be reported as true
        assertTrue("String \"5\" should be considered non‑zero", NumberConversions.isIntTypeNotZero("5", mockConverter));

        // 2. Zero String should be reported as false
        assertFalse("String \"0\" should be considered zero", NumberConversions.isIntTypeNotZero("0", mockConverter));

        // 3. Non‑zero Integer should be reported as true
        assertTrue("Integer 7 should be considered non‑zero", NumberConversions.isIntTypeNotZero(Integer.valueOf(7), mockConverter));

        // 4. Zero Integer should be reported as false
        assertFalse("Integer 0 should be considered zero", NumberConversions.isIntTypeNotZero(Integer.valueOf(0), mockConverter));

        // 5. Null input should be reported as false (toLong treats null as 0)
        assertFalse("null should be considered zero", NumberConversions.isIntTypeNotZero(null, mockConverter));
    }
}
