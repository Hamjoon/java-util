package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalDateTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link LocalDateTimeConversions#toString(LocalDateTime, Converter)}.
 *
 * The original test expected the method to delegate to {@code Converter.convert},
 * but the actual implementation simply returns {@code LocalDateTime.toString()}.
 * This version validates the real behaviour and ensures the mock converter is
 * never invoked.
 */
public class LocalDateTimeConversions_toString_16_SUTest {

    @Test
    public void testToString() {
        // Arrange – a concrete LocalDateTime and a mocked Converter (not used)
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 12, 34, 56);
        Converter converter = Mockito.mock(Converter.class);

        // Act – convert the LocalDateTime
        String result = LocalDateTimeConversions.toString(ldt, converter);

        // Assert – the string returned matches the LocalDateTime's default format
        assertEquals("2023-01-01T12:34:56", result);
        // The method should not interact with the converter at all
        Mockito.verifyNoInteractions(converter);

        // Act – pass a null source value
        String nullResult = LocalDateTimeConversions.toString(null, converter);

        // Assert – null input yields null output and still no interaction with the converter
        assertNull(nullResult);
        Mockito.verifyNoInteractions(converter);
    }
}
