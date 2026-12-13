package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Map;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Tests for {@link TimestampConversions#toMap(Object, Converter)}.
 */
public class TimestampConversions_toMap_8_SBTest {

    @Test
    public void testToMap() {
        // Arrange – a deterministic instant and a mock Converter that supplies a known ZoneId
        long epochMillis = 1_632_072_800_123L; // 2021-09-30T12:00:00.123Z
        Timestamp timestamp = new Timestamp(epochMillis);

        // Mock the Converter and its Options hierarchy
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act – invoke the method under test
        Map<String, Object> result = TimestampConversions.toMap(timestamp, converter);

        // Build the expected OffsetDateTime using the same ZoneId the mock provides
        OffsetDateTime expectedOdt = OffsetDateTime.ofInstant(timestamp.toInstant(), ZoneOffset.UTC);

        // Assert – verify each map entry matches the expected values
        assertThat(result, isA(Map.class));
        assertThat(result.size(), is(5));

        assertThat(result.get(MapConversions.DATE), equalTo(expectedOdt.toLocalDate().toString()));
        assertThat(result.get(MapConversions.TIME), equalTo(expectedOdt.toLocalTime().toString()));
        assertThat(result.get(MapConversions.ZONE), equalTo("UTC"));
        assertThat(result.get(MapConversions.EPOCH_MILLIS), equalTo(epochMillis));
        assertThat(result.get(MapConversions.NANOS), equalTo(expectedOdt.getNano()));
    }
}
