package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.ZoneOffset;
import java.util.Map;

/**
 * Tests for {@link ZoneOffsetConversions#toMap(Object, Converter)}.
 */
public class ZoneOffsetConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a ZoneOffset instance and a mock Converter (not expected to be used)
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(5, 30, 0); // +05:30
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the ZoneOffset to a Map
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, mockConverter);

        // Assert – the map contains the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertThat("Map should contain exactly two entries", result.entrySet(), Matchers.hasSize(2));
        assertThat("Map must contain the 'totalSeconds' entry",
                result, Matchers.hasEntry("totalSeconds", offset.getTotalSeconds()));
        assertThat("Map must contain the 'id' entry",
                result, Matchers.hasEntry("id", offset.getId()));

        // Verify that the supplied Converter was never invoked (ZoneOffset is a simple value object)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
