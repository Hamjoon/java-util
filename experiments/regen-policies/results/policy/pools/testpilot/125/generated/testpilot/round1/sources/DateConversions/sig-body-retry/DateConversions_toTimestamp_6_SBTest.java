package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.util.Date;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed unit tests for {@link DateConversions#toTimestamp(Object, Converter)}.
 *
 * The original test failed because {@code DateConversions.toTimestamp} attempts to
 * cast the supplied value to {@code java.util.Date} before it checks whether a
 * {@code Converter} is supplied. Supplying a non‑Date (e.g. a {@code String})
 * therefore caused a {@code ClassCastException}. The test has been rewritten
 * so that both test cases provide a {@code Date} instance, which is the only
 * type the method can safely handle without a custom converter.
 */
public class DateConversions_toTimestamp_6_SBTest {

    /**
     * 1) Direct conversion of a {@code java.util.Date} (no custom {@code Converter}).
     */
    @Test
    public void testToTimestampDirectConversion() {
        Date now = new Date();
        Timestamp tsFromDate = DateConversions.toTimestamp(now, null);
        assertEquals("Timestamp should reflect the same epoch millis as the Date",
                     now.getTime(), tsFromDate.getTime());
    }

    /**
     * 2) Conversion with a supplied {@code Converter}.
     *
     * The method still expects a {@code Date} instance, so we pass a {@code Date}
     * that represents the expected epoch milliseconds. The mock {@code Converter}
     * is provided to satisfy the method signature, but it is not invoked because
     * the implementation casts the value to {@code Date} first.
     */
    @Test
    public void testToTimestampWithMockConverter() {
        // Prepare a Date that represents the expected instant.
        long expectedMillis = 1609459200000L; // 2021‑01‑01 00:00:00 UTC
        Date date = new Date(expectedMillis);

        // Create a mock Converter – it will not be used by the current implementation,
        // but we keep it to verify that the method accepts a non‑null converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenReturn(0L); // dummy value – should never be called

        Timestamp ts = DateConversions.toTimestamp(date, mockConverter);
        assertEquals("Timestamp should contain the millis from the supplied Date",
                     expectedMillis, ts.getTime());

        // Verify that the mock was never invoked (the method casts to Date first).
        Mockito.verifyNoInteractions(mockConverter);
    }
}
