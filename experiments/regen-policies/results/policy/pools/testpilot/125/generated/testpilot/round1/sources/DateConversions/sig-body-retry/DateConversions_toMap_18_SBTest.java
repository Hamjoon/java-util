package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class DateConversions_toMap_18_SBTest {

    @Test
    public void testToMap() {
        // Arrange – a known instant and a specific zone
        long epochMillis = 1_672_345_678_901L; // arbitrary epoch millis
        Date date = new Date(epochMillis);
        ZoneId zoneId = ZoneId.of("America/New_York");

        // Create a real Options instance and set the desired ZoneId
        Options options = new Options();
        options.setZoneId(zoneId);

        // Mock a Converter that returns the Options instance above
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act – invoke the method under test
        Map<String, Object> result = DateConversions.toMap(date, converter);

        // Assert – map contains the expected keys and values
        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly 4 entries", 4, result.size());

        // Build the expected ZonedDateTime for comparison
        ZonedDateTime expectedZdt = ZonedDateTime.ofInstant(date.toInstant(), zoneId);
        String expectedDate = expectedZdt.toLocalDate().toString();
        String expectedTime = expectedZdt.toLocalTime().toString();

        assertEquals("DATE entry mismatch", expectedDate, result.get(MapConversions.DATE));
        assertEquals("TIME entry mismatch", expectedTime, result.get(MapConversions.TIME));
        assertEquals("ZONE entry mismatch", zoneId.toString(), result.get(MapConversions.ZONE));
        assertEquals("EPOCH_MILLIS entry mismatch", epochMillis, result.get(MapConversions.EPOCH_MILLIS));
    }
}
