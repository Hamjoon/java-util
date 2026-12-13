package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getShortName_4_SBTest {

    @Test
    public void testGetShortName() {
        // Normal class should return its simple name
        assertEquals("String", Converter.getShortName(String.class));

        // java.sql.Date is a special case and should return the fully‑qualified name
        assertEquals("java.sql.Date", Converter.getShortName(java.sql.Date.class));
    }
}
