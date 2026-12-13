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
        // null input should be treated as zero / not a float type
        assertFalse(NumberConversions.isFloatTypeNotZero(null, null));

        // Direct Float values
        assertFalse(NumberConversions.isFloatTypeNotZero(Float.valueOf(0f), null));
        assertTrue(NumberConversions.isFloatTypeNotZero(Float.valueOf(1.2f), null));

        // Direct Double values
        assertFalse(NumberConversions.isFloatTypeNotZero(Double.valueOf(0.0), null));
        assertTrue(NumberConversions.isFloatTypeNotZero(Double.valueOf(-3.14), null));

        // Direct BigDecimal values
        assertFalse(NumberConversions.isFloatTypeNotZero(new BigDecimal("0.0"), null));
        assertTrue(NumberConversions.isFloatTypeNotZero(new BigDecimal("2.5"), null));

        // Non‑float numeric type – should be considered “not a float type”
        assertFalse(NumberConversions.isFloatTypeNotZero(Integer.valueOf(5), null));

        // Use a mock Converter for values that are not directly a float type
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("0.0", Float.class)).thenReturn(0f);
        Mockito.when(mockConverter.convert("2.5", Float.class)).thenReturn(2.5f);

        // String that converts to zero via the mock converter
        assertFalse(NumberConversions.isFloatTypeNotZero("0.0", mockConverter));

        // String that converts to a non‑zero float via the mock converter
        assertTrue(NumberConversions.isFloatTypeNotZero("2.5", mockConverter));
    }
}
