package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.Duration;

import static org.junit.Assert.*;

public class NumberConversions_toDuration_28_STest {

    @Test
    public void testToDuration() {
        // 1. Direct Duration instance is NOT supported by the current implementation
        //    It throws a ClassCastException because the method tries to treat the value as a Number.
        Duration original = Duration.ofMinutes(5).plusSeconds(30);
        try {
            NumberConversions.toDuration(original, null);
            fail("When a Duration is supplied the method should throw a ClassCastException");
        } catch (ClassCastException e) {
            // expected – the implementation does not handle Duration values directly
        }

        // 2. Numeric input is interpreted as milliseconds
        Long millis = 12_345L;
        Duration expectedFromLong = Duration.ofMillis(millis);
        assertEquals("Long value should be converted to Duration of that many milliseconds",
                expectedFromLong,
                NumberConversions.toDuration(millis, null));

        Integer seconds = 42; // interpreted as milliseconds as well
        Duration expectedFromInt = Duration.ofMillis(seconds.longValue());
        assertEquals("Integer value should be converted to Duration of that many milliseconds",
                expectedFromInt,
                NumberConversions.toDuration(seconds, null));

        // 3. String input should be parsed using Duration.parse (ISO‑8601 format)
        String isoString = "PT1H30M15.5S";
        Duration expectedFromString = Duration.parse(isoString);
        assertEquals("ISO‑8601 string should be parsed into the correct Duration",
                expectedFromString,
                NumberConversions.toDuration(isoString, null));

        // 4. Null input should yield null (graceful handling)
        assertNull("Null input should result in null Duration",
                NumberConversions.toDuration(null, null));
    }
}
