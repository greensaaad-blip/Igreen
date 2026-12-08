package app.igreen.core.download

data class ModelFile(val name: String, val url: String, val sha256: String, val bytes: Long)

object DownloadPlan {
    /** Files still to fetch. A partial file resumes; a full but unverified or oversized file is fetched again. */
    fun next(files: List<ModelFile>, local: Map<String, Long>, verified: Set<String>): List<ModelFile> =
        files.filter { f ->
            val size = local[f.name] ?: 0L
            !(size == f.bytes && f.name in verified)
        }

    /** Local model files no longer in the list (left over from an older model), safe to delete. */
    fun stale(files: List<ModelFile>, localNames: List<String>): List<String> {
        val keep = files.map { it.name }.toSet()
        return localNames.filter { it.endsWith(".onnx") || it.endsWith(".txt") }
            .filter { it !in keep && it != "verified.txt" }
    }

    fun resumeFrom(file: ModelFile, localSize: Long): Long = if (localSize in 1 until file.bytes) localSize else 0L
}
