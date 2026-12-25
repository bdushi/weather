package al.bruno.assistant.data.repository

import al.bruno.assistant.data.AssistantConfig
import al.bruno.assistant.data.di.Assistant
import al.bruno.assistant.data.network.AssistantNetworkDataSource
import al.bruno.assistant.data.network.model.AnswerLine
import al.bruno.assistant.data.network.model.AskRequest
import al.bruno.assistant.data.network.model.TurnRequest
import al.bruno.assistant.domain.model.AssistantConsent
import al.bruno.assistant.domain.model.AssistantError
import al.bruno.assistant.domain.model.AssistantQuestion
import al.bruno.assistant.domain.model.AssistantReply
import al.bruno.assistant.domain.repository.AssistantPass
import al.bruno.assistant.domain.repository.AssistantRepository
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformWhile
import org.koin.core.annotation.Single

/**
 * Counts questions with a random id, which says nothing about the user or the phone.
 *
 * @property pass Null in an app where nobody gets more questions.
 */
@Single(createdAtStart = false, binds = [AssistantRepository::class])
internal class AssistantRepositoryImpl(
    private val dataSource: AssistantNetworkDataSource,
    private val config: AssistantConfig,
    @Assistant private val store: DataStore<Preferences>,
    private val pass: AssistantPass?,
) : AssistantRepository {

    override val consent: Flow<AssistantConsent> =
        if (!config.isAvailable) flowOf(AssistantConsent.UNAVAILABLE)
        else store.data.catch { emit(emptyPreferences()) }.map {
            when (it[CONSENT]) {
                null -> AssistantConsent.UNDECIDED
                true -> AssistantConsent.AGREED
                false -> AssistantConsent.REFUSED
            }
        }.distinctUntilChanged()

    override fun ask(question: AssistantQuestion): Flow<AssistantReply> = flow {
        check(consent.first() == AssistantConsent.AGREED)
        var ended = false
        dataSource.ask(question.toRequest(installId(), pass?.token())).map { it.toReply() }.transformWhile { reply ->
            emit(reply)
            ended = reply is AssistantReply.Done || reply is AssistantReply.Failed
            ended.not()
        }.collect { emit(it) }
        if (!ended) emit(AssistantReply.Failed(AssistantError.OTHER))
    }.catch { emit(AssistantReply.Failed(AssistantError.OTHER)) }

    override suspend fun setConsent(agreed: Boolean) {
        store.edit { it[CONSENT] = agreed }
    }

    private suspend fun installId(): String =
        store.edit { if (it[INSTALL_ID] == null) it[INSTALL_ID] = UUID.randomUUID().toString() }.let { checkNotNull(it[INSTALL_ID]) }

    private fun AssistantQuestion.toRequest(installId: String, subscription: String?) = AskRequest(
        app = config.app,
        installId = installId,
        language = language,
        context = context,
        question = question,
        history = history.map { TurnRequest(it.question, it.answer) },
        source = source,
        subscription = subscription,
    )

    private fun AnswerLine.toReply(): AssistantReply = when {
        text != null -> AssistantReply.Text(text)
        data != null -> AssistantReply.Data(data.toString())
        done -> AssistantReply.Done
        else -> AssistantReply.Failed(
            when (error) {
                "daily_limit" -> AssistantError.DAILY_LIMIT
                "monthly_limit" -> AssistantError.MONTHLY_LIMIT
                "busy" -> AssistantError.BUSY
                "off_topic" -> AssistantError.OFF_TOPIC
                "paused" -> AssistantError.PAUSED
                else -> AssistantError.OTHER
            }
        )
    }

    private companion object {
        val CONSENT = booleanPreferencesKey("consent")
        val INSTALL_ID = stringPreferencesKey("install_id")
    }
}
