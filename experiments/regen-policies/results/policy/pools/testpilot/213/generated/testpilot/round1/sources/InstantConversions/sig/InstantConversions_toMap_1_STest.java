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
        Map<?,?> result = InstantConversions.toMap(instant, mockConverter);

        // Assert: the map contains the expected keys and values
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // The keys used by InstantConversions are "epochSecond" and "nano"
        assertThat(result, Matchers.hasEntry("epochSecond", 1_234_567_890L));
        assertThat(result, Matchers.hasEntry("nano", 123_456_789));
    }
}
