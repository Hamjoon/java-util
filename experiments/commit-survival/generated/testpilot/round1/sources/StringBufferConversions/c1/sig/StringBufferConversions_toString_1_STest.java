package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringBufferConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);

        // A custom object that will be converted via the mock Converter
        Object customObject = new Object();
        Mockito.when(mockConverter.convert(customObject, String.class)).thenReturn("converted");

        // 1. CharSequence (StringBuilder) – should be converted without invoking the Converter
        StringBuilder sb = new StringBuilder("builder");
        String sbResult = StringBufferConversions.toString(sb, mockConverter);
        assertEquals("builder", sbResult);
        // Verify that the mock Converter was never called for the StringBuilder
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.eq(sb), Mockito.eq(String.class));

        // 2. Custom object – should be delegated to the Converter
        String customResult = StringBufferConversions.toString(customObject, mockConverter);
        assertEquals("converted", customResult);
        // Verify that the mock Converter was called exactly once for the custom object
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(customObject, String.class);

        // 3. Null input – should return null (no conversion attempted)
        String nullResult = StringBufferConversions.toString(null, mockConverter);
        assertNull(nullResult);
        // No additional interactions with the mock for the null case
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
