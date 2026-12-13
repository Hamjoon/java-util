package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;

import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class SafeSimpleDateFormat_hashCode_12_SUTest {

    @Test
    public void testHashCode() {
        // Same pattern, default locale & timezone -> equal hash codes
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy-MM-dd");

        int hash1 = sdf1.hashCode();
        int hash2 = sdf2.hashCode();

        assertEquals("Hash codes should be equal for identical formatters", hash1, hash2);
        // Re‑calling hashCode must return the same value
        assertEquals("Hash code must be stable across calls", hash1, sdf1.hashCode());

        // Different pattern -> different hash code
        SafeSimpleDateFormat sdfDiffPattern = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertNotEquals("Different pattern should produce different hash code",
                hash1, sdfDiffPattern.hashCode());

        // Same pattern but different locale -> different hash code
        SafeSimpleDateFormat sdfDiffLocale = new SafeSimpleDateFormat("yyyy-MM-dd");
        // Choose a locale that is unlikely to be the JVM default
        sdfDiffLocale.setLocale(Locale.GERMANY);
        assertNotEquals("Different locale should produce different hash code",
                hash1, sdfDiffLocale.hashCode());

        // Same pattern & locale but different timezone -> different hash code
        SafeSimpleDateFormat sdfDiffTZ = new SafeSimpleDateFormat("yyyy-MM-dd");
        sdfDiffTZ.setLocale(Locale.GERMANY);
        // Choose a timezone that is unlikely to be the JVM default
        sdfDiffTZ.setTimeZone(TimeZone.getTimeZone("GMT+02:00"));
        assertNotEquals("Different timezone should produce different hash code",
                hash1, sdfDiffTZ.hashCode());
    }
}
