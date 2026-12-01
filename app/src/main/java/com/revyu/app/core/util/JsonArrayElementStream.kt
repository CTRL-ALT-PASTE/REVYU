package com.revyu.app.core.util

/**
 * Reads a streamed JSON reply of the form {"<arrayKey>":[ {...}, {...} ]} and reports each array
 * element as soon as it is complete, long before the whole reply has arrived.
 *
 * Feed it the text chunks as they stream in. It tolerates text before the first '{' (code fences,
 * intro text), <think>...</think> blocks, braces and quotes inside strings, and chunks that split
 * anywhere. Elements are returned as raw JSON strings; decoding them is the caller's job. This is
 * a best-effort preview aid: the final, authoritative parse still happens on the full reply.
 */
class JsonArrayElementStream(private val arrayKey: String) {
    private val raw = StringBuilder()
    private var pos = 0
    private var depth = 0
    private var inString = false
    private var escaped = false
    private var stringStart = -1
    private var lastRootString: String? = null
    private var pendingKey: String? = null
    private var inTargetArray = false
    private var elementStart = -1
    private var inThink = false

    /** Characters received so far, handy as a progress signal before any element completes. */
    val charsReceived: Int get() = raw.length

    fun feed(chunk: String): List<String> {
        if (chunk.isEmpty()) return emptyList()
        raw.append(chunk)
        val completed = mutableListOf<String>()
        while (pos < raw.length) {
            if (inThink) {
                val end = raw.indexOf(THINK_CLOSE, pos)
                if (end < 0) {
                    pos = maxOf(pos, raw.length - (THINK_CLOSE.length - 1))
                    break
                }
                pos = end + THINK_CLOSE.length
                inThink = false
                continue
            }
            val c = raw[pos]
            if (inString) {
                when {
                    escaped -> escaped = false
                    c == '\\' -> escaped = true
                    c == '"' -> {
                        inString = false
                        if (depth == 1) lastRootString = raw.substring(stringStart + 1, pos)
                    }
                }
                pos++
                continue
            }
            if (c == '<') {
                val remaining = raw.length - pos
                if (remaining < THINK_OPEN.length && THINK_OPEN.startsWith(raw.substring(pos))) break
                if (raw.startsWith(THINK_OPEN, pos)) {
                    inThink = true
                    pos += THINK_OPEN.length
                    continue
                }
            }
            when (c) {
                '"' -> if (depth >= 1) {
                    inString = true
                    stringStart = pos
                }
                '{', '[' -> {
                    depth++
                    if (inTargetArray && depth == 3) {
                        elementStart = pos
                    } else if (c == '[' && depth == 2 && pendingKey == arrayKey) {
                        inTargetArray = true
                    }
                }
                '}', ']' -> {
                    if (inTargetArray && depth == 3 && elementStart >= 0) {
                        completed += raw.substring(elementStart, pos + 1)
                        elementStart = -1
                    } else if (inTargetArray && depth == 2 && c == ']') {
                        inTargetArray = false
                        pendingKey = null
                    }
                    if (depth > 0) depth--
                }
                ':' -> if (depth == 1) pendingKey = lastRootString
                ',' -> if (depth == 1) pendingKey = null
            }
            pos++
        }
        return completed
    }

    private companion object {
        const val THINK_OPEN = "<think>"
        const val THINK_CLOSE = "</think>"
    }
}