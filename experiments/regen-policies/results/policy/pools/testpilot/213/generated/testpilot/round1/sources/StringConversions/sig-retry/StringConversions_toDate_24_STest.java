package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

/**
 * Tests for {@link StringConversions#toDate(Object, Converter)}.
 *
 * The original test failed with a {@code ClassCastException} because
 * {@code StringConversions.toDate(..)} attempted to treat a {@code Date}
 * (or {@code Long}) as a {@code String}.  Supplying a {@link Converter}
 * implementation that knows how to handle those types resolves the problem.
 */
public class StringConversions_toDate_24_STest {

    /**
     * Simple {@link Converter} implementation that can convert an {@code Object}
     * to a {@code java.util.Date}.  It supports:
     * <ul>
     *   <li>{@code Date} – returned unchanged</li>
     *   <li>{@code Number} – interpreted as epoch milliseconds</li>
     *   <li>{@code String} – parsed as an ISO‑8601 date using {@link DateUtilities}</li>
     * </ul>
     */
    private static final Converter DATE_CONVERTER = new Converter() {
        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> target) {
            if (target != Date.class) {
                throw new IllegalArgumentException("Only Date conversion is supported");
            }

            if (source instanceof Date) {
                return (T) source;                     // already a Date
            }
            if (source instanceof Number) {
                return (T) new Date(((Number) source).longValue()); // epoch millis
            }
            if (source instanceof String) {
                return (T) DateUtilities.parseDate((String) source); // ISO‑8601
            }

            throw new IllegalArgumentException(
                    "Cannot convert type " + source.getClass() + " to Date");
        }
    };

    @Test
    public void testToDate() {
        // 1) Passing a java.util.Date should return an equal Date (same instant)
        Date now = new Date();
        Date resultNow = StringConversions.toDate(now, DATE_CONVERTER);
        assertEquals("Date instance should be returned unchanged", now, resultNow);

        // 2) Passing a Long (epoch milliseconds) should be converted to a Date with the same instant
        long epoch = 1609459200000L; // 2021‑01‑01 00:00:00 UTC
        Date expectedFromLong = new Date(epoch);
        Date resultFromLong = StringConversions.toDate(epoch, DATE_CONVERTER);
        assertEquals("Long epoch should be converted to the correct Date", expectedFromLong, resultFromLong);

        // 3) Passing an ISO‑8601 date‑time string should be parsed correctly
        String isoString = "2021-01-01T00:00:00Z";
        Date expectedFromString = DateUtilities.parseDate(isoString);
        Date resultFromString = StringConversions.toDate(isoString, DATE_CONVERTER);
        assertEquals("ISO‑8601 string should be parsed to the correct Date", expectedFromString, resultFromString);
    }
}
