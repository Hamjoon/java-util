package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class CharacterConversions_toByte_3_STest {

    @Test
    public void testToByte() {
        // 1. Direct conversion of a Character – should return the numeric value of the char as a byte
        char ch = 'A'; // ASCII 65
        byte resultFromChar = CharacterConversions.toByte(ch, null);
        assertEquals((byte)65, resultFromChar);
        assertThat(resultFromChar, is((byte)65));

        // 2. Conversion of a String via a supplied Converter – the Converter should be invoked
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "7";
        // Configure the mock to return the expected Byte when asked to convert the String
        Mockito.when(mockConverter.convert(numericString, Byte.class)).thenReturn((byte)7);

        byte resultFromString = CharacterConversions.toByte(numericString, mockConverter);
        assertEquals((byte)7, resultFromString);
        assertThat(resultFromString, is((byte)7));

        // Verify that the mock Converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(numericString, Byte.class);
    }
}
