package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Period;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toPeriod(Object, Converter)}.
 *
 * The original test attempted to pass a {@link Period} instance directly to
 * {@code toPeriod}.  The current implementation of {@code toPeriod} expects a
 * {@link String} (or {@code null}) and casts the supplied object to {@code String}
 * before parsing, which results in a {@code ClassCastException} when a
 * {@code Period} is supplied.  The test has therefore been adjusted to only
 * exercise the supported input types.
 */
public class StringConversions_toPeriod_23_STest {

    @Test
    public void testToPeriod() {
        // Arrange – a mock Converter (the implementation of toPeriod does not use it for the
        // supported input types, but the method signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a valid ISO‑8601 period string.
        Object isoString = "P2Y3M4D";
        Period expectedIso = Period.of(2, 3, 4);
        Period actualIso = StringConversions.toPeriod(isoString, mockConverter);
        assertEquals("ISO‑8601 period string should be parsed correctly", expectedIso, actualIso);

        // 2. Null input should yield null output.
        assertNull("Null input must produce null output",
                StringConversions.toPeriod(null, mockConverter));
    }
}
