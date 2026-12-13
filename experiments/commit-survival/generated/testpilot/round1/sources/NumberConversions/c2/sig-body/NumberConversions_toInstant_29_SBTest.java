package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.Instant;

public class NumberConversions_toInstant_29_SBTest {

    @Test
    public void testToInstant() {
        // 1. Direct numeric conversion without a Converter (Long input)
        Instant instantFromLong = NumberConversions.toInstant(123456789L, null);
        assertThat(instantFromLong, Matchers.equalTo(Instant.ofEpochMilli(123456789L)));

        // 2. Direct numeric conversion without a Converter (Integer input)
        Instant instantFromInt = NumberConversions.toInstant(42, null);
        assertThat(instantFromInt, Matchers.equalTo(Instant.ofEpochMilli(42L)));

        // 3. Conversion via a mocked Converter for a String representation
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the converter to return a Long when asked to convert a String to Long
        Mockito.when(mockConverter.convert(Mockito.eq("1000"), Mockito.eq(Long.class)))
               .thenReturn(1000L);

        Instant instantFromString = NumberConversions.toInstant("1000", mockConverter);
        assertThat(instantFromString, Matchers.equalTo(Instant.ofEpochMilli(1000L)));

        // Verify that the mock was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq("1000"), Mockito.eq(Long.class));
    }
}
