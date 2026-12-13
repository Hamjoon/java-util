package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toShort(Object, Converter)}.
 */
public class CharacterConversions_toShort_4_SBTest {

    @Test
    public void testToShort() {
        // Arrange: a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Case 1: simple ASCII character 'A' (value 65)
        Character chA = 'A';
        short resultA = CharacterConversions.toShort(chA, mockConverter);
        assertEquals("Conversion of 'A' should yield 65", (short) 65, resultA);

        // Case 2: character with a value that exceeds the positive range of short
        // char value 40000 -> short should wrap to a negative value (-25536)
        char highChar = (char) 40000;
        short resultHigh = CharacterConversions.toShort(highChar, mockConverter);
        short expectedHigh = (short) 40000; // Java's casting rules
        assertEquals("Conversion of char 40000 should wrap to signed short", expectedHigh, resultHigh);
    }
}
