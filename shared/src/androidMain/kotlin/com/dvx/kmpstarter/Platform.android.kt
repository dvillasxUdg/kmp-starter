package com.dvx.kmpstarter

import android.os.Build

// RELEASE es null en las pruebas locales, que usan un android.jar sin implementación.
actual fun currentPlatform(): Platform = Platform(name = "Android", version = Build.VERSION.RELEASE.orEmpty())
