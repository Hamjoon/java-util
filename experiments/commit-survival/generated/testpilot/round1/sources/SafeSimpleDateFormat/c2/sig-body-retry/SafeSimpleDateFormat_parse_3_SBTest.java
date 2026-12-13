package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Tests for {@link SafeSimpleDateFormat#parse(String, ParsePosition)}.
 * The test covers:
 * <ul>
 *   <li>Successful full parse</li>
 *   <li>Successful partial parse (extra characters after a valid date)</li>
 *   <li>Failed parse (invalid input) and proper error index handling</li>
 *   <li>Failed parse when the month is out of range (strict parsing)</li>
 * </ul>
 */
public class SafeSimpleDateFormat_parse_3_SBTest {

    @Test
    public void testParse() throws Exception {
        // Arrange – a thread‑safe formatter for the ISO‑like pattern
        SafeSimpleDateFormat safeFmt = new SafeSimpleDateFormat("yyyy-MM-dd");
        // Ensure strict parsing – otherwise month 13 would roll over to the next year
        safeFmt.setLenient(false);

        SimpleDateFormat referenceFmt = new SimpleDateFormat("yyyy-MM-dd");
        referenceFmt.setLenient(false); // make reference strict

        // -----------------------------------------------------------------
        // 1. Full, correct date string
        // -----------------------------------------------------------------
        String fullDate = "2023-08-15";
        ParsePosition posFull = new ParsePosition(0);
        Date resultFull = safeFmt.parse(fullDate, posFull);

        // Expected date using a known‑good formatter
        Date expectedFull = referenceFmt.parse(fullDate);

        assertNotNull("Full parse should return a non‑null Date", resultFull);
        assertEquals("Full parse should produce the same instant as reference", expectedFull, resultFull);
        assertEquals("ParsePosition index should be at end of string after full parse",
                fullDate.length(), posFull.getIndex());
        assertEquals("ParsePosition error index should be -1 after successful parse", -1, posFull.getErrorIndex());

        // -----------------------------------------------------------------
        // 2. Partial parse – valid date followed by junk
        // -----------------------------------------------------------------
        String partialDate = "2023-08-15XYZ";
        ParsePosition posPartial = new ParsePosition(0);
        Date resultPartial = safeFmt.parse(partialDate, posPartial);
        Date expectedPartial = referenceFmt.parse(fullDate); // same date as before

        assertNotNull("Partial parse should still return a Date", resultPartial);
        assertEquals("Partial parse should produce the same instant as reference", expectedPartial, resultPartial);
        assertEquals("ParsePosition index should stop at the end of the parsed date",
                fullDate.length(), posPartial.getIndex());
        assertEquals("ParsePosition error index should be -1 after successful partial parse", -1, posPartial.getErrorIndex());

        // -----------------------------------------------------------------
        // 3. Invalid parse – completely unparsable string
        // -----------------------------------------------------------------
        String invalid = "not-a-date";
        ParsePosition posInvalid = new ParsePosition(0);
        Date resultInvalid = safeFmt.parse(invalid, posInvalid);

        assertNull("Parse of an invalid string should return null", resultInvalid);
        // SimpleDateFormat sets errorIndex to the index where parsing failed (0 here)
        assertEquals("ParsePosition error index should be set to the failure point", 0, posInvalid.getErrorIndex());
        // Index should remain unchanged (still 0) because nothing was consumed
        assertEquals("ParsePosition index should remain at start after failure", 0, posInvalid.getIndex());

        // -----------------------------------------------------------------
        // 4. Invalid month – lenient parsing is disabled in SafeSimpleDateFormat,
        //    so it should behave like the reference formatter.
        // -----------------------------------------------------------------
        String badMonth = "2023-13-01";
        ParsePosition posBadMonth = new ParsePosition(0);
        Date resultBadMonth = safeFmt.parse(badMonth, posBadMonth);
        Date expectedBadMonth = null;
        try {
            expectedBadMonth = referenceFmt.parse(badMonth);
        } catch (Exception ignored) {
        }

        assertNull("Parse with an out‑of‑range month should return null", resultBadMonth);
        // The error index is typically the position of the offending month component (5)
        assertEquals("ParsePosition error index should point to the offending month", 5, posBadMonth.getErrorIndex());
        assertEquals("ParsePosition index should stay at start after failure", 0, posBadMonth.getIndex());
    }
}
