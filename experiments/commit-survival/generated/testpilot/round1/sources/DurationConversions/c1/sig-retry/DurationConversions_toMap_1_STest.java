package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Duration;
import java.util.Map;

/**
 * Tests for {@link DurationConversions#toMap(Object, Converter)}.
 */
public class DurationConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // ----- normal conversion -------------------------------------------------
        Duration duration = Duration.ofSeconds(5, 123_456_789);
        Converter converter = Mockito.mock(Converter.class);

        Map<String, Object> result = DurationConversions.toMap(duration, converter);

        // result must be a non‑null CompactLinkedMap containing the expected entries
        assertNotNull("Resulting map should not be null", result);
        assertThat("Result should be a CompactLinkedMap", result, Matchers.instanceOf(CompactLinkedMap.class));
        assertEquals("Seconds value is incorrect", Long.valueOf(5L), result.get("seconds"));
        assertEquals("Nanos value is incorrect", Integer.valueOf(123_456_789), result.get("nanos"));

        // ----- null input --------------------------------------------------------
        assertNull("Null input should produce null output", DurationConversions.toMap(null, converter));
    }
}
