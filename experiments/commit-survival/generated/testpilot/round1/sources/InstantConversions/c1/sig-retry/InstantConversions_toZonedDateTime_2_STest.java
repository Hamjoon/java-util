package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link InstantConversions#toZonedDateTime(Object, Converter)}.
 *
 * The original test passed {@code null} as the {@link Converter} argument, which caused a
 * {@code NullPointerException} inside {@code InstantConversions.toZonedDateTime} because the
 * implementation unconditionally calls {@code converter.getOptions()}.  The fix is to supply a
 * mock {@link Converter} that returns a non‑null options map (an empty {@link CompactLinkedMap})
 * for the first two conversion scenarios and is also used for the fallback conversion test.
 */
public class InstantConversions_toZonedDateTime_2_STest {

    @Test
    public void testToZonedDateTime() {
        // ----------------------------------------------------------------------
        // 1. Prepare a mock Converter that safely handles the internal calls made
        //    by InstantConversions.toZonedDateTime.
        // ----------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // The library expects a non‑null options map; an empty map is sufficient.
        Mockito.when(mockConverter.getOptions()).thenReturn(new CompactLinkedMap<>());

        // ----------------------------------------------------------------------
        // 2. Convert an Instant – should become a ZonedDateTime in the system
        //    default zone.
        // ----------------------------------------------------------------------
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZonedDateTime expectedFromInstant = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());

        ZonedDateTime actualFromInstant = InstantConversions.toZonedDateTime(instant, mockConverter);
        assertEquals("Instant should be converted to ZonedDateTime using system default zone",
                     expectedFromInstant, actualFromInstant);

        // ----------------------------------------------------------------------
        // 3. Convert a java.util.Date – should produce the same ZonedDateTime as the
        //    Instant above.
        // ----------------------------------------------------------------------
        Date date = Date.from(instant);
        ZonedDateTime actualFromDate = InstantConversions.toZonedDateTime(date, mockConverter);
        assertEquals("Date should be converted to the same ZonedDateTime as the equivalent Instant",
                     expectedFromInstant, actualFromDate);

        // ----------------------------------------------------------------------
        // 4. Fallback to a custom Converter for an unknown type.
        // ----------------------------------------------------------------------
        Object unknown = new Object();
        ZonedDateTime fallbackZdt = ZonedDateTime.of(2025, 5, 15, 10, 20, 30, 0, ZoneId.of("UTC"));

        // Configure the mock to return the fallback value when asked to convert the unknown object.
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(fallbackZdt);

        ZonedDateTime actualFromUnknown = InstantConversions.toZonedDateTime(unknown, mockConverter);
        assertEquals("When the source type is unknown, the provided Converter should be used",
                     fallbackZdt, actualFromUnknown);

        // Verify that the mock's convert method was invoked exactly once for the unknown case.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(unknown), Mockito.eq(ZonedDateTime.class));
    }
}
