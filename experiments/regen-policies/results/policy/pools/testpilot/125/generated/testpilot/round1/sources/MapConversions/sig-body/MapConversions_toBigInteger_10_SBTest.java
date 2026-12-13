package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toBigInteger(Object, Converter)}.
 */
public class MapConversions_toBigInteger_10_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter (the implementation of toBigInteger does not use it for simple types)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Pass a BigInteger directly – should be returned unchanged
        BigInteger original = new BigInteger("123456789012345678901234567890");
        BigInteger resultFromBigInt = MapConversions.toBigInteger(original, mockConverter);
        assertEquals("When the source object is already a BigInteger it should be returned unchanged",
                     original, resultFromBigInt);

        // 2) Pass a numeric String – should be parsed into a BigInteger
        String numericString = "987654321098765432109876543210";
        BigInteger expectedFromString = new BigInteger(numericString);
        BigInteger resultFromString = MapConversions.toBigInteger(numericString, mockConverter);
        assertEquals("A numeric String should be converted to the corresponding BigInteger",
                     expectedFromString, resultFromString);
    }
}
