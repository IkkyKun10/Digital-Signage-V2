package com.sentuh.dsv2.presenter.ui.state

import androidx.compose.runtime.Stable
import com.sentuh.dsv2.domain.model.DownloadContentDomain

/**
 * @author riezky maisyar
 */

@Stable
data class MainState(
    val contentState: DownloadContentDomain = DownloadContentDomain(),
    val isActiveCampaign: Boolean = false
)