package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toAtomicLong_8_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a mock Converter that will return a known long value
        Converter converter = Mockito.mock(Converter.class);
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 20, 12, 34, 56, 0, ZoneId.of("UTC"));
        long expectedLong = 1589970896000L; // arbitrary epoch‑millis value

        // The internal toLong method ultimately calls converter.convert(..., Long.class)
        Mockito.when(converter.convert(Mockito.eq(zdt), Mockito.eq(Long.class)))
               .thenReturn(expectedLong);

        // Act: invoke the method under test
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(zdt, converter);

        // Assert: verify the AtomicLong contains the expected value and the converter was used correctly
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the value returned by the converter",
                     expectedLong, result.get());

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(converter, Mockito.times(1)).convert(zdt, Long.class);
    }
}
