package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToByte_24_SDTest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull(Converter.convertToByte(null));

        // Byte input should be returned unchanged
        Byte original = (byte) 42;
        assertEquals(original, Converter.convertToByte(original));

        // Integer within byte range should be converted correctly
        Integer intInRange = 127;
        assertEquals(Byte.valueOf(intInRange.byteValue()), Converter.convertToByte(intInRange));

        // Integer outside byte range should be truncated to low‑order 8 bits (standard Java casting behavior)
        Integer intOutOfRange = 300; // 300 = 0x12C -> low‑order byte = 0x2C = 44
        assertEquals(Byte.valueOf((byte) (intOutOfRange.intValue())), Converter.convertToByte(intOutOfRange));

        // String containing a valid number should be parsed to a Byte
        String numericString = "85";
        assertEquals(Byte.valueOf((byte) 85), Converter.convertToByte(numericString));

        // String containing a number outside the byte range should be truncated similarly
        String outOfRangeString = "258"; // 258 -> low‑order byte = 2
        assertEquals(Byte.valueOf((byte) 258), Converter.convertToByte(outOfRangeString));
    }
}
