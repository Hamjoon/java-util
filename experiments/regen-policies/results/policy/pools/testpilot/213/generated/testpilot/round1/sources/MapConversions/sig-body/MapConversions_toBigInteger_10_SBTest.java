package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toBigInteger_10_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – create a mock Converter that knows how to turn String values into BigInteger
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("456"), Mockito.eq(BigInteger.class)))
               .thenReturn(new BigInteger("456"));
        Mockito.when(mockConverter.convert(Mockito.eq("789"), Mockito.eq(BigInteger.class)))
               .thenReturn(new BigInteger("789"));

        // 1. Direct BigInteger – should be returned unchanged, no conversion needed
        BigInteger direct = new BigInteger("10");
        BigInteger resultDirect = MapConversions.toBigInteger(direct, mockConverter);
        assertSame("When the source is already a BigInteger it should be returned as‑is", direct, resultDirect);

        // 2. String that represents a number – conversion should be delegated to the Converter
        BigInteger resultFromString = MapConversions.toBigInteger("456", mockConverter);
        assertEquals("String numeric value should be converted to BigInteger", new BigInteger("456"), resultFromString);
        // Verify that the mock was called exactly once for the string case
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq("456"), Mockito.eq(BigInteger.class));

        // 3. Map containing a known key ("value") with a numeric string – the map should be unpacked
        Map<String, Object> map = new HashMap<>();
        map.put("value", "789");
        BigInteger resultFromMap = MapConversions.toBigInteger(map, mockConverter);
        assertEquals("Map with key 'value' should be unpacked and converted", new BigInteger("789"), resultFromMap);
        // Verify that the mock was called for the extracted value
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq("789"), Mockito.eq(BigInteger.class));

        // 4. Null input – should safely return null without invoking the converter
        assertNull("Null input should result in null output", MapConversions.toBigInteger(null, mockConverter));
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
