package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class MapConversions_toZonedDateTime_31_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Prepare a known ZonedDateTime instance
        ZonedDateTime expected = ZonedDateTime.parse("2022-03-04T10:15:30+01:00[Europe/Paris]");

        // Mock a Converter that will be used by MapConversions
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the mock is asked to convert the ISO‑8601 string to ZonedDateTime, return the expected instance
        when(mockConverter.convert("2022-03-04T10:15:30+01:00[Europe/Paris]", ZonedDateTime.class))
                .thenReturn(expected);

        // 1. Convert from a String – the mock should be invoked and the result must equal the expected value
        Object fromString = "2022-03-04T10:15:30+01:00[Europe/Paris]";
        ZonedDateTime resultFromString = MapConversions.toZonedDateTime(fromString, mockConverter);
        assertThat("Result from String should match expected ZonedDateTime", resultFromString, is(expected));
        // Verify that the converter was called exactly once for the String case
        verify(mockConverter, times(1)).convert(fromString, ZonedDateTime.class);

        // 2. Convert from an already‑ZonedDateTime – the method should return the same instance without using the converter
        ZonedDateTime resultFromZdt = MapConversions.toZonedDateTime(expected, mockConverter);
        assertSame("When input is already a ZonedDateTime, the same instance should be returned", expected, resultFromZdt);
        // No additional interactions with the mock should have occurred
        verifyNoMoreInteractions(mockConverter);
    }
}
