package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toCharacter_26_STest {

    @Test
    public void testToCharacter() {
        // Direct numeric conversion (int -> char)
        assertEquals('A', NumberConversions.toCharacter(65, null));

        // Direct string conversion (first character of the string)
        assertEquals('B', NumberConversions.toCharacter("B", null));

        // Direct character conversion (already a Character)
        assertEquals('C', NumberConversions.toCharacter('C', null));

        // Null input should return the null character (as defined by the library)
        assertEquals('\0', NumberConversions.toCharacter(null, null));

        // Unsupported type should result in IllegalArgumentException
        try {
            NumberConversions.toCharacter(new Object(), null);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Conversion using a custom Converter (mocked)
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the mock is asked to convert the Integer 123 to Character, return 'z'
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(Character.class)))
               .thenReturn('z');

        char converted = NumberConversions.toCharacter(123, mockConverter);
        assertEquals('z', converted);
        // Verify that the mock converter was actually invoked
        Mockito.verify(mockConverter).convert(123, Character.class);
    }
}
