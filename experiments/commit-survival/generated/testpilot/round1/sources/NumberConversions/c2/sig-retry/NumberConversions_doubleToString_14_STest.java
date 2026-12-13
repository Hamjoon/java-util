package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_doubleToString_14_STest {

    @Test
    public void testDoubleToString() {
        // 1. Verify default conversion when no Converter is supplied.
        Double value = Double.valueOf(123.45);
        String defaultResult = NumberConversions.doubleToString(value, null);
        assertEquals(Double.toString(123.45), defaultResult);

        // 2. Verify that a null source returns null regardless of the Converter.
        assertNull(NumberConversions.doubleToString(null, null));
        assertNull(NumberConversions.doubleToString(null, Mockito.mock(Converter.class)));

        // 3. Verify that a supplied Converter is used and its result is returned.
        Converter mockConverter = Mockito.mock(Converter.class);
        // The Converter API expects both the source object and the target class.
        Mockito.when(mockConverter.convert(value, String.class)).thenReturn("customString");

        String customResult = NumberConversions.doubleToString(value, mockConverter);
        assertEquals("customString", customResult);
        // Ensure the converter was invoked exactly once with the original Double and String.class.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(value, String.class);
    }
}
