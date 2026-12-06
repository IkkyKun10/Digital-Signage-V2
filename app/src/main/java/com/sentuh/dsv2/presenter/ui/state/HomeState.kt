package com.sentuh.dsv2.presenter.ui.state

import androidx.compose.runtime.Stable
import com.sentuh.dsv2.data.remote.model.Template
import com.sentuh.dsv2.domain.model.DataSearchTemplateDomain
import me.jahnen.libaums.core.fs.UsbFile

/**
 * @author riezky maisyar
 */

@Stable
data class HomeState(
    val template: Template = Template(),
    val searchQuery: String = "",
    val listTemplate: List<DataSearchTemplateDomain> = emptyList(),
    val isLoading: Boolean = false,
    val msgError: String? = null,
    val sthxFiles: List<UsbFile> = emptyList(),
)