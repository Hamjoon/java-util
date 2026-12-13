package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringBuilderConversions_toString_1_STest {

    @Test
    public void testToString() {
        // 1️⃣ When the source object is a StringBuilder the method should return its contents
        StringBuilder sb = new StringBuilder("hello world");
        String sbResult = StringBuilderConversions.toString(sb, null);
        assertEquals("hello world", sbResult);

        // 2️⃣ When the source object is NOT a StringBuilder the method must delegate to the Converter
        Integer source = 123;
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, String.class)).thenReturn("converted-123");

        String convResult = StringBuilderConversions.toString(source, mockConverter);
        assertEquals("converted-123", convResult);

        // Verify that the converter was invoked exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, String.class);
    }
}
