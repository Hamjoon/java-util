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
        // 1. Direct conversion from a Character – should use the char's numeric value.
        Character ch = 'A'; // ASCII 65
        byte resultFromChar = CharacterConversions.toByte(ch, null);
        assertEquals("Character 'A' should convert to 65", (byte)65, resultFromChar);

        // 2. Conversion from a Number (Integer) – should use the number's byte value.
        Integer intVal = 12;
        byte resultFromInt = CharacterConversions.toByte(intVal, null);
        assertEquals("Integer 12 should convert to 12", (byte)12, resultFromInt);

        // 3. Conversion from a String that represents a number.
        String strVal = "127";
        byte resultFromString = CharacterConversions.toByte(strVal, null);
        assertEquals("String \"127\" should convert to 127", (byte)127, resultFromString);

        // 4. When the source object is not directly convertible, the supplied Converter
        //    should be invoked. We verify that the mock is called and its return value is used.
        class Dummy {}
        Dummy dummy = new Dummy();

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // Configure the mock: when asked to convert the dummy to a Byte, return (byte)9.
        Mockito.when(mockConverter.convert(Mockito.eq(dummy), Mockito.eq(Byte.class)))
               .thenReturn((byte)9);

        byte resultFromDummy = CharacterConversions.toByte(dummy, mockConverter);
        assertEquals("Mock converter should supply the byte value 9", (byte)9, resultFromDummy);
        // Verify that the converter was indeed called once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(dummy), Mockito.eq(Byte.class));
    }
}
