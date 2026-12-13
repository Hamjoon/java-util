package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Tests for {@link LocalDateConversions#toBigDecimal(Object, Converter)}.
 */
public class LocalDateConversions_toBigDecimal_13_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a known LocalDate and a mock Converter
        LocalDate date = LocalDate.of(2020, 5, 15);
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);

        // Stub the converter to return a non‑null options object with a known ZoneId
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneOffset.UTC);

        // The Instant that LocalDateConversions.toBigDecimal should produce for the above date
        Instant expectedInstant = date.atStartOfDay(ZoneOffset.UTC).toInstant();

        // The value we want InstantConversions.toBigDecimal to return
        BigDecimal expectedBigDecimal = new BigDecimal("123.45");

        // Mock the static call to InstantConversions.toBigDecimal
        try (MockedStatic<InstantConversions> mocked = Mockito.mockStatic(InstantConversions.class)) {
            mocked.when(() -> InstantConversions.toBigDecimal(expectedInstant, converter))
                  .thenReturn(expectedBigDecimal);

            // Act – invoke the method under test
            BigDecimal actual = LocalDateConversions.toBigDecimal(date, converter);

            // Assert – the result must be the mocked BigDecimal
            assertEquals(
                "The BigDecimal returned by toBigDecimal should be the one supplied by the mocked InstantConversions",
                expectedBigDecimal,
                actual
            );

            // Verify that the static method was called with the expected arguments
            mocked.verify(() -> InstantConversions.toBigDecimal(expectedInstant, converter));
        }
    }
}
