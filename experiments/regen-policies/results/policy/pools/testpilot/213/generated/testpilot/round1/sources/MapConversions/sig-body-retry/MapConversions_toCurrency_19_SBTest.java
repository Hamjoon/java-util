package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Currency;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toCurrency(Object, Converter)}.
 */
public class MapConversions_toCurrency_19_SBTest {

    @Test
    public void testToCurrency() {
        // Arrange – a mock Converter (the conversion logic for Currency does not need it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Map containing a valid ISO 4217 currency code should produce the matching Currency.
        //    MapConversions expects the key to be either "value" or "_v".
        Map<String, Object> codeMap = new HashMap<>();
        codeMap.put("value", "USD");               // <-- correct key for MapConversions
        Currency fromCode = MapConversions.toCurrency(codeMap, mockConverter);
        assertEquals(Currency.getInstance("USD"), fromCode);

        // 2. Passing an already‑converted Currency should be returned unchanged (identity).
        Currency usd = Currency.getInstance("USD");
        Currency fromCurrency = MapConversions.toCurrency(usd, mockConverter);
        assertSame(usd, fromCurrency);

        // 3. A map that does not contain any recognised currency keys should yield null.
        Map<String, Object> badMap = new HashMap<>();
        badMap.put("foo", "bar");                  // no "value" or "_v" key
        Currency fromBad = MapConversions.toCurrency(badMap, mockConverter);
        assertNull(fromBad);
    }
}
