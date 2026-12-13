package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;
import java.math.BigInteger;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringConversions_toBigInteger_13_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input should be treated as empty and return ZERO
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger(null, mockConverter));

        // Act & Assert – empty string should return ZERO
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", mockConverter));

        // Act & Assert – a plain integer string should be parsed correctly
        assertEquals(new BigInteger("12345"), StringConversions.toBigInteger("12345", mockConverter));

        // Act & Assert – a decimal string should be truncated to its integer part
        assertEquals(new BigInteger("12345"), StringConversions.toBigInteger("12345.678", mockConverter));

        // Act & Assert – a non‑numeric string must cause an IllegalArgumentException
        try {
            StringConversions.toBigInteger("abc", mockConverter);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                       Matchers.containsString("Value 'abc' not parseable as a BigInteger value."));
        }
    }
}
