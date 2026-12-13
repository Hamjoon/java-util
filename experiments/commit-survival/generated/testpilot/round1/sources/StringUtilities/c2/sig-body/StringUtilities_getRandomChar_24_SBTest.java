package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Random;

public class StringUtilities_getRandomChar_24_SBTest {

    @Test
    public void testGetRandomChar() {
        // Create a mock Random to control the output of nextInt(26)
        Random mockRandom = Mockito.mock(Random.class);

        // Case 1: upper = true, nextInt returns 0 -> should produce "A"
        Mockito.when(mockRandom.nextInt(26)).thenReturn(0);
        String upperResult = StringUtilities.getRandomChar(mockRandom, true);
        assertNotNull("Result should not be null", upperResult);
        assertEquals("When upper is true and random returns 0, result should be \"A\"", "A", upperResult);
        // Verify that nextInt was called with the correct bound
        Mockito.verify(mockRandom, Mockito.times(1)).nextInt(26);

        // Reset the mock's interaction count for the next case
        Mockito.reset(mockRandom);

        // Case 2: upper = false, nextInt returns 25 -> should produce "z"
        Mockito.when(mockRandom.nextInt(26)).thenReturn(25);
        String lowerResult = StringUtilities.getRandomChar(mockRandom, false);
        assertNotNull("Result should not be null", lowerResult);
        assertEquals("When upper is false and random returns 25, result should be \"z\"", "z", lowerResult);
        // Verify that nextInt was called with the correct bound again
        Mockito.verify(mockRandom, Mockito.times(1)).nextInt(26);
    }
}
