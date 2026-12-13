package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toBigInteger(Object, Converter)}.
 */
public class CharacterConversions_toBigInteger_12_STest {

    @Test
    public void testToBigInteger() {
        // Create a mock Converter – the implementation of toBigInteger does not
        // depend on the Converter for the primitive/standard types we are testing,
        // but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Character representing a digit – the conversion uses the character's
        //    Unicode code point, not its numeric value. '7' has code point 55.
        BigInteger fromChar = CharacterConversions.toBigInteger('7', mockConverter);
        assertEquals("Character '7' should convert to its code point (55)",
                BigInteger.valueOf('7'), fromChar);

        // 2. String containing a large integer value
        String largeNumber = "123456789012345678901234567890";
        BigInteger fromString = CharacterConversions.toBigInteger(largeNumber, mockConverter);
        assertEquals("String numeric value should convert correctly",
                new BigInteger(largeNumber), fromString);

        // 3. Integer value
        BigInteger fromInt = CharacterConversions.toBigInteger(Integer.valueOf(42), mockConverter);
        assertEquals("Integer 42 should convert to BigInteger 42", BigInteger.valueOf(42), fromInt);

        // 4. Boolean true should become 1, false should become 0
        BigInteger fromTrue = CharacterConversions.toBigInteger(Boolean.TRUE, mockConverter);
        assertEquals("Boolean true should convert to BigInteger 1", BigInteger.ONE, fromTrue);
        BigInteger fromFalse = CharacterConversions.toBigInteger(Boolean.FALSE, mockConverter);
        assertEquals("Boolean false should convert to BigInteger 0", BigInteger.ZERO, fromFalse);

        // 5. Null input should return null
        assertNull("Null input should return null", CharacterConversions.toBigInteger(null, mockConverter));
    }
}
