package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.TimeZone;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BigDecimalConversions_toCalendar_1_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: create a mock Converter that returns an Options object with a known TimeZone (UTC)
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Input: 2.5 seconds -> expected 2500 milliseconds
        BigDecimal seconds = new BigDecimal("2.5");

        // Act: invoke the method under test
        Calendar result = BigDecimalConversions.toCalendar(seconds, converter);

        // Assert: the Calendar should be in UTC and hold the correct millisecond value
        assertNotNull("Resulting Calendar must not be null", result);
        assertEquals("Calendar time zone should be UTC", TimeZone.getTimeZone("UTC"), result.getTimeZone());
        assertEquals("Milliseconds derived from seconds should match", 2500L, result.getTimeInMillis());

        // Additional Hamcrest style check (optional but demonstrates usage)
        assertThat(result.getTimeInMillis(), is(2500L));
        assertThat(result.getTimeZone().getID(), is("UTC"));
    }
}
