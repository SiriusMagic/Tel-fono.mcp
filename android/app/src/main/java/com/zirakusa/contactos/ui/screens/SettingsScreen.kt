package com.zirakusa.contactos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zirakusa.telefono.R
import com.zirakusa.contactos.ui.AppActions
import com.zirakusa.contactos.ui.Page
import com.zirakusa.contactos.ui.ContactosState
import com.zirakusa.contactos.ui.theme.ContactosColors
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import com.zirakusa.familia.Familia
import com.zirakusa.familia.ui.FamiliaPage
import com.zirakusa.familia.ui.FamiliaPageScreen
import com.zirakusa.familia.ui.FamiliaSettingsRows
import com.zirakusa.familia.ui.FamiliaMcp
import com.zirakusa.telefono.mcp.McpMode
import com.zirakusa.telefono.mcp.RelayLink

/**
 * «Ajustes»: contacts (show, storage, duplicates, order, name, .vcf), then the family's settings from Stone (module
 * `familia`): Temas y personalización, Pantalla inmersiva, Idioma, Modo MCP (Teléfono's, opens Arka), Opiniones y
 * sugerencias and Sobre Contactos.
 */
@Composable fun SettingsScreen(state: ContactosState, actions: AppActions) {
    var page by rememberSaveable { mutableStateOf<FamiliaPage?>(null) }
    page?.let { shown ->
        FamiliaPageScreen(shown, { page = it }) { AppLook(state.themeMode, state.accent, state::changeTheme, state::changeAccent) }
        return
    }
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(ContactosColors.Background).systemBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PageTop(stringResource(R.string.c_settings)) { state.page = Page.LIST }
        ContactsSettings(state, actions)
        // Contactos' tools (contacts_) are served by Teléfono's Modo MCP, which Arka turns on.
        val status = when {
            !McpMode.remote -> stringResource(R.string.mcp_status_off)
            McpMode.state == RelayLink.State.ONLINE -> stringResource(R.string.mcp_online)
            McpMode.state == RelayLink.State.CONNECTING -> stringResource(R.string.mcp_connecting)
            else -> stringResource(R.string.mcp_offline)
        }
        FamiliaSettingsRows({ page = it }, FamiliaMcp(McpMode.remote, status) { Familia.openArka(context) })
        Text("", Modifier.padding(bottom = 16.dp))
    }
}
