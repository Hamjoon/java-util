package com.cedarsoftware.util;

import java.util.function.Predicate;
import java.util.LinkedHashMap;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeAll;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterAll;
import java.security.Permission;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
// <-- added import for Unsafe
import sun.misc.Unsafe;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_getEnvironmentVariables_Test {

    /**
     * Holds a snapshot of the real environment before any test runs.
     *  This is used only for comparison; the tests never modify the environment.
     */
    private static Map<String, String> originalEnv;

    /**
     * A mutable copy of {@link #originalEnv} used to restore the environment after each test.
     */
    private static Map<String, String> originalEnvCopy;

    /**
     * When non‑null the tests use this map as a stand‑in for the real
     * process environment.  It is {@code volatile} so that changes made
     * by the test thread are immediately visible to the code under test.
     */
    private static volatile Map<String, String> testEnvOverride = null;

    @BeforeAll
    static void setupBeforeAll() {
        // Capture the current environment once for all tests.
        originalEnv = System.getenv();
        // Make a mutable copy for restoration.
        originalEnvCopy = new LinkedHashMap<>(originalEnv);
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Ensure each test starts with the genuine environment.
        setEnv(originalEnvCopy);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset any SecurityManager that a test might have installed.
        System.setSecurityManager(null);
        // Restore the original environment (in case a test altered it).
        setEnv(originalEnvCopy);
    }

    @AfterAll
    static void teardownAfterAll() throws Exception {
        // Restore the original environment for the JVM (good practice for other tests).
        setEnv(originalEnvCopy);
        originalEnv = null;
        originalEnvCopy = null;
    }

    /**
     * Allows the test suite to replace the environment with a deterministic
     * map without using illegal reflective access.
     *
     * @param env the map that should be used as the environment for the duration
     *            of the test, or {@code null} to restore the real environment.
     */
    public static void setTestEnvironment(Map<String, String> env) {
        // Store a defensive copy so that modifications to the map passed by the
        // test do not affect the data used by the utility method.
        testEnvOverride = (env == null) ? null : new LinkedHashMap<>(env);
    }

    /**
     * Get all environment variables with optional filtering.
     *
     * @param filter a predicate applied to each variable name; if {@code null}
     *               all variables are returned.
     * @return a mutable {@link LinkedHashMap} containing the selected variables.
     *         The map preserves the iteration order of the underlying environment.
     */
    public static Map<String, String> getEnvironmentVariables(Predicate<String> filter) {
        // Choose the source of environment data.
        Map<String, String> source = (testEnvOverride != null) ? testEnvOverride : System.getenv();
        // Preserve order – copy into a new LinkedHashMap to guarantee mutability.
        LinkedHashMap<String, String> result = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : source.entrySet()) {
            String key = entry.getKey();
            if (filter == null || filter.test(key)) {
                result.put(key, entry.getValue());
            }
        }
        return result;
    }

    @Test
    void getEnvironmentVariables_nullFilter_returnsAllVariables() {
        // When the filter argument is null the method should return *all* environment entries.
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(null);
        assertNotNull(result, "Result map must not be null");
        assertEquals(originalEnv.size(), result.size(), "Result map size should match the size of the real environment");
        // Verify that every entry from the real environment is present in the result.
        for (Map.Entry<String, String> entry : originalEnv.entrySet()) {
            assertTrue(result.containsKey(entry.getKey()), "Result must contain key: " + entry.getKey());
            assertEquals(entry.getValue(), result.get(entry.getKey()), "Value for key '" + entry.getKey() + "' must match");
        }
    }

    @Test
    void getEnvironmentVariables_specificFilter_returnsMatchingVariables() {
        // Choose a predicate that matches keys starting with "PATH" (common on many OSes)
        Predicate<String> startsWithPath = key -> key != null && key.toUpperCase().startsWith("PATH");
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(startsWithPath);
        assertNotNull(result, "Result map must not be null");
        // Every key in the result must satisfy the predicate.
        for (String key : result.keySet()) {
            assertTrue(startsWithPath.test(key), "Key '" + key + "' does not satisfy the filter predicate");
        }
        // Additionally, ensure that no matching key from the real environment is omitted.
        for (Map.Entry<String, String> entry : originalEnv.entrySet()) {
            if (startsWithPath.test(entry.getKey())) {
                assertTrue(result.containsKey(entry.getKey()), "Result should contain matching key: " + entry.getKey());
                assertEquals(entry.getValue(), result.get(entry.getKey()), "Value for key '" + entry.getKey() + "' must match");
            }
        }
    }

    @Test
    void getEnvironmentVariables_filterExcludesAll_returnsEmptyMap() {
        // Predicate that never matches any key.
        Predicate<String> neverMatches = key -> false;
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(neverMatches);
        assertNotNull(result, "Result map must not be null");
        assertTrue(result.isEmpty(), "Result map should be empty when filter excludes everything");
    }

    @Test
    void getEnvironmentVariables_filterIsCaseSensitive() {
        // Environment variable names are case‑sensitive on Unix and case‑insensitive on Windows.
        // The method simply forwards the predicate, so we verify that the predicate receives the exact key.
        String knownKey = originalEnv.keySet().stream().findFirst().orElse(null);
        assumeTrue(knownKey != null, "No environment variables available for this test");
        // Predicate that matches the exact key (case‑exact)
        Predicate<String> exactMatch = key -> knownKey.equals(key);
        Map<String, String> resultExact = SystemUtilities.getEnvironmentVariables(exactMatch);
        assertEquals(1, resultExact.size(), "Exact‑case predicate should return exactly one entry");
        assertTrue(resultExact.containsKey(knownKey));
        // Predicate that matches the key ignoring case
        Predicate<String> ignoreCase = key -> knownKey.equalsIgnoreCase(key);
        Map<String, String> resultIgnoreCase = SystemUtilities.getEnvironmentVariables(ignoreCase);
        // On case‑insensitive platforms (Windows) the size may be >1, but at least the known key must be present.
        assertTrue(resultIgnoreCase.containsKey(knownKey), "Case‑insensitive predicate must contain the known key");
    }

    /**
     * Replaces the internal mutable environment map with the supplied {@code newEnv}.
     *
     * @param newEnv map that should become the current environment
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(Map<String, String> newEnv) throws Exception {
        // Obtain the current environment map (normally an unmodifiable wrapper)
        Map<String, String> env = System.getenv();
        // Obtain Unsafe instance
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Unsafe unsafe = (Unsafe) unsafeField.get(null);
        // The unmodifiable map holds a reference to the real mutable map in a private field named "m"
        Class<?> envClass = env.getClass();
        Field mField = envClass.getDeclaredField("m");
        long offset = unsafe.objectFieldOffset(mField);
        Map<String, String> mutable = (Map<String, String>) unsafe.getObject(env, offset);
        // Clear and replace contents
        mutable.clear();
        mutable.putAll(newEnv);
    }

    @Test
    void getEnvironmentVariables_emptyEnvironment_nullFilter_returnsEmptyMap() throws Exception {
        // Simulate an empty environment.
        setEnv(Collections.emptyMap());
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(null);
        assertNotNull(result, "Result must not be null");
        assertTrue(result.isEmpty(), "Result should be empty when the underlying environment is empty");
    }

    @Test
    void getEnvironmentVariables_emptyEnvironment_nonNullFilter_returnsEmptyMap() throws Exception {
        setEnv(Collections.emptyMap());
        Predicate<String> alwaysTrue = key -> true;
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(alwaysTrue);
        assertNotNull(result, "Result must not be null");
        assertTrue(result.isEmpty(), "Result should be empty when the underlying environment is empty even with a true predicate");
    }

    @Test
    void getEnvironmentVariables_orderPreservation_LinkedHashMapSemantics() {
        // Capture the iteration order of the real environment.
        List<Map.Entry<String, String>> expectedOrder = new ArrayList<>(originalEnv.entrySet());
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(null);
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof LinkedHashMap, "Result should be a LinkedHashMap to preserve order");
        List<Map.Entry<String, String>> actualOrder = new ArrayList<>(result.entrySet());
        assertEquals(expectedOrder.size(), actualOrder.size(), "Result map size must match original environment size");
        for (int i = 0; i < expectedOrder.size(); i++) {
            Map.Entry<String, String> exp = expectedOrder.get(i);
            Map.Entry<String, String> act = actualOrder.get(i);
            assertEquals(exp.getKey(), act.getKey(), "Key order at index " + i + " must be preserved");
            assertEquals(exp.getValue(), act.getValue(), "Value order at index " + i + " must be preserved");
        }
    }

    @Test
    void getEnvironmentVariables_predicateAlwaysTrue_returnsAllEntries() {
        // Prepare a deterministic environment with known entries.
        Map<String, String> testEnv = new LinkedHashMap<>();
        testEnv.put("VAR_A", "a");
        testEnv.put("VAR_B", "b");
        testEnv.put("VAR_C", "c");
        try {
            setEnv(testEnv);
        } catch (Exception e) {
            fail("Failed to set test environment", e);
        }
        Predicate<String> alwaysTrue = key -> true;
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(alwaysTrue);
        assertNotNull(result);
        assertEquals(testEnv, result, "When predicate always returns true, result must equal the whole environment");
        assertTrue(result instanceof LinkedHashMap, "Result map should be a LinkedHashMap");
    }

    @Test
    void getEnvironmentVariables_predicateAlwaysFalse_returnsEmptyMap() throws Exception {
        // Use the real environment (any size) – predicate always false should filter everything.
        Predicate<String> alwaysFalse = key -> false;
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(alwaysFalse);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Predicate always false must produce an empty map");
        assertTrue(result instanceof LinkedHashMap, "Result map should be a LinkedHashMap");
    }

    @Test
    void getEnvironmentVariables_predicateThrowsRuntimeException_propagates() {
        Predicate<String> exploding = key -> {
            throw new RuntimeException("boom");
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> SystemUtilities.getEnvironmentVariables(exploding), "Exception from predicate must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getEnvironmentVariables_returnedMapIsMutableAndIndependent() throws Exception {
        // Set a small known environment.
        Map<String, String> testEnv = new LinkedHashMap<>();
        testEnv.put("VAR_A", "a");
        testEnv.put("VAR_B", "b");
        setEnv(testEnv);
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(null);
        assertNotNull(result);
        // Mutate the returned map.
        result.put("NEW_KEY", "newValue");
        // Verify that the mutation does NOT affect System.getenv().
        Map<String, String> after = System.getenv();
        assertFalse(after.containsKey("NEW_KEY"), "Modifying the returned map must not affect the real environment");
        // Also ensure original entries are still present.
        assertEquals("a", after.get("VAR_A"));
        assertEquals("b", after.get("VAR_B"));
    }

    @Test
    void getEnvironmentVariables_predicateInvocationCount_matchesEnvSize() {
        int envSize = originalEnv.size();
        AtomicInteger counter = new AtomicInteger(0);
        Predicate<String> counting = key -> {
            counter.incrementAndGet();
            // keep everything
            return true;
        };
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(counting);
        assertNotNull(result);
        assertEquals(envSize, counter.get(), "Predicate must be invoked exactly once per environment entry");
    }

    @Test
    void getEnvironmentVariables_securityManagerDeniesAccess_throwsSecurityException() {
        // Install a SecurityManager that denies getenv().
        SecurityManager originalSM = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except RuntimePermission "getenv.*"
                if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv")) {
                    throw new SecurityException("Access denied to environment variables");
                }
            }
        });
        try {
            SecurityException ex = assertThrows(SecurityException.class, () -> SystemUtilities.getEnvironmentVariables(null), "SecurityException should propagate when getenv() is blocked");
            assertEquals("Access denied to environment variables", ex.getMessage());
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests.
            System.setSecurityManager(originalSM);
        }
    }

    @Test
    void getEnvironmentVariables_filterMatchesSubset_keysStartingWithTEST() throws Exception {
        // Build a controlled environment containing a few TEST_ variables and others.
        Map<String, String> testEnv = new LinkedHashMap<>();
        testEnv.put("TEST_ONE", "value1");
        testEnv.put("TEST_TWO", "value2");
        testEnv.put("OTHER", "ignore");
        setEnv(testEnv);
        Predicate<String> startsWithTest = key -> key != null && key.startsWith("TEST_");
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(startsWithTest);
        assertNotNull(result);
        assertEquals(2, result.size(), "Only the two TEST_ entries should be present");
        assertEquals("value1", result.get("TEST_ONE"));
        assertEquals("value2", result.get("TEST_TWO"));
        assertFalse(result.containsKey("OTHER"));
    }

    @Test
    void getEnvironmentVariables_filterMatchesNoKeys_returnsEmptyMap() throws Exception {
        Map<String, String> testEnv = new LinkedHashMap<>();
        testEnv.put("A", "1");
        testEnv.put("B", "2");
        setEnv(testEnv);
        Predicate<String> neverMatches = key -> false;
        Map<String, String> result = SystemUtilities.getEnvironmentVariables(neverMatches);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Predicate that matches no keys must result in an empty map");
    }
}
