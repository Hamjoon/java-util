package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_getRandomString_23_SDUTest {

    @Test
    public void testGetRandomString() {
        // Mock Random to produce a deterministic sequence:
        // 1 -> length offset (range = maxLen-minLen+1 = 3) => length = 1 + minLen = 4
        // 0,1,2,3 -> character offsets for 'a','b','c','d'
        Random mockRandom = Mockito.mock(Random.class);
        Mockito.when(mockRandom.nextInt(Mockito.anyInt()))
               .thenReturn(1, 0, 1, 2, 3);

        String result = StringUtilities.getRandomString(mockRandom, 3, 5);

        // Expected string: first char uppercase 'A', rest lowercase 'b','c','d'
        assertEquals("Abcd", result);

        // Additional sanity checks (still pass for the deterministic case)
        assertTrue("Length should be within the requested bounds",
                result.length() >= 3 && result.length() <= 5);
        assertTrue("First character must be uppercase",
                Character.isUpperCase(result.charAt(0)));
        for (int i = 1; i < result.length(); i++) {
            assertTrue("Subsequent characters must be lowercase",
                    Character.isLowerCase(result.charAt(i)));
        }
        assertThat("String should contain only alphabetic characters",
                result, Matchers.matchesPattern("[A-Za-z]+"));
    }
}
