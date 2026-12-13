package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StringUtilities_getRandomString_23_SDTest {

    @Test
    public void testGetRandomString() {
        // Arrange: mock Random to produce a deterministic sequence.
        // 1st call -> length offset (0)  => length = minLen + 0 = 2
        // 2nd call -> first character offset (0) => 'a' -> 'A'
        // 3rd call -> second character offset (1) => 'b'
        Random mockRandom = mock(Random.class);
        when(mockRandom.nextInt(anyInt())).thenReturn(0, 0, 1);

        int minLen = 2;
        int maxLen = 3; // maxLen - minLen + 1 == 2, so first nextInt call is with bound 2

        // Act
        String result = StringUtilities.getRandomString(mockRandom, minLen, maxLen);

        // Assert: verify the string matches the expected deterministic output.
        assertEquals("Ab", result);
        // Additional sanity checks (they also pass for the expected value)
        assertTrue("Length should be within bounds", result.length() >= minLen && result.length() <= maxLen);
        assertTrue("First character must be uppercase", Character.isUpperCase(result.charAt(0)));
        for (int i = 1; i < result.length(); i++) {
            assertTrue("Subsequent characters must be lowercase", Character.isLowerCase(result.charAt(i)));
        }
        // Verify that Random.nextInt was called the expected number of times:
        // 1 time for length, then once per character.
        verify(mockRandom, times(1)).nextInt(maxLen - minLen + 1); // length decision
        verify(mockRandom, times(result.length())).nextInt(26);    // character decisions
        verifyNoMoreInteractions(mockRandom);
    }
}
