package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ZonedDateTimeConversions_toMap_16_STest {

    @Test
    public void testToMap() {
        // Arrange – a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 15,               // year, month, day
                10, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneId.of("America/New_York")); // zone with DST offset -04:00 on this date

        // A mock Converter – the conversion logic does not depend on it for the fields we test
        @SuppressWarnings("unchecked")
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act – invoke the static toMap method
        Map<String, Object> result = ZonedDateTimeConversions.toMap(zdt, mockConverter);

        // Assert – the result is a CompactLinkedMap with the expected entries
        assertThat(result, instanceOf(CompactLinkedMap.class));

        // Basic temporal fields
        assertThat(result, hasEntry("year",   (Object)2023));
        assertThat(result, hasEntry("month",  (Object)5));
        assertThat(result, hasEntry("day",    (Object)15));
        assertThat(result, hasEntry("hour",   (Object)10));
        assertThat(result, hasEntry("minute", (Object)30));
        assertThat(result, hasEntry("second", (Object)45));
        assertThat(result, hasEntry("nano",   (Object)123_456_789));

        // Zone‑related fields – offset is formatted as “-04:00” for this instant
        assertThat(result, hasEntry("offset", (Object)"-04:00"));
        assertThat(result, hasEntry("zone",   (Object)"America/New_York"));

        // The map should contain exactly the nine expected keys
        assertThat(result.keySet(), containsInAnyOrder(
                "year", "month", "day", "hour", "minute", "second", "nano", "offset", "zone"));
    }
}
