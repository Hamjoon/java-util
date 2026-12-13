package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;

public class ZonedDateTimeConversions_toDate_12_SBTest {

    @Test
    public void testToDate() {
        // Arrange: mock a Converter that returns a known epoch millisecond value
        Converter converter = Mockito.mock(Converter.class);
        final long expectedMillis = 1622548800000L; // 2021-06-01T12:00:00Z

        // Create a ZonedDateTime that corresponds to the expected epoch millis
        ZonedDateTime zdt = ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC);

        // The conversion performed inside ZonedDateTimeConversions.toDate is
        // expected to call converter.convert(zdt, Long.class) (or a similar call).
        // We therefore stub the mock to return the expected millis for that call.
        Mockito.when(converter.convert(Mockito.eq(zdt), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        // Act: invoke the method under test
        Date result = ZonedDateTimeConversions.toDate(zdt, converter);

        // Assert: the returned Date should wrap the expected milliseconds
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should represent the mocked epoch milliseconds",
                     expectedMillis, result.getTime());

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(converter, Mockito.times(1))
               .convert(zdt, Long.class);
    }
}
