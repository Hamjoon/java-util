package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.Duration;

import static org.junit.Assert.*;

public class DoubleConversions_toDuration_11_STest {

    @Test
    public void testToDurationFromDouble() {
        // 1. Convert a Double (seconds) to a Duration.
        Double seconds = 2.75; // 2 seconds + 750 milliseconds
        Duration expected = Duration.ofSeconds(2).plusNanos(750_000_000);
        Duration actual = DoubleConversions.toDuration(seconds, null);
        assertEquals("Double value should be converted to the correct Duration", expected, actual);
    }

    @Test
    public void testToDurationWithInvalidInput() {
        // 2. Passing a Duration (or any non‑Double) should result in a ClassCastException
        // because DoubleConversions.toDuration expects a Double source.
        Duration source = Duration.ofMinutes(3);
        assertThrows(
                ClassCastException.class,
                () -> DoubleConversions.toDuration(source, null)
        );
    }
}
