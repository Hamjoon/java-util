package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toDuration_31_STest {

    @Test
    public void testToDuration() {
        // Arrange – create a real Converter instance using default options
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // 1. ISO‑8601 duration string
        Duration isoDuration = MapConversions.toDuration("PT1H30M", converter);
        assertEquals(Duration.ofHours(1).plusMinutes(30), isoDuration);

        // 2. Numeric string interpreted as milliseconds
        Duration numericString = MapConversions.toDuration("1500", converter);
        assertEquals(Duration.ofMillis(1500), numericString);

        // 3. Long value interpreted as milliseconds
        Duration longValue = MapConversions.toDuration(2000L, converter);
        assertEquals(Duration.ofMillis(2000), longValue);

        // 4. Already a Duration – should be returned unchanged (same instance)
        Duration original = Duration.ofSeconds(45);
        Duration sameInstance = MapConversions.toDuration(original, converter);
        assertSame(original, sameInstance);

        // 5. Null input – should return null
        assertNull(MapConversions.toDuration(null, converter));
    }
}
