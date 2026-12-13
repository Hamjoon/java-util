package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toCharacter(Object, Converter)}.
 */
public class StringConversions_toCharacter_12_STest {

    @Test
    public void testToCharacter() {
        // 1. Null source should return the null‑character.
        assertEquals('\0', StringConversions.toCharacter(null, null));

        // 2. Direct Character instance.
        assertEquals('A', StringConversions.toCharacter(Character.valueOf('A'), null));

        // 3. String of length 1.
        assertEquals('z', StringConversions.toCharacter("z", null));

        // 4. String longer than one character – the first character is used.
        assertEquals('h', StringConversions.toCharacter("hello", null));

        // 5. Numeric source – the numeric value is cast to char.
        assertEquals((char) 65, StringConversions.toCharacter(Integer.valueOf(65), null));
        assertEquals((char) 0x41, StringConversions.toCharacter(Long.valueOf(0x41L), null));

        // 6. When the source cannot be handled directly, the supplied Converter is consulted.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Character.class))).thenReturn('X');

        assertEquals('X', StringConversions.toCharacter(new Object(), mockConverter));

        // Verify that the mock was actually invoked.
        Mockito.verify(mockConverter).convert(Mockito.any(), Mockito.eq(Character.class));
    }
}
