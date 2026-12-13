package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Duration;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link MapConversions#toDuration(Object, Converter)}.
 */
public class MapConversions_toDuration_33_SBTest {

    @Test
    public void testToDuration() {
        // Arrange – a mock Converter (not actually used for the Map case, but required by the API)
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        // The mock is configured just in case MapConversions falls back to a String conversion.
        Mockito.when(converter.convert(Mockito.anyString(), Mockito.eq(Duration.class)))
               .thenAnswer(invocation -> {
                   String iso = invocation.getArgument(0);
                   return Duration.parse(iso);
               });

        // Act – ask MapConversions to convert a Map representation of a duration.
        // The MapConversions implementation expects a map with "seconds" and "nanos" entries.
        long totalSeconds = 1L * 3600 + 30L * 60 + 15L; // 1 hour, 30 minutes, 15 seconds = 5415 seconds
        Map<String, Object> durationMap = Map.of(
                "seconds", totalSeconds,
                "nanos", 0L
        );

        Duration result = MapConversions.toDuration(durationMap, converter);

        // Assert – the result must match the expected Duration.
        Duration expected = Duration.ofHours(1).plusMinutes(30).plusSeconds(15);
        assertEquals("The converted Duration does not match the expected value.", expected, result);
    }
}
