package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

public class NumberConversions_floatingPointToBigDecimal_20_SBTest {

    @Test
    public void testFloatingPointToBigDecimal() {
        // Direct double value – no converter needed
        BigDecimal fromDouble = NumberConversions.floatingPointToBigDecimal(10.5d, null);
        assertEquals(BigDecimal.valueOf(10.5d), fromDouble);

        // Direct float value – should be promoted to double internally
        BigDecimal fromFloat = NumberConversions.floatingPointToBigDecimal(2.5f, null);
        assertEquals(BigDecimal.valueOf(2.5d), fromFloat);

        // String value that requires a Converter to turn into a double
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123.45", Double.class)).thenReturn(123.45d);

        BigDecimal fromString = NumberConversions.floatingPointToBigDecimal("123.45", mockConverter);
        assertEquals(new BigDecimal("123.45"), fromString);

        // Verify that the mock converter was actually invoked with the expected arguments
        Mockito.verify(mockConverter).convert("123.45", Double.class);
    }
}
