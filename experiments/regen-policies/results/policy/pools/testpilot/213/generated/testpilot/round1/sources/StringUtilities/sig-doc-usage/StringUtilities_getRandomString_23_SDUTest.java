package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#getRandomString(java.util.Random, int, int)}.
 */
public class StringUtilities_getRandomString_23_SDUTest {

    @Test
    public void testGetRandomString() {
        // Arrange – a mock Random that will produce a deterministic sequence:
        // 1st call: length selector (maxLen-minLen+1 = 1) -> 0  => length = 3
        // 2nd call: first char (uppercase) -> 0  => 'A'
        // 3rd call: second char (lowercase) -> 1 => 'b'
        // 4th call: third char (lowercase) -> 2 => 'c'
        Random mockRandom = Mockito.mock(Random.class);
        Mockito.when(mockRandom.nextInt(Mockito.anyInt()))
               .thenReturn(0, 0, 1, 2);   // sequence of returns for successive calls

        // Act
        String result = StringUtilities.getRandomString(mockRandom, 3, 3);

        // Assert – exact string expected from the stubbed random values
        assertEquals("Abc", result);

        // Additional generic checks (still using the same deterministic result)
        assertThat(result.length(), is(3));
        assertTrue("First character must be uppercase", Character.isUpperCase(result.charAt(0)));
        assertTrue("Subsequent characters must be lowercase",
                result.substring(1).chars().allMatch(ch -> Character.isLowerCase(ch)));
        assertTrue("All characters must be alphabetic", result.chars().allMatch(Character::isLetter));
    }
}
