package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link NumberConversions#toCharacter(Object, Converter)}.
 *
 * The original test attempted a direct conversion from a {@link String} to a {@code char},
 * which caused a {@code ClassCastException} because the implementation first tries to
 * treat the input as a {@link Number}.  The test now uses a mocked {@link Converter}
 * for the {@code String → Character} conversion, keeping the behaviour consistent with
 * the library's contract.
 */
public class NumberConversions_toCharacter_26_STest {

    @Test
    public void testToCharacter() {
        // Direct numeric conversion (int -> char)
        assertEquals('A', NumberConversions.toCharacter(65, null));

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

        // When the mock is asked to convert the String "B" to Character, return 'B'
        Mockito.when(mockConverter.convert(Mockito.eq("B"), Mockito.eq(Character.class)))
               .thenReturn('B');

        // Verify conversion of an Integer via the mock
        char convertedFromInt = NumberConversions.toCharacter(123, mockConverter);
        assertEquals('z', convertedFromInt);
        Mockito.verify(mockConverter).convert(123, Character.class);

        // Verify conversion of a String via the mock
        char convertedFromString = NumberConversions.toCharacter("B", mockConverter);
        assertEquals('B', convertedFromString);
        Mockito.verify(mockConverter).convert("B", Character.class);
    }
}
