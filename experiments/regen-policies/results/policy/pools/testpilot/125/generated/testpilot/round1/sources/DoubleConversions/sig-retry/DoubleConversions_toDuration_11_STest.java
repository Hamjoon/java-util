package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.time.Duration;
import static org.junit.Assert.*;

/**
 * Tests for {@link DoubleConversions#toDuration(Object, Converter)}.
 *
 * The {@code DoubleConversions.toDuration} method is designed to convert a {@link Double}
 * value (representing seconds) into a {@link Duration}.  It does not handle non‑numeric
 * inputs – those are expected to be processed by a higher‑level {@link Converter}
 * implementation.  Therefore this test verifies only the numeric conversion path.
 */
public class DoubleConversions_toDuration_11_STest {

    @Test
    public void testNumericConversion() {
        // Arrange – a dummy Converter (not used for numeric inputs)
        Converter dummyConverter = null;

        // Act – convert a Double representing seconds to a Duration
        Double numericInput = 2.5;                     // 2.5 seconds
        Duration result = DoubleConversions.toDuration(numericInput, dummyConverter);

        // Assert – 2.5 seconds equals 2500 milliseconds
        assertEquals(Duration.ofMillis(2500), result);
    }
}
