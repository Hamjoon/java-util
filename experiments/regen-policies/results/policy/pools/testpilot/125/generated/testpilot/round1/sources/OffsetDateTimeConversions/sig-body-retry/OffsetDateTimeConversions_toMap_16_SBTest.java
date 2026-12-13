package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.Map;

/**
 * Fixed test – supplies a non‑null {@link Converter} instance so that
 * {@code OffsetDateTimeConversions.toMap(...)} can safely call
 * {@code converter.getOptions()}.
 */
public class OffsetDateTimeConversions_toMap_16_SBTest {

    @Test
    public void testToMap() {
        // Arrange – create a known OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 17,               // year, month, day
                13, 45, 30, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(5, 30)); // +05:30

        // Provide a minimal Converter implementation – only getOptions() is needed
        Converter dummyConverter = new Converter() {
            @Override
            public Map<String, Object> getOptions() {
                // No conversion options are required for this test
                return Collections.emptyMap();
            }
        };

        // Act – invoke the static conversion method with the dummy converter
        Map<String, Object> result = OffsetDateTimeConversions.toMap(odt, dummyConverter);

        // Assert – the map must contain the three expected entries with correct string values
        assertNotNull("Result map should not be null", result);
        assertEquals("Map should contain exactly three entries", 3, result.size());

        assertEquals("2023-05-17", result.get(MapConversions.DATE));
        assertEquals("13:45:30.123456789", result.get(MapConversions.TIME));
        assertEquals("+05:30", result.get(MapConversions.OFFSET));
    }
}
