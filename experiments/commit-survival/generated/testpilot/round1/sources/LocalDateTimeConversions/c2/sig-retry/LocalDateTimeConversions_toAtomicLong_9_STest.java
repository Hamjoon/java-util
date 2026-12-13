package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Fixed test for {@link LocalDateTimeConversions#toAtomicLong(Object, Converter)}.
 *
 * <p>The original test passed {@code null} as the {@code Converter} argument,
 * which caused a {@code NullPointerException} because the implementation
 * accesses {@code converter.getOptions()}.  This version creates a real
 * {@code Converter} instance (the default implementation provided by the
 * library) and uses it for all conversions.</p>
 */
public class LocalDateTimeConversions_toAtomicLong_9_STest {

    @Test
    public void testToAtomicLong() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // a Converter instance required by the conversion methods
            Converter converter = new Converter();

            // 1️⃣ Convert a LocalDateTime to AtomicLong (epoch milliseconds)
            LocalDateTime ldt = LocalDateTime.of(2020, 1, 2, 3, 4, 5, 0);
            AtomicLong atomicFromLdt = LocalDateTimeConversions.toAtomicLong(ldt, converter);
            long expectedMillis = ldt.atZone(ZoneId.of("UTC")).toInstant().toEpochMilli();
            assertEquals("AtomicLong value should match epoch milliseconds of the LocalDateTime",
                         expectedMillis, atomicFromLdt.get());

            // 2️⃣ Convert a plain Number (Long) to AtomicLong
            Long sourceNumber = 12345L;
            AtomicLong atomicFromNumber = LocalDateTimeConversions.toAtomicLong(sourceNumber, converter);
            assertEquals("AtomicLong value should equal the original long value",
                         sourceNumber.longValue(), atomicFromNumber.get());

            // 3️⃣ Convert a String representation of a number to AtomicLong
            String sourceString = "98765";
            AtomicLong atomicFromString = LocalDateTimeConversions.toAtomicLong(sourceString, converter);
            assertEquals("AtomicLong value should equal the parsed long value from String",
                         Long.parseLong(sourceString), atomicFromString.get());

        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalZone);
        }
    }
}
