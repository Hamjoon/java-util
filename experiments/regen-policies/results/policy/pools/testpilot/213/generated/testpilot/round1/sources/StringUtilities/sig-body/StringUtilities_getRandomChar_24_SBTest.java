package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;
import org.mockito.Mockito;

public class StringUtilities_getRandomChar_24_SBTest {

    @Test
    public void testGetRandomChar() {
        // Mock a Random to produce deterministic values.
        Random mockRandom = Mockito.mock(Random.class);
        // First call returns 0 (should map to 'A' when upper = true)
        // Second call returns 25 (should map to 'z' when upper = false)
        Mockito.when(mockRandom.nextInt(26)).thenReturn(0, 25);

        // Upper case request: expect "A"
        String upperResult = StringUtilities.getRandomChar(mockRandom, true);
        assertEquals("A", upperResult);

        // Lower case request: expect "z"
        String lowerResult = StringUtilities.getRandomChar(mockRandom, false);
        assertEquals("z", lowerResult);
    }
}
