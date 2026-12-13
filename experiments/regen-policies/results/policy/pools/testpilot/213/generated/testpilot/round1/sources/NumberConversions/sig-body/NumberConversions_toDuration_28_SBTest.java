package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.assertEquals;

public class NumberConversions_toDuration_28_SBTest {

    // A simple custom Number implementation that does not match any of the
    // instanceof checks in NumberConversions#toDuration, forcing the fallback path.
    private static class MyNumber extends Number {
        private final String value;

        MyNumber(String value) {
            this.value = value;
        }

        @Override
        public int intValue() {
            return (int) doubleValue();
        }

        @Override
        public long longValue() {
            return (long) doubleValue();
        }

        @Override
        public float floatValue() {
            return Float.parseFloat(value);
        }

        @Override
        public double doubleValue() {
            return Double.parseDouble(value);
        }

        @Override
        public String toString() {
            return value;
        }
    }

    @Test
    public void testToDuration() {
        // Whole‑number types – interpreted as milliseconds
        assertEquals(Duration.ofMillis(1500L),
                NumberConversions.toDuration(Long.valueOf(1500L), null));

        assertEquals(Duration.ofMillis(2000L),
                NumberConversions.toDuration(Integer.valueOf(2000), null));

        assertEquals(Duration.ofMillis(3000L),
                NumberConversions.toDuration(new BigInteger("3000"), null));

        assertEquals(Duration.ofMillis(4000L),
                NumberConversions.toDuration(new AtomicLong(4000L), null));

        assertEquals(Duration.ofMillis(5000L),
                NumberConversions.toDuration(new AtomicInteger(5000), null));

        // BigDecimal – interpreted as seconds (fractional allowed)
        assertEquals(Duration.ofSeconds(1, 500_000_000L),
                NumberConversions.toDuration(new BigDecimal("1.5"), null));

        // Double – interpreted as seconds (fractional allowed)
        assertEquals(Duration.ofSeconds(2, 750_000_000L),
                NumberConversions.toDuration(Double.valueOf(2.75), null));

        // Float – interpreted as seconds (fractional allowed)
        assertEquals(Duration.ofSeconds(3, 125_000_000L),
                NumberConversions.toDuration(Float.valueOf(3.125f), null));

        // Fallback – custom Number not matching any instanceof above,
        // uses the string representation as seconds.
        assertEquals(Duration.ofSeconds(4, 200_000_000L),
                NumberConversions.toDuration(new MyNumber("4.2"), null));
    }
}
