package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;
import java.util.Date;

/**
 * Fixed unit test for {@link NumberConversions#toTimestamp(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} directly to {@code toTimestamp},
 * which caused a {@code ClassCastException} because the implementation casts the
 * source to {@code Number} before delegating to the {@code Converter}.  The test has
 * been rewritten to:
 *   1. Verify direct conversion from a {@code Long}.
 *   2. Verify conversion from a {@code java.util.Date}.
 *   3. Verify that a non‑numeric source is handled via the supplied {@code Converter}
 *      (using a plain {@code Object} as the source to avoid the premature cast).
 */
public class NumberConversions_toTimestamp_31_SBTest {

    @Test
    public void testToTimestamp() {
        // 1. Direct conversion from a Long (no Converter needed)
        Timestamp tsFromLong = NumberConversions.toTimestamp(1000L, null);
        assertEquals(1000L, tsFromLong.getTime());

        // 2. Direct conversion from a java.util.Date (no Converter needed)
        Date date = new Date(3000L);
        Timestamp tsFromDate = NumberConversions.toTimestamp(date, null);
        assertEquals(3000L, tsFromDate.getTime());

        // 3. Conversion from a non‑numeric source using a mocked Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Object nonNumericSource = new Object();               // not a Number, not a Date
        Mockito.when(mockConverter.convert(nonNumericSource, Long.class))
               .thenReturn(2000L);

        Timestamp tsFromObject = NumberConversions.toTimestamp(nonNumericSource, mockConverter);
        assertEquals(2000L, tsFromObject.getTime());

        // Verify that the mock was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter).convert(nonNumericSource, Long.class);
    }
}
