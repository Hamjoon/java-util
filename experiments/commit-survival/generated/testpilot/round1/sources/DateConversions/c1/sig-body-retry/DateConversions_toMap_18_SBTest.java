package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class DateConversions_toMap_18_SBTest {

    @Test
    public void testToMap() {
        // Arrange – a known instant and a mock Converter that supplies a known ZoneId
        Instant instant = Instant.parse("2023-01-02T03:04:05.123Z");
        Date date = Date.from(instant);
        ZoneId zoneId = ZoneId.of("America/New_York");

        // Mock the Converter and its Options hierarchy
        Converter converter = mock(Converter.class);
        Converter.Options options = mock(Converter.Options.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(zoneId);

        // Act – invoke the method under test
        Map<String, Object> result = DateConversions.toMap(date, converter);

        // Build the expected ZonedDateTime using the same zone the mock supplies
        ZonedDateTime expectedZdt = instant.atZone(zoneId);

        // Assert – the map contains the four expected entries with correct values
        assertTrue("Result should be a Map", result instanceof Map);
        assertEquals(4, result.size());

        assertThat(result.get(MapConversions.DATE), equalTo(expectedZdt.toLocalDate().toString()));
        assertThat(result.get(MapConversions.TIME), equalTo(expectedZdt.toLocalTime().toString()));
        assertThat(result.get(MapConversions.ZONE), equalTo(zoneId.toString()));
        assertThat(result.get(MapConversions.EPOCH_MILLIS), equalTo(date.getTime()));
    }
}
