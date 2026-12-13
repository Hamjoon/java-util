package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#getRandomString(Random, int, int)}.
 */
public class StringUtilities_getRandomString_23_SDTest {

    @Test
    public void testGetRandomString() {
        // Arrange: a mock Random that will produce a deterministic string.
        Random mockRandom = Mockito.mock(Random.class);

        // The length is forced to be exactly 5 (minLen == maxLen == 5).
        // getRandomString will call random.nextInt(maxLen - minLen + 1) -> nextInt(1)
        Mockito.when(mockRandom.nextInt(1)).thenReturn(0); // length offset = 0, so length = 5

        // For each character it will call random.nextInt(26).  We return 0,1,2,3,4 in order.
        // This yields the letters a,b,c,d,e which are then turned into "Abcde".
        Mockito.when(mockRandom.nextInt(26)).thenReturn(0, 1, 2, 3, 4);

        // Act
        String result = StringUtilities.getRandomString(mockRandom, 5, 5);

        // Assert
        assertEquals("Abcde", result);
        // Additional sanity checks
        assertTrue("First character must be uppercase", Character.isUpperCase(result.charAt(0)));
        for (int i = 1; i < result.length(); i++) {
            assertTrue("Subsequent characters must be lowercase", Character.isLowerCase(result.charAt(i)));
        }
        assertEquals(5, result.length());
    }
}
