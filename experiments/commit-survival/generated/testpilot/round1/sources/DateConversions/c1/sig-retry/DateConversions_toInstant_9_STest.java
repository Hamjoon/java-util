package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toInstant(Object, Converter)}.
 */
public class DateConversions_toInstant_9_STest {

    @Test
    public void testToInstant() {
        // --------------------------------------------------------------------
        // 1) Direct conversion of a java.util.Date (no Converter needed)
        // --------------------------------------------------------------------
        long epochMillis = 1_622_548_800_000L; // 2021-06-01T12:00:00Z
        Date javaDate = new Date(epochMillis);
        Instant expectedFromDate = Instant.ofEpochMilli(epochMillis);

        Instant resultFromDate = DateConversions.toInstant(javaDate, null);
        assertThat("Instant derived from java.util.Date should match epoch millis",
                resultFromDate, is(expectedFromDate));

        // --------------------------------------------------------------------
        // 2) Conversion of an ISO‑8601 string representation (no Converter needed)
        // --------------------------------------------------------------------
        String isoString = "2021-06-01T12:00:00Z";
        Instant expectedFromString = Instant.parse(isoString);

        // The method should be able to parse a CharSequence directly.
        Instant resultFromString = DateConversions.toInstant(isoString, null);
        assertThat("Instant derived from ISO‑8601 string should match expected",
                resultFromString, is(expectedFromString));
    }
}
