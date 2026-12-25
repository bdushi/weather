package al.bruno.assistant.presentation

import androidx.annotation.StringRes

/**
 * What only the app knows about its use of the assistant. Provided by the app.
 *
 * @property sharedInfo What is sent together with a question, to end the sentence "It receives your questions, together with".
 * @property lookupInfo Who else gets something when the server looks it up for an answer.
 * @property offTopic What the assistant can help with, shown instead of an answer to any other question.
 */
data class AssistantTexts(
    @get:StringRes val sharedInfo: Int,
    @get:StringRes val lookupInfo: Int,
    @get:StringRes val offTopic: Int,
)
