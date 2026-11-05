package com.plantogether.data

import com.plantogether.domain.*
import java.net.HttpURLConnection
import java.net.URI
import kotlinx.coroutines.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable private data class ParticipantInput(val interests: Set<Interest>)
@Serializable private data class CandidateInput(
    val id: String, val minutes: Int, val costCents: Long, val currency: String,
    val setting: Setting, val intensity: Intensity, val interests: Set<Interest>, val categories: Set<Category>
)
@Serializable private data class PersonalisationRequest(
    val version: Int = 1, val participants: List<ParticipantInput>, val candidates: List<CandidateInput>
)
@Serializable private enum class Framing(val text: String) {
    SHARED_MOMENT("Make room for a shared moment."),
    SMALL_DISCOVERY("Enjoy a small discovery together."),
    TIME_TOGETHER("A little time for the two of you.")
}
@Serializable private data class PersonalisedChoice(val id: String, val framing: Framing, val focus: List<Interest?>)
@Serializable private data class PersonalisationResponse(
    val version: Int, val source: String, val model: String?, val reason: String?, val choices: List<PersonalisedChoice>
)
data class PersonalisationResult(val candidates: List<Candidate>, val notice: String)

/** Only approved framing/tag selections cross this boundary; catalogue prose and steps never do. */
class PersonalisationClient(private val baseUrl: String) {
    private val json = Json { encodeDefaults = true }

    suspend fun personalise(session: Session): PersonalisationResult {
        if (baseUrl.isBlank()) return PersonalisationResult(session.candidates, "Your ready-made plans are here. Choose what you'd enjoy together.")
        return try {
            withTimeout(8_000) {
                val body = PersonalisationRequest(participants = listOf(session.first, session.second).map { ParticipantInput(it.interests) },
                    candidates = session.candidates.map { c -> c.template.let {
                        CandidateInput(it.id, it.minutes, it.costCents, it.currency, it.setting, it.intensity, it.interests, it.categories)
                    } })
                val raw = post(json.encodeToString(body))
                val response = json.decodeFromString<PersonalisationResponse>(raw)
                require(response.version == 1)
                if (response.source == "CURATED_FALLBACK") {
                    require(response.choices.isEmpty() && response.model == null)
                    val message = when (response.reason) {
                        "timeout" -> "We couldn't personalise in time. You can still explore your ready-made plans."
                        "rate_limit" -> "Personalisation is busy right now. You can still choose a ready-made plan."
                        "provider_unavailable" -> "Personalisation is unavailable right now. You can still explore your ready-made plans."
                        "invalid_output" -> "We couldn't verify the personalisation. You can still explore your ready-made plans."
                        else -> error("Unknown fallback reason")
                    }
                    fallback(session, message)
                } else {
                    require(response.reason == null)
                    val source = when (response.source) {
                        "DEMO" -> { require(response.model == null); "Demo personalisation · fake provider" }
                        "LIVE_AI" -> {
                            require(response.model?.matches(Regex("[A-Za-z0-9./_-]{1,100}")) == true)
                            "Live AI · Groq (${response.model})"
                        }
                        else -> error("Unknown source")
                    }
                    require(response.choices.map { it.id } == session.candidates.map { it.template.id })
                    val candidates = session.candidates.zip(response.choices).map { (candidate, choice) ->
                        require(choice.focus.size == 2)
                        val focusText = listOf(session.first, session.second).zip(choice.focus).joinToString("\n") { (person, focus) ->
                            val allowed = person.interests intersect candidate.template.interests
                            require(if (allowed.isEmpty()) focus == null else focus in allowed)
                            if (focus == null) "${person.name}: no direct interest match."
                            else "${person.name}: a focus on ${focus.label.lowercase()}."
                        }
                        candidate.copy(source = source, personalisation = "${choice.framing.text}\n$focusText")
                    }
                    PersonalisationResult(candidates, if (response.source == "DEMO")
                        "Demo personalisation · simulated provider. Activity details and steps stay the same."
                        else "AI has added a personal touch. Activity details and steps stay the same.")
                }
            }
        } catch (_: TimeoutCancellationException) {
            fallback(session, "We couldn't personalise in time. You can still explore your ready-made plans.")
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) {
            fallback(session, "We couldn't personalise this time. You can still explore your ready-made plans.")
        }
    }

    private fun fallback(session: Session, notice: String) = PersonalisationResult(
        session.candidates.map { it.copy(source = "Curated fallback", personalisation = null) }, notice)

    private suspend fun post(body: String): String = coroutineScope {
        val connection = URI("${baseUrl.trimEnd('/')}/v1/personalise").toURL().openConnection() as HttpURLConnection
        connection.apply {
            requestMethod = "POST"; connectTimeout = 1_500; readTimeout = 6_000
            instanceFollowRedirects = false; doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
        }
        val call = async(Dispatchers.IO) {
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            require(connection.responseCode == 200)
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                val result = StringBuilder()
                val buffer = CharArray(2_048)
                while (true) {
                    val size = reader.read(buffer)
                    if (size < 0) break
                    require(result.length + size <= 32_768)
                    result.append(buffer, 0, size)
                }
                result.toString()
            }
        }
        // Cancellation of await reaches finally immediately and closes the socket.
        try { call.await() } finally { connection.disconnect() }
    }
}
