package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Random;

/**
 * Tests for {@link StringUtilities#getRandomString(java.util.Random, int, int)}.
 */
public class StringUtilities_getRandomString_23_STest {

    @Test
    public void testGetRandomString() {
        // deterministic seed – the same seed must always produce the same result
        Random seededRandom = new Random(12345L);
        String result = StringUtilities.getRandomString(seededRandom, 5, 10);

        // basic sanity checks
        assertNotNull("Result should never be null", result);
        assertTrue("Length should be within the requested bounds",
                result.length() >= 5 && result.length() <= 10);
        // the implementation uses alphanumeric characters (a‑z, A‑Z, 0‑9)
        assertThat("String should contain only alphanumeric characters",
                result, Matchers.matchesPattern("[A-Za-z0-9]+"));

        // verify that a fixed length request always returns that exact length
        Random anotherRandom = new Random(54321L);
        String fixedLength = StringUtilities.getRandomString(anotherRandom, 8, 8);
        assertEquals("When minLen == maxLen the returned string must have that exact length",
                8, fixedLength.length());
        assertThat("Fixed‑length string should also be alphanumeric",
                fixedLength, Matchers.matchesPattern("[A-Za-z0-9]+"));
    }
}
