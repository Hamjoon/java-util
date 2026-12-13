package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.Duration;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link DurationConversions#toMap(Object, Converter)}.
 */
public class DurationConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange – a Duration with both seconds and nanos
        long expectedSeconds = 123L;
        int expectedNanos = 456_789;
        Duration duration = Duration.ofSeconds(expectedSeconds, expectedNanos);

        // Act – invoke the static conversion method.
        // The Converter argument is not used by the implementation, so a mock (or null) is acceptable.
        Converter mockConverter = Mockito.mock(Converter.class);
        Map<String, Object> result = DurationConversions.toMap(duration, mockConverter);

        // Assert – the result must be a CompactLinkedMap containing the correct entries.
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // Verify map size
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify individual entries
        assertThat(result, hasEntry(equalTo("seconds"), equalTo(expectedSeconds)));
        assertThat(result, hasEntry(equalTo("nanos"), equalTo(expectedNanos)));

        // Additional sanity checks – the values are of the expected types
        assertTrue("Seconds value should be a Long", result.get("seconds") instanceof Long);
        assertTrue("Nanos value should be an Integer", result.get("nanos") instanceof Integer);
    }
}
