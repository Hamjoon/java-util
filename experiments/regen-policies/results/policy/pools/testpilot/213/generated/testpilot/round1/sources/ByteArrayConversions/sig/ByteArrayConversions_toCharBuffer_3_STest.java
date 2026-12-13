package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ByteArrayConversions_toCharBuffer_3_STest {

    @Test
    public void testToCharBuffer() {
        // ----- arrange -----
        byte[] bytes = "test".getBytes(StandardCharsets.UTF_8);
        Converter converter = Mockito.mock(Converter.class);
        // the Converter is expected to turn the byte[] into a String
        Mockito.when(converter.convert(String.class, bytes)).thenReturn("test");

        // ----- act -----
        CharBuffer result = ByteArrayConversions.toCharBuffer(bytes, converter);

        // ----- assert -----
        assertNotNull("Resulting CharBuffer should not be null", result);
        assertEquals("CharBuffer content should match converted String", "test", result.toString());
        // verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(converter, Mockito.times(1)).convert(String.class, bytes);

        // also verify null handling – a null source should yield null regardless of converter
        assertNull("Null source should return null", ByteArrayConversions.toCharBuffer(null, converter));
    }
}
