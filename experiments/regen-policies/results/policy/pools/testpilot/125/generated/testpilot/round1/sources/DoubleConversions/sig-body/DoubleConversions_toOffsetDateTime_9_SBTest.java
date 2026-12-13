package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link DoubleConversions#toOffsetDateTime(Object, Converter)}.
 */
public class DoubleConversions_toOffsetDateTime_9_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – mock a Converter that returns an Options object whose ZoneId is UTC.
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneOffset.UTC);

        // Act – convert a Double representing the epoch second 0.
        Double input = 0.0;
        OffsetDateTime actual = DoubleConversions.toOffsetDateTime(input, converter);

        // Assert – the result should be the epoch at UTC expressed as an OffsetDateTime.
        OffsetDateTime expected = Instant.ofEpochSecond(0L)
                                          .atZone(ZoneOffset.UTC)
                                          .toOffsetDateTime();
        assertEquals("OffsetDateTime conversion from Double epoch seconds failed", expected, actual);
    }
}
