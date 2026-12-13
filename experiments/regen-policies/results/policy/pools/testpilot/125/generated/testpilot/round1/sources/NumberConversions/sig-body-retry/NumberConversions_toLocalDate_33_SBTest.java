package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toLocalDate(Object, Converter)}.
 * The test covers several typical source types that the conversion routine
 * should handle without needing a custom {@link Converter} implementation.
 */
public class NumberConversions_toLocalDate_33_SBTest {

    /**
     * A very simple {@link Converter} that simply returns the source object
     * when the target type is {@link LocalDate}.  This allows the
     * {@code toLocalDate} method to accept a {@link LocalDate} directly
     * without throwing a {@code ClassCastException}.
     */
    private static final Converter IDENTITY_LOCALDATE_CONVERTER = (source, targetClass) -> {
        if (targetClass == LocalDate.class && source instanceof LocalDate) {
            @SuppressWarnings("unchecked")
            LocalDate result = (LocalDate) source;
            return (LocalDate) result;
        }
        // Let the conversion routine handle other types (return null)
        return null;
    };

    @Test
    public void testToLocalDate() {
        // 1. Direct LocalDate – should be returned unchanged.
        LocalDate ld = LocalDate.of(2022, 5, 10);
        assertEquals(ld, NumberConversions.toLocalDate(ld, IDENTITY_LOCALDATE_CONVERTER));

        // 2. LocalDateTime – only the date part should be kept.
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 10, 15, 30, 45);
        assertEquals(ld, NumberConversions.toLocalDate(ldt, null));

        // 3. ZonedDateTime – conversion should respect the zone and then drop the time.
        ZonedDateTime zdt = ZonedDateTime.of(2022, 5, 10, 23, 0, 0, 0, ZoneId.of("America/New_York"));
        assertEquals(ld, NumberConversions.toLocalDate(zdt, null));

        // 4. java.util.Date – interpreted in the default system zone.
        //    Create a Date that represents 2022‑05‑10 00:00:00 UTC.
        //    When the default zone is not UTC the date part may shift, so we
        //    normalise the expectation by converting via ZonedDateTime first.
        Date utilDate = Date.from(zdt.toInstant()); // same instant as the ZonedDateTime above
        LocalDate expectedFromDate = utilDate.toInstant()
                                             .atZone(ZoneId.systemDefault())
                                             .toLocalDate();
        assertEquals(expectedFromDate, NumberConversions.toLocalDate(utilDate, null));
    }
}
