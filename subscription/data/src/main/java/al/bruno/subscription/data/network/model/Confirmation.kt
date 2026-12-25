package al.bruno.subscription.data.network.model

import kotlinx.serialization.Serializable

@Serializable
internal data class ConfirmationRequest(val app: String, val token: String)

@Serializable
internal data class ConfirmationResponse(val paid: Boolean)
