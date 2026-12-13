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
 * Tests for {@link CharBufferConversions#toString(Object, Converter)}.
 */
public class CharBufferConversions_toString_4_SBTest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (the method under test should not actually use it
        // when the source is already a CharBuffer)
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test with a CharBuffer value
        CharBuffer source = CharBuffer.wrap("hello world");
        String result = CharBufferConversions.toString(source, mockConverter);

        // Assert – the returned String should match the CharBuffer's content
        assertThat(result, is("hello world"));
        // The converter should not have been used because the source is already a CharBuffer
        Mockito.verifyNoInteractions(mockConverter);

        // Act – invoke the method under test with a null value
        String nullResult = CharBufferConversions.toString(null, mockConverter);

        // Assert – a null input should yield a null result
        assertNull(nullResult);
        // Still no interaction with the converter
        Mockito.verifyNoInteractions(mockConverter);
    }
}
