package com.dvx.kmpstarter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dvx.kmpstarter.shared.resources.Res
import com.dvx.kmpstarter.shared.resources.greeting_platform
import com.dvx.kmpstarter.shared.resources.greeting_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(Res.string.greeting_title),
                    style = MaterialTheme.typography.headlineLarge,
                )
                Text(text = stringResource(Res.string.greeting_platform, currentPlatform().displayName))
            }
        }
    }
}
