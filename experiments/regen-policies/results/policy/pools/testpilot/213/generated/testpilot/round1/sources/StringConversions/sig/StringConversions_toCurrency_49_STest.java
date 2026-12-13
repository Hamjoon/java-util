package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.Currency;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toCurrency_49_STest {

    @Test
    public void testToCurrency() {
        // 1. Convert a valid ISO 4217 currency code string to a Currency instance
        Currency usdFromString = StringConversions.toCurrency("USD", null);
        assertNotNull("Currency should not be null for a valid code", usdFromString);
        assertEquals("Currency code should match", "USD", usdFromString.getCurrencyCode());

        // 2. Pass an existing Currency instance – the method should return the same instance
        Currency eur = Currency.getInstance("EUR");
        Currency eurFromCurrency = StringConversions.toCurrency(eur, null);
        assertSame("When a Currency is supplied it should be returned unchanged", eur, eurFromCurrency);

        // 3. Verify that the method is tolerant of leading/trailing whitespace
        Currency gbpFromString = StringConversions.toCurrency("  GBP  ", null);
        assertNotNull(gbpFromString);
        assertEquals("GBP", gbpFromString.getCurrencyCode());

        // 4. Ensure that a null input yields null output (no exception)
        Currency nullResult = StringConversions.toCurrency(null, null);
        assertNull("Null input should produce null output", nullResult);
    }
}
