package com.sentuh.dsv2.presenter.ui.state

import com.sentuh.dsv2.data.remote.model.Template
import com.sentuh.dsv2.domain.model.DataSearchTemplateDomain

/**
 * @author riezky maisyar
 */

data class MainState(
    val template: Template = Template(),
    val searchQuery: String = "",
    val listTemplate: List<DataSearchTemplateDomain> = emptyList(),
)