package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterArrayConversions_toStringBuilder_2_SBTest {

    @Test
    public void testToStringBuilder() {
        // Normal non‑empty array
        Character[] chars = new Character[] { 'a', 'b', 'c' };
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(chars, null);
        assertNotNull("Resulting StringBuilder should not be null", sb);
        assertEquals("abc", sb.toString());

        // Empty array should produce an empty StringBuilder
        Character[] empty = new Character[0];
        StringBuilder sbEmpty = CharacterArrayConversions.toStringBuilder(empty, null);
        assertNotNull("Empty StringBuilder should not be null", sbEmpty);
        assertEquals(0, sbEmpty.length());

        // Verify that the Converter argument is ignored (no interaction)
        Converter mockConverter = Mockito.mock(Converter.class);
        StringBuilder sbWithMock = CharacterArrayConversions.toStringBuilder(chars, mockConverter);
        assertEquals("abc", sbWithMock.toString());
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
