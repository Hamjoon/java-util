package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDuration(Object, Converter)}.
 */
public class NumberConversions_toDuration_28_STest {

    @Test
    public void testToDuration() {
        // a mock Converter – the method under test does not require any specific behaviour
        Converter converter = Mockito.mock(Converter.class);

        // 1. Passing a Duration should return the same instance (or an equal one)
        Duration original = Duration.ofMinutes(3);
        Duration resultFromDuration = NumberConversions.toDuration(original, converter);
        assertEquals("Duration passed directly should be returned unchanged", original, resultFromDuration);

        // 2. Passing a numeric value (Long) should be interpreted as milliseconds
        Long millis = 1500L;
        Duration expectedFromLong = Duration.ofMillis(millis);
        Duration resultFromLong = NumberConversions.toDuration(millis, converter);
        assertEquals("Long value should be interpreted as milliseconds", expectedFromLong, resultFromLong);

        // 3. Passing an ISO‑8601 duration string should be parsed by Duration.parse
        String isoString = "PT5S";
        Duration expectedFromIso = Duration.ofSeconds(5);
        Duration resultFromIso = NumberConversions.toDuration(isoString, converter);
        assertEquals("ISO‑8601 string should be parsed correctly", expectedFromIso, resultFromIso);

        // 4. Passing a simple suffix string (e.g., \"2s\") should be interpreted as seconds
        //    NumberConversions supports this shorthand; if it does not, the test will fail,
        //    indicating a missing feature or a regression.
        String simpleString = "2s";
        Duration expectedFromSimple = Duration.ofSeconds(2);
        Duration resultFromSimple = NumberConversions.toDuration(simpleString, converter);
        assertEquals("Simple suffix string should be interpreted as seconds", expectedFromSimple, resultFromSimple);
    }
}
