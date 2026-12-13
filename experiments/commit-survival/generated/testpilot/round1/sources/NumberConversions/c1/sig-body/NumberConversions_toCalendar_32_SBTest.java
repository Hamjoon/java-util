package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.Calendar;

public class NumberConversions_toCalendar_32_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: create a mock Converter that will return a known epoch millisecond value
        Converter mockConverter = Mockito.mock(Converter.class);
        final long expectedMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        Object dummyInput = new Object(); // the actual value is irrelevant – conversion is mocked

        // Act: invoke the method under test
        Calendar result = NumberConversions.toCalendar(dummyInput, mockConverter);

        // Assert: the Calendar is not null and contains the expected time
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar should contain the mocked epoch milliseconds",
                     expectedMillis, result.getTimeInMillis());

        // Verify that the mock was used as expected
        Mockito.verify(mockConverter).convert(dummyInput, Long.class);
    }
}
