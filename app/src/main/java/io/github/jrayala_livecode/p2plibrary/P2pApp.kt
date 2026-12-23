package io.github.jrayala_livecode.p2plibrary

import android.app.Application
import io.github.jrayala_livecode.p2plibrary.di.AppGraph

class P2pApp : Application() {
    val graph by lazy { AppGraph(this) }
}
