package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

public class BigDecimalConversions_toString_13_SBTest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – various BigDecimal inputs
        assertEquals("123.45", BigDecimalConversions.toString(new BigDecimal("123.4500"), mockConverter));
        assertEquals("0",      BigDecimalConversions.toString(new BigDecimal("0.0000"),   mockConverter));
        assertEquals("-12.34", BigDecimalConversions.toString(new BigDecimal("-12.3400"), mockConverter));
        assertEquals("1000",   BigDecimalConversions.toString(new BigDecimal("1000"),    mockConverter));
        assertEquals("1000",   BigDecimalConversions.toString(new BigDecimal("1E+3"),   mockConverter));

        // Act & Assert – null input should throw NullPointerException
        try {
            BigDecimalConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when 'from' is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
