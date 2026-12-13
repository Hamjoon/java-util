package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BigDecimalConversions_toString_14_STest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = mock(Converter.class);
        BigDecimal bd = new BigDecimal("12345.6789");

        // Case 1: BigDecimal input – should return its plain string representation
        String resultFromBigDecimal = BigDecimalConversions.toString(bd, mockConverter);
        assertEquals("12345.6789", resultFromBigDecimal);

        // Case 2: null input – should return null (no conversion attempted)
        String resultFromNull = BigDecimalConversions.toString(null, mockConverter);
        assertNull(resultFromNull);
        // verify that the converter was not called for the null case
        verifyNoMoreInteractions(mockConverter);

        // Reset mock for the next scenario
        reset(mockConverter);

        // Case 3: Non‑BigDecimal input – should delegate to the Converter
        Integer intValue = 42;
        when(mockConverter.convert(intValue, String.class)).thenReturn("converted-42");

        String resultFromInteger = BigDecimalConversions.toString(intValue, mockConverter);
        assertEquals("converted-42", resultFromInteger);
        verify(mockConverter, times(1)).convert(intValue, String.class);
    }
}
