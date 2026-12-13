package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

public class NumberConversions_isFloatTypeNotZero_23_STest {

    @Test
    public void testIsFloatTypeNotZero() {
        // Arrange – a mock Converter (the method under test should not invoke it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – various inputs covering true, false and edge cases
        // The method does not accept null; therefore we omit the null test case.
        assertFalse(NumberConversions.isFloatTypeNotZero(Integer.valueOf(5), mockConverter));

        assertFalse(NumberConversions.isFloatTypeNotZero(Float.valueOf(0.0f), mockConverter));
        assertTrue(NumberConversions.isFloatTypeNotZero(Float.valueOf(2.5f), mockConverter));

        assertFalse(NumberConversions.isFloatTypeNotZero(Double.valueOf(0.0), mockConverter));
        assertTrue(NumberConversions.isFloatTypeNotZero(Double.valueOf(-3.14), mockConverter));

        assertFalse(NumberConversions.isFloatTypeNotZero(BigDecimal.ZERO, mockConverter));
        assertTrue(NumberConversions.isFloatTypeNotZero(BigDecimal.valueOf(10), mockConverter));

        // Verify that the Converter was never used – the method should rely solely on type checks
        Mockito.verifyNoInteractions(mockConverter);
    }
}
