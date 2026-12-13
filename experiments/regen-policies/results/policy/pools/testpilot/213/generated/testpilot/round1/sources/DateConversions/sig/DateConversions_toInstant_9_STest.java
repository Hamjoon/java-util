package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DateConversions_toInstant_9_STest {

    @Test
    public void testToInstant() {
        // 1. Direct conversion of java.util.Date (no custom converter needed)
        Date date = new Date(1609459200000L); // 2021‑01‑01T00:00:00Z
        Instant instantFromDate = DateConversions.toInstant(date, null);
        assertThat(instantFromDate, is(Instant.ofEpochMilli(date.getTime())));

        // 2. Direct conversion of java.time.Instant (should be returned unchanged)
        Instant now = Instant.now();
        Instant instantFromInstant = DateConversions.toInstant(now, null);
        assertSame(now, instantFromInstant);

        // 3. Conversion via a supplied Converter (e.g., a String that the Converter knows how to handle)
        String source = "2022-12-31T23:59:59Z";
        Instant expected = Instant.parse(source);

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // The Converter contract in cedarsoftware is: <T> T convert(Object from, Class<T> toClass)
        Mockito.when(mockConverter.convert(Mockito.eq(source), Mockito.eq(Instant.class)))
               .thenReturn(expected);

        Instant instantFromConverter = DateConversions.toInstant(source, mockConverter);
        assertSame("The mock converter's result should be returned unchanged", expected, instantFromConverter);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(source), Mockito.eq(Instant.class));
    }
}
