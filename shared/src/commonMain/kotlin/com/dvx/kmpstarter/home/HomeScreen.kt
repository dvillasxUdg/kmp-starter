package com.dvx.kmpstarter.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dvx.kmpstarter.currentPlatform
import com.dvx.kmpstarter.designsystem.AppIconButton
import com.dvx.kmpstarter.designsystem.AppIcons
import com.dvx.kmpstarter.designsystem.AppScaffold
import com.dvx.kmpstarter.designsystem.Spacing
import com.dvx.kmpstarter.shared.resources.Res
import com.dvx.kmpstarter.shared.resources.action_settings
import com.dvx.kmpstarter.shared.resources.greeting_platform
import com.dvx.kmpstarter.shared.resources.greeting_title
import com.dvx.kmpstarter.shared.resources.home_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun HomeScreen(onOpenSettings: () -> Unit) {
    AppScaffold(
        title = stringResource(Res.string.home_title),
        actions = {
            AppIconButton(
                icon = AppIcons.settings,
                contentDescription = stringResource(Res.string.action_settings),
                onClick = onOpenSettings,
            )
        },
    ) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.small, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(Spacing.medium),
        ) {
            Text(
                text = stringResource(Res.string.greeting_title),
                style = MaterialTheme.typography.headlineLarge,
            )
            Text(text = stringResource(Res.string.greeting_platform, currentPlatform().displayName))
        }
    }
}
