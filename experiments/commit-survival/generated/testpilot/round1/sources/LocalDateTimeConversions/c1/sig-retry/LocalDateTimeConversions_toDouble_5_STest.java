package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link LocalDateTimeConversions#toDouble(Object, Converter)}.
 */
public class LocalDateTimeConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // ----- 1. Conversion of a LocalDateTime instance -----
        // Choose a fixed LocalDateTime to make the test deterministic.
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000); // 2023‑05‑17T12:34:56.123

        // The implementation converts the LocalDateTime to an epoch‑second value (as a double)
        // using UTC as the reference zone.  Compute the expected value the same way.
        double expectedEpochSeconds = ldt.toInstant(ZoneOffset.UTC).toEpochMilli() / 1000.0;

        // The Converter argument is not used for LocalDateTime, but we still pass a mock.
        // Stub getOptions() so that the internal call to getZoneId() does not NPE.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        double actual = LocalDateTimeConversions.toDouble(ldt, mockConverter);
        assertThat("LocalDateTime should be converted to epoch seconds as double",
                actual, closeTo(expectedEpochSeconds, 0.000001));

        // Verify that the mock Converter was never invoked for the LocalDateTime case.
        Mockito.verifyNoInteractions(mockConverter);

        // ----- 2. Delegation for non‑LocalDateTime values -----
        // Prepare a mock that returns a known double for any conversion request.
        Converter delegatingConverter = Mockito.mock(Converter.class);
        // Stub getOptions() as well – the method may still be consulted even when delegating.
        ConverterOptions delegatingOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(delegatingOptions.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(delegatingConverter.getOptions()).thenReturn(delegatingOptions);
        Mockito.when(delegatingConverter.convert(Mockito.any(), Mockito.eq(Double.class))).thenReturn(99.9);

        // Pass a non‑LocalDateTime object (e.g., a String) and expect the mock's value.
        Object nonLdt = "any value";
        double delegatedResult = LocalDateTimeConversions.toDouble(nonLdt, delegatingConverter);
        assertEquals("Non‑LocalDateTime values should be delegated to the Converter",
                99.9, delegatedResult, 0.0);

        // Verify that the converter was called exactly once with the supplied arguments.
        Mockito.verify(delegatingConverter, Mockito.times(1))
                .convert(nonLdt, Double.class);
    }
}
