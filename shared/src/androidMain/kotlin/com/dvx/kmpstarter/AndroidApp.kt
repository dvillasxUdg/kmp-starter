package com.dvx.kmpstarter

import android.content.Context
import com.dvx.kmpstarter.di.initKoin

fun startApp(
    context: Context,
    config: AppConfig,
) = initKoin(config = config, filesDirectory = context.filesDir.absolutePath)
