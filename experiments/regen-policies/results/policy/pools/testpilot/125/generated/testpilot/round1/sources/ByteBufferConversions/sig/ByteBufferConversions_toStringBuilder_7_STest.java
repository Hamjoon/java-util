package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.ByteBuffer;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toStringBuilder_7_STest {

    @Test
    public void testToStringBuilder() {
        // Prepare a ByteBuffer containing the ASCII characters "abc"
        byte[] data = new byte[] { 'a', 'b', 'c' };
        ByteBuffer buffer = ByteBuffer.wrap(data);

        // Create a mock Converter – it should NOT be used for a ByteBuffer input
        Converter mockConverter = mock(Converter.class);

        // Invoke the method under test
        StringBuilder result = ByteBufferConversions.toStringBuilder(buffer, mockConverter);

        // Verify the result is a StringBuilder with the expected content
        assertNotNull("Resulting StringBuilder should not be null", result);
        assertEquals("StringBuilder content should match the buffer data", "abc", result.toString());

        // Ensure the mock Converter was never called (the conversion should be handled directly)
        verifyZeroInteractions(mockConverter);

        // Additional sanity check: passing null should return null (as per typical contract)
        assertNull("Passing null should return null", ByteBufferConversions.toStringBuilder(null, mockConverter));
    }
}
