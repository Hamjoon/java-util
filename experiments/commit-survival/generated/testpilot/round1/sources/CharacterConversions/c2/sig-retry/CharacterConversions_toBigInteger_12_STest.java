package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;

import static org.junit.Assert.*;

public class CharacterConversions_toBigInteger_12_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter that will be used only for the String case
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123", BigInteger.class))
               .thenReturn(new BigInteger("123"));

        // Act & Assert – Character digit conversion (code‑point value of the char)
        BigInteger fromChar = CharacterConversions.toBigInteger('5', mockConverter);
        // The implementation returns the char's Unicode code point (53 for '5')
        assertEquals("Character '5' should become BigInteger 53 (its code point)",
                     BigInteger.valueOf('5'), fromChar);

        // Act & Assert – Character non‑digit conversion (code‑point value of the char)
        BigInteger fromCharAlpha = CharacterConversions.toBigInteger('A', mockConverter);
        // The implementation returns the char's Unicode code point (65 for 'A')
        assertEquals("Character 'A' should become BigInteger 65 (its code point)",
                     BigInteger.valueOf('A'), fromCharAlpha);

        // Act & Assert – Number conversion (direct conversion without delegating to the Converter)
        BigInteger fromInt = CharacterConversions.toBigInteger(Integer.valueOf(42), mockConverter);
        assertEquals("Integer 42 should become BigInteger 42", BigInteger.valueOf(42), fromInt);

        BigInteger fromLong = CharacterConversions.toBigInteger(Long.valueOf(99L), mockConverter);
        assertEquals("Long 99 should become BigInteger 99", BigInteger.valueOf(99), fromLong);

        // Act & Assert – String conversion (delegates to the supplied Converter)
        BigInteger fromString = CharacterConversions.toBigInteger("123", mockConverter);
        assertEquals("String \"123\" should become BigInteger 123 via the Converter",
                     new BigInteger("123"), fromString);
        // Verify that the mock Converter was actually invoked for the String case
        Mockito.verify(mockConverter).convert("123", BigInteger.class);

        // Act & Assert – Null handling (should return null, not throw)
        assertNull("Null input should result in null output",
                   CharacterConversions.toBigInteger(null, mockConverter));
    }
}
