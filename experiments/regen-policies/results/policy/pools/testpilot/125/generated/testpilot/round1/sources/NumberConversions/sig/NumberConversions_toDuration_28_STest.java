package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import org.mockito.Mockito;

public class NumberConversions_toDuration_28_STest {

    @Test
    public void testToDuration() {
        // Arrange: a mock Converter (not used by the current implementation but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. When the source object is already a Duration, the method should return the same instance.
        Duration original = Duration.ofSeconds(42);
        Duration fromDuration = NumberConversions.toDuration(original, mockConverter);
        assertSame("When a Duration is supplied, the same instance should be returned", original, fromDuration);

        // 2. When the source object is a Number (Long), it should be interpreted as milliseconds.
        Long millis = 1234L;
        Duration expectedFromLong = Duration.ofMillis(millis);
        Duration fromLong = NumberConversions.toDuration(millis, mockConverter);
        assertEquals("Long value should be converted to Duration of equivalent milliseconds", expectedFromLong, fromLong);

        // 3. When the source object is a String in ISO‑8601 format, it should be parsed correctly.
        String isoString = "PT1H30M15.5S"; // 1 hour, 30 minutes, 15.5 seconds
        Duration expectedFromString = Duration.parse(isoString);
        Duration fromString = NumberConversions.toDuration(isoString, mockConverter);
        assertEquals("ISO‑8601 string should be parsed into the correct Duration", expectedFromString, fromString);
    }
}
