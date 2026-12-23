package io.github.jrayala_livecode.p2plibrary.playback

// Same wording as the web app's downloadText.ts.

/** The job's progress runs 0.1-0.9 while the file transfers; this is the transfer alone. */
fun percent(progress: Double): Int = Math.round(((progress - 0.1) / 0.8).coerceIn(0.0, 1.0) * 100).toInt()

fun statusText(status: String, progress: Double?, error: String? = null): String = when (status) {
    "queued" -> when (error) {
        "no_candidates" -> "Nobody sharing yet — will try another search."
        "stuck_retry" -> "Download stalled — trying again."
        else -> "Waiting for its turn"
    }
    "searching" -> "Looking for it on Soulseek…"
    "downloading" -> "Downloading · ${percent(progress ?: 0.0)}%"
    "validating" -> "Checking the file…"
    "ready" -> "In your library"
    "busy" -> "The music catalog is busy. Trying again shortly."
    "starting" -> "Asking the server…"
    else -> "Could not download"
}

fun failureText(error: String?): String = when {
    error == "cancelled" -> "Stopped looking for this song."
    error == "no_candidates" -> "Nobody on Soulseek is sharing this song right now."
    error == null -> "Something went wrong."
    error.startsWith("duration_mismatch") -> "The file found was a different version of the song."
    error.startsWith("stuck") -> "The download stopped moving."
    error == "completed_file_missing" -> "The file went missing after it arrived."
    error.startsWith("slskd") -> "The Soulseek app did not answer."
    else -> "Something went wrong."
}
