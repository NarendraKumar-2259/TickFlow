package com.tickflow.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Root of the Hilt dependency graph. Process-lifecycle hooks (socket start/stop) arrive in Phase 1. */
@HiltAndroidApp
class TickFlowApplication : Application()
