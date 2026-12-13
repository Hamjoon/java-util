package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toStringBuilder(Object, Converter)}.
 */
public class CharBufferConversions_toStringBuilder_7_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange – a simple source object and a mock Converter that returns a CharBuffer
        String source = "Hello, CharBuffer!";
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expectedBuffer = CharBuffer.wrap(source);
        // The Converter contract used by CharBufferConversions is: convert(Object, Class<T>) -> T
        Mockito.when(mockConverter.convert(source, CharBuffer.class)).thenReturn(expectedBuffer);

        // Act – invoke the method under test
        StringBuilder result = CharBufferConversions.toStringBuilder(source, mockConverter);

        // Assert – the StringBuilder should contain exactly the characters from the source string
        assertNotNull("Resulting StringBuilder must not be null", result);
        assertEquals("StringBuilder content does not match expected value",
                     source, result.toString());

        // Verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(source, CharBuffer.class);
    }
}
