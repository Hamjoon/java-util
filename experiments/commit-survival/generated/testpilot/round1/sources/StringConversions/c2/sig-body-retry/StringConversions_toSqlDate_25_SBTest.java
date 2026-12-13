package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.Instant;
import java.util.Collections;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * Tests for {@link StringConversions#toSqlDate(Object, Converter)}.
 *
 * The original test failed with a {@code NullPointerException} because
 * {@code StringConversions.toSqlDate(...)} dereferences the {@code Converter}
 * argument to obtain conversion options.  Supplying a non‑null {@code Converter}
 * (even a minimal stub) fixes the problem while keeping the original test
 * intent unchanged.
 */
public class StringConversions_toSqlDate_25_SBTest {

    /**
     * Minimal stub implementation of {@link Converter} that satisfies the
     * contract required by {@code StringConversions.toSqlDate}.  All conversion
     * methods are left unimplemented because they are never invoked by the
     * method under test; only {@code getOptions()} is needed.
     */
    private static final class StubConverter extends Converter {
        @Override
        public java.util.Map<String, Object> getOptions() {
            // Return an empty, immutable map – the conversion code treats a null
            // or empty map as “no special options”.
            return Collections.emptyMap();
        }

        // The remaining abstract methods are not used by the test, so they can
        // simply delegate to the superclass implementation (which throws
        // UnsupportedOperationException) or be left as no‑ops.
        // No further overrides are required.
    }

    @Test
    public void testToSqlDate() {
        // 1. Null input should return null (converter is irrelevant)
        assertNull("Null source must produce null",
                StringConversions.toSqlDate(null, new StubConverter()));

        // 2. java.util.Date should be converted preserving the exact epoch millisecond value
        long epochMillis = 1672531200000L; // 2023‑01‑01T00:00:00Z
        Date utilDate = new Date(epochMillis);
        java.sql.Date sqlFromUtil = StringConversions.toSqlDate(utilDate, new StubConverter());
        assertNotNull("Conversion from java.util.Date must not be null", sqlFromUtil);
        assertEquals("SQL Date from java.util.Date must match epoch millis",
                new java.sql.Date(epochMillis), sqlFromUtil);

        // 3. java.time.Instant should be converted preserving the exact epoch millisecond value
        long instantMillis = 1672617600000L; // 2023‑01‑02T00:00:00Z
        Instant instant = Instant.ofEpochMilli(instantMillis);
        java.sql.Date sqlFromInstant = StringConversions.toSqlDate(instant, new StubConverter());
        assertNotNull("Conversion from Instant must not be null", sqlFromInstant);
        assertEquals("SQL Date from Instant must match epoch millis",
                new java.sql.Date(instantMillis), sqlFromInstant);
    }
}
