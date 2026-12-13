package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Map;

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
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the static toMap method
        Map<String, Object> result = ZonedDateTimeConversions.toMap(zdt, mockConverter);

        // Assert – the result is a CompactLinkedMap with the expected entries
        assertThat(result, instanceOf(CompactLinkedMap.class));

        // The actual implementation returns three entries: date, time and zone
        assertThat(result, hasEntry("date", (Object) "2023-05-15"));
        assertThat(result, hasEntry("time", (Object) "10:30:45.123456789"));
        assertThat(result, hasEntry("zone", (Object) "America/New_York"));

        // The map should contain exactly the three expected keys
        assertThat(result.keySet(), containsInAnyOrder("date", "time", "zone"));
    }
}
