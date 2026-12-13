package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_isIntTypeNotZero_22_SBTest {

    @Test
    public void testIsIntTypeNotZero() {
        // A mock Converter is supplied – the actual conversion logic in NumberConversions
        // will handle primitive wrappers and Strings without needing the mock to do anything.
        Converter mockConverter = Mockito.mock(Converter.class);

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
