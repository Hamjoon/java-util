package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.DateTimeException;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed unit test for {@link StringConversions#toZoneId(Object, Converter)}.
 * The original test failed because the {@code Converter} mock was set up
 * with a method signature that does not exist in the current version of the
 * library.  Instead of using Mockito we provide a minimal concrete
 * implementation of {@code Converter} that returns the expected value.
 */
public class StringConversions_toZoneId_34_STest {

    @Test
    public void testToZoneId() {
        // 1. null input should return null
        assertNull(StringConversions.toZoneId(null, null));

        // 2. Input already a ZoneId should be returned unchanged
        ZoneId utc = ZoneId.of("UTC");
        assertSame(utc, StringConversions.toZoneId(utc, null));

        // 3. String input should be parsed to a ZoneId
        ZoneId ny = StringConversions.toZoneId("America/New_York", null);
        assertEquals(ZoneId.of("America/New_York"), ny);

        // 4. java.util.TimeZone should be converted to a ZoneId with the same ID
        TimeZone tzParis = TimeZone.getTimeZone("Europe/Paris");
        ZoneId paris = StringConversions.toZoneId(tzParis, null);
        assertEquals(ZoneId.of("Europe/Paris"), paris);

        // 5. ZoneOffset (which extends ZoneId) should be returned as‑is
        ZoneOffset offset = ZoneOffset.ofHours(-5);
        ZoneId offsetResult = StringConversions.toZoneId(offset, null);
        assertSame(offset, offsetResult);

        // 6. Invalid zone string should throw DateTimeException
        try {
            StringConversions.toZoneId("Invalid/Zone", null);
            fail("Expected DateTimeException for an invalid zone ID");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(DateTimeException.class));
        }

        // 7. When a Converter is supplied, it should be used for non‑String objects
        class Dummy {}
        Dummy dummy = new Dummy();

        // Simple stub implementation of Converter that always returns "UTC" for String conversion
        Converter stubConverter = new Converter() {
            @Override
            public <T> T convertIfNecessary(Object source, Class<T> targetClass) {
                // In this test we only care about converting to String, so we return "UTC"
                return targetClass.cast("UTC");
            }
        };

        ZoneId fromConverter = StringConversions.toZoneId(dummy, stubConverter);
        assertEquals(ZoneId.of("UTC"), fromConverter);
    }
}
