package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ZonedDateTimeConversions#toLong(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLong_1_STest {

    @Test
    public void testToLong() {
        // ------------------------------------------------------------
        // 1. Convert a ZonedDateTime directly – no Converter interaction
        // ------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneId.of("UTC"));
        long expectedEpochMilli = zdt.toInstant().toEpochMilli();

        // a mock converter that should NOT be used for a ZonedDateTime input
        Converter mockForZdt = Mockito.mock(Converter.class);

        long actualFromZdt = ZonedDateTimeConversions.toLong(zdt, mockForZdt);
        assertThat("Epoch milli from ZonedDateTime should match", actualFromZdt, is(expectedEpochMilli));

        // verify that the mock was never called
        Mockito.verifyNoInteractions(mockForZdt);

        // ------------------------------------------------------------
        // 2. Convert a String representation – Converter must be used
        // ------------------------------------------------------------
        String isoString = "2023-05-10T12:30:45Z";

        // mock converter that will turn the String into the expected ZonedDateTime
        @SuppressWarnings("unchecked")
        Converter mockForString = Mockito.mock(Converter.class);
        Mockito.when(mockForString.convert(Mockito.eq(isoString), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(zdt);

        long actualFromString = ZonedDateTimeConversions.toLong(isoString, mockForString);
        assertThat("Epoch milli from String should match", actualFromString, is(expectedEpochMilli));

        // verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockForString, Mockito.times(1))
               .convert(Mockito.eq(isoString), Mockito.eq(ZonedDateTime.class));
    }
}
