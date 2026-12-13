package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLocalTime_5_SBTest {

    @Test
    public void testToLocalTime() {
        // ------------------------------------------------------------
        // 1. Direct OffsetDateTime input – no converter needed.
        // ------------------------------------------------------------
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10,
                                              14, 30, 45, 0,
                                              ZoneOffset.UTC);
        LocalTime expected = LocalTime.of(14, 30, 45);

        // The method should simply extract the LocalTime part.
        LocalTime resultDirect = OffsetDateTimeConversions.toLocalTime(odt, null);
        assertThat("LocalTime extracted from OffsetDateTime should match", resultDirect, is(expected));

        // ------------------------------------------------------------
        // 2. String input – conversion delegated to a Converter.
        // ------------------------------------------------------------
        // Mock a Converter that knows how to turn the supplied String into the OffsetDateTime above.
        Converter mockConverter = Mockito.mock(Converter.class);
        String isoString = "2023-05-10T14:30:45Z";

        // The real library's Converter interface has a method:
        //   <T> T convert(Object from, Class<T> to);
        // We stub it for the specific call we expect.
        Mockito.when(mockConverter.convert(Mockito.eq(isoString), Mockito.eq(OffsetDateTime.class)))
               .thenReturn(odt);

        // Now invoke the method under test with the string and the mocked converter.
        LocalTime resultFromString = OffsetDateTimeConversions.toLocalTime(isoString, mockConverter);
        assertThat("LocalTime obtained via Converter should match", resultFromString, is(expected));

        // Verify that the mock was used exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(isoString), Mockito.eq(OffsetDateTime.class));
    }
}
