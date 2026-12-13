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
        // -----------------------------------------------------------------
        // 1. Direct BigInteger inside a map – should be returned unchanged,
        //    i.e. the converter must NOT be invoked.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger direct = new BigInteger("10");
        Map<String, Object> mapDirect = new HashMap<>();
        mapDirect.put("value", direct);

        BigInteger resultDirect = MapConversions.toBigInteger(mapDirect, mockConverter);
        assertSame("When the map contains a BigInteger it should be returned as‑is", direct, resultDirect);
        // No conversion should have happened
        Mockito.verifyNoInteractions(mockConverter);
        Mockito.reset(mockConverter);

        // -----------------------------------------------------------------
        // 2. String that represents a number – conversion should be delegated
        //    to the Converter.
        // -----------------------------------------------------------------
        Mockito.when(mockConverter.convert(Mockito.eq("456"), Mockito.eq(BigInteger.class)))
               .thenReturn(new BigInteger("456"));

        BigInteger resultFromString = MapConversions.toBigInteger("456", mockConverter);
        assertEquals("String numeric value should be converted to BigInteger",
                     new BigInteger("456"), resultFromString);
        // Verify that the mock was called exactly once for the string case
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq("456"), Mockito.eq(BigInteger.class));
        Mockito.reset(mockConverter);

        // -----------------------------------------------------------------
        // 3. Map containing a known key ("value") with a numeric string – the map
        //    should be unpacked and the value converted.
        // -----------------------------------------------------------------
        Mockito.when(mockConverter.convert(Mockito.eq("789"), Mockito.eq(BigInteger.class)))
               .thenReturn(new BigInteger("789"));

        Map<String, Object> map = new HashMap<>();
        map.put("value", "789");
        BigInteger resultFromMap = MapConversions.toBigInteger(map, mockConverter);
        assertEquals("Map with key 'value' should be unpacked and converted",
                     new BigInteger("789"), resultFromMap);
        // Verify that the mock was called for the extracted value
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq("789"), Mockito.eq(BigInteger.class));
        Mockito.reset(mockConverter);

        // -----------------------------------------------------------------
        // 4. Null input – should safely return null without invoking the converter
        // -----------------------------------------------------------------
        assertNull("Null input should result in null output",
                   MapConversions.toBigInteger(null, mockConverter));
        Mockito.verifyNoInteractions(mockConverter);
    }
}
