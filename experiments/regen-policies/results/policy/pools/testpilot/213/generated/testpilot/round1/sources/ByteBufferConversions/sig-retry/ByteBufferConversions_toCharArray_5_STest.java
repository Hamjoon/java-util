package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.util.Collections;

import static org.junit.Assert.*;

public class ByteBufferConversions_toCharArray_5_STest {

    @Test
    public void testToCharArray() {
        // Create a mock Converter that supplies a non‑null options map (required by the implementation)
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        // 1) Direct conversion from a ByteBuffer containing ASCII bytes
        ByteBuffer buffer = ByteBuffer.wrap(new byte[]{'a', 'b', 'c'});
        char[] fromBuffer = ByteBufferConversions.toCharArray(buffer, mockConverter);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, fromBuffer);

        // 2) Conversion of an unsupported type should delegate to the supplied Converter
        Integer unsupported = 123;
        // The library expects a conversion to char[].class
        Mockito.when(mockConverter.convert(unsupported, char[].class))
               .thenReturn(new char[]{'1', '2', '3'});

        char[] fromConverter = ByteBufferConversions.toCharArray(unsupported, mockConverter);
        assertArrayEquals(new char[]{'1', '2', '3'}, fromConverter);

        // Verify that the mock was actually invoked for the unsupported type
        Mockito.verify(mockConverter).convert(unsupported, char[].class);
    }
}
