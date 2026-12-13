package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;
import org.mockito.Mockito;

public class StringUtilities_getRandomChar_24_SBUTest {

    @Test
    public void testGetRandomChar() {
        // Mock a Random to control the value returned by nextInt(26)
        Random mockRandom = Mockito.mock(Random.class);

        // When nextInt(26) returns 0, we expect 'A' for upper case and 'a' for lower case
        Mockito.when(mockRandom.nextInt(26)).thenReturn(0);
        assertEquals("A", StringUtilities.getRandomChar(mockRandom, true));
        assertEquals("a", StringUtilities.getRandomChar(mockRandom, false));

        // When nextInt(26) returns 25, we expect 'Z' for upper case and 'z' for lower case
        Mockito.when(mockRandom.nextInt(26)).thenReturn(25);
        assertEquals("Z", StringUtilities.getRandomChar(mockRandom, true));
        assertEquals("z", StringUtilities.getRandomChar(mockRandom, false));

        // Verify that nextInt(26) was called exactly four times
        Mockito.verify(mockRandom, Mockito.times(4)).nextInt(26);
    }
}
