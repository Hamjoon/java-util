package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link StringConversions#toDuration(Object, Converter)}.
 *
 * The original test attempted to pass a {@link Duration} instance directly to
 * {@code StringConversions.toDuration}, but the implementation only accepts
 * {@link String} values (or delegates to a {@link Converter} for other types).
 * This version respects that contract:
 * <ul>
 *   <li>Verifies ISO‑8601 string parsing.</li>
 *   <li>Verifies that a non‑String value is handed to the supplied {@link Converter}.</li>
 *   <li>Ensures the {@link Converter} is invoked with the correct arguments.</li>
 * </ul>
 */
public class StringConversions_toDuration_19_STest {

    @Test
    public void testToDuration() {
        // 1. Direct ISO‑8601 string conversion (no Converter needed)
        Duration fromString = StringConversions.toDuration("PT5M", null);
        assertEquals("String 'PT5M' should be parsed to 5 minutes",
                     Duration.ofMinutes(5), fromString);

        // 2. Another ISO‑8601 string to prove normal parsing works for different values
        Duration fromHoursString = StringConversions.toDuration("PT2H", null);
        assertEquals("String 'PT2H' should be parsed to 2 hours",
                     Duration.ofHours(2), fromHoursString);

        // 3. When a non‑String, non‑Duration value is supplied the supplied Converter must be used
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter turning an Integer into a Duration of that many seconds
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(Duration.class)))
               .thenReturn(Duration.ofSeconds(123));

        Duration fromInteger = StringConversions.toDuration(123, mockConverter);
        assertEquals("Converter should turn Integer 123 into 123 seconds",
                     Duration.ofSeconds(123), fromInteger);
        Mockito.verify(mockConverter).convert(123, Duration.class);
    }
}
