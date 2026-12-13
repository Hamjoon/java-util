package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Period;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toPeriod(Object, Converter)}.
 */
public class StringConversions_toPeriod_23_STest {

    @Test
    public void testToPeriod() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert an ISO‑8601 period string.
        Object isoString = "P1Y2M3D";
        Period expectedIso = Period.of(1, 2, 3);
        Period actualIso = StringConversions.toPeriod(isoString, mockConverter);
        assertEquals("ISO‑8601 string should be converted to the correct Period", expectedIso, actualIso);

        // 2. Convert a human‑readable period string (the implementation also supports this format).
        Object readableString = "2 years 4 months 6 days";
        Period expectedReadable = Period.of(2, 4, 6);
        Period actualReadable = StringConversions.toPeriod(readableString, mockConverter);
        assertEquals("Human‑readable string should be converted to the correct Period", expectedReadable, actualReadable);

        // 3. Pass a Period instance – it should be returned unchanged.
        Period original = Period.of(5, 6, 7);
        Period returned = StringConversions.toPeriod(original, mockConverter);
        assertSame("When a Period is supplied it should be returned unchanged", original, returned);

        // 4. Null input should yield null.
        assertNull("Null input must return null", StringConversions.toPeriod(null, mockConverter));
    }
}
