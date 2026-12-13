package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toStringBuffer(Object, Converter)}.
 */
public class CharBufferConversions_toStringBuffer_6_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange
        Object source = new Object();                     // the object to be converted
        CharBuffer expectedCharBuffer = CharBuffer.wrap("converted text");

        // Create a mock Converter that returns the expected CharBuffer when asked to convert the source.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, CharBuffer.class))
               .thenReturn(expectedCharBuffer);

        // Act
        StringBuffer result = CharBufferConversions.toStringBuffer(source, mockConverter);

        // Assert
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertThat("Resulting StringBuffer should contain the same characters as the CharBuffer",
                result.toString(), is("converted text"));
        assertThat("Result should be an instance of StringBuffer", result, instanceOf(StringBuffer.class));

        // Verify that the converter was invoked exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(source, CharBuffer.class);
    }
}
