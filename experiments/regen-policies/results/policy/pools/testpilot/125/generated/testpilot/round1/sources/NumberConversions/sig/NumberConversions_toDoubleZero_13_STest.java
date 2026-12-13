package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for NumberConversions#toDoubleZero(Object, Converter).
 */
public class NumberConversions_toDoubleZero_13_STest {

    @Test
    public void testToDoubleZero() {
        // Arrange – create a mock Converter that knows how to handle a few cases
        Converter converter = Mockito.mock(Converter.class);
        // A String that can be parsed to a Double
        Mockito.when(converter.convert(Mockito.eq(Double.class), Mockito.eq("3.14")))
               .thenReturn(3.14);
        // A String that cannot be converted – the mock returns null
        Mockito.when(converter.convert(Mockito.eq(Double.class), Mockito.eq("bad")))
               .thenReturn(null);

        // Act & Assert

        // 1. Null source should yield 0.0
        assertEquals(0.0, NumberConversions.toDoubleZero(null, converter), 0.0);

        // 2. A Double instance should be returned unchanged
        Double sourceDouble = 5.0;
        assertEquals(5.0, NumberConversions.toDoubleZero(sourceDouble, converter), 0.0);

        // 3. A convertible String should be parsed to the corresponding double value
        assertEquals(3.14, NumberConversions.toDoubleZero("3.14", converter), 0.0);

        // 4. A non‑convertible String should result in the default zero value
        assertEquals(0.0, NumberConversions.toDoubleZero("bad", converter), 0.0);
    }
}
