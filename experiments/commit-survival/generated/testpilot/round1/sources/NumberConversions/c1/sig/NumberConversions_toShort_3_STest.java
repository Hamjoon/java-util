package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // Direct numeric conversion (Integer -> short)
        assertEquals((short) 42, NumberConversions.toShort(Integer.valueOf(42), null));

        // String conversion (numeric string -> short)
        assertEquals((short) 55, NumberConversions.toShort("55", null));

        // Null input should yield the default short value (0)
        assertEquals((short) 0, NumberConversions.toShort(null, null));

        // Conversion of an arbitrary object using a supplied Converter
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the converter to return a specific short value when asked to convert the custom object
        Mockito.when(mockConverter.convert(customObject, Short.class)).thenReturn((short) 123);

        short converted = NumberConversions.toShort(customObject, mockConverter);
        assertEquals((short) 123, converted);

        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter).convert(customObject, Short.class);
    }
}
