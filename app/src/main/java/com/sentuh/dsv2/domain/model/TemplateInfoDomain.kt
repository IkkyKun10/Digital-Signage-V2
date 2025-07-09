package com.sentuh.dsv2.domain.model

import com.sentuh.dsv2.data.remote.model.Template

/**
 * @author riezky maisyar
 */

data class TemplateInfoDomain(
    val template: Template? = null,
    val message: String? = null,
    val status: Boolean? = null
)