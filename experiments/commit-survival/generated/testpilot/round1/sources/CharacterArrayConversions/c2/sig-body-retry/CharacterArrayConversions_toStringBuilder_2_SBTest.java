package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterArrayConversions_toStringBuilder_2_SBTest {

    @Test
    public void testToStringBuilder() {
        // Normal non‑empty array
        Character[] chars = new Character[] { 'J', 'u', 'n', 'i', 't' };
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(chars, null);
        assertNotNull("Resulting StringBuilder should not be null", sb);
        // The array spells "Junit" (lower‑case 'u'), not "JUnit"
        assertEquals("StringBuilder content should match the character array", "Junit", sb.toString());

        // Empty array – should produce an empty StringBuilder
        Character[] empty = new Character[0];
        Converter mockConverter = Mockito.mock(Converter.class);
        StringBuilder sbEmpty = CharacterArrayConversions.toStringBuilder(empty, mockConverter);
        assertNotNull("Resulting StringBuilder for empty array should not be null", sbEmpty);
        assertEquals("StringBuilder for empty array should be empty", "", sbEmpty.toString());

        // Ensure distinct instances are returned for distinct calls
        assertNotSame("Each call should return a new StringBuilder instance", sb, sbEmpty);
    }
}
