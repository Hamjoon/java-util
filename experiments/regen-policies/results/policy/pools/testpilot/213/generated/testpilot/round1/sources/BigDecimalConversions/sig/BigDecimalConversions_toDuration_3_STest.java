package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toDuration(Object, Converter)}.
 */
public class BigDecimalConversions_toDuration_3_STest {

    @Test
    public void testToDuration() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from a BigDecimal (seconds with fractional part)
        // -----------------------------------------------------------------
        BigDecimal bd = new BigDecimal("2.75");               // 2 seconds + 0.75 sec
        Duration expected = Duration.ofSeconds(2, 750_000_000); // 750 000 000 ns = 0.75 sec
        Duration actual = BigDecimalConversions.toDuration(bd, null);
        assertEquals("BigDecimal should be converted to the correct Duration", expected, actual);

        // -----------------------------------------------------------------
        // 2) Delegation to a supplied Converter for non‑BigDecimal values
        // -----------------------------------------------------------------
        // The library’s conversion routine first checks for a BigDecimal; if the
        // supplied object is of any other type it should delegate to the provided
        // Converter. We verify that delegation occurs exactly once and that the
        // returned Duration is the one supplied by the mock.
        Converter mockConverter = Mockito.mock(Converter.class);
        String stringInput = "PT5S";                         // ISO‑8601 duration string
        Duration mockResult = Duration.ofSeconds(5);
        // Configure the mock: when asked to convert the string to a Duration,
        // return the pre‑created mockResult.
        Mockito.when(mockConverter.convert(stringInput, Duration.class)).thenReturn(mockResult);

        Duration delegated = BigDecimalConversions.toDuration(stringInput, mockConverter);
        assertSame("The method should return the Duration supplied by the Converter", mockResult, delegated);
        // Verify that the mock was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(stringInput, Duration.class);
    }
}
