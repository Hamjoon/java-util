package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Options;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Map;

/**
 * Tests for {@link DateConversions#toMap(Object, Converter)}.
 */
public class DateConversions_toMap_18_SBTest {

    @Test
    public void testToMap() {
        // Arrange – a fixed instant and a mock Converter that returns a known ZoneId
        long epochMillis = 1_640_995_200_000L; // 2022-01-01T00:00:00Z
        Date date = new Date(epochMillis);

        // Mock Options to return the desired ZoneId
        Options mockOptions = Mockito.mock(Options.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Mock Converter to return the mocked Options
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – invoke the method under test
        Map<String, Object> result = DateConversions.toMap(date, mockConverter);

        // Assert – verify map contents
        assertNotNull("Result map must not be null", result);
        assertEquals("Result map must contain exactly 4 entries", 4, result.size());

        ZonedDateTime expectedZdt = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.of("UTC"));
        String expectedDate = expectedZdt.toLocalDate().toString();
        String expectedTime = expectedZdt.toLocalTime().toString();
        String expectedZone = "UTC";
        Long expectedEpoch = epochMillis;

        assertThat(result, Matchers.hasEntry(MapConversions.DATE, expectedDate));
        assertThat(result, Matchers.hasEntry(MapConversions.TIME, expectedTime));
        assertThat(result, Matchers.hasEntry(MapConversions.ZONE, expectedZone));
        assertThat(result, Matchers.hasEntry(MapConversions.EPOCH_MILLIS, expectedEpoch));
    }
}
