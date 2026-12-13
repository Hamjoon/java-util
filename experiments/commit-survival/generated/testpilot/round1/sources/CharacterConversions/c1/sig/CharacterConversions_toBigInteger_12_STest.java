package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class CharacterConversions_toBigInteger_12_STest {

    @Test
    public void testToBigInteger() {
        // 1. Direct conversion from a Character representing a digit
        Object charInput = '7';
        BigInteger fromChar = CharacterConversions.toBigInteger(charInput, null);
        assertEquals(BigInteger.valueOf(7), fromChar);

        // 2. Direct conversion from a numeric String
        Object stringInput = "456";
        BigInteger fromString = CharacterConversions.toBigInteger(stringInput, null);
        assertEquals(new BigInteger("456"), fromString);

        // 3. Direct conversion from a Number (Integer)
        Object intInput = Integer.valueOf(12);
        BigInteger fromInt = CharacterConversions.toBigInteger(intInput, null);
        assertEquals(BigInteger.valueOf(12), fromInt);

        // 4. Conversion delegated to a Converter for an unsupported type
        class Dummy {}
        Dummy dummy = new Dummy();

        // Mock a Converter that knows how to turn Dummy into a BigInteger
        @SuppressWarnings("unchecked")
        Converter<BigInteger> mockConverter = (Converter<BigInteger>) Mockito.mock(Converter.class);
        when(mockConverter.convert(eq(dummy), eq(BigInteger.class))).thenReturn(BigInteger.valueOf(999));

        BigInteger fromDummy = CharacterConversions.toBigInteger(dummy, mockConverter);
        assertEquals(BigInteger.valueOf(999), fromDummy);

        // Verify that the mock was actually invoked
        verify(mockConverter, times(1)).convert(eq(dummy), eq(BigInteger.class));
    }
}
