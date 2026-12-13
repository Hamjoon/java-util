package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class ZoneIdConversions_toZoneOffset_3_STest {

    @Test
    public void testToZoneOffset() {
        // Arrange – a mock Converter that can turn a String into a ZoneOffset
        Converter converter = mock(Converter.class);
        when(converter.convert(anyString(), eq(ZoneOffset.class)))
                .thenAnswer(invocation -> {
                    String value = invocation.getArgument(0, String.class);
                    return ZoneOffset.of(value);
                });

        // 1. Direct String conversion
        ZoneOffset fromString = ZoneIdConversions.toZoneOffset("+02:00", converter);
        assertEquals(ZoneOffset.ofHoursMinutes(2, 0), fromString);

        // 2. Conversion from a ZoneId (UTC should map to ZoneOffset.UTC)
        ZoneOffset fromZoneId = ZoneIdConversions.toZoneOffset(ZoneId.of("UTC"), converter);
        assertEquals(ZoneOffset.UTC, fromZoneId);

        // 3. Conversion from a map that contains an "offset" entry
        CompactMap map = new CompactMap();
        map.put("offset", "+05:30");
        ZoneOffset fromMap = ZoneIdConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.ofHoursMinutes(5, 30), fromMap);

        // 4. Null input should yield null
        assertNull(ZoneIdConversions.toZoneOffset(null, converter));
    }
}
