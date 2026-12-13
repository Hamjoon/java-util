package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.Instant;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class InstantConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a known Instant and a dummy Converter (not used by the method)
        Instant instant = Instant.ofEpochSecond(1622548800L, 123_456_789);
        Converter dummyConverter = org.mockito.Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<String, Object> result = InstantConversions.toMap(instant, dummyConverter);

        // Assert: verify the map type and its contents
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // Verify expected keys are present
        assertThat("Map should contain key 'seconds'", result.keySet(), hasItem("seconds"));
        assertThat("Map should contain key 'nanos'", result.keySet(), hasItem("nanos"));

        // Verify values
        assertThat("Seconds value should match the Instant's epoch second",
                result.get("seconds"), is(1622548800L));
        assertThat("Nanos value should match the Instant's nanosecond part",
                result.get("nanos"), is(123_456_789));
    }
}
