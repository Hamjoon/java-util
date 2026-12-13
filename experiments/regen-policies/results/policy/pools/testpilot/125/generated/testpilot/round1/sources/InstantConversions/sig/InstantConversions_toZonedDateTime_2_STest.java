package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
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
        // 1. Direct conversion of an Instant – the Converter must NOT be used.
        // -------------------------------------------------
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        Converter mockConverter = Mockito.mock(Converter.class);

        ZonedDateTime fromInstant = InstantConversions.toZonedDateTime(instant, mockConverter);

        // The resulting ZonedDateTime must represent the same instant (zone may differ).
        assertEquals("Instant should be preserved", instant, fromInstant.toInstant());

        // Verify that the mock converter was never called for a known type.
        Mockito.verifyNoInteractions(mockConverter);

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
