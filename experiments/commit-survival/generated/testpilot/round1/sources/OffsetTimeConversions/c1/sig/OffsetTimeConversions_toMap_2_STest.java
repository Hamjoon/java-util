package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class OffsetTimeConversions_toMap_2_STest {

    @Test
    public void testToMap() {
        // Arrange: create a known OffsetTime instance
        ZoneOffset zoneOffset = ZoneOffset.ofHoursMinutes(2, 30); // +02:30
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789, zoneOffset);

        // A mock Converter – the implementation of OffsetTimeConversions does not
        // invoke any conversion on the supplied Converter for the fields we are testing,
        // but we provide a mock to satisfy the method contract.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, mockConverter);

        // Assert: the result should be a CompactLinkedMap containing the expected entries
        assertThat("Result map should be a CompactLinkedMap", result, instanceOf(CompactLinkedMap.class));

        assertThat(result, allOf(
                hasEntry("hour",   (Object)13),
                hasEntry("minute", (Object)45),
                hasEntry("second", (Object)30),
                hasEntry("nano",   (Object)123_456_789),
                hasEntry("offset", (Object)zoneOffset.getId())
        ));

        // Verify that the mock converter was not used (no unexpected interactions)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
