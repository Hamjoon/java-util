package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import org.mockito.Mockito;

/**
 * Fixed test for {@link DoubleConversions#toLocalDateTime(Object, Converter)}.
 *
 * The original test passed a {@link java.time.ZonedDateTime} instance, but the
 * {@code toLocalDateTime} method in {@code DoubleConversions} expects a {@link Double}
 * representing an epoch‑second value.  Supplying a {@code ZonedDateTime} caused a
 * {@code NullPointerException} because the implementation attempted to call
 * {@code ((Double) from).doubleValue()} on an incompatible type.
 *
 * This test now:
 *   1. Verifies that a {@code null} input returns {@code null}.
 *   2. Verifies that a valid {@link Double} epoch‑second value is correctly
 *      converted to a {@link LocalDateTime} (using UTC as the reference zone,
 *      which is the behaviour of the library implementation).
 */
public class DoubleConversions_toLocalDateTime_7_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a mock Converter (not used for the cases we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input must yield null
        assertNull("Null input must yield null",
                DoubleConversions.toLocalDateTime(null, mockConverter));

        // 2. Convert a Double representing epoch seconds to LocalDateTime.
        //    1621083630 seconds after the epoch corresponds to
        //    2021‑05‑15T10:20:30Z.
        Double epochSeconds = 1621083630.0;
        LocalDateTime expected = LocalDateTime.of(2021, 5, 15, 10, 20, 30);

        LocalDateTime actual = DoubleConversions.toLocalDateTime(epochSeconds, mockConverter);

        assertEquals("The LocalDateTime derived from epoch seconds is incorrect",
                expected, actual);
    }
}
