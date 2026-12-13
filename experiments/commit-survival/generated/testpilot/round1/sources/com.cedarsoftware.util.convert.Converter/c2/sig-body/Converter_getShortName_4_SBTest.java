package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getShortName_4_SBTest {

    @Test
    public void testGetShortName() {
        // Regular class should return its simple name
        String stringShortName = Converter.getShortName(String.class);
        assertEquals("String", stringShortName);

        // java.sql.Date is a special case – it should return the fully‑qualified name
        String sqlDateShortName = Converter.getShortName(java.sql.Date.class);
        assertEquals("java.sql.Date", sqlDateShortName);
    }
}
