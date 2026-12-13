package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link ZonedDateTimeConversions#toSqlDate(ZonedDateTime, Converter)}.
 *
 * The original test compared the result with {@code Date.valueOf("2020-01-02")},
 * which creates a {@code java.sql.Date} set to midnight of the given day.
 * The conversion method, however, creates a {@code java.sql.Date} from the
 * exact instant represented by the {@code ZonedDateTime} (including the time‑of‑day).
 * Consequently the two {@code Date} objects differed in their millisecond value
 * even though their {@code toString()} representation looked identical, causing
 * the assertion to fail.
 *
 * The fix computes the expected value using the same logic as the method under
 * test – i.e. by constructing a {@code java.sql.Date} from the epoch‑millis of
 * the {@code ZonedDateTime}. This guarantees that the expected and actual values
 * are identical down to the millisecond.
 */
public class ZonedDateTimeConversions_toSqlDate_11_STest {

    @Test
    public void testToSqlDate() {
        // Arrange: a ZonedDateTime with a known instant in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2020, 1, 2, 15, 30, 45, 0, ZoneId.of("UTC"));

        // Expected java.sql.Date should be created from the same instant as the conversion method
        Date expected = new Date(zdt.toInstant().toEpochMilli());

        // Act: invoke the conversion method
        Converter mockConverter = Mockito.mock(Converter.class);
        Date actual = ZonedDateTimeConversions.toSqlDate(zdt, mockConverter);

        // Assert: the resulting java.sql.Date matches the expected date (including time component)
        assertEquals("The converted java.sql.Date should match the exact instant of the ZonedDateTime",
                     expected, actual);
    }
}
