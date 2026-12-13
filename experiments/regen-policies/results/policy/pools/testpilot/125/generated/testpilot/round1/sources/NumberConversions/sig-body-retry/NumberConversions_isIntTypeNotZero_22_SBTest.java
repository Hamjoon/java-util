package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NumberConversions_isIntTypeNotZero_22_SBTest {

    @Test
    public void testIsIntTypeNotZero() {
        // Mock Converter – it will be used only for String inputs.
        Converter mockConverter = mock(Converter.class);
        // Define conversion behaviour for the String values used in the test.
        when(mockConverter.convert("0", Integer.class)).thenReturn(0);
        when(mockConverter.convert("123", Integer.class)).thenReturn(123);

        // Zero values – should return false
        assertFalse(NumberConversions.isIntTypeNotZero(Integer.valueOf(0), mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(Long.valueOf(0L), mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero("0", mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(null, mockConverter));

        // Non‑zero values – should return true
        assertTrue(NumberConversions.isIntTypeNotZero(Integer.valueOf(42), mockConverter));
        assertTrue(NumberConversions.isIntTypeNotZero(Long.valueOf(-5L), mockConverter));
        assertTrue(NumberConversions.isIntTypeNotZero("123", mockConverter));
    }
}
