package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Duration;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link MapConversions#toDuration(Object, Converter)}.
 */
public class MapConversions_toDuration_33_SBTest {

    @Test
    public void testToDuration() {
        // Arrange – a mock Converter that knows how to turn an ISO‑8601 duration string into a java.time.Duration
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.anyString(), Mockito.eq(Duration.class)))
               .thenAnswer(invocation -> {
                   String iso = invocation.getArgument(0);
                   return Duration.parse(iso);
               });

        // Act – ask MapConversions to convert a string representation of a duration
        String isoDuration = "PT1H30M15S"; // 1 hour, 30 minutes, 15 seconds
        Duration result = MapConversions.toDuration(isoDuration, converter);

        // Assert – the result must match the expected Duration
        Duration expected = Duration.ofHours(1).plusMinutes(30).plusSeconds(15);
        assertEquals("The converted Duration does not match the expected value.", expected, result);
    }
}
