package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Random;
import java.util.Queue;
import java.util.LinkedList;
import org.mockito.stubbing.Answer;
import org.mockito.invocation.InvocationOnMock;

/**
 * Tests for {@link StringUtilities#getRandomString(Random, int, int)}.
 */
public class StringUtilities_getRandomString_23_SBUTest {

    @Test
    public void testGetRandomString() {
        // Arrange: mock Random to return a deterministic sequence.
        Random mockRandom = Mockito.mock(Random.class);

        // Desired parameters
        int minLen = 5;
        int maxLen = 10;

        // Sequence of values that mockRandom.nextInt(...) will return:
        // 1. For length: maxLen - minLen + 1 = 6 -> return 2  (=> length = 5 + 2 = 7)
        // 2‑8. For each character (7 chars total) use nextInt(26):
        //    0 -> 'A' (uppercase first char)
        //    1 -> 'b', 2 -> 'c', 3 -> 'd', 4 -> 'e', 5 -> 'f', 6 -> 'g'
        Queue<Integer> answers = new LinkedList<>();
        answers.add(2); // length offset
        answers.add(0); // first char (uppercase)
        answers.add(1); // second char (lowercase)
        answers.add(2);
        answers.add(3);
        answers.add(4);
        answers.add(5);
        answers.add(6);

        Mockito.when(mockRandom.nextInt(Mockito.anyInt())).thenAnswer(new Answer<Integer>() {
            @Override
            public Integer answer(InvocationOnMock invocation) {
                // The argument is the bound passed to nextInt; we ignore it because our queue
                // already contains appropriate values for the expected bounds.
                return answers.poll();
            }
        });

        // Act
        String result = StringUtilities.getRandomString(mockRandom, minLen, maxLen);

        // Assert
        // Expected string based on the mocked sequence: "Abcdefg"
        assertEquals("Abcdefg", result);
        // Verify length is within the requested bounds
        assertTrue("Length should be >= minLen", result.length() >= minLen);
        assertTrue("Length should be <= maxLen", result.length() <= maxLen);
        // Verify first character is uppercase and the rest are lowercase
        assertTrue("First character should be uppercase", Character.isUpperCase(result.charAt(0)));
        for (int i = 1; i < result.length(); i++) {
            assertTrue("Character at index " + i + " should be lowercase", Character.isLowerCase(result.charAt(i)));
        }

        // Verify that nextInt was called the expected number of times (1 for length + length for chars)
        Mockito.verify(mockRandom, Mockito.times(1)).nextInt(maxLen - minLen + 1);
        Mockito.verify(mockRandom, Mockito.times(result.length())).nextInt(26);
    }
}
