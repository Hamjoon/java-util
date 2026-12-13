package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toZoneOffset_39_SBTest {

    @Test
    public void testToZoneOffset_FromStringValues() {
        // Arrange – a mock Converter (the implementation of toZoneOffset does not use it for simple Map inputs)
        Converter converter = Mockito.mock(Converter.class);

        // Act – supply a Map that contains the textual representation under the key "offset"
        Map<String, Object> plusTwoMap = new HashMap<>();
        plusTwoMap.put("offset", "+02:00");
        ZoneOffset offsetPlusTwo = MapConversions.toZoneOffset(plusTwoMap, converter);
        assertEquals(ZoneOffset.ofHours(2), offsetPlusTwo);

        Map<String, Object> zeroMap = new HashMap<>();
        zeroMap.put("offset", "Z");
        ZoneOffset offsetZero = MapConversions.toZoneOffset(zeroMap, converter);
        assertEquals(ZoneOffset.UTC, offsetZero);

        Map<String, Object> minusFiveMap = new HashMap<>();
        minusFiveMap.put("offset", "-05:00");
        ZoneOffset offsetMinusFive = MapConversions.toZoneOffset(minusFiveMap, converter);
        assertEquals(ZoneOffset.ofHours(-5), offsetMinusFive);
    }

    @Test
    public void testToZoneOffset_FromNumericSeconds() {
        // Arrange – a mock Converter
        Converter converter = Mockito.mock(Converter.class);

        // Act – supply a Map that contains the total seconds offset under the key "totalSeconds"
        Map<String, Object> secondsMap = new HashMap<>();
        secondsMap.put("totalSeconds", 3600); // +01:00
        ZoneOffset offsetFromSeconds = MapConversions.toZoneOffset(secondsMap, converter);
        assertEquals(ZoneOffset.ofHours(1), offsetFromSeconds);
    }
}
