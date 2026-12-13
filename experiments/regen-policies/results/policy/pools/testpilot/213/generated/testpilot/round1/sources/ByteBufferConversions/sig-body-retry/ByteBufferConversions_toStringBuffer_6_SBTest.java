package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteBufferConversions_toStringBuffer_6_SBTest {

    @Test
    public void testToStringBuffer() {
        // Use a real Converter instance with default options.
        // The default Converter can handle conversion from a String to a CharBuffer.
        Converter converter = new Converter(new ConverterOptions());

        String input = "Hello, ByteBufferConversions!";
        StringBuffer result = ByteBufferConversions.toStringBuffer(input, converter);

        // Verify that a non‑null StringBuffer is returned
        assertNotNull("Resulting StringBuffer should not be null", result);
        // Verify that the content matches the original input
        assertEquals("StringBuffer content should match the input string", input, result.toString());
        // Verify the concrete type is indeed StringBuffer
        assertTrue("Result should be an instance of StringBuffer", result instanceof StringBuffer);
    }
}
