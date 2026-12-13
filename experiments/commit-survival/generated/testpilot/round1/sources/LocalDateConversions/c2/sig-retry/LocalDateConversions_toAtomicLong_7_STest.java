package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link LocalDateConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test failed with a {@code NullPointerException} because the
 * {@code Converter} mock returned {@code null} for {@code getOptions()}, and
 * {@code LocalDateConversions} dereferences {@code getOptions().getZoneId()}.
 *
 * This version stubs {@code getOptions()} to return a non‑null {@code ConverterOptions}
 * (also mocked) with a valid {@code ZoneId}. The rest of the test logic remains
 * unchanged.
 */
public class LocalDateConversions_toAtomicLong_7_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a LocalDate that will be converted via the mock Converter
        LocalDate date = LocalDate.of(2020, 1, 1);
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);

        // The conversion contract: LocalDate -> Long (epoch day, for example)
        Mockito.when(mockConverter.convert(date, Long.class)).thenReturn(123L);
        // Prevent NPE inside LocalDateConversions by providing a non‑null options object
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // Act – convert the LocalDate
        AtomicLong fromDate = LocalDateConversions.toAtomicLong(date, mockConverter);

        // Assert – the result should be a new AtomicLong wrapping the mocked Long value
        assertNotNull("Result should not be null", fromDate);
        assertEquals("AtomicLong should contain the value supplied by the mock converter",
                     123L, fromDate.get());

        // Act – pass an AtomicLong directly (should be returned unchanged)
        AtomicLong original = new AtomicLong(456L);
        AtomicLong fromAtomic = LocalDateConversions.toAtomicLong(original, mockConverter);

        // Assert – the same instance should be returned
        assertSame("When the source is already an AtomicLong the same instance must be returned",
                   original, fromAtomic);

        // Act – pass a null source
        AtomicLong fromNull = LocalDateConversions.toAtomicLong(null, mockConverter);

        // Assert – null input yields null output
        assertNull("Null source should result in null", fromNull);
    }
}
