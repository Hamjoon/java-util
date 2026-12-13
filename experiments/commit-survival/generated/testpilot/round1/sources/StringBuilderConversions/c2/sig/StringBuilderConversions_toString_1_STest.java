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

        // Act – convert a plain Integer (should delegate to the Converter)
        String resultFromInt = StringBuilderConversions.toString(5, mockConverter);

        // Assert – the result comes from the mock Converter and the correct method was called
        assertEquals("five", resultFromInt);
        verify(mockConverter, times(1)).convert(eq(5), eq(String.class));
    }
}
