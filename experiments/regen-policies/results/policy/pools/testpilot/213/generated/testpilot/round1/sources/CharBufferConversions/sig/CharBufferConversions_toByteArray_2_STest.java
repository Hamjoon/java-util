package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toByteArray(Object, Converter)}.
 */
public class CharBufferConversions_toByteArray_2_STest {

    @Test
    public void testToByteArray() {
        // ------------------------------------------------------------
        // 1. Verify that a CharSequence is converted via the supplied Converter
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "hello world";
        byte[] expectedBytes = new byte[]{1, 2, 3, 4};

        // Stub the converter to return the expected byte array when asked to convert the String
        Mockito.when(mockConverter.convert(source, byte[].class)).thenReturn(expectedBytes);

        // Invoke the method under test
        byte[] actualBytes = CharBufferConversions.toByteArray(source, mockConverter);

        // The result should be exactly the stubbed byte array
        assertArrayEquals("Converter should supply the byte array", expectedBytes, actualBytes);

        // The converter must have been called once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, byte[].class);
        Mockito.verifyNoMoreInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2. Verify that an already‑byte[] argument is returned unchanged
        // ------------------------------------------------------------
        Converter anotherMock = Mockito.mock(Converter.class);
        byte[] original = new byte[]{9, 8, 7};

        byte[] returned = CharBufferConversions.toByteArray(original, anotherMock);

        // The same instance should be returned (no copy, no conversion)
        assertSame("When a byte[] is supplied it should be returned unchanged", original, returned);

        // The converter must not have been used at all for a byte[] input
        Mockito.verifyZeroInteractions(anotherMock);
    }
}
