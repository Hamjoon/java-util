package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link BigIntegerConversions#toCalendar(Object, Converter)}.
 */
public class BigIntegerConversions_toCalendar_6_STest {

    @Test
    public void testToCalendar() {
        // Arrange: a known epoch millisecond value wrapped in a BigInteger
        long epochMillis = 1_622_548_800_000L; // 2021‑06‑01T00:00:00Z
        BigInteger bigInt = BigInteger.valueOf(epochMillis);

        // Mock a Converter that knows how to turn the BigInteger into a Date
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Date expectedDate = new Date(epochMillis);
        Mockito.when(mockConverter.convert(Mockito.eq(bigInt), Mockito.eq(Date.class)))
               .thenReturn(expectedDate);

        // Mock the ConverterOptions to avoid NPE when toCalendar accesses getOptions().getTimeZone()
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getDefault());
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: invoke the method under test
        Calendar result = BigIntegerConversions.toCalendar(bigInt, mockConverter);

        // Assert: the result is a Calendar with the correct time
        assertNotNull("Resulting Calendar should not be null", result);
        assertThat("Result should be a Calendar instance", result, Matchers.instanceOf(Calendar.class));
        assertEquals("Calendar time should match the epoch milliseconds supplied",
                     epochMillis, result.getTimeInMillis());

        // Verify that the mock Converter was used exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(bigInt), Mockito.eq(Date.class));
    }
}
