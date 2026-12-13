package com.cedarsoftware.util.convert;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.LocalTime;
import java.util.Map;

/**
 * Tests for {@link LocalTimeConversions#toMap(Object, Converter)}.
 */
public class LocalTimeConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: a LocalTime instance and a simple identity Converter.
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        Converter identityConverter = new Converter() {
            @Override
            public Object convert(Object from, Class<?> toClass) {
                // For this test we just return the original value – no real conversion needed.
                return from;
            }
        };

        // Act: invoke the method under test.
        Map<String, Object> result = LocalTimeConversions.toMap(time, identityConverter);

        // Assert: the map contains the expected keys and values.
        assertNotNull("Result map should not be null", result);
        assertThat("Map should contain exactly the expected keys",
                result.keySet(),
                Matchers.containsInAnyOrder("hour", "minute", "second", "nano"));
        assertEquals("Hour value is incorrect", 13, result.get("hour"));
        assertEquals("Minute value is incorrect", 45, result.get("minute"));
        assertEquals("Second value is incorrect", 30, result.get("second"));
        assertEquals("Nano value is incorrect", 123_456_789, result.get("nano"));
    }
}
