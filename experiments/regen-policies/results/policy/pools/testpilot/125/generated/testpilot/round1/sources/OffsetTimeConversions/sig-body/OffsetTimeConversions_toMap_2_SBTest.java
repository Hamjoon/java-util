package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class OffsetTimeConversions_toMap_2_SBTest {

    @Test
    public void testToMap() {
        // Arrange – create a sample OffsetTime and a mock Converter (the method does not use it)
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHoursMinutes(2, 30));
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, mockConverter);

        // Assert – the map should be a CompactMap with insertion order, contain exactly one entry,
        // the key should be MapConversions.TIME and the value should be the string representation of the OffsetTime
        assertNotNull("Resulting map must not be null", result);
        assertThat("Result should be a CompactMap", result, instanceOf(CompactMap.class));
        assertThat("Map should contain exactly one entry", result.entrySet(), hasSize(1));
        assertThat("Map should contain the TIME key", result, hasKey(MapConversions.TIME));
        assertThat("Value for TIME key must match OffsetTime.toString()", result.get(MapConversions.TIME), is(offsetTime.toString()));

        // Verify that the Converter mock was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
