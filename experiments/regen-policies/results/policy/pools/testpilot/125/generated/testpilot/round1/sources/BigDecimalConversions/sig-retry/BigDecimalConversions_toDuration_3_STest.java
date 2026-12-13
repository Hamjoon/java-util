package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Duration;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BigDecimalConversions_toDuration_3_STest {

    @Test
    public void testToDuration_FromStringUsingConverter() {
        // Arrange ------------------------------------------------------------
        // Use a String representation of a decimal number.
        // The production code does not handle BigDecimal directly, so we rely on the
        // supplied Converter to perform the conversion.
        String source = "123.456789012"; // 123 seconds + 456,789,012 ns

        // Expected Duration built from the same seconds and nanos
        Duration expected = Duration.ofSeconds(123, 456_789_012L);

        // Mock a Converter – it *must* be invoked for a String source.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, Duration.class)).thenReturn(expected);

        // Act ----------------------------------------------------------------
        Duration result = BigDecimalConversions.toDuration(source, mockConverter);

        // Assert -------------------------------------------------------------
        assertThat("Duration should be built via the supplied Converter",
                result, is(equalTo(expected)));

        // Verify that the mock converter was used exactly once.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(source, Duration.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }

    @Test
    public void testToDuration_NullInput() {
        // Arrange ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert --------------------------------------------------------
        assertNull("Null input must yield null",
                BigDecimalConversions.toDuration(null, mockConverter));

        // No interaction with the converter is expected for a null source.
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToDuration_AlreadyDuration() {
        // Arrange ------------------------------------------------------------
        Duration already = Duration.ofMinutes(5);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act ---------------------------------------------------------------
        Duration same = BigDecimalConversions.toDuration(already, mockConverter);

        // Assert -------------------------------------------------------------
        assertSame("If the source is already a Duration, the same instance must be returned",
                already, same);

        // The converter must not be called when the source is already a Duration.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
