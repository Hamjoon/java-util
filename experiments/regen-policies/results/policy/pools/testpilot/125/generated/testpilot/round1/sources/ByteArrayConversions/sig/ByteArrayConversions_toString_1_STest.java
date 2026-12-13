package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Simple byte[] should be converted to a UTF‑8 string
        byte[] primitiveBytes = new byte[] { 65, 66, 67 }; // "ABC"
        String fromPrimitive = ByteArrayConversions.toString(primitiveBytes, null);
        assertEquals("ABC", fromPrimitive);

        // Byte[] (object array) should be handled the same way
        Byte[] objectBytes = new Byte[] { 65, 66, 67 };
        String fromObject = ByteArrayConversions.toString(objectBytes, null);
        assertEquals("ABC", fromObject);

        // Null input should return null (no conversion possible)
        assertNull(ByteArrayConversions.toString(null, null));
    }
}
