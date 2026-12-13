package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Random;
import static org.mockito.Mockito.*;

public class StringUtilities_getRandomChar_24_STest {

    @Test
    public void testGetRandomChar() {
        // Arrange – mock a Random that always returns the same index (5)
        Random mockRandom = mock(Random.class);
        // The implementation of getRandomChar is expected to call nextInt(26)
        when(mockRandom.nextInt(26)).thenReturn(5);

        // Act – lower‑case request
        char lower = StringUtilities.getRandomChar(mockRandom, false);
        // Act – upper‑case request
        char upper = StringUtilities.getRandomChar(mockRandom, true);

        // Assert – verify the mock was used as expected
        verify(mockRandom, times(2)).nextInt(26);

        // Expected characters: index 5 corresponds to 'f' and 'F'
        assertEquals('f', lower);
        assertEquals('F', upper);
    }
}
