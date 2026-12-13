package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#getRandomString(Random, int, int)}.
 */
public class StringUtilities_getRandomString_23_SDTest {

    @Test
    public void testGetRandomString() {
        // Arrange: mock Random to produce a deterministic sequence.
        // Desired outcome: length = 5 (minLen=3, maxLen=5) and characters a,b,c,d,e
        //   length = minLen + random.nextInt(maxLen-minLen+1) => 3 + 2 = 5
        //   chars = 'a'+0, 'a'+1, 'a'+2, 'a'+3, 'a'+4 => a,b,c,d,e
        //   first char should be upper‑cased => 'A'
        Random mockRandom = Mockito.mock(Random.class);
        // first call: length selector, then five calls for characters
        Mockito.when(mockRandom.nextInt(Mockito.anyInt()))
               .thenReturn(2,   // length selector (2 -> length 5)
                           0,   // char 0 -> 'a'
                           1,   // char 1 -> 'b'
                           2,   // char 2 -> 'c'
                           3,   // char 3 -> 'd'
                           4);  // char 4 -> 'e'

        // Act
        String result = StringUtilities.getRandomString(mockRandom, 3, 5);

        // Assert: exact string, length bounds, proper case, alphabetic only
        assertEquals("Abcde", result);
        assertThat(result.length(), is(both(greaterThanOrEqualTo(3)).and(lessThanOrEqualTo(5))));
        assertThat(result.charAt(0), is(inRange('A', 'Z')));
        for (int i = 1; i < result.length(); i++) {
            assertThat(result.charAt(i), is(inRange('a', 'z')));
        }

        // Verify that Random.nextInt was called the expected number of times:
        // 1 for length + result.length() for characters
        Mockito.verify(mockRandom, Mockito.times(1)).nextInt(5 - 3 + 1); // length selector
        Mockito.verify(mockRandom, Mockito.times(result.length())).nextInt(26); // character selector
    }

    // Helper matcher for character range
    private static org.hamcrest.Matcher<Character> inRange(char low, char high) {
        return new org.hamcrest.TypeSafeMatcher<Character>() {
            @Override
            protected boolean matchesSafely(Character item) {
                return item >= low && item <= high;
            }

            @Override
            public void describeTo(org.hamcrest.Description description) {
                description.appendText("a character between '")
                           .appendText(String.valueOf(low))
                           .appendText("' and '")
                           .appendText(String.valueOf(high))
                           .appendText("'");
            }
        };
    }
}
