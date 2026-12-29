package com.auvalys.music.feature.about

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auvalys.music.BuildConfig
import com.auvalys.music.R
import com.auvalys.music.core.feature.SettingsScope
import com.auvalys.music.ui.components.AuvalysMark
import com.auvalys.music.ui.components.Toasts
import com.auvalys.music.ui.components.drawAuvalysMark
import com.auvalys.music.ui.nav.Route
import com.auvalys.music.ui.settings.SettingsSection
import com.auvalys.music.ui.theme.Au

/**
 * "Tentang": the app, who made it, what it is based on (the GPL asks for that credit and for the source code), and the
 * open-source licences.
 */
internal object AboutPage {
    private const val UPSTREAM = "https://github.com/Lintar-144hz/Auvalys"
    private const val SOURCE = "https://github.com/ValZz48/wotaku-android"

    @Composable
    fun Content(scope: SettingsScope) {
        val context = LocalContext.current
        val c = Au.colors
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = scope.screen.bottomPadding.calculateBottomPadding())) {
            com.auvalys.music.ui.settings.SettingsHeaderFirst()
            Row(
                Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp).fillMaxWidth().clip(com.auvalys.music.ui.settings.SettingsCardShape).background(c.surface).padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(Modifier.size(64.dp)) { drawAuvalysMark(AuvalysMark.forPage(c.dark)) }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("WOTAKU", style = Au.type.display.copy(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold), color = c.text)
                    Text(
                        stringResource(R.string.look_version_line, BuildConfig.VERSION_NAME) + if (BuildConfig.DEBUG) "  \u00B7  debug" else "",
                        style = com.auvalys.music.ui.settings.rowSubStyle(),
                        color = c.muted,
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            SettingsSection(stringResource(R.string.look_credits), top = 0.dp) {
                com.auvalys.music.ui.settings.SettingsRow(stringResource(R.string.look_made_by), value = "Orang Ganteng Studio")
                com.auvalys.music.ui.settings.SettingsRow(stringResource(R.string.look_based_on), value = "Auvalys \u00B7 DAPZ.DEV", onClick = { openUrl(context, UPSTREAM) })
                com.auvalys.music.ui.settings.SettingsRow(stringResource(R.string.look_source), value = "GPL-3.0", onClick = { openUrl(context, SOURCE) })
            }
            // the open-source licences (docs/LICENCES-AUDIT.md): one quiet row under everything else
            SettingsSection(null) {
                com.auvalys.music.ui.settings.SettingsRow(stringResource(R.string.look_licences), onClick = { scope.screen.open(Route.Settings(AboutFeature.LICENCES_PAGE)) })
            }
            Spacer(Modifier.height(48.dp))
        }
    }

    private fun openUrl(context: Context, url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            .onFailure { Toasts.show(context.getString(R.string.look_open_failed)) }
    }
}
