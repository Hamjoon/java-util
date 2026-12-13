package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toAtomicLong_8_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Convert a ZonedDateTime – the result should be the epoch‑millis wrapped in an AtomicLong
        ZonedDateTime zdt = ZonedDateTime.of(2020, 1, 2, 3, 4, 5, 0, ZoneId.of("UTC"));
        long expectedMillis = zdt.toInstant().toEpochMilli();

        AtomicLong fromZdt = ZonedDateTimeConversions.toAtomicLong(zdt, null);
        assertNotNull("AtomicLong from ZonedDateTime must not be null", fromZdt);
        assertEquals("AtomicLong value from ZonedDateTime is incorrect", expectedMillis, fromZdt.get());

        // 2. Convert a plain Long – use the generic Converter which knows how to wrap a Long into an AtomicLong
        Long plainLong = 123456789L;
        AtomicLong fromLong = Converter.convert(plainLong, AtomicLong.class);
        assertNotNull("AtomicLong from Long must not be null", fromLong);
        assertEquals("AtomicLong value from Long is incorrect", plainLong.longValue(), fromLong.get());

        // 3. Convert a String that represents a number – the generic Converter parses the string and wraps it
        String numericString = "987654321";
        AtomicLong fromString = Converter.convert(numericString, AtomicLong.class);
        assertNotNull("AtomicLong from numeric String must not be null", fromString);
        assertEquals("AtomicLong value from numeric String is incorrect",
                Long.parseLong(numericString), fromString.get());

        // 4. Null input should result in null output (no NPE)
        assertNull("AtomicLong from null should be null", ZonedDateTimeConversions.toAtomicLong(null, null));
    }
}
