package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toString(Object, Converter)}.
 */
public class BigDecimalConversions_toString_13_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (the method does not depend on it for BigDecimal handling)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal BigDecimal conversion
        java.math.BigDecimal bd1 = new java.math.BigDecimal("12345.6789");
        String result1 = BigDecimalConversions.toString(bd1, mockConverter);
        assertEquals("12345.6789", result1);

        // Act & Assert – BigDecimal with zero scale should produce an integer string
        java.math.BigDecimal bd2 = new java.math.BigDecimal("1000");
        String result2 = BigDecimalConversions.toString(bd2, mockConverter);
        assertEquals("1000", result2);
    }

    @Test
    public void testToString_NullInput_ThrowsNPE() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input should throw NullPointerException as per current implementation
        assertThrows(NullPointerException.class, () -> {
            BigDecimalConversions.toString(null, mockConverter);
        });
    }
}
