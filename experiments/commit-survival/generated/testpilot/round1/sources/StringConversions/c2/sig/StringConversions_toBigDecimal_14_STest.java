package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toBigDecimal_14_STest {

    @Test
    public void testToBigDecimal() {
        // 1. Null input should return null (no conversion needed)
        assertNull("Null source should produce null", StringConversions.toBigDecimal(null, null));

        // 2. String that represents a decimal number should be converted correctly
        BigDecimal fromString = StringConversions.toBigDecimal("123.45", null);
        assertNotNull("String conversion returned null", fromString);
        assertEquals("String conversion mismatch", new BigDecimal("123.45"), fromString);

        // 3. Integer input should be converted to a BigDecimal with the same numeric value
        BigDecimal fromInt = StringConversions.toBigDecimal(Integer.valueOf(10), null);
        assertNotNull("Integer conversion returned null", fromInt);
        assertEquals("Integer conversion mismatch", BigDecimal.valueOf(10), fromInt);

        // 4. When a custom object is supplied, the method should delegate to the provided Converter
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal expected = new BigDecimal("99.99");
        Mockito.when(mockConverter.convert(customObject, BigDecimal.class)).thenReturn(expected);

        BigDecimal fromCustom = StringConversions.toBigDecimal(customObject, mockConverter);
        assertSame("Custom conversion should return the value supplied by the mock Converter", expected, fromCustom);
        Mockito.verify(mockConverter).convert(customObject, BigDecimal.class);
    }
}
