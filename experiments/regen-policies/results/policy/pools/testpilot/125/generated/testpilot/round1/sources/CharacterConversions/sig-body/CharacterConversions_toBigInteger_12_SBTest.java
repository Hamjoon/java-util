package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toBigInteger_12_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal Character conversion
        Character chA = 'A'; // Unicode value 65
        BigInteger resultA = CharacterConversions.toBigInteger(chA, mockConverter);
        assertEquals(BigInteger.valueOf(65L), resultA);

        // Act & Assert – numeric character conversion
        Character ch5 = '5'; // Unicode value 53
        BigInteger result5 = CharacterConversions.toBigInteger(ch5, mockConverter);
        assertEquals(BigInteger.valueOf(53L), result5);

        // Act & Assert – primitive char (auto‑boxed) conversion
        BigInteger resultPrimitive = CharacterConversions.toBigInteger('Z', mockConverter);
        assertEquals(BigInteger.valueOf('Z'), resultPrimitive);

        // Act & Assert – non‑character input should throw ClassCastException
        try {
            CharacterConversions.toBigInteger("not a char", mockConverter);
            fail("Expected ClassCastException when passing a non‑Character object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
