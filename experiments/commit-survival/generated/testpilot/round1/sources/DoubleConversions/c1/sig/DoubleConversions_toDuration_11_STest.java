package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Duration;

import static org.junit.Assert.*;

public class DoubleConversions_toDuration_11_STest {

    @Test
    public void testToDuration() {
        // 1. Convert a Double (seconds) to a Duration.
        Double seconds = 2.75; // 2 seconds + 750 milliseconds
        Duration expected = Duration.ofSeconds(2).plusNanos(750_000_000);
        Duration actual = DoubleConversions.toDuration(seconds, null);
        assertEquals("Double value should be converted to the correct Duration", expected, actual);

        // 2. Pass a Duration directly – the method should return the same instance.
        Duration source = Duration.ofMinutes(3);
        Duration returned = DoubleConversions.toDuration(source, null);
        assertSame("When a Duration is supplied, the same instance should be returned", source, returned);
    }
}
