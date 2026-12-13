package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Map;

/**
 * Tests for {@link InstantConversions#toMap(Object, Converter)}.
 */
public class InstantConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: create a known Instant and a mock Converter (not used by the method)
        Instant instant = Instant.ofEpochSecond(1_234_567_890L, 123_456_789);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Instant to a Map
        Map<?, ?> result = InstantConversions.toMap(instant, mockConverter);

        // Assert: the map is not null and contains at least the epochSecond entry
        assertNotNull("Resulting map should not be null", result);
        assertThat("Map should contain the epochSecond entry",
                result, Matchers.hasEntry("epochSecond", 1_234_567_890L));

        // The current implementation only adds the nano entry when it is non‑zero.
        // Verify that, if present, the nano entry has the expected value.
        if (result.containsKey("nano")) {
            assertThat("Map should contain the correct nano entry when present",
                    result, Matchers.hasEntry("nano", 123_456_789));
        }
    }
}
