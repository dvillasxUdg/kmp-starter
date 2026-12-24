package com.dvx.kmpstarter

import platform.UIKit.UIDevice

actual fun currentPlatform(): Platform =
    Platform(
        name = UIDevice.currentDevice.systemName,
        version = UIDevice.currentDevice.systemVersion,
    )
