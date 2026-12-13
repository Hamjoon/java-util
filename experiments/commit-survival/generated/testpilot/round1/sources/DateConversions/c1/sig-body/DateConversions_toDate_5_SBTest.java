package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.Date;

public class DateConversions_toDate_5_SBTest {

    @Test
    public void testToDate() {
        // Arrange: create a mock Converter that returns a known epoch millisecond value
        Converter converter = Mockito.mock(Converter.class);
        long expectedMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Object input = "any input that the converter can handle";

        // The DateConversions.toDate method ultimately calls toLong, which uses
        // converter.convert(..., Long.class).  We stub that call.
        Mockito.when(converter.convert(Mockito.eq(input), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        // Act: invoke the method under test
        Date result = DateConversions.toDate(input, converter);

        // Assert: the returned Date should represent the stubbed epoch milliseconds
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should be constructed from the long returned by the converter",
                     new Date(expectedMillis), result);

        // Verify that the converter was asked to convert the input to a Long
        Mockito.verify(converter).convert(input, Long.class);
    }
}
