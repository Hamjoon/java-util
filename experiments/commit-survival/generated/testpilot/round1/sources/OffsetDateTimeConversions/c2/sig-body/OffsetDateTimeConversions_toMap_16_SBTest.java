package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Map;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toMap_16_SBTest {

    @Test
    public void testToMap() {
        // Arrange: a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 17,               // year, month, day
                12, 34, 56, 0,             // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(5, 30) // +05:30 offset
        );

        // The Converter is not used when the source object is already a ZonedDateTime,
        // but we provide a mock to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = OffsetDateTimeConversions.toMap(zdt, mockConverter);

        // Assert: the map contains the expected three entries with correct string values
        assertNotNull("Result map should not be null", result);
        assertEquals("Result map should contain exactly three entries", 3, result.size());

        assertEquals("Date entry should match the ZonedDateTime's local date",
                zdt.toLocalDate().toString(),
                result.get(MapConversions.DATE));

        assertEquals("Time entry should match the ZonedDateTime's local time",
                zdt.toLocalTime().toString(),
                result.get(MapConversions.TIME));

        assertEquals("Offset entry should match the ZonedDateTime's offset",
                zdt.getOffset().toString(),
                result.get(MapConversions.OFFSET));
    }
}
