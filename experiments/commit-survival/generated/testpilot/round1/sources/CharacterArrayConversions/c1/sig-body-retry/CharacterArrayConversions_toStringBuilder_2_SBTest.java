package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterArrayConversions#toStringBuilder(Object, Converter)}.
 */
public class CharacterArrayConversions_toStringBuilder_2_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange – a non‑empty character array and a mock Converter (not used by the method)
        Character[] chars = new Character[] { 'J', 'u', 'n', 'i', 't' };
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the array to a StringBuilder
        StringBuilder result = CharacterArrayConversions.toStringBuilder(chars, mockConverter);

        // Assert – the builder contains the concatenated characters
        assertNotNull("Resulting StringBuilder should not be null", result);
        // The method simply concatenates the characters as‑is, so the expected string is "Junit"
        assertEquals("Builder should contain the concatenated characters", "Junit", result.toString());

        // Also verify that an empty array yields an empty StringBuilder
        Character[] empty = new Character[0];
        StringBuilder emptyResult = CharacterArrayConversions.toStringBuilder(empty, mockConverter);
        assertNotNull("Resulting StringBuilder for empty array should not be null", emptyResult);
        assertEquals("Builder for empty array should be empty", "", emptyResult.toString());
    }
}
