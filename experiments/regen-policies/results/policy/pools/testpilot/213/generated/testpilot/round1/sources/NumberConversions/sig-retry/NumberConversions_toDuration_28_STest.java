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
    public void testToDurationWithNumber() {
        // a mock Converter – the method under test does not require any specific behaviour
        Converter converter = Mockito.mock(Converter.class);

        // Passing a numeric value (Long) should be interpreted as milliseconds
        Long millis = 1500L;
        Duration expected = Duration.ofMillis(millis);
        Duration result = NumberConversions.toDuration(millis, converter);
        assertEquals("Long value should be interpreted as milliseconds", expected, result);
    }

    @Test
    public void testToDurationWithIsoString() {
        Converter converter = Mockito.mock(Converter.class);

        // Passing an ISO‑8601 duration string should be parsed by Duration.parse
        String isoString = "PT5S";
        Duration expected = Duration.ofSeconds(5);
        Duration result = NumberConversions.toDuration(isoString, converter);
        assertEquals("ISO‑8601 string should be parsed correctly", expected, result);
    }

    @Test
    public void testToDurationWithSimpleString() {
        Converter converter = Mockito.mock(Converter.class);

        // Passing a simple suffix string (e.g., "2s") should be interpreted as seconds
        String simpleString = "2s";
        Duration expected = Duration.ofSeconds(2);
        Duration result = NumberConversions.toDuration(simpleString, converter);
        assertEquals("Simple suffix string should be interpreted as seconds", expected, result);
    }

    @Test
    public void testToDurationWithDurationThrowsClassCastException() {
        Converter converter = Mockito.mock(Converter.class);

        // Passing a Duration directly is not supported and should result in a ClassCastException
        Duration input = Duration.ofMinutes(3);
        assertThrows(ClassCastException.class,
                () -> NumberConversions.toDuration(input, converter));
    }
}
