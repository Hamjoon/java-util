package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate19(long)}.
 */
public class UniqueIdGenerator_getDate19_4_STest {

    @Test
    public void testGetDate19() {
        // Capture the time just before the ID is generated
        long before = System.currentTimeMillis();

        // Generate a 19‑digit unique ID using the library under test
        long uniqueId19 = UniqueIdGenerator.getUniqueId19();

        // Extract the Date from the generated ID
        Date extractedDate = UniqueIdGenerator.getDate19(uniqueId19);

        // Capture the time just after the ID is generated
        long after = System.currentTimeMillis();

        // Verify that a non‑null Date is returned
        assertNotNull("The extracted Date should not be null", extractedDate);

        // Verify that the extracted timestamp falls within the generation window
        long extractedTime = extractedDate.getTime();
        assertTrue(
                "The extracted timestamp should be between the before and after timestamps",
                extractedTime >= before && extractedTime <= after
        );
    }
}
