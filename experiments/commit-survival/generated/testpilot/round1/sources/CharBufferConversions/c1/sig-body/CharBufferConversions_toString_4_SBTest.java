package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toString(Object, Converter)}.
 */
public class CharBufferConversions_toString_4_SBTest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter that pretends to convert any input to a known CharBuffer
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expectedBuffer = CharBuffer.wrap("converted");
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(CharBuffer.class)))
               .thenReturn(expectedBuffer);

        // Act – invoke the method under test
        String result = CharBufferConversions.toString(new Object(), mockConverter);

        // Assert – the returned string should be the content of the mocked CharBuffer
        assertEquals("converted", result);

        // Verify – the converter was asked to convert the original object to a CharBuffer
        Mockito.verify(mockConverter).convert(Mockito.any(), Mockito.eq(CharBuffer.class));
    }
}
