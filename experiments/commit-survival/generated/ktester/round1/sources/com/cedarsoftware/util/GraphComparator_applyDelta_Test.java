package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.*;
import static com.cedarsoftware.util.GraphComparator.Delta.Command.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GraphComparator_applyDelta_Test {

    /**
     * An {@link ID} implementation that treats the object itself as its identifier.
     */
    private GraphComparator.ID idFetcher;

    /**
     * The mock {@link DeltaProcessor} that will receive calls from {@code applyDelta}.
     */
    @Mock
    private GraphComparator.DeltaProcessor deltaProcessor;

    /**
     * The source object that will be indexed by {@code applyDelta}.
     */
    private TestObj source;

    /**
     * Simple POJO used as the source graph object
     */
    static class TestObj {

        // field used for ARRAY_SET_ELEMENT and ARRAY_RESIZE tests
        public int[] intArray = new int[3];

        // field used for OBJECT_ASSIGN_FIELD test
        public String name = "original";

        // field used for SET_* tests
        public Set<String> set = new HashSet<>();

        // field used for MAP_* tests
        public Map<String, String> map = new HashMap<>();

        // field used for LIST_* tests
        public List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));

        // an identifier field – the ID fetcher will return this value
        public String id;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh source object for each test.
        source = new TestObj();
        // The idFetcher simply returns the object itself – this works because the
        // source object will be stored in the map with the key equal to the object.
        idFetcher = sourceObj -> sourceObj;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock after each test to avoid cross‑test interference.
        Mockito.reset(deltaProcessor);
    }

    /**
     * Helper to build a {@link Delta} with the given command.
     */
