package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;

public class OffsetTimeConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: create a sample OffsetTime and a mock Converter
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789,
                ZoneOffset.ofHoursMinutes(2, 30));
        String expected = offsetTime.toString(); // ISO‑8601 format, e.g. "13:45:30.123456789+02:30"
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        String result = OffsetTimeConversions.toString(offsetTime, converter);

        // Assert: verify the string conversion is correct and the converter is not used
        assertThat(result, Matchers.is(expected));
        // Updated to the current Mockito API
        Mockito.verifyNoInteractions(converter);

        // Additional check: null input should yield null output
        assertNull(OffsetTimeConversions.toString(null, converter));
    }
}
