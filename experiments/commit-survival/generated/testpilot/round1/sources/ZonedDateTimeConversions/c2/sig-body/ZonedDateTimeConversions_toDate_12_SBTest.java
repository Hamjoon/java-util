package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

public class ZonedDateTimeConversions_toDate_12_SBTest {

    @Test
    public void testToDate() {
        // Arrange: mock a Converter that always returns a known epoch millisecond value
        Converter converter = Mockito.mock(Converter.class);
        final long expectedMillis = 1622548800000L; // 2021-06-01T12:00:00Z
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        Object dummyInput = new Object(); // the actual value is irrelevant for this test

        // Act: invoke the method under test
        Date result = ZonedDateTimeConversions.toDate(dummyInput, converter);

        // Assert: the returned Date should wrap the expected milliseconds
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should represent the mocked epoch milliseconds",
                     expectedMillis, result.getTime());

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(converter, Mockito.times(1))
               .convert(dummyInput, Long.class);
    }
}
