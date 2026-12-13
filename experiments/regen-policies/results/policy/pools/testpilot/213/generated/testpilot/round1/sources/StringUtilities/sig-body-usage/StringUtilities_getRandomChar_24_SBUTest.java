package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Random;

public class StringUtilities_getRandomChar_24_SBUTest {

    @Test
    public void testGetRandomChar() {
        // Mock a Random to return deterministic values for nextInt(26)
        Random mockRandom = Mockito.mock(Random.class);
        // First call: 0 -> 'A' or 'a'
        // Second call: 25 -> 'Z' or 'z'
        Mockito.when(mockRandom.nextInt(26)).thenReturn(0, 25);

        // Uppercase request should yield 'A' when nextInt returns 0
        String upperFirst = StringUtilities.getRandomChar(mockRandom, true);
        assertEquals("A", upperFirst);
        assertEquals(1, upperFirst.length());

        // Lowercase request should yield 'z' when nextInt returns 25
        String lowerSecond = StringUtilities.getRandomChar(mockRandom, false);
        assertEquals("z", lowerSecond);
        assertEquals(1, lowerSecond.length());

        // Verify that nextInt was called exactly twice with argument 26
        Mockito.verify(mockRandom, Mockito.times(2)).nextInt(26);
    }
}
