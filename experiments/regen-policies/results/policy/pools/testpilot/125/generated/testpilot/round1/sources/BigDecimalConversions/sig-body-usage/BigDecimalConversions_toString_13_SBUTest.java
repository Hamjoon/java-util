package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toString(Object, Converter)}.
 */
public class BigDecimalConversions_toString_13_SBUTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Test 1: value with trailing zeros after decimal point
        BigDecimal bd1 = new BigDecimal("123.4500");
        String result1 = BigDecimalConversions.toString(bd1, mockConverter);
        assertEquals("123.45", result1);

        // Test 2: value that is a whole number but represented with a scale
        BigDecimal bd2 = new BigDecimal("1000.000");
        String result2 = BigDecimalConversions.toString(bd2, mockConverter);
        assertEquals("1000", result2);

        // Test 3: value with no trailing zeros
        BigDecimal bd3 = new BigDecimal("0.00123");
        String result3 = BigDecimalConversions.toString(bd3, mockConverter);
        assertEquals("0.00123", result3);

        // Test 4: negative number with trailing zeros
        BigDecimal bd4 = new BigDecimal("-45.6000");
        String result4 = BigDecimalConversions.toString(bd4, mockConverter);
        assertEquals("-45.6", result4);
    }
}
