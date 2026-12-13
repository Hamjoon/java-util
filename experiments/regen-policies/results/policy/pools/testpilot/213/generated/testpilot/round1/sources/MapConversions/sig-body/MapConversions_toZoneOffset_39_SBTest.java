package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class MapConversions_toZoneOffset_39_SBTest {

    @Test
    public void testToZoneOffset() {
        // Arrange – a mock Converter (the implementation of toZoneOffset does not use it for simple String inputs)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – various valid textual representations of a ZoneOffset
        ZoneOffset offsetPlusTwo = MapConversions.toZoneOffset("+02:00", converter);
        assertEquals(ZoneOffset.ofHours(2), offsetPlusTwo);

        ZoneOffset offsetZero = MapConversions.toZoneOffset("Z", converter);
        assertEquals(ZoneOffset.UTC, offsetZero);

        ZoneOffset offsetMinusFive = MapConversions.toZoneOffset("-05:00", converter);
        assertEquals(ZoneOffset.ofHours(-5), offsetMinusFive);

        // Act & Assert – numeric representation (seconds) – the method should also accept an Integer
        ZoneOffset offsetFromSeconds = MapConversions.toZoneOffset(3600, converter);
        assertEquals(ZoneOffset.ofHours(1), offsetFromSeconds);
    }
}
