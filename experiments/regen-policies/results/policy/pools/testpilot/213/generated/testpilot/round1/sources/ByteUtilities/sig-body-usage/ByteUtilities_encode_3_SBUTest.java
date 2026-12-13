package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_3_SBUTest {

    @Test
    public void testEncode() {
        // Typical case from the documentation
        byte[] typical = new byte[] {(byte)0x1F, (byte)0x8B, (byte)0x3C};
        assertEquals("1F8B3C", ByteUtilities.encode(typical));

        // Empty array should produce an empty string
        assertEquals("", ByteUtilities.encode(new byte[0]));

        // Full range of nibble values to ensure each hex digit is correct
        byte[] fullRange = new byte[] {
                (byte)0x00, (byte)0x0F, (byte)0x10,
                (byte)0x7F, (byte)0x80, (byte)0xFF
        };
        assertEquals("000F107F80FF", ByteUtilities.encode(fullRange));

        // Negative signed bytes (Java bytes are signed) – they should be treated as unsigned values
        byte[] negatives = new byte[] {(byte)-1, (byte)-128, (byte)-16};
        assertEquals("FF80F0", ByteUtilities.encode(negatives));
    }
}
