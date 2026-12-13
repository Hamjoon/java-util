package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;

public class InstantConversions_toOffsetDateTime_3_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a known instant and a converter that supplies a fixed GMT+02:00 time zone
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");

        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(tz);

        // Act: invoke the method under test
        OffsetDateTime result = InstantConversions.toOffsetDateTime(instant, converter);

        // Assert: the result should have the same instant and a +02:00 offset
        assertNotNull(result);
        assertEquals(instant, result.toInstant());
        assertEquals(ZoneOffset.ofHours(2), result.getOffset());

        // Verify interaction with the mocked converter
        Mockito.verify(converter).getOptions();
        Mockito.verify(options).getTimeZone();
    }
}
