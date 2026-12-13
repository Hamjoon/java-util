package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code CharArrayConversions.toByteArray(Object, Converter)} method.
 */
public class CharArrayConversions_toByteArray_6_SBTest {

    @Test
    public void testToByteArray() {
        // Arrange – a simple char array and a mock Converter that pretends to turn it into a ByteBuffer
        char[] source = new char[] { 'a', 'b', 'c' };
        byte[] expectedBytes = new byte[] { 97, 98, 99 }; // ASCII values of 'a','b','c'

        // Mock the Converter interface (the real library defines it in the same package)
        Converter mockConverter = Mockito.mock(Converter.class);
        ByteBuffer mockBuffer = ByteBuffer.wrap(expectedBytes);

        // Stub the conversion call
        Mockito.when(mockConverter.convert(Mockito.eq(source), Mockito.eq(ByteBuffer.class)))
               .thenReturn(mockBuffer);

        // CharArrayConversions also asks the converter for its options (e.g., charset). 
        // Provide a non‑null options mock to avoid NPE.
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – invoke the method under test
        byte[] actual = CharArrayConversions.toByteArray(source, mockConverter);

        // Assert – the returned byte array must contain the expected bytes
        assertThat("Resulting byte array should have the same length as the expected array",
                   actual.length, is(expectedBytes.length));
        assertThat("Resulting byte array content should match the expected bytes",
                   actual, is(expectedBytes));

        // Verify that the mock was used exactly as we expected
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(source), Mockito.eq(ByteBuffer.class));
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
        Mockito.verify(mockOptions, Mockito.times(1)).getCharset();
    }
}
