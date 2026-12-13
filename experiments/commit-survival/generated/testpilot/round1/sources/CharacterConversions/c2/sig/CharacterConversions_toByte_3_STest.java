package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toByte(Object, Converter)}.
 */
public class CharacterConversions_toByte_3_STest {

    @Test
    public void testToByte() {
        // 1. Direct conversion from a Character – should return the character's numeric value as a byte.
        byte fromChar = CharacterConversions.toByte('A', null);
        assertEquals((byte) 65, fromChar);

        // 2. Conversion from a numeric String – should parse the string and return the byte value.
        byte fromString = CharacterConversions.toByte("123", null);
        assertEquals((byte) 123, fromString);

        // 3. Conversion from a Number (Integer) – should cast to byte, including overflow handling.
        byte fromInteger = CharacterConversions.toByte(Integer.valueOf(200), null);
        assertEquals((byte) 200, fromInteger); // 200 as a signed byte is -56, which is (byte)200

        // 4. When the source object is null (or an unsupported type), the supplied Converter should be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter returning a specific byte value.
        Mockito.when(mockConverter.convert(Mockito.isNull(), Mockito.eq(Byte.class))).thenReturn((byte) 42);
        byte fromConverter = CharacterConversions.toByte(null, mockConverter);
        assertEquals((byte) 42, fromConverter);
        // Verify that the converter was indeed called with the expected arguments.
        Mockito.verify(mockConverter).convert(null, Byte.class);
    }
}
