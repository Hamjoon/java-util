package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers; // optional, for clarity

import java.nio.CharBuffer;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.eq;   // <-- added import

public class MapConversions_toCharBuffer_44_SBTest {

    @Test
    public void testToCharBuffer() {
        // Arrange – a map that contains a value under one of the recognised VALUE_KEYS
        Map<String, Object> source = new HashMap<>();
        source.put("value", "hello world");

        // Mock a Converter that knows how to turn a String into a CharBuffer
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expected = CharBuffer.wrap("hello world");
        Mockito.when(mockConverter.convert(eq("hello world"), eq(CharBuffer.class)))
               .thenReturn(expected);

        // Act – invoke the method under test
        CharBuffer actual = MapConversions.toCharBuffer(source, mockConverter);

        // Assert – the result should be the CharBuffer supplied by the mock converter
        assertNotNull("Resulting CharBuffer must not be null", actual);
        assertThat("Resulting CharBuffer should contain the expected characters",
                actual.toString(), is("hello world"));
        assertSame("The CharBuffer returned should be the exact instance from the converter",
                expected, actual);

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq("hello world"), eq(CharBuffer.class));
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
