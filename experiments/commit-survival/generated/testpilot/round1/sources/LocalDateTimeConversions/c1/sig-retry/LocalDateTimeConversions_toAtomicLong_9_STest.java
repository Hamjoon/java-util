package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

public class LocalDateTimeConversions_toAtomicLong_9_STest {

    @Test
    public void testToAtomicLong() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 1️⃣ Convert a LocalDateTime → AtomicLong (epoch milliseconds)
            LocalDateTime ldt = LocalDateTime.of(2020, 1, 1, 0, 0, 0);
            AtomicLong fromLdt = LocalDateTimeConversions.toAtomicLong(ldt, null);
            long expectedLdt = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            assertNotNull("AtomicLong from LocalDateTime should not be null", fromLdt);
            assertEquals("AtomicLong value from LocalDateTime is incorrect", expectedLdt, fromLdt.get());

            // 2️⃣ Convert a Number → AtomicLong
            Integer number = 42;
            AtomicLong fromNumber = LocalDateTimeConversions.toAtomicLong(number, null);
            assertNotNull("AtomicLong from Number should not be null", fromNumber);
            assertEquals("AtomicLong value from Number is incorrect", 42L, fromNumber.get());

            // 3️⃣ Convert a CharSequence using a mocked Converter
            Converter mockConverter = Mockito.mock(Converter.class);
            // The Converter API is generic: <T> T convertIfNecessary(Object source, Class<T> targetClass)
            // Use an explicit generic invocation to make Mockito happy.
            Mockito.when(mockConverter.<Long>convertIfNecessary("12345", Long.class)).thenReturn(12345L);
            AtomicLong fromString = LocalDateTimeConversions.toAtomicLong("12345", mockConverter);
            assertNotNull("AtomicLong from CharSequence should not be null", fromString);
            assertEquals("AtomicLong value from CharSequence is incorrect", 12345L, fromString.get());
            Mockito.verify(mockConverter).convertIfNecessary("12345", Long.class);

            // 4️⃣ Null input should yield null
            assertNull("Null input must return null", LocalDateTimeConversions.toAtomicLong(null, null));

        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
