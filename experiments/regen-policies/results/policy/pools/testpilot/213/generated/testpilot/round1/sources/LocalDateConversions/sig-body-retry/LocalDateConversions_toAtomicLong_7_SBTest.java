package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class LocalDateConversions_toAtomicLong_7_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: a known LocalDate and a mock Converter that returns a non‑null ConverterOptions
        LocalDate date = LocalDate.of(2020, 1, 1);
        long expectedEpochDay = date.toEpochDay(); // the long value LocalDateConversions should use

        // Mock the ConverterOptions to return a valid ZoneId (required by the conversion code)
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // Mock the Converter to return the mocked options
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: invoke the method under test
        AtomicLong result = LocalDateConversions.toAtomicLong(date, mockConverter);

        // Assert: the result is non‑null and contains the expected epoch‑day value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the epoch day of the LocalDate",
                     expectedEpochDay, result.get());

        // Additional sanity check using Hamcrest
        assertThat(result, is(notNullValue()));
        assertThat(result.get(), is(expectedEpochDay));
    }
}
