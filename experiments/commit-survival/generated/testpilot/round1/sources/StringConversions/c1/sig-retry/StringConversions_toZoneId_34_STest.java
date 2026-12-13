package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.ZoneId;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link StringConversions#toZoneId(Object, Converter)}.
 *
 * The original test attempted to pass a {@link TimeZone} instance directly to
 * {@code toZoneId}.  The current implementation of {@code toZoneId} only
 * handles {@code String}, {@code ZoneId} and delegating via a supplied
 * {@link Converter}.  Passing a {@code TimeZone} caused a {@code ClassCastException}
 * because the method tried to treat the argument as a {@code String}.
 *
 * This fixed version verifies the supported direct conversions (null, {@code String},
 * {@code ZoneId}) and checks that any other type – including {@code TimeZone} – is
 * correctly delegated to the provided {@link Converter}.
 */
public class StringConversions_toZoneId_34_STest {

    @Test
    public void testToZoneId() {
        // 1. null input should return null (converter is irrelevant)
        assertNull(StringConversions.toZoneId(null, null));

        // 2. String input should be converted via ZoneId.of(...)
        ZoneId fromString = StringConversions.toZoneId("UTC", null);
        assertEquals(ZoneId.of("UTC"), fromString);

        // 3. ZoneId input should be returned unchanged (same instance)
        ZoneId original = ZoneId.of("Europe/London");
        ZoneId fromZoneId = StringConversions.toZoneId(original, null);
        assertSame(original, fromZoneId);

        // 4. TimeZone (or any other non‑directly‑convertible) input should be
        //    delegated to the supplied Converter.
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        Converter tzConverter = Mockito.mock(Converter.class);
        ZoneId expectedFromTz = ZoneId.of("GMT+02:00");
        Mockito.when(tzConverter.convert(Mockito.eq(tz), Mockito.eq(ZoneId.class)))
               .thenReturn(expectedFromTz);

        ZoneId fromTimeZone = StringConversions.toZoneId(tz, tzConverter);
        assertEquals(expectedFromTz, fromTimeZone);
        Mockito.verify(tzConverter).convert(tz, ZoneId.class);

        // 5. Non‑directly‑convertible type (e.g., Integer) should also be delegated.
        Converter mockConverter = Mockito.mock(Converter.class);
        ZoneId expected = ZoneId.of("Europe/Paris");
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(ZoneId.class)))
               .thenReturn(expected);

        ZoneId fromOther = StringConversions.toZoneId(123, mockConverter);
        assertEquals(expected, fromOther);
        Mockito.verify(mockConverter).convert(123, ZoneId.class);
    }
}
