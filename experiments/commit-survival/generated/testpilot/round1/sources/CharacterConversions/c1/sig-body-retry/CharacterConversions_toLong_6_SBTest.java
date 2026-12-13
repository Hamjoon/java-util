package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;   // added import for Converter

public class CharacterConversions_toLong_6_SBTest {

    @Test
    public void testToLong() {
        // 1. Direct Character conversion
        Character ch = 'Z';
        long resultChar = CharacterConversions.toLong(ch, null);
        assertEquals((long) ch.charValue(), resultChar);

        // 2. Single‑character String conversion
        String s = "a";
        long resultString = CharacterConversions.toLong(s, null);
        assertEquals((long) 'a', resultString);

        // 3. Verify that a provided Converter is NOT used for simple character conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        long resultWithMock = CharacterConversions.toLong('B', mockConverter);
        assertEquals((long) 'B', resultWithMock);
        // verify that the mock was never interacted with
        Mockito.verifyNoInteractions(mockConverter);   // replaced verifyZeroInteractions

        // 4. Invalid input (empty string) should raise an IllegalArgumentException
        try {
            CharacterConversions.toLong("", null);
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }
}
