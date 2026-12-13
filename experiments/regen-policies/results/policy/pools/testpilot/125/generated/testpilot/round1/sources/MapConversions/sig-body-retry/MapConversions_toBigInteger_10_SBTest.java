package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toBigInteger(Object, Converter)}.
 *
 * The {@code MapConversions.toBigInteger} method expects its first argument to be a {@link Map}
 * that contains a key named {@code "value"} whose associated value can be converted to a
 * {@link BigInteger}.  The original test passed a {@link BigInteger} directly, which caused a
 * {@code ClassCastException} because the implementation casts the source object to {@code Map}.
 *
 * This fixed test supplies the required map structure for both a {@code BigInteger} source and
 * a numeric {@code String} source.
 */
public class MapConversions_toBigInteger_10_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter (the implementation of toBigInteger does not use it for simple types)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Pass a Map that holds a BigInteger directly – should be returned unchanged
        BigInteger original = new BigInteger("123456789012345678901234567890");
        Map<String, Object> mapWithBigInt = new HashMap<>();
        mapWithBigInt.put("value", original);
        BigInteger resultFromBigInt = MapConversions.toBigInteger(mapWithBigInt, mockConverter);
        assertEquals("When the source map contains a BigInteger it should be returned unchanged",
                     original, resultFromBigInt);

        // 2) Pass a Map that holds a numeric String – should be parsed into a BigInteger
        String numericString = "987654321098765432109876543210";
        BigInteger expectedFromString = new BigInteger(numericString);
        Map<String, Object> mapWithString = new HashMap<>();
        mapWithString.put("value", numericString);
        BigInteger resultFromString = MapConversions.toBigInteger(mapWithString, mockConverter);
        assertEquals("A numeric String inside the map should be converted to the corresponding BigInteger",
                     expectedFromString, resultFromString);
    }
}
