package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Currency;
import java.util.Locale;

import static org.junit.Assert.*;

public class MapConversions_toCurrency_19_STest {

    @Test
    public void testToCurrency() {
        // Arrange – a mock Converter for the fallback path
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert from a String
        Currency fromString = MapConversions.toCurrency("USD", mockConverter);
        assertEquals(Currency.getInstance("USD"), fromString);

        // 2. Convert from an existing Currency instance (should be returned unchanged)
        Currency eur = Currency.getInstance("EUR");
        Currency fromCurrency = MapConversions.toCurrency(eur, mockConverter);
        assertSame(eur, fromCurrency);

        // 3. Convert from a Locale
        Currency fromLocale = MapConversions.toCurrency(Locale.JAPAN, mockConverter);
        assertEquals(Currency.getInstance(Locale.JAPAN), fromLocale);

        // 4. Convert from null (expected to return null)
        assertNull(MapConversions.toCurrency(null, mockConverter));

        // 5. Fallback conversion using the supplied Converter
        Object unknown = new Object();
        Currency expectedFallback = Currency.getInstance("GBP");
        Mockito.when(mockConverter.convert(unknown, Currency.class)).thenReturn(expectedFallback);

        Currency fromUnknown = MapConversions.toCurrency(unknown, mockConverter);
        assertEquals(expectedFallback, fromUnknown);
        Mockito.verify(mockConverter).convert(unknown, Currency.class);
    }
}
