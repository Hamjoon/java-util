package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Tests for {@link LocalDateTimeConversions#toMap(Object, Converter)}.
 */
public class LocalDateTimeConversions_toMap_20_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a known LocalDateTime instance
        LocalDateTime now = LocalDateTime.of(2023, 5, 17, 12, 34, 56);

        // Act: invoke the static conversion method (converter argument is not used)
        Map<?, ?> result = LocalDateTimeConversions.toMap(now, null);

        // Assert: result is a non‑null map containing exactly one entry
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key must be the constant defined in MapConversions
        Object expectedKey = MapConversions.LOCAL_DATE_TIME;
        assertTrue("Map should contain the expected key", result.containsKey(expectedKey));

        // The value must be the string representation of the LocalDateTime
        Object expectedValue = now.toString();
        assertEquals("Map value should be the LocalDateTime string", expectedValue, result.get(expectedKey));

        // Optional: use Hamcrest for a more expressive assertion
        assertThat(result, Matchers.hasEntry(expectedKey, expectedValue));
    }
}
