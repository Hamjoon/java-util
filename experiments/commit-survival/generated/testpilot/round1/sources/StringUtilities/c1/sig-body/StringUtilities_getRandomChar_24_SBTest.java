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
        // Arrange: mock Random to return a predictable sequence of values.
        Random mockRandom = Mockito.mock(Random.class);
        // The sequence: 0 -> 'A'/'a', 25 -> 'Z'/'z', 5 -> 'F'/'f'
        Mockito.when(mockRandom.nextInt(26)).thenReturn(0, 25, 5);

        // Act & Assert: upper case
        String upperZero = StringUtilities.getRandomChar(mockRandom, true);
        assertEquals("A", upperZero);
        assertThat(upperZero, Matchers.hasLength(1));
        assertThat(upperZero.charAt(0), Matchers.isIn("ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray()));

        // Act & Assert: lower case
        String lowerTwentyFive = StringUtilities.getRandomChar(mockRandom, false);
        assertEquals("z", lowerTwentyFive);
        assertThat(lowerTwentyFive, Matchers.hasLength(1));
        assertThat(lowerTwentyFive.charAt(0), Matchers.isIn("abcdefghijklmnopqrstuvwxyz".toCharArray()));

        // Act & Assert: another upper case value
        String upperFive = StringUtilities.getRandomChar(mockRandom, true);
        assertEquals("F", upperFive);
        assertThat(upperFive, Matchers.hasLength(1));
        assertThat(upperFive.charAt(0), Matchers.isIn("ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray()));
    }
}
