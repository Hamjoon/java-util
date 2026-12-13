package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteBufferConversions_toStringBuffer_6_SBTest {

    @Test
    public void testToStringBuffer() {
        // A minimal Converter that knows how to turn any object into a CharBuffer
        Converter converter = new Converter() {
            @Override
            @SuppressWarnings("unchecked")
            public <T> T convert(Object from, Class<T> toClass) {
                if (toClass == CharBuffer.class) {
                    // Convert the source object to its String representation and wrap it
                    return (T) CharBuffer.wrap(String.valueOf(from));
                }
                // For any other conversion request, return null (not used in this test)
                return null;
            }
        };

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
