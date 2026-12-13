package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharBufferConversions_toByteArray_2_STest {

    @Test
    public void testToByteArray() {
        // Arrange – create a mock Converter that maps specific characters to byte values
        Converter mockConverter = Mockito.mock(Converter.class);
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
