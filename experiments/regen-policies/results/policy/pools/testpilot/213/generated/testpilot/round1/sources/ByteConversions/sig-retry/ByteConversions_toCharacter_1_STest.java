package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ByteConversions_toCharacter_1_STest {

    @Test
    public void testToCharacter() {
        // Direct numeric conversion (byte -> char)
        assertEquals(Character.valueOf('A'), ByteConversions.toCharacter((byte) 65, null));

        // Direct string conversion (single‑character string -> char)
        assertEquals(Character.valueOf('z'), ByteConversions.toCharacter("z", null));

        // Direct character conversion (char -> Character)
        assertEquals(Character.valueOf('Q'), ByteConversions.toCharacter('Q', null));

        // Null source should yield null result
        assertNull(ByteConversions.toCharacter(null, null));

        // When the source type is not natively supported, the supplied Converter should be invoked
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();
        Mockito.when(mockConverter.convert(customObject, Character.class)).thenReturn('C');

        assertEquals(Character.valueOf('C'), ByteConversions.toCharacter(customObject, mockConverter));
        Mockito.verify(mockConverter).convert(customObject, Character.class);
    }
}
