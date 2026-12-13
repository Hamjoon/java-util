package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

/**
 * Fixed test for {@link CharBufferConversions#toByteArray(String, Converter)}.
 * The original test failed with a NPE because the mocked {@link Converter}
 * returned {@code null} for {@code getOptions()}, which {@code toByteArray}
 * uses to obtain the charset.  The fix stubs {@code getOptions()} to return a
 * mock {@link ConverterOptions} that supplies a non‑null charset.
 */
public class CharBufferConversions_toByteArray_2_STest {

    @Test
    public void testToByteArray() {
        // Arrange – create a mock Converter that maps specific characters to byte values
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);

        // Stub the options/charset chain used inside CharBufferConversions
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Stub the per‑character conversion
        Mockito.when(mockConverter.convert(Mockito.eq('A'), Mockito.eq(Byte.class))).thenReturn((byte) 1);
        Mockito.when(mockConverter.convert(Mockito.eq('B'), Mockito.eq(Byte.class))).thenReturn((byte) 2);
        Mockito.when(mockConverter.convert(Mockito.eq('C'), Mockito.eq(Byte.class))).thenReturn((byte) 3);

        String input = "ABC";

        // Act – invoke the method under test
        byte[] result = CharBufferConversions.toByteArray(input, mockConverter);

        // Assert – verify the byte array matches the expected conversion
        assertArrayEquals(new byte[]{1, 2, 3}, result);

        // Verify that the converter was called exactly once for each character
        Mockito.verify(mockConverter, Mockito.times(1)).convert('A', Byte.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert('B', Byte.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert('C', Byte.class);
    }
}
