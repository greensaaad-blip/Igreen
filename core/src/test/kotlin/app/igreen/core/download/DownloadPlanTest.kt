package app.igreen.core.download

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class DownloadPlanTest {
    private val a = ModelFile("a.onnx", "https://x/a", "aa", 100)
    private val b = ModelFile("b.onnx", "https://x/b", "bb", 200)

    @Test fun nothing_local_fetches_all() =
        assertEquals(listOf(a, b), DownloadPlan.next(listOf(a, b), emptyMap(), emptySet()))

    @Test fun partial_file_is_resumed() =
        assertEquals(listOf(b), DownloadPlan.next(listOf(a, b), mapOf("a.onnx" to 100L, "b.onnx" to 50L), setOf("a.onnx")))

    @Test fun complete_and_verified_needs_nothing() =
        assertEquals(emptyList<ModelFile>(), DownloadPlan.next(listOf(a), mapOf("a.onnx" to 100L), setOf("a.onnx")))

    @Test fun complete_but_unverified_is_fetched_again() =
        assertEquals(listOf(a), DownloadPlan.next(listOf(a), mapOf("a.onnx" to 100L), emptySet()))

    @Test fun oversized_file_is_fetched_again() =
        assertEquals(listOf(a), DownloadPlan.next(listOf(a), mapOf("a.onnx" to 150L), setOf("a.onnx")))

    @Test fun resume_offset_is_local_size_when_partial() {
        assertEquals(50L, DownloadPlan.resumeFrom(b, 50L))
        assertEquals(0L, DownloadPlan.resumeFrom(b, 250L))
    }

    @Test fun files_from_an_older_model_are_stale() =
        assertEquals(listOf("old-encoder.onnx"),
            DownloadPlan.stale(listOf(a, b), listOf("a.onnx", "old-encoder.onnx", "verified.txt", "b.onnx")))
}
