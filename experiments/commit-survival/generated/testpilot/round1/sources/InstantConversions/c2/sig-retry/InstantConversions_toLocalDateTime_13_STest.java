package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class InstantConversions_toLocalDateTime_13_STest {

    @Test
    public void testToLocalDateTime() {
        // ----- 1. Convert from java.time.Instant -----
        Instant instant = Instant.parse("2023-01-02T03:04:05Z");

        // a dummy converter – it should never be invoked for an Instant
        Converter dummyConverter = Mockito.mock(Converter.class);
        // stub the options to avoid NPE inside InstantConversions
        ConverterOptions dummyOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(dummyConverter.getOptions()).thenReturn(dummyOptions);
        Mockito.when(dummyOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        LocalDateTime fromInstant = InstantConversions.toLocalDateTime(instant, dummyConverter);
        LocalDateTime expectedFromInstant = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        assertEquals("Instant should be converted to LocalDateTime using the system default zone",
                expectedFromInstant, fromInstant);
        // verify that the dummy converter was not used for conversion
        Mockito.verifyNoInteractions(dummyConverter);

        // ----- 2. Pass‑through when the object is already a LocalDateTime -----
        LocalDateTime original = LocalDateTime.of(2022, 5, 10, 12, 30, 45);
        LocalDateTime passThrough = InstantConversions.toLocalDateTime(original, dummyConverter);
        assertSame("When the source is already a LocalDateTime the same instance must be returned",
                original, passThrough);

        // ----- 3. Fallback to the supplied Converter for an unknown type -----
        Object unknown = new Object();
        LocalDateTime fallbackResult = LocalDateTime.of(2000, 1, 1, 0, 0);
        Converter mockConverter = Mockito.mock(Converter.class);
        // stub options for the mock converter as well
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        Mockito.when(mockConverter.convert(unknown, LocalDateTime.class)).thenReturn(fallbackResult);

        LocalDateTime fromUnknown = InstantConversions.toLocalDateTime(unknown, mockConverter);
        assertSame("For an unsupported type the method must delegate to the provided Converter",
                fallbackResult, fromUnknown);
        Mockito.verify(mockConverter).convert(unknown, LocalDateTime.class);
    }
}
