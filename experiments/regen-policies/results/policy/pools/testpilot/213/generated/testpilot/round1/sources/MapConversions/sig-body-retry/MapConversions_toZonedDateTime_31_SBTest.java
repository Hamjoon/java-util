package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class MapConversions_toZonedDateTime_31_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Prepare a known ZonedDateTime instance
        ZonedDateTime expected = ZonedDateTime.parse("2022-03-04T10:15:30+01:00[Europe/Paris]");

        // Mock a Converter that will be used by MapConversions
        Converter mockConverter = mock(Converter.class);
        // When the mock is asked to convert the ISO‑8601 string to ZonedDateTime, return the expected instance
        when(mockConverter.convert("2022-03-04T10:15:30+01:00[Europe/Paris]", ZonedDateTime.class))
                .thenReturn(expected);

        // -----------------------------------------------------------------
        // 1. Convert from a String wrapped in a Map – the mock should be invoked
        // -----------------------------------------------------------------
        Map<String, Object> mapFromString = new HashMap<>();
        mapFromString.put("value", "2022-03-04T10:15:30+01:00[Europe/Paris]");

        ZonedDateTime resultFromString = MapConversions.toZonedDateTime(mapFromString, mockConverter);
        assertThat("Result from String should match expected ZonedDateTime", resultFromString, is(expected));

        // Verify that the converter was called exactly once for the String case
        verify(mockConverter, times(1)).convert("2022-03-04T10:15:30+01:00[Europe/Paris]", ZonedDateTime.class);

        // -----------------------------------------------------------------
        // 2. Convert from an already‑ZonedDateTime wrapped in a Map – the method
        //    should return the same instance without using the converter
        // -----------------------------------------------------------------
        Map<String, Object> mapFromZdt = new HashMap<>();
        mapFromZdt.put("value", expected);

        ZonedDateTime resultFromZdt = MapConversions.toZonedDateTime(mapFromZdt, mockConverter);
        assertSame("When input is already a ZonedDateTime, the same instance should be returned",
                expected, resultFromZdt);

        // No additional interactions with the mock should have occurred after the first call
        verifyNoMoreInteractions(mockConverter);
    }
}
