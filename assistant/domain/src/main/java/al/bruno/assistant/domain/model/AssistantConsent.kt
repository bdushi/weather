package al.bruno.assistant.domain.model

/**
 * Whether the user agreed that questions are sent and used for training.
 *
 * - [LOADING]: Not read yet.
 * - [UNAVAILABLE]: This build of the app has no assistant, so there is nothing to ask.
 * - [UNDECIDED]: Never asked, or not answered.
 *
 * @property showsAssistant Whether the way to the assistant is shown. After a refusal, only the settings can bring it back.
 */
enum class AssistantConsent {
    LOADING, UNAVAILABLE, UNDECIDED, AGREED, REFUSED;

    val showsAssistant: Boolean get() = this == UNDECIDED || this == AGREED
}
