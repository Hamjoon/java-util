package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

public class NumberConversions_toInstant_29_STest {

    @Test
    public void testToInstant() {
        // 1. Convert a Long (epoch milliseconds) to Instant
        Long epochMilli = 1_600_000_000_000L; // 2020-09-13T12:26:40Z
        Instant expectedFromLong = Instant.ofEpochMilli(epochMilli);
        Instant actualFromLong = NumberConversions.toInstant(epochMilli, null);
        assertThat("Long should be converted to Instant via epoch milliseconds", actualFromLong, is(expectedFromLong));

        // 2. Convert an ISO‑8601 String to Instant
        String isoString = "2021-03-15T10:15:30Z";
        Instant expectedFromString = Instant.parse(isoString);
        Instant actualFromString = NumberConversions.toInstant(isoString, null);
        assertThat("String should be parsed to Instant", actualFromString, is(expectedFromString));

        // 3. When the source object is not directly supported, the supplied Converter must be used
        Object customObj = new Object();
        Instant expectedFromConverter = Instant.parse("1999-12-31T23:59:59Z");
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // Note: Converter.convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(same(customObj), eq(Instant.class))).thenReturn(expectedFromConverter);

        Instant actualFromConverter = NumberConversions.toInstant(customObj, mockConverter);
        assertThat("Converter should be invoked for unsupported types", actualFromConverter, is(expectedFromConverter));
        Mockito.verify(mockConverter, Mockito.times(1)).convert(same(customObj), eq(Instant.class));
    }
}
