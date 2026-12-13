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
        // Arrange – create a mock Converter that knows how to produce a CharBuffer
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        // When converting a non‑null String we return a CharBuffer wrapping the same text
        Mockito.when(mockConverter.convert(Mockito.eq("hello world"), Mockito.eq(CharBuffer.class)))
               .thenReturn(CharBuffer.wrap("hello world"));

        // When converting a null source we simulate the library returning null
        Mockito.when(mockConverter.convert(Mockito.isNull(), Mockito.eq(CharBuffer.class)))
               .thenReturn(null);

        // Act – invoke the method under test with a normal value
        String result = CharBufferConversions.toString("hello world", mockConverter);

        // Assert – the returned String should match the CharBuffer's content
        assertThat(result, is("hello world"));
        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq("hello world"), Mockito.eq(CharBuffer.class));

        // Act – invoke the method under test with a null value
        String nullResult = CharBufferConversions.toString(null, mockConverter);

        // Assert – a null input should yield a null result
        assertNull(nullResult);
        // Verify that the converter was called for the null case as well
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.isNull(), Mockito.eq(CharBuffer.class));
    }
}
