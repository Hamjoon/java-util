package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link CharBufferConversions#toStringBuffer(Object, Converter)}.
 */
public class CharBufferConversions_toStringBuffer_6_SBTest {

    @Test
    public void testToStringBuffer_usesConverterWhenSourceIsNotCharBuffer() {
        // Arrange
        Object source = new Object();                     // the object to be converted
        final String expectedText = "converted text";

        // A simple Converter implementation that knows how to convert any source to a CharBuffer
        // containing the expected text when the target type is CharBuffer.
        Converter converter = new Converter() {
            @SuppressWarnings("unchecked")
            @Override
            public <T> T convert(Object src, Class<T> targetClass) {
                if (targetClass == CharBuffer.class) {
                    // Return a CharBuffer wrapping the expected text.
                    return (T) CharBuffer.wrap(expectedText);
                }
                // For any other target type we simply return null (not used in this test).
                return null;
            }
        };

        // Act
        StringBuffer result = CharBufferConversions.toStringBuffer(source, converter);

        // Assert
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertThat("Resulting StringBuffer should contain the same characters as the expected text",
                result.toString(), is(expectedText));
        assertThat("Result should be an instance of StringBuffer", result, instanceOf(StringBuffer.class));
    }

    @Test
    public void testToStringBuffer_whenSourceIsAlreadyCharBuffer() {
        // Arrange
        CharBuffer source = CharBuffer.wrap("already a CharBuffer");
        // No conversion needed, so we can pass a dummy converter (it should never be invoked).
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act
        StringBuffer result = CharBufferConversions.toStringBuffer(source, dummyConverter);

        // Assert
        assertNotNull(result);
        assertThat(result.toString(), is("already a CharBuffer"));
        // Verify that the converter was never called because the source was already a CharBuffer.
        Mockito.verifyNoInteractions(dummyConverter);
    }
}
