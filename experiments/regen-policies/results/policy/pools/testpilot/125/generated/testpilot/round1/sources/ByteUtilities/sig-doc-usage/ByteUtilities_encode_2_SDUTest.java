package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_2_SDUTest {

    @Test
    public void testEncode() {
        // Standard conversion – each byte becomes two upper‑case hex characters
        byte[] standard = new byte[] {(byte)0x1F, (byte)0x8B, (byte)0x3C};
        assertEquals("1F8B3C", ByteUtilities.encode(standard));

        // Empty array should yield an empty string, not null or an exception
        assertEquals("", ByteUtilities.encode(new byte[0]));

        // Leading zero bytes must be represented as "00"
        byte[] leadingZeros = new byte[] {0x00, 0x0A, (byte)0xFF};
        assertEquals("000AFF", ByteUtilities.encode(leadingZeros));

        // Negative byte values are treated as unsigned (e.g., -128 == 0x80, -1 == 0xFF)
        byte[] negatives = new byte[] {(byte)-128, (byte)-1};
        assertEquals("80FF", ByteUtilities.encode(negatives));
    }
}
