package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class InstantConversions_toLong_4_STest {

    @Test
    public void testToLong() {
        // ----- 1. Direct Instant conversion (epoch‑millis) -----
        Instant instant = Instant.ofEpochMilli(123_456_789L);
        // a mock converter is supplied but should not be used for Instant
        Converter mockConverter = Mockito.mock(Converter.class);
        long fromInstant = InstantConversions.toLong(instant, mockConverter);
        assertEquals("Instant should be converted to its epoch‑millis value",
                     123_456_789L, fromInstant);
        // verify that the mock converter was never called for the Instant case
        Mockito.verifyNoInteractions(mockConverter);

        // ----- 2. Delegation to supplied Converter for an unknown type -----
        Object unknown = new Object();
        Converter delegatingConverter = Mockito.mock(Converter.class);
        // Simulate that the delegating converter knows how to turn the unknown object into a Long
        Mockito.when(delegatingConverter.convert(Mockito.eq(unknown), Mockito.eq(Long.class)))
               .thenReturn(42L);

        long delegated = InstantConversions.toLong(unknown, delegatingConverter);
        assertEquals("When the source type is not recognised, the method should delegate to the supplied Converter",
                     42L, delegated);
        // ensure the delegating converter was called exactly once with the expected arguments
        Mockito.verify(delegatingConverter, Mockito.times(1))
               .convert(Mockito.eq(unknown), Mockito.eq(Long.class));
    }
}
