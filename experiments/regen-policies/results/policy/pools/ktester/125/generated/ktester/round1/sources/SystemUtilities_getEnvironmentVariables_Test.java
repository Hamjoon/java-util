package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Predicate;
import static org.junit.jupiter.api.Assertions.*;
import java.security.Permission;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_getEnvironmentVariables_Test {

    /**
     * Snapshot of the real environment taken before each test.
     */
    private Map<String, String> realEnv;

    @BeforeEach
    void setupBeforeEach() {
        // Capture a copy of the current environment.  The map returned by
        // System.getenv() is unmodifiable, so we copy it into a mutable map.
        realEnv = new LinkedHashMap<>(System.getenv());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean‑up; the method under test does not modify any state.
        realEnv = null;
    }

    @Test
    void getEnvironmentVariables_returnsAllWhenFilterIsNull() {
        // Act
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(null);
        // Assert – the result must contain every entry that the real environment has.
        assertEquals(realEnv.size(), result.size(), "Result size should match the size of the real environment");
        assertTrue(result.entrySet().containsAll(realEnv.entrySet()), "All environment entries must be present when filter is null");
        // The implementation uses a LinkedHashMap – verify the concrete type.
        assertTrue(result instanceof LinkedHashMap, "Result map should be a LinkedHashMap to preserve insertion order");
    }

    @Test
    void getEnvironmentVariables_filtersByKey() {
        // Choose a key that is guaranteed to exist on most platforms.
        // If none is found, the test is skipped (cannot make a reliable assertion).
        Optional<String> optionalKey = realEnv.keySet().stream().findFirst();
        assumeTrue(optionalKey.isPresent(), "No environment variable available to test filtering");
        String knownKey = optionalKey.get();
        // Filter that only accepts the known key.
        Predicate<String> filter = key -> key.equals(knownKey);
        // Act
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(filter);
        // Assert
        assertEquals(1, result.size(), "Only the matching key should be present");
        assertTrue(result.containsKey(knownKey), "Result must contain the filtered key");
        assertEquals(realEnv.get(knownKey), result.get(knownKey), "Value for the filtered key must match the real environment");
    }

    @Test
    void getEnvironmentVariables_filterMatchesNone_returnsEmptyMap() {
        // Predicate that never matches any key.
        Predicate<String> filter = key -> false;
        // Act
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(filter);
        // Assert
        assertTrue(result.isEmpty(), "When filter matches nothing the map should be empty");
        assertTrue(result instanceof LinkedHashMap, "Even an empty result should be a LinkedHashMap");
    }

    @Test
    void getEnvironmentVariables_filterIsCaseSensitive() {
        // Take a known key (if any) and create a case‑different version.
        Optional<String> optionalKey = realEnv.keySet().stream().findFirst();
        assumeTrue(optionalKey.isPresent(), "No environment variable available to test case sensitivity");
        String knownKey = optionalKey.get();
        String tempKey = knownKey.toUpperCase(Locale.ROOT);
        if (tempKey.equals(knownKey)) {
            // If the key is already upper‑case, make it lower‑case instead.
            tempKey = knownKey.toLowerCase(Locale.ROOT);
        }
        // must be effectively final for the lambda
        final String differentCaseKey = tempKey;
        // Predicate that matches the altered‑case key.
        Predicate<String> filter = key -> key.equals(differentCaseKey);
        // Act
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(filter);
        // Assert – because System.getenv() keys are case‑sensitive on most OSes,
        // the result should be empty when the case does not match.
        assertTrue(result.isEmpty(), "Filter should be case‑sensitive; a mismatched case must yield no entries");
    }

    @Test
    void getEnvironmentVariables_filterMatchesSingleKnownVariable_PATH() {
        // "PATH" is a common variable but may be absent on some platforms.
        assumeTrue(realEnv.containsKey("PATH") || realEnv.keySet().stream().anyMatch(k -> k.equalsIgnoreCase("PATH")), "No PATH variable present – cannot test this scenario.");
        Predicate<String> filter = key -> key.equals("PATH");
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(filter);
        // If the exact key is present we expect one entry, otherwise empty.
        if (realEnv.containsKey("PATH")) {
            assertEquals(1, result.size(), "Expected exactly one entry for PATH");
            assertEquals(realEnv.get("PATH"), result.get("PATH"));
        } else {
            assertTrue(result.isEmpty(), "PATH not present in environment – result should be empty");
        }
        assertTrue(result instanceof LinkedHashMap);
    }

    @Test
    void getEnvironmentVariables_filterAlwaysTrueBehavesLikeNullFilter() {
        Predicate<String> filter = key -> true;
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(filter);
        assertEquals(realEnv.size(), result.size(), "When filter always returns true the size must equal the real environment size");
        assertTrue(result.entrySet().containsAll(realEnv.entrySet()), "All entries must be present");
        assertTrue(result instanceof LinkedHashMap);
    }

    @Test
    void getEnvironmentVariables_filterStartsWithJAVA() {
        Predicate<String> filter = key -> key.startsWith("JAVA");
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(filter);
        // Expected keys computed from the snapshot.
        Set<String> expectedKeys = realEnv.keySet().stream().filter(k -> k.startsWith("JAVA")).collect(Collectors.toSet());
        assertEquals(expectedKeys.size(), result.size(), "Number of entries with keys starting with JAVA should match expectation");
        assertTrue(result.keySet().containsAll(expectedKeys), "Result must contain all keys that start with JAVA");
        assertTrue(result instanceof LinkedHashMap);
    }

    @Test
    void getEnvironmentVariables_predicateInvokedForEveryEntry() {
        AtomicInteger counter = new AtomicInteger(0);
        Predicate<String> filter = key -> {
            counter.incrementAndGet();
            // keep everything
            return true;
        };
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(filter);
        assertEquals(realEnv.size(), result.size(), "Result size must equal the real environment size");
        assertEquals(realEnv.size(), counter.get(), "Predicate should be invoked exactly once per environment entry");
        assertTrue(result instanceof LinkedHashMap);
    }

    @Test
    void getEnvironmentVariables_predicateThrowsIllegalStateException() {
        // The predicate throws when it sees the key "HOME".
        Predicate<String> filter = key -> {
            if ("HOME".equals(key)) {
                throw new IllegalStateException("boom");
            }
            return true;
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> SystemUtilities.getEnvironmentVariables(filter), "Exception from predicate must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getEnvironmentVariables_caseInsensitiveFilterForPATH() {
        // Use equalsIgnoreCase to match PATH irrespective of case.
        Predicate<String> filter = key -> key.equalsIgnoreCase("PATH");
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(filter);
        // Determine the actual key name used in the environment (could be PATH, Path, etc.).
        Optional<String> actualKey = realEnv.keySet().stream().filter(k -> k.equalsIgnoreCase("PATH")).findFirst();
        if (actualKey.isPresent()) {
            assertEquals(1, result.size(), "Exactly one entry should match case‑insensitive PATH");
            assertTrue(result.containsKey(actualKey.get()));
            assertEquals(realEnv.get(actualKey.get()), result.get(actualKey.get()));
        } else {
            assertTrue(result.isEmpty(), "No PATH‑like variable present – result should be empty");
        }
        assertTrue(result instanceof LinkedHashMap);
    }

    @Test
    void getEnvironmentVariables_filterKeyLengthGreaterThan10() {
        Predicate<String> filter = key -> key.length() > 10;
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(filter);
        Set<String> expectedKeys = realEnv.keySet().stream().filter(k -> k.length() > 10).collect(Collectors.toSet());
        assertEquals(expectedKeys.size(), result.size(), "Only keys longer than 10 characters should be present");
        assertTrue(result.keySet().containsAll(expectedKeys));
        assertTrue(result instanceof LinkedHashMap);
    }

    @Test
    void getEnvironmentVariables_resultPreservesInsertionOrder() {
        // Use a filter that returns true for all entries to keep the original order.
        Predicate<String> filter = key -> true;
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(filter);
        // Build a list of keys from the original environment in iteration order.
        List<String> expectedOrder = new ArrayList<>(realEnv.keySet());
        List<String> actualOrder = new ArrayList<>(result.keySet());
        assertEquals(expectedOrder, actualOrder, "Iteration order of the result must match the order of System.getenv()");
        assertTrue(result instanceof LinkedHashMap);
    }

    @Test
    void getEnvironmentVariables_returnedMapIsMutableAndIndependent() {
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(null);
        // Mutate the returned map.
        result.put("NEW_VAR_FOR_TEST", "someValue");
        // Verify mutation succeeded.
        assertEquals("someValue", result.get("NEW_VAR_FOR_TEST"));
        // Ensure the real environment is untouched.
        assertFalse(System.getenv().containsKey("NEW_VAR_FOR_TEST"), "System.getenv() must not be affected by modifications to the returned map");
    }

    @Test
    void getEnvironmentVariables_propagatesSecurityException() {
        // Save the original security manager so we can restore it later.
        SecurityManager original = System.getSecurityManager();
        // Install a restrictive security manager that denies getenv().
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except RuntimePermission "getenv.*"
                if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv")) {
                    throw new SecurityException("Access to environment variables denied");
                }
            }
        });
        try {
            SecurityException ex = assertThrows(SecurityException.class, () -> SystemUtilities.getEnvironmentVariables(null), "SecurityException should propagate when getenv() is blocked");
            assertTrue(ex.getMessage().contains("denied"));
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests.
            System.setSecurityManager(original);
        }
    }

    @Test
    void getEnvironmentVariables_predicateThrowsNullPointerException() {
        Predicate<String> filter = key -> {
            if (key == null) {
                throw new NullPointerException("key is null");
            }
            return true;
        };
        NullPointerException ex = assertThrows(NullPointerException.class, () -> SystemUtilities.getEnvironmentVariables(filter), "NullPointerException from predicate must propagate");
        assertEquals("key is null", ex.getMessage());
    }

    @Test
    void getEnvironmentVariables_predicateThrowsIllegalArgumentException() {
        Predicate<String> filter = key -> {
            throw new IllegalArgumentException("bad argument");
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> SystemUtilities.getEnvironmentVariables(filter), "IllegalArgumentException from predicate must propagate");
        assertEquals("bad argument", ex.getMessage());
    }
}
