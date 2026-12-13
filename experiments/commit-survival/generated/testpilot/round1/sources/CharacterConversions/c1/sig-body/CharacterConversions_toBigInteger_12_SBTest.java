package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.mockito.Mockito;

public class CharacterConversions_toBigInteger_12_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Character inputChar = 'Z'; // Unicode value 90

        // Act
        BigInteger result = CharacterConversions.toBigInteger(inputChar, mockConverter);

        // Assert – correct conversion
        assertEquals(BigInteger.valueOf((int) inputChar), result);

        // Assert – illegal argument (non‑character) should throw ClassCastException
        try {
            CharacterConversions.toBigInteger("A", mockConverter);
            fail("Expected ClassCastException when passing a non‑Character object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
