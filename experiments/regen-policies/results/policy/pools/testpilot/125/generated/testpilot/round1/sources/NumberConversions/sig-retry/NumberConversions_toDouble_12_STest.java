package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDouble(Object, Converter)}.
 */
public class NumberConversions_toDouble_12_STest {

    @Test
    public void testToDouble() {
        // 1. Simple numeric conversion – Integer to double
        double fromInt = NumberConversions.toDouble(Integer.valueOf(42), null);
        assertEquals(42.0, fromInt, 0.0);

        // 2. String numeric conversion via a supplied Converter
        String numericString = "123.456";
        Converter stringConverter = Mockito.mock(Converter.class);
        Mockito.when(stringConverter.convert(numericString, Double.class)).thenReturn(123.456);
        double fromString = NumberConversions.toDouble(numericString, stringConverter);
        assertEquals(123.456, fromString, 0.0);
        Mockito.verify(stringConverter).convert(numericString, Double.class);

        // 3. Null source should yield 0.0 (the documented default)
        double fromNull = NumberConversions.toDouble(null, null);
        assertEquals(0.0, fromNull, 0.0);

        // 4. Custom conversion via a supplied Converter
        Object customObj = new Object();
        Converter customConverter = Mockito.mock(Converter.class);
        Mockito.when(customConverter.convert(customObj, Double.class)).thenReturn(7.77);
        double fromCustom = NumberConversions.toDouble(customObj, customConverter);
        assertEquals(7.77, fromCustom, 0.0);
        Mockito.verify(customConverter).convert(customObj, Double.class);
    }
}
