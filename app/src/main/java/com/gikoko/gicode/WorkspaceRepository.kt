package com.gikoko.gicode

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.documentfile.provider.DocumentFile

data class WorkspaceItem(val name: String, val uri: Uri, val isDirectory: Boolean, val size: Long)

/**
 * SAF-only project operations.
 *
 * Every URI is resolved against the user-selected tree before it can be read,
 * written, listed or deleted. Arbitrary content URIs are not accepted.
 */
class WorkspaceRepository(private val context: Context, treeUri: Uri) {
    private val root = DocumentFile.fromTreeUri(context, treeUri)
        ?: throw IllegalArgumentException("Selected folder is no longer accessible")

    fun list(folder: DocumentFile = root): List<WorkspaceItem> {
        val selected = findInWorkspace(folder.uri) ?: error("Folder is outside the selected workspace")
        require(selected.isDirectory) { "Selected item is not a folder" }
        return selected.listFiles()
            .map { WorkspaceItem(it.name ?: "(unnamed)", it.uri, it.isDirectory, it.length()) }
            .sortedWith(compareByDescending<WorkspaceItem> { it.isDirectory }.thenBy { it.name.lowercase() })
    }

    fun read(uri: Uri, maxBytes: Int = 1_000_000): String {
        require(maxBytes in 1..5_000_000)
        val file = findInWorkspace(uri) ?: error("File is outside the selected workspace")
        require(file.isFile) { "Selected item is not a file" }
        return readResolved(file, maxBytes)
    }

    private fun readResolved(file: DocumentFile, maxBytes: Int): String {
        require(file.length() <= maxBytes) { "File exceeds the read limit" }
        return context.contentResolver.openInputStream(file.uri)?.use { input ->
            val output = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                total += count
                require(total <= maxBytes) { "File exceeds the read limit" }
                output.write(buffer, 0, count)
            }
            String(output.toByteArray(), Charsets.UTF_8)
        } ?: error("Unable to open file")
    }

    fun write(parentUri: Uri, fileName: String, content: String, confirmed: Boolean): Uri {
        require(confirmed) { "Explicit confirmation required" }
        require(fileName.isNotBlank() && fileName != "." && fileName != "..")
        require(!fileName.contains("/") && !fileName.contains("\\"))
        require(fileName.none { it.isISOControl() }) { "File name contains control characters" }
        require(content.toByteArray(Charsets.UTF_8).size <= 2_000_000)
        val parent = findInWorkspace(parentUri) ?: error("Folder is outside the selected workspace")
        require(parent.isDirectory && parent.canWrite())
        require(parent.findFile(fileName) == null) { "Existing files are never overwritten automatically" }
        val created = parent.createFile("application/octet-stream", fileName) ?: error("Unable to create file")
        try {
            context.contentResolver.openOutputStream(created.uri, "w")?.use {
                it.write(content.toByteArray(Charsets.UTF_8))
                it.flush()
            } ?: error("Unable to write file")
        } catch (e: Exception) {
            created.delete()
            throw e
        }
        return created.uri
    }

    fun delete(uri: Uri, confirmed: Boolean): Boolean {
        require(confirmed) { "Explicit confirmation required" }
        val target = findInWorkspace(uri) ?: error("Item is outside the selected workspace")
        require(!sameDocument(target.uri, root.uri)) { "The selected workspace root cannot be deleted" }
        require(target.canWrite())
        return target.delete()
    }

    private fun sameDocument(left: Uri, right: Uri): Boolean {
        if (left == right) return true
        if (left.authority != right.authority) return false
        return try {
            DocumentsContract.getDocumentId(left) == DocumentsContract.getDocumentId(right)
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    /**
     * Resolves a URI only if it is reachable from the selected SAF tree.
     * Traversal is bounded to avoid unbounded work on large/provider-backed trees.
     */
    private fun findInWorkspace(targetUri: Uri): DocumentFile? {
        val seen = HashSet<String>()
        var visited = 0

        fun walk(node: DocumentFile, depth: Int, alreadyCounted: Boolean = false): DocumentFile? {
            if (!alreadyCounted) {
                visited++
                if (visited > MAX_WORKSPACE_NODES) return null
            }
            if (!seen.add(node.uri.toString())) return null
            if (sameDocument(node.uri, targetUri)) return node
            if (!node.isDirectory || depth >= MAX_WORKSPACE_DEPTH) return null

            val children = try {
                node.listFiles()
            } catch (_: SecurityException) {
                return null
            } catch (_: UnsupportedOperationException) {
                return null
            }
            for (child in children) {
                visited++
                if (visited > MAX_WORKSPACE_NODES) return null
                if (sameDocument(child.uri, targetUri)) return child
                if (child.isDirectory) {
                    val found = walk(child, depth + 1, alreadyCounted = true)
                    if (found != null) return found
                }
            }
            return null
        }

        return walk(root, 0)
    }

    fun searchText(query: String, maxFiles: Int = 250): List<Pair<WorkspaceItem, Int>> {
        require(query.isNotBlank())
        require(maxFiles in 1..2_000)
        val matches = mutableListOf<Pair<WorkspaceItem, Int>>()
        var visitedFiles = 0

        fun walk(folder: DocumentFile, depth: Int) {
            if (visitedFiles >= maxFiles || depth >= MAX_WORKSPACE_DEPTH) return
            val children = try {
                folder.listFiles()
            } catch (_: SecurityException) {
                return
            } catch (_: UnsupportedOperationException) {
                return
            }
            for (file in children) {
                if (visitedFiles >= maxFiles) return
                if (file.isDirectory) {
                    walk(file, depth + 1)
                } else if (file.isFile && (file.name ?: "").matches(
                        Regex(".*\\.(kt|java|xml|json|md|txt|gradle|kts|py|js|ts)$", RegexOption.IGNORE_CASE)
                    )
                ) {
                    visitedFiles++
                    try {
                        val text = readResolved(file, 250_000)
                        val count = text.lineSequence().count { it.contains(query, ignoreCase = true) }
                        if (count > 0) {
                            matches += WorkspaceItem(file.name ?: "", file.uri, false, file.length()) to count
                        }
                    } catch (_: Exception) {
                        // Skip unreadable or oversized files.
                    }
                }
            }
        }

        walk(root, 0)
        return matches
    }

    companion object {
        private const val MAX_WORKSPACE_NODES = 5_000
        private const val MAX_WORKSPACE_DEPTH = 32
    }
}
