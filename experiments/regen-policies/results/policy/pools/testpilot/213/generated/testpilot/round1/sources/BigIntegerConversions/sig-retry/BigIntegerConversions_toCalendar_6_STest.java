package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.math.BigInteger;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BigIntegerConversions#toCalendar(Object, Converter)}.
 */
public class BigIntegerConversions_toCalendar_6_STest {

    @Test
    public void testToCalendar() {
        // A known epoch‑millisecond value (2021‑06‑01T00:00:00Z)
        final long expectedMillis = 1622505600000L;
        BigInteger source = BigInteger.valueOf(expectedMillis);

        // Mock a Converter – the conversion logic inside toCalendar does not depend on it,
        // but the method signature requires a non‑null instance.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Stub the conversion of a BigInteger to Long (used internally by toCalendar)
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenAnswer(invocation -> ((BigInteger) invocation.getArgument(0)).longValue());

        // Stub getOptions() so that toCalendar can obtain a non‑null time‑zone.
        ConverterOptions options = new ConverterOptions();
        // Ensure a time‑zone is present; using the default JVM time‑zone is sufficient.
        options.setTimeZone(TimeZone.getDefault());
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        Calendar result = BigIntegerConversions.toCalendar(source, mockConverter);

        assertNotNull("The returned Calendar should not be null", result);
        assertEquals("Calendar should represent the exact epoch milliseconds supplied",
                     expectedMillis, result.getTimeInMillis());

        // Additional sanity check: the Calendar should be in the default time zone
        // and have the correct year/month/day for the given instant.
        assertThat(result.get(Calendar.YEAR), is(2021));
        assertThat(result.get(Calendar.MONTH), is(Calendar.JUNE));
        assertThat(result.get(Calendar.DAY_OF_MONTH), is(1));
    }
}