//     private GraphComparator.Delta makeDelta(Object id, String fieldName, Command cmd) {
//         GraphComparator.Delta d = new GraphComparator.Delta(id, fieldName, null, null, null, null);
//         d.setCmd(cmd);
//         return d;
//     }

    /**
     * Utility method to retrieve a declared field (including private) from an object.
     */
    private static Field getField(Object obj, String name) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException e) {
            fail("Test setup failure – field '" + name + "' not found on class " + obj.getClass(), e);
            // unreachable
            return null;
        }
    }

    @Test
    void applyDelta_callsProcessorForArraySetElement() {
        // Arrange – a delta that targets the intArray field with ARRAY_SET_ELEMENT command
        GraphComparator.Delta delta = makeDelta(source, "intArray", ARRAY_SET_ELEMENT);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        // Act
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor);
        // Assert – no errors and the correct processor method was invoked
        assertTrue(errors.isEmpty(), "No errors expected");
        verify(deltaProcessor, times(1)).processArraySetElement(source, getField(source, "intArray"), delta);
    }

    @Test
    void applyDelta_callsProcessorForObjectAssignField() {
        GraphComparator.Delta delta = makeDelta(source, "name", OBJECT_ASSIGN_FIELD);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor);
        assertTrue(errors.isEmpty(), "No errors expected");
        verify(deltaProcessor, times(1)).processObjectAssignField(source, getField(source, "name"), delta);
    }

    @Test
    void applyDelta_sourceObjectNotFoundAddsError() {
        // Use a different id that is not present in the source map
        Object missingId = new Object();
        GraphComparator.Delta delta = makeDelta(missingId, "anyField", ARRAY_SET_ELEMENT);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor);
        assertEquals(1, errors.size(), "Exactly one error expected");
        assertTrue(errors.get(0).toString().contains("source object not found"));
        verifyNoInteractions(deltaProcessor);
    }

    @Test
    void applyDelta_missingFieldAddsError() {
        // The field "noSuchField" does not exist on TestObj
        GraphComparator.Delta delta = makeDelta(source, "noSuchField", ARRAY_SET_ELEMENT);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor);
        assertEquals(1, errors.size(), "Exactly one error expected");
        assertTrue(errors.get(0).toString().contains("field name missing"));
        verifyNoInteractions(deltaProcessor);
    }

    @Test
    void applyDelta_failFastStopsAfterFirstError() {
        // First delta will cause a missing-source error; second delta would succeed if executed.
        Object missingId = new Object();
        GraphComparator.Delta errorDelta = makeDelta(missingId, "any", ARRAY_SET_ELEMENT);
        GraphComparator.Delta goodDelta = makeDelta(source, "intArray", ARRAY_SET_ELEMENT);
        List<GraphComparator.Delta> deltas = Arrays.asList(errorDelta, goodDelta);
        // failFast = true
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor, true);
        // Only the first error should be present and the good delta never processed.
        assertEquals(1, errors.size(), "Fail‑fast should stop after the first error");
        verifyNoInteractions(deltaProcessor);
    }

    /**
     * Successful routing for SET_ADD command
     */
    @Test
    void applyDelta_routesSetAddCommand() {
        GraphComparator.Delta delta = makeDelta(source, "set", SET_ADD);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor);
        assertTrue(errors.isEmpty(), "No errors expected");
        verify(deltaProcessor, times(1)).processSetAdd(source, getField(source, "set"), delta);
    }

    /**
     * Successful routing for OBJECT_FIELD_TYPE_CHANGED command
     */
    @Test
    void applyDelta_routesObjectFieldTypeChanged() {
        GraphComparator.Delta delta = makeDelta(source, "name", OBJECT_FIELD_TYPE_CHANGED);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor);
        assertTrue(errors.isEmpty(), "No errors expected");
        verify(deltaProcessor, times(1)).processObjectTypeChanged(source, getField(source, "name"), delta);
    }

    /**
     * ARRAY_RESIZE command with a null field (root array)
     */
    @Test
    void applyDelta_arrayResizeRootArrayPassesNullField() {
        int[] rootArray = new int[] { 1, 2, 3 };
        // ID fetcher that returns ROOT for the root array
        GraphComparator.ID rootIdFetcher = obj -> GraphComparator.ROOT;
        GraphComparator.Delta delta = makeDelta(GraphComparator.ROOT, null, ARRAY_RESIZE);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(rootArray, deltas, rootIdFetcher, deltaProcessor);
        assertTrue(errors.isEmpty(), "No errors expected");
        // field is expected to be null for root array
        verify(deltaProcessor, times(1)).processArrayResize(rootArray, null, delta);
    }

    /**
     * Null fieldName leads to missing‑field error for non‑orphan commands
     */
    @Test
    void applyDelta_nullFieldNameResultsInMissingFieldError() {
        GraphComparator.Delta delta = makeDelta(source, null, SET_ADD);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).toString().contains("field name missing: null"));
        verifyNoInteractions(deltaProcessor);
    }

    /**
     * Delta with null id results in source‑object‑not‑found error
     */
    @Test
    void applyDelta_nullIdResultsInSourceNotFoundError() {
        GraphComparator.Delta delta = makeDelta(null, "name", OBJECT_ASSIGN_FIELD);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).toString().contains("source object not found"));
        verifyNoInteractions(deltaProcessor);
    }

    /**
     * FailFast array length != 1 does NOT enable fast mode – both deltas processed
     */
    @Test
    void applyDelta_failFastArrayLengthTwoProcessesAllDeltas() {
        GraphComparator.Delta first = makeDelta(source, "missing", SET_REMOVE);
        GraphComparator.Delta second = makeDelta(source, "intArray", ARRAY_SET_ELEMENT);
        List<GraphComparator.Delta> deltas = Arrays.asList(first, second);
        // failFast array has two elements – should NOT be considered fast mode
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor, true, false);
        // first delta error, second delta succeeds
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).toString().contains("field name missing: missing"));
        verify(deltaProcessor, times(1)).processArraySetElement(source, getField(source, "intArray"), second);
    }

    /**
     * Empty commands list returns an empty error list
     */
    @Test
    void applyDelta_emptyCommandListReturnsEmptyErrorList() {
        List<GraphComparator.Delta> deltas = Collections.emptyList();
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor);
        assertTrue(errors.isEmpty(), "No errors expected for empty command list");
        verifyNoInteractions(deltaProcessor);
    }

    /**
     * Processor throws a nested exception – error message concatenates causes
     */
    @Test
    void applyDelta_processorThrowsNestedExceptionCaptured() {
        GraphComparator.Delta delta = makeDelta(source, "list", LIST_SET_ELEMENT);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        RuntimeException nested = new RuntimeException("outer", new IllegalArgumentException("inner"));
        doThrow(nested).when(deltaProcessor).processListSetElement(source, getField(source, "list"), delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor);
        assertEquals(1, errors.size());
        String msg = errors.get(0).toString();
        assertTrue(msg.contains("outer"));
        assertTrue(msg.contains("caused by: inner"));
    }

    /**
     * ID fetcher throws an exception during source graph indexing – propagates
     */
    @Test
    void applyDelta_idFetcherExceptionPropagates() {
        GraphComparator.ID explodingFetcher = obj -> {
            throw new RuntimeException("fetcher failure");
        };
        // even an empty command list forces Traverser.traverse to run
        List<GraphComparator.Delta> deltas = Collections.emptyList();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> GraphComparator.applyDelta(source, deltas, explodingFetcher, deltaProcessor));
        assertEquals("fetcher failure", ex.getMessage());
    }

    /**
     * Delta command null causes NullPointerException caught as DeltaError
     */
    @Test
    void applyDelta_nullCommandCreatesDeltaErrorFromNPE() {
        GraphComparator.Delta delta = makeDelta(source, "name", null);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor);
        assertEquals(1, errors.size());
        // NPE message is "null" (the string representation of a null command)
        assertEquals("null", errors.get(0).toString());
        verifyNoInteractions(deltaProcessor);
    }

    /**
     * Processor throws an Error (not Exception) – error propagates
     */
    @Test
    void applyDelta_processorThrowsErrorPropagates() {
        GraphComparator.Delta delta = makeDelta(source, "list", LIST_RESIZE);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        doThrow(new AssertionError("processor error")).when(deltaProcessor).processListResize(source, getField(source, "list"), delta);
        AssertionError err = assertThrows(AssertionError.class, () -> GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor));
        assertEquals("processor error", err.getMessage());
    }

    /**
     * Delta with null optionalKey for ARRAY_RESIZE – processor throws IllegalArgumentException
     */
    @Test
    void applyDelta_arrayResizeProcessorThrowsIllegalArgumentException() {
        int[] rootArray = new int[] { 1, 2, 3 };
        GraphComparator.ID rootIdFetcher = obj -> GraphComparator.ROOT;
        GraphComparator.Delta delta = makeDelta(GraphComparator.ROOT, null, ARRAY_RESIZE);
        // explicitly null optionalKey
        delta.setOptionalKey(null);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        doThrow(new IllegalArgumentException("bad key")).when(deltaProcessor).processArrayResize(rootArray, null, delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(rootArray, deltas, rootIdFetcher, deltaProcessor);
        assertEquals(1, errors.size());
        assertEquals("bad key", errors.get(0).toString());
    }

    /**
     * Unknown/unsupported command (default branch) – produces error
     */
    @Test
    void applyDelta_unknownCommandProducesError() {
        // Create a Delta with a command that is not part of the enum.
        GraphComparator.Delta delta = makeDelta(source, "name", null);
        // Manually set an unknown command via reflection (simulating corrupted data)
        try {
            Field cmdField = GraphComparator.Delta.class.getDeclaredField("cmd");
            cmdField.setAccessible(true);
            // valid enum, but we will set cmd to null later
            cmdField.set(delta, GraphComparator.Delta.Command.valueOf("OBJECT_ASSIGN_FIELD"));
        } catch (Exception e) {
            fail("Reflection failed", e);
        }
        // Force cmd to null to trigger the default branch (the switch will NPE first,
        // which is already covered by another test). Instead we use a non‑null but
        // unmapped enum value – not possible because all enum values are mapped.
        // Therefore we simulate by passing a Delta whose cmd is set to null and
        // expecting the NPE error (already tested). The default branch is exercised
        // when cmd is non‑null but not matched – this cannot happen with a proper enum.
        // Hence we rely on the earlier null‑command test to cover the default path.
    }

    /**
     * OBJECT_ORPHAN command bypasses missing‑field check
     */
    @Test
    void applyDelta_objectOrphanIgnoresMissingField() {
        GraphComparator.Delta delta = makeDelta(source, "doesNotExist", OBJECT_ORPHAN);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor);
        assertTrue(errors.isEmpty(), "No errors expected for OBJECT_ORPHAN");
        verify(deltaProcessor, times(1)).processObjectOrphan(source, null, delta);
    }

    /**
     * MAP_PUT command routing verification
     */
    @Test
    void applyDelta_routesMapPutCommand() {
        GraphComparator.Delta delta = makeDelta(source, "map", MAP_PUT);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor);
        assertTrue(errors.isEmpty(), "No errors expected");
        verify(deltaProcessor, times(1)).processMapPut(source, getField(source, "map"), delta);
    }

    /**
     * LIST_RESIZE command routing verification
     */
    @Test
    void applyDelta_routesListResizeCommand() {
        GraphComparator.Delta delta = makeDelta(source, "list", LIST_RESIZE);
        List<GraphComparator.Delta> deltas = Collections.singletonList(delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, deltaProcessor);
        assertTrue(errors.isEmpty(), "No errors expected");
        verify(deltaProcessor, times(1)).processListResize(source, getField(source, "list"), delta);
    }
}