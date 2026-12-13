package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class MapConversions_toDouble_7_STest {

    @Test
    public void testToDouble() {
        // Arrange – a mock Converter (not used for the simple cases we test)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – numeric input (Integer)
        Double fromInteger = MapConversions.toDouble(123, converter);
        assertEquals(Double.valueOf(123.0), fromInteger);

        // Act & Assert – numeric input (String)
        Double fromString = MapConversions.toDouble("45.67", converter);
        assertEquals(Double.valueOf(45.67), fromString);

        // Act & Assert – non‑numeric String should yield null
        Double fromInvalidString = MapConversions.toDouble("not a number", converter);
        assertNull(fromInvalidString);

        // Act & Assert – null input should yield null
        Double fromNull = MapConversions.toDouble(null, converter);
        assertNull(fromNull);
    }
}
