package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Duration;

import static org.junit.Assert.assertEquals;

public class DurationConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // Direct java.time.Duration – seconds are returned as a double
        assertEquals(5.0, DurationConversions.toDouble(Duration.ofSeconds(5), null), 0.000001);
        // Millisecond precision – should be expressed in seconds with fraction
        assertEquals(1.5, DurationConversions.toDouble(Duration.ofMillis(1500), null), 0.000001);

        // Prepare a mock Converter for non‑Duration inputs (String and custom object)
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        // Mock conversion of string representations to Duration
        Mockito.when(mockConverter.convert("2.5s", Duration.class)).thenReturn(Duration.ofMillis(2500));
        Mockito.when(mockConverter.convert("2m", Duration.class)).thenReturn(Duration.ofMinutes(2));

        // Mock conversion of a custom object to a Duration of 7 seconds
        Object custom = new Object();
        Mockito.when(mockConverter.convert(custom, Duration.class)).thenReturn(Duration.ofSeconds(7));

        // String representations (seconds, minutes, etc.) – now use the mock converter
        assertEquals(2.5, DurationConversions.toDouble("2.5s", mockConverter), 0.000001);
        assertEquals(120.0, DurationConversions.toDouble("2m", mockConverter), 0.000001);

        // Numeric values – should be converted to double directly without a converter
        assertEquals(3.0, DurationConversions.toDouble(Integer.valueOf(3), null), 0.000001);
        assertEquals(4.75, DurationConversions.toDouble(Double.valueOf(4.75), null), 0.000001);

        // When the object is not directly convertible, the supplied Converter should be used.
        double converted = DurationConversions.toDouble(custom, mockConverter);
        assertEquals(7.0, converted, 0.000001);

        // Verify that the mock converter was actually invoked for each non‑Duration case
        Mockito.verify(mockConverter).convert("2.5s", Duration.class);
        Mockito.verify(mockConverter).convert("2m", Duration.class);
        Mockito.verify(mockConverter).convert(custom, Duration.class);
    }
}
