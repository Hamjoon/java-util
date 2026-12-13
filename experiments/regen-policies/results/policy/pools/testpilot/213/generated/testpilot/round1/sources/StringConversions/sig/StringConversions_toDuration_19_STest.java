package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toDuration_19_STest {

    @Test
    public void testToDuration() {
        // 1. Direct ISO‑8601 string conversion (no Converter needed)
        Duration fromString = StringConversions.toDuration("PT5M", null);
        assertEquals("String 'PT5M' should be parsed to 5 minutes", Duration.ofMinutes(5), fromString);

        // 2. Passing a Duration instance should return the same instance (no conversion)
        Duration original = Duration.ofHours(2);
        Duration fromDuration = StringConversions.toDuration(original, null);
        assertSame("When a Duration is supplied it should be returned unchanged", original, fromDuration);

        // 3. When a non‑String, non‑Duration value is supplied the supplied Converter must be used
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter turning an Integer into a Duration of that many seconds
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(Duration.class)))
               .thenReturn(Duration.ofSeconds(123));

        Duration fromInteger = StringConversions.toDuration(123, mockConverter);
        assertEquals("Converter should turn Integer 123 into 123 seconds", Duration.ofSeconds(123), fromInteger);
        Mockito.verify(mockConverter).convert(123, Duration.class);
    }
}
