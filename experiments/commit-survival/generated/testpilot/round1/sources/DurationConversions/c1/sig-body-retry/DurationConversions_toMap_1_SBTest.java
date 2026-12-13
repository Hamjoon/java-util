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

public class DurationConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a Duration with known seconds and nanos
        long expectedSeconds = 12345L;
        int expectedNanos = 678901234;
        Duration duration = Duration.ofSeconds(expectedSeconds, expectedNanos);

        // A Converter is not used by the method, but we provide a mock to satisfy the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<String, Object> result = DurationConversions.toMap(duration, mockConverter);

        // Assert: result is a CompactLinkedMap (the implementation used by the method)
        assertTrue("Result should be an instance of CompactLinkedMap", result instanceof CompactLinkedMap);

        // Assert: map contains exactly two entries
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Assert: the entries have the correct keys and values
        // Use explicit generic types to avoid type‑inference problems with allOf
        assertThat(result, allOf(
                Matchers.<String, Object>hasEntry("seconds", expectedSeconds),
                Matchers.<String, Object>hasEntry("nanos", expectedNanos)
        ));

        // Additional sanity checks using direct getters
        assertEquals("Seconds value mismatch", expectedSeconds, result.get("seconds"));
        assertEquals("Nanos value mismatch", expectedNanos, result.get("nanos"));
    }
}
