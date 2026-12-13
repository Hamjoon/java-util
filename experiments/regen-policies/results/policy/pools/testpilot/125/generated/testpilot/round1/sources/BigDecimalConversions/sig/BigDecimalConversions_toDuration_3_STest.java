package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Duration;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BigDecimalConversions_toDuration_3_STest {

    @Test
    public void testToDuration() {
        // Arrange ------------------------------------------------------------
        // A BigDecimal with a fractional part (seconds + nanoseconds)
        BigDecimal source = new BigDecimal("123.456789012"); // 123 seconds + 456,789,012 ns
        // Mock a Converter – it should NOT be invoked because the source is a Number
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act ----------------------------------------------------------------
        Duration result = BigDecimalConversions.toDuration(source, mockConverter);

        // Assert -------------------------------------------------------------
        // Expected Duration built from the same seconds and nanos
        Duration expected = Duration.ofSeconds(123, 456_789_012L);
        assertThat("Duration should be correctly built from BigDecimal", result, is(equalTo(expected)));

        // Verify that the mock converter was never used
        Mockito.verifyNoInteractions(mockConverter);

        // Additional sanity checks -------------------------------------------------
        // Passing a null should return null
        assertNull("Null input must yield null", BigDecimalConversions.toDuration(null, mockConverter));

        // Passing an already‑a‑Duration should return the same instance
        Duration already = Duration.ofMinutes(5);
        Duration same = BigDecimalConversions.toDuration(already, mockConverter);
        assertSame("If the source is already a Duration, the same instance must be returned", already, same);
    }
}
