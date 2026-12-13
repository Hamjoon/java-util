package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for NumberConversions.isFloatTypeNotZero(Object, Converter).
 */
public class NumberConversions_isFloatTypeNotZero_23_SBTest {

    @Test
    public void testIsFloatTypeNotZero() {
        // Arrange – create a mock Converter that returns a specific double for given inputs
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123.45", Double.class)).thenReturn(123.45);
        Mockito.when(mockConverter.convert("0.0", Double.class)).thenReturn(0.0);
        Mockito.when(mockConverter.convert(null, Double.class)).thenReturn(0.0);

        // Act & Assert – non‑zero value should return true
        assertTrue(NumberConversions.isFloatTypeNotZero("123.45", mockConverter));

        // Act & Assert – zero value should return false
        assertFalse(NumberConversions.isFloatTypeNotZero("0.0", mockConverter));

        // Act & Assert – null should be treated as zero and return false
        assertFalse(NumberConversions.isFloatTypeNotZero(null, mockConverter));
    }
}
