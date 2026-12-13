package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertSame;

public class DateConversions_toInstant_9_STest {

    @Test
    public void testToInstant() {
        // 1. Direct conversion of java.util.Date (no custom converter needed)
        Date date = new Date(1609459200000L); // 2021‑01‑01T00:00:00Z
        Instant instantFromDate = DateConversions.toInstant(date, null);
        assertThat(instantFromDate, is(Instant.ofEpochMilli(date.getTime())));

        // 2. Conversion of an Instant via a supplied Converter.
        // The real implementation does not handle Instant directly, so we use a mock
        // to define the expected behaviour.
        Instant originalInstant = Instant.now();

        @SuppressWarnings("unchecked")
        Converter<Instant> mockInstantConverter = Mockito.mock(Converter.class);
        Mockito.when(mockInstantConverter.convert(Mockito.eq(originalInstant), Mockito.eq(Instant.class)))
               .thenReturn(originalInstant);

        Instant instantFromInstantConverter = DateConversions.toInstant(originalInstant, mockInstantConverter);
        assertSame("When a Converter is supplied, its result should be returned unchanged",
                   originalInstant, instantFromInstantConverter);
        Mockito.verify(mockInstantConverter, Mockito.times(1))
               .convert(Mockito.eq(originalInstant), Mockito.eq(Instant.class));

        // 3. Conversion of a String via a supplied Converter (e.g., a String that the Converter knows how to handle)
        String source = "2022-12-31T23:59:59Z";
        Instant expected = Instant.parse(source);

        @SuppressWarnings("unchecked")
        Converter<String> mockStringConverter = Mockito.mock(Converter.class);
        Mockito.when(mockStringConverter.convert(Mockito.eq(source), Mockito.eq(Instant.class)))
               .thenReturn(expected);

        Instant instantFromStringConverter = DateConversions.toInstant(source, mockStringConverter);
        assertSame("The mock converter's result should be returned unchanged", expected, instantFromStringConverter);
        Mockito.verify(mockStringConverter, Mockito.times(1))
               .convert(Mockito.eq(source), Mockito.eq(Instant.class));
    }
}
