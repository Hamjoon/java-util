package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ByteUtilities_encode_3_SBDTest {

    @Test
    public void testEncode() {
        // Empty array should produce an empty string
        assertEquals("", ByteUtilities.encode(new byte[0]));

        // Simple known values
        byte[] simple = new byte[] { 0x0F, (byte) 0xA0, (byte) 0xFF };
        assertEquals("0FA0FF", ByteUtilities.encode(simple));

        // Values that test sign‑extension handling
        byte[] signed = new byte[] { 0x00, 0x7F, (byte) 0x80, (byte) 0xFF };
        assertEquals("007F80FF", ByteUtilities.encode(signed));

        // Mixed positive and negative values
        byte[] mixed = new byte[] { (byte) 0x12, (byte) 0x34, (byte) 0xAB, (byte) 0xCD };
        assertEquals("1234ABCD", ByteUtilities.encode(mixed));

        // Verify that the method never returns null
        assertNotNull(ByteUtilities.encode(new byte[] { 0x01 }));
    }
}
