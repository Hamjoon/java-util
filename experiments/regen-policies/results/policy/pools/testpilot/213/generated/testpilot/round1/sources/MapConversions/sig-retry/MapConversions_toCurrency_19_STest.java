package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Currency;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toCurrency_19_STest {

    @Test
    public void testToCurrency() {
        // Arrange – a mock Converter for the fallback path
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert from a Map containing a currency code
        Map<String, Object> mapUsd = new HashMap<>();
        mapUsd.put("currencyCode", "USD");
        Currency fromMap = MapConversions.toCurrency(mapUsd, mockConverter);
        assertEquals(Currency.getInstance("USD"), fromMap);

        // 2. Convert from a Map containing a Locale (the conversion should use the Locale's currency)
        Map<String, Object> mapLocale = new HashMap<>();
        mapLocale.put("locale", Locale.JAPAN);
        Currency fromLocaleMap = MapConversions.toCurrency(mapLocale, mockConverter);
        assertEquals(Currency.getInstance(Locale.JAPAN), fromLocaleMap);

        // 3. Convert from null (expected to return null)
        assertNull(MapConversions.toCurrency(null, mockConverter));

        // 4. Fallback conversion using the supplied Converter for an unknown type
        Object unknown = new Object();
        Currency expectedFallback = Currency.getInstance("GBP");
        Mockito.when(mockConverter.convert(unknown, Currency.class)).thenReturn(expectedFallback);

        Currency fromUnknown = MapConversions.toCurrency(unknown, mockConverter);
        assertEquals(expectedFallback, fromUnknown);
        Mockito.verify(mockConverter).convert(unknown, Currency.class);
    }
}
