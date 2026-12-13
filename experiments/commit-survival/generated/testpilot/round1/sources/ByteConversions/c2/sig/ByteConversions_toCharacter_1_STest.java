package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ByteConversions_toCharacter_1_STest {

    @Test
    public void testToCharacter() {
        // Direct Character instance – should be returned unchanged
        assertEquals(Character.valueOf('A'), ByteConversions.toCharacter(Character.valueOf('A'), null));

        // Numeric conversion – byte value 66 corresponds to 'B'
        assertEquals(Character.valueOf('B'), ByteConversions.toCharacter(Byte.valueOf((byte) 66), null));

        // Single‑character String – should be converted to that character
        assertEquals(Character.valueOf('C'), ByteConversions.toCharacter("C", null));

        // Null source – should return null
        assertNull(ByteConversions.toCharacter(null, null));

        // String longer than one character – should throw IllegalArgumentException
        try {
            ByteConversions.toCharacter("TooLong", null);
            fail("Expected IllegalArgumentException for a String longer than one character");
        } catch (IllegalArgumentException ignored) {
            // expected path
        }

        // Delegation to a provided Converter for an unsupported type
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObject, Character.class)).thenReturn('Z');

        assertEquals(Character.valueOf('Z'), ByteConversions.toCharacter(customObject, mockConverter));
        Mockito.verify(mockConverter).convert(customObject, Character.class);
    }
}
