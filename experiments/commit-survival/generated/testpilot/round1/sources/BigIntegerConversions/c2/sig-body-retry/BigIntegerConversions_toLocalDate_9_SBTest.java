package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.math.BigInteger;

/**
 * Tests for {@link BigIntegerConversions#toLocalDate(Object, Converter)}.
 */
public class BigIntegerConversions_toLocalDate_9_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a BigInteger value (the actual value is irrelevant because we mock the Converter)
        BigInteger source = new BigInteger("1234567890");

        // Expected ZonedDateTime that the mocked Converter will return
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 5, 17, 10, 30, 0, 0, ZoneId.of("UTC"));

        // Mock the Converter and its options
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);

        // The conversion method needs a non‑null options object with a ZoneId
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Stub the convert method to return the expected ZonedDateTime when asked for ZonedDateTime.class
        Mockito.when(mockConverter.convert(eq(source), eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act: invoke the method under test
        LocalDate result = BigIntegerConversions.toLocalDate(source, mockConverter);

        // Assert: the LocalDate extracted from the ZonedDateTime matches the expected date
        LocalDate expectedDate = LocalDate.of(2023, 5, 17);
        assertThat("The converted LocalDate should match the date part of the mocked ZonedDateTime",
                result, Matchers.is(expectedDate));

        // Verify that the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq(source), eq(ZonedDateTime.class));
    }
}
