package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class InstantConversions_toZonedDateTime_2_STest {

    @Test
    public void testToZonedDateTime() {
        // -------------------------------------------------
        // 1. Direct conversion of an Instant – the Converter must NOT be used
        //    for the actual conversion, but the method may still query
        //    ConverterOptions for a default ZoneId.  We therefore stub
        //    getOptions() to avoid a NullPointerException.
        // -------------------------------------------------
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");

        // Mock the Converter and its options
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        ZonedDateTime fromInstant = InstantConversions.toZonedDateTime(instant, mockConverter);

        // The resulting ZonedDateTime must represent the same instant (zone may differ).
        assertEquals("Instant should be preserved", instant, fromInstant.toInstant());

        // Verify that the mock converter was never called for a known type.
        // Only getOptions()/getZoneId() are allowed – no convert(...) calls.
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());
        Mockito.verifyNoMoreInteractions(mockConverter);

        // -------------------------------------------------
        // 2. Fallback conversion – an unknown type should be delegated to the Converter.
        // -------------------------------------------------
        class Dummy {}

        Dummy dummy = new Dummy();
        ZonedDateTime expected = ZonedDateTime.of(2020, 5, 10, 15, 30, 0, 0, ZoneId.of("UTC"));

        // Configure the mock to return the expected ZonedDateTime when asked to convert Dummy.
        Mockito.when(mockConverter.convert(dummy, ZonedDateTime.class)).thenReturn(expected);

        ZonedDateTime fromDummy = InstantConversions.toZonedDateTime(dummy, mockConverter);

        // The method must return exactly what the mock supplied.
        assertSame("Fallback conversion should return the mock's result", expected, fromDummy);

        // Verify that the converter was invoked exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummy, ZonedDateTime.class);
    }
}
