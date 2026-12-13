package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class MapConversions_toBigDecimal_9_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create a mock Converter that knows how to convert a String to BigDecimal
        Converter converter = Mockito.mock(Converter.class);
        String stringValue = "123.45";
        BigDecimal expected = new BigDecimal("123.45");
        Mockito.when(converter.convert(stringValue, BigDecimal.class)).thenReturn(expected);

        // Act: invoke the method under test
        BigDecimal result = MapConversions.toBigDecimal(stringValue, converter);

        // Assert: the result should be the BigDecimal produced by the mock Converter
        assertEquals("Converted value should match the expected BigDecimal", expected, result);

        // Additional sanity check: a null source should yield null (no conversion attempted)
        assertNull("Null source should return null", MapConversions.toBigDecimal(null, converter));
    }
}
