package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;

public class UniqueIdGenerator_getInstant19_6_STest {

    @Test
    public void testGetInstant19() {
        // Capture the time just before the ID is generated
        Instant before = Instant.now();

        // Generate a 19‑digit unique ID
        long uniqueId19 = UniqueIdGenerator.getUniqueId19();

        // Extract the Instant from the generated ID
        Instant extracted = UniqueIdGenerator.getInstant19(uniqueId19);

        // Capture the time just after the ID is generated
        Instant after = Instant.now();

        // The extracted Instant must lie between the two captured Instants
        assertFalse("Extracted instant is before the generation window", extracted.isBefore(before));
        assertFalse("Extracted instant is after the generation window", extracted.isAfter(after));
    }
}
