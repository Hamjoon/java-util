package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StringBuilderConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter that knows how to convert an Integer to a String
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(5), eq(String.class))).thenReturn("five");

        // Act – convert a StringBuilder (should NOT use the Converter)
        StringBuilder sb = new StringBuilder("abc");
        String resultFromSb = StringBuilderConversions.toString(sb, mockConverter);

        // Assert – the result is the StringBuilder's content and the Converter was never invoked
        assertEquals("abc", resultFromSb);
        verifyNoInteractions(mockConverter);

        // Act – convert a plain Integer (StringBuilderConversions falls back to Object.toString())
        String resultFromInt = StringBuilderConversions.toString(5, mockConverter);

        // Assert – the result is the default String representation and the Converter was still never invoked
        assertEquals("5", resultFromInt);
        verifyNoInteractions(mockConverter);
    }
}
