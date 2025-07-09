package com.sentuh.dsv2.domain.model.migration

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class CredentialsDto(

	@SerialName("message")
	val message: String? = null,

	@SerialName("user")
	val user: User? = null,

	@SerialName("status")
	val status: Boolean? = null,

	@SerialName("token")
	val token: String? = null
)

@Serializable
data class User(

	@SerialName("role")
	val role: Role? = null,

	@SerialName("group_name")
	val groupName: String? = null,

	@SerialName("created_at")
	val createdAt: String? = null,

	@SerialName("avatar")
	val avatar: String? = null,

	@SerialName("updated_at")
	val updatedAt: String? = null,

	@SerialName("role_akses")
	val roleAkses: String? = null,

	@SerialName("role_id")
	val roleId: Int? = null,

	@SerialName("company_name")
	val companyName: String? = null,

	@SerialName("name")
	val name: String? = null,

	@SerialName("status_user")
	val statusUser: String? = null,

	@SerialName("id")
	val id: Int? = null,

	@SerialName("email")
	val email: String? = null,

	@SerialName("username")
	val username: String? = null,

	@SerialName("status")
	val status: String? = null
)

@Serializable
data class Role(

	@SerialName("name")
	val name: String? = null,

	@SerialName("id")
	val id: Int? = null,

	@SerialName("guard_name")
	val guardName: String? = null
)
