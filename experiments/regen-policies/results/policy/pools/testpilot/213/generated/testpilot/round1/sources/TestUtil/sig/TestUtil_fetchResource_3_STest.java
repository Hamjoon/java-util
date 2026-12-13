package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_fetchResource_3_STest {

    @Test
    public void testFetchResource() {
        // Attempt to fetch a resource that does not exist.
        // According to the contract of TestUtil.fetchResource(String),
        // a missing resource should result in a null return value.
        String missing = TestUtil.fetchResource("this_resource_does_not_exist_12345.txt");
        assertNull("fetchResource should return null when the resource cannot be found", missing);
    }
}
