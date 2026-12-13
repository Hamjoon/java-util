package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.ByteBuffer;
import static org.junit.Assert.*;

public class ByteBufferConversions_toCharArray_5_STest {

    @Test
    public void testToCharArray() {
        // 1) Direct conversion from a ByteBuffer containing ASCII bytes
        ByteBuffer buffer = ByteBuffer.wrap(new byte[]{'a', 'b', 'c'});
        char[] fromBuffer = ByteBufferConversions.toCharArray(buffer, null);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, fromBuffer);

        // 2) Conversion of an unsupported type should delegate to the supplied Converter
        Integer unsupported = 123;
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
        // The library expects a conversion to char[].class
        org.mockito.Mockito.when(mockConverter.convert(unsupported, char[].class))
                .thenReturn(new char[]{'1', '2', '3'});

        char[] fromConverter = ByteBufferConversions.toCharArray(unsupported, mockConverter);
        assertArrayEquals(new char[]{'1', '2', '3'}, fromConverter);

        // Verify that the mock was actually invoked
        org.mockito.Mockito.verify(mockConverter).convert(unsupported, char[].class);
    }
}
