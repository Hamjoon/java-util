package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class VoidConversions_toCharacter_3_STest {

    @Test
    public void testToCharacter() {
        // null source returns null (converter not needed)
        assertNull(VoidConversions.toCharacter(null, null));

        // source is already a Character – should be returned unchanged
        Character original = 'Z';
        assertEquals(original, VoidConversions.toCharacter(original, null));

        // source is a single‑character String – first char is returned
        assertEquals(Character.valueOf('A'), VoidConversions.toCharacter("A", null));

        // empty String – VoidConversions returns the null character '\0'
        assertEquals(Character.valueOf('\0'), VoidConversions.toCharacter("", null));

        // source is a Number – numeric value is cast to char (65 -> 'A')
        assertEquals(Character.valueOf('A'), VoidConversions.toCharacter(Integer.valueOf(65), null));

        // source is an unsupported type – the provided Converter should be invoked
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, Character.class)).thenReturn('X');

        assertEquals(Character.valueOf('X'), VoidConversions.toCharacter(custom, mockConverter));

        // verify that the mock converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter).convert(custom, Character.class);
    }
}
