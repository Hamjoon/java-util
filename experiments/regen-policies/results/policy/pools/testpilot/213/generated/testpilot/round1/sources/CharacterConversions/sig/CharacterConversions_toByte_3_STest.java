package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toByte(Object, Converter)}.
 */
public class CharacterConversions_toByte_3_STest {

    @Test
    public void testToByte() {
        // 1️⃣  Null source should yield the default byte value (0)
        assertEquals((byte) 0, CharacterConversions.toByte(null, null));

        // 2️⃣  Numeric source (Integer) should be converted via Number#byteValue()
        assertEquals((byte) 42, CharacterConversions.toByte(Integer.valueOf(42), null));

        // 3️⃣  Character source should be converted to its underlying Unicode code point cast to byte
        assertEquals((byte) 65, CharacterConversions.toByte(Character.valueOf('A'), null));

        // 4️⃣  String that parses as a byte should be parsed correctly
        assertEquals((byte) 7, CharacterConversions.toByte("7", null));

        // 5️⃣  Non‑convertible object should be delegated to the supplied Converter
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter returning a specific byte value for the custom object
        Mockito.when(mockConverter.convert(customObj, Byte.class)).thenReturn((byte) 99);

        byte converted = CharacterConversions.toByte(customObj, mockConverter);
        assertEquals((byte) 99, converted);
        // Verify that the converter was indeed invoked with the expected arguments
        Mockito.verify(mockConverter).convert(customObj, Byte.class);
    }
}
