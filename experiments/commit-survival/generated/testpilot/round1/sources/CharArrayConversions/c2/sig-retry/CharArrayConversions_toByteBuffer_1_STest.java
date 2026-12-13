package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toByteBuffer(Object, Converter)}.
 */
public class CharArrayConversions_toByteBuffer_1_STest {

    @Test
    public void testToByteBuffer() {
        // Arrange: a char array to be converted and a mock Converter that returns a known byte[]
        char[] source = new char[] {'a', 'b', 'c'};
        Converter mockConverter = Mockito.mock(Converter.class);
        byte[] expectedBytes = new byte[] {1, 2, 3};

        // Stub the conversion of the char[] to byte[]
        Mockito.when(mockConverter.convert(source, byte[].class)).thenReturn(expectedBytes);

        // CharArrayConversions uses converter.getOptions().getCharset(),
        // so we need to provide a non‑null options object.
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: invoke the method under test
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, mockConverter);

        // Assert: the ByteBuffer is not null and contains exactly the expected bytes
        assertNotNull("Resulting ByteBuffer should not be null", result);
        assertEquals("ByteBuffer should contain the same number of bytes as the expected array",
                     expectedBytes.length, result.remaining());

        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals("ByteBuffer contents should match the bytes supplied by the mock Converter",
                         expectedBytes, actual);

        // Verify that the mock Converter was used exactly as expected
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, byte[].class);
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
        Mockito.verify(mockOptions, Mockito.times(1)).getCharset();
    }
}
