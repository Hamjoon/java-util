package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.ZonedDateTime;

/**
 * Tests for {@link NumberConversions#toZonedDateTime(Object, Converter)}.
 */
public class NumberConversions_toZonedDateTime_35_STest {

    @Test
    public void testToZonedDateTime() {
        // ------------------------------------------------------------
        // Scenario 1 – the source object is already a ZonedDateTime.
        // The method should return the same instance and must NOT invoke
        // the supplied Converter.
        // ------------------------------------------------------------
        ZonedDateTime alreadyZdt = ZonedDateTime.parse("2022-12-31T23:59:59Z");
        Converter unusedConverter = Mockito.mock(Converter.class);

        ZonedDateTime resultFromZdt = NumberConversions.toZonedDateTime(alreadyZdt, unusedConverter);
        assertSame("When the input is a ZonedDateTime the same instance must be returned",
                alreadyZdt, resultFromZdt);
        // Verify that the converter was never called.
        Mockito.verifyNoInteractions(unusedConverter);

        // ------------------------------------------------------------
        // Scenario 2 – the source object is a String that the Converter can
        // turn into a ZonedDateTime. The method must delegate to the
        // Converter and return the value supplied by it.
        // ------------------------------------------------------------
        String isoString = "2023-01-01T12:00:00Z";
        ZonedDateTime expectedZdt = ZonedDateTime.parse(isoString);

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // The library's Converter contract is <T> T convert(Object from, Class<T> to)
        Mockito.when(mockConverter.convert(isoString, ZonedDateTime.class)).thenReturn(expectedZdt);

        ZonedDateTime resultFromString = NumberConversions.toZonedDateTime(isoString, mockConverter);
        assertEquals("The ZonedDateTime returned must be the one supplied by the Converter",
                expectedZdt, resultFromString);
        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(isoString, ZonedDateTime.class);
    }
}
