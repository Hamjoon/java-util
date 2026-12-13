package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CharacterArrayConversions_toStringBuilder_2_SBTest {

    @Test
    public void testToStringBuilder() {
        // Normal non‑empty Character[] conversion
        Character[] chars = new Character[]{'J', 'u', 'n', 'i', 't'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(chars, null);
        assertNotNull("Resulting StringBuilder should not be null", sb);
        // The expected string should match the actual characters in the array ("Junit")
        assertEquals("StringBuilder content should match the character array", "Junit", sb.toString());
        assertThat(sb.length(), Matchers.is(5));

        // Empty Character[] conversion
        Character[] empty = new Character[0];
        StringBuilder sbEmpty = CharacterArrayConversions.toStringBuilder(empty, null);
        assertNotNull("Resulting StringBuilder for empty array should not be null", sbEmpty);
        assertEquals("StringBuilder for empty array should have length 0", 0, sbEmpty.length());

        // Invalid type should cause a ClassCastException
        try {
            CharacterArrayConversions.toStringBuilder(new int[]{1, 2, 3}, null);
            fail("Expected ClassCastException when passing a non‑Character[]");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
