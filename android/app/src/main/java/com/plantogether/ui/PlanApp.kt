package com.plantogether.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.plantogether.domain.*

private val Palette = lightColorScheme(
    primary = Color(0xFF326452), onPrimary = Color.White,
    primaryContainer = Color(0xFFD5EBDD), onPrimaryContainer = Color(0xFF153D2D),
    secondary = Color(0xFF676047), secondaryContainer = Color(0xFFF0E8CE),
    background = Color(0xFFFAF9F4), surface = Color(0xFFFAF9F4),
    surfaceVariant = Color(0xFFEEEFE7), onSurface = Color(0xFF202A24)
)

@Composable
fun PlanApp(model: PlanViewModel) {
    val state by model.state.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    MaterialTheme(colorScheme = Palette) {
        Surface(Modifier.fillMaxSize()) {
            NavHost(navController = nav, startDestination = "sessions",
                enterTransition = { androidx.compose.animation.EnterTransition.None },
                exitTransition = { androidx.compose.animation.ExitTransition.None }) {
                composable("sessions") {
                    SessionsScreen(state, newSession = { model.create { nav.navigate("session/$it") } },
                        open = { model.lockChoices(); nav.navigate("session/$it") }, retry = model::observe)
                }
                composable("session/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    val session = state.sessions.firstOrNull { it.id == entry.arguments?.getString("id") }
                    when {
                        state.loading -> LoadingScreen()
                        session == null -> Page("Session unavailable", back = { nav.popBackStack() }) {
                            Heading("We couldn't open this session.", "Return to Sessions and try again. Stored data has been kept.")
                            Secondary("Back to sessions") { nav.popBackStack() }
                        }
                        else -> SessionScreen(session, state, model) { model.lockChoices(); nav.popBackStack() }
                    }
                }
            }
            state.error?.let { message ->
                AlertDialog(onDismissRequest = model::clearError, title = { Text("Something went wrong") },
                    text = { Text(message) }, confirmButton = {
                        TextButton(onClick = { model.clearError(); model.observe() }) { Text("Reload saved data") }
                    }, dismissButton = { TextButton(onClick = model::clearError) { Text("Close") } })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Page(
    title: String, back: (() -> Unit)? = null, footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(topBar = {
        TopAppBar(title = { Text(title, style = MaterialTheme.typography.titleMedium) },
            navigationIcon = { if (back != null) TextButton(onClick = back) { Text("Back") } })
    }, bottomBar = {
        if (footer != null) Surface(shadowElevation = 4.dp) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp), content = footer)
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
            .imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp), content = content)
    }
}

@Composable private fun Heading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
        Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
@Composable private fun Notice(text: String) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(16.dp)) {
        Text(text, Modifier.fillMaxWidth().padding(16.dp), style = MaterialTheme.typography.bodyMedium)
    }
}
@Composable private fun Primary(label: String, enabled: Boolean = true, action: () -> Unit) {
    Button(onClick = action, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(label) }
}
@Composable private fun Secondary(label: String, enabled: Boolean = true, action: () -> Unit) {
    OutlinedButton(onClick = action, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(label) }
}
@Composable private fun LoadingScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            CircularProgressIndicator(); Text("Opening your saved sessions…")
        }
    }
}

@Composable
private fun SessionsScreen(state: AppState, newSession: () -> Unit, open: (String) -> Unit, retry: () -> Unit) {
    if (state.loading) { LoadingScreen(); return }
    Page("Plan Together", footer = { Primary("New session", !state.busy && state.error == null, newSession) }) {
        Text("A LITTLE TIME, TOGETHER", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Heading("Find your next\nshared yes.", "Two people. One phone. A small plan you both want to do.")
        if (state.sessions.isEmpty()) {
            Notice("Start with your shared limits, take turns choosing privately, then reveal your mutual favourites.")
            Text("Your sessions and saved plans stay on this device. Personalisation sends only interests and eligible activity facts to the configured service.")
            if (state.error != null) Secondary("Try loading again", action = retry)
        } else {
            Text("Your sessions", style = MaterialTheme.typography.titleLarge)
            state.sessions.forEach { s ->
                OutlinedCard(onClick = { open(s.id) }, modifier = Modifier.fillMaxWidth(), enabled = !state.busy) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(s.saved?.candidate?.template?.title ?: "${s.first.name.ifBlank { "Person 1" }} + ${s.second.name.ifBlank { "Person 2" }}",
                            style = MaterialTheme.typography.titleMedium)
                        Text(when {
                            s.saved?.completed == true -> "Completed · tap to reopen"
                            s.saved != null -> "Saved plan · ${s.saved.checkedStepIds.size} of ${s.saved.candidate.template.steps.size} steps"
                            s.stage in setOf(Stage.CHOOSE_FIRST, Stage.CHOOSE_SECOND, Stage.HANDOVER_FIRST, Stage.HANDOVER_SECOND) -> "Private choices in progress"
                            s.stage == Stage.REVEAL -> "Mutual favourites ready"
                            s.stage == Stage.EXPLORE -> "Plans ready to explore"
                            else -> "Setup in progress"
                        }, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${s.draft.minutes.ifBlank { "—" }} min available · EUR ${s.draft.budget.ifBlank { "—" }} total",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Text("Curated activities · no account needed", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SessionScreen(s: Session, state: AppState, vm: PlanViewModel, home: () -> Unit) {
    val busy = state.busy
    val effectiveStage = if (state.unlockedSession == s.id) s.stage else s.stage.gated()
    var editTarget by remember { mutableStateOf<Stage?>(null) }
    var editMenu by remember { mutableStateOf(false) }
    val edit = { editMenu = true }
    val back = {
        when (effectiveStage) {
            Stage.CHOOSE_FIRST, Stage.CHOOSE_SECOND -> vm.lockChoices()
            Stage.PROFILE_FIRST -> if (s.editing) home() else vm.stage(s.id, Stage.SETUP)
            Stage.PROFILE_SECOND -> if (s.editing) home() else vm.stage(s.id, Stage.HANDOVER_PREFERENCES)
            else -> home()
        }
    }
    BackHandler { if (!busy) back() }
    when (effectiveStage) {
        Stage.SETUP -> SetupScreen(s, busy, back, { vm.draft(s.id, it) }, { vm.continueSetup(s.id) })
        Stage.PROFILE_FIRST, Stage.PROFILE_SECOND -> {
            val person = if (effectiveStage == Stage.PROFILE_FIRST) 0 else 1
            key(person) { ProfileScreen(s, person, busy, back, { vm.profile(s.id, person, it) }, { vm.finishProfile(s.id, person) }) }
        }
        Stage.HANDOVER_PREFERENCES -> Handover(s.second.name.ifBlank { "Person 2" }, "Add your preferences",
            "Choose your interests and limits. You'll explore the plans together afterwards.", busy, back) {
            vm.stage(s.id, Stage.PROFILE_SECOND)
        }
        Stage.EXPLORE -> ExploreScreen(s, busy, s.id in state.personalising, back, edit) { vm.startChoices(s.id) }
        Stage.HANDOVER_FIRST, Stage.HANDOVER_SECOND -> {
            val person = if (effectiveStage == Stage.HANDOVER_FIRST) 0 else 1
            Handover(s.profile(person).name, "Make your private choices",
                "Pick any plans you'd enjoy, or finish with none. Only mutual favourites will be revealed together.", busy, back) {
                vm.unlock(s.id, person)
            }
        }
        Stage.CHOOSE_FIRST, Stage.CHOOSE_SECOND -> {
            val person = if (effectiveStage == Stage.CHOOSE_FIRST) 0 else 1
            key(person) { ChoicesScreen(s, person, busy, back,
                { vm.toggleChoice(s.id, person, it) }, { vm.finishChoices(s.id, person) }) }
        }
        Stage.REVEAL -> RevealScreen(s, busy, back, edit, { vm.chooseAgain(s.id) }) { vm.save(s.id, it) }
        Stage.SAVED -> s.saved?.let { SavedScreen(it, busy, home, { vm.checkStep(s.id, it) }, { vm.complete(s.id) }) }
    }
    if (editMenu) AlertDialog(onDismissRequest = { editMenu = false }, title = { Text("Adjust your next round") },
        text = {
            Column {
                Text("Keep your inputs and change only what you need.")
                TextButton(onClick = { editMenu = false; editTarget = Stage.SETUP }) { Text("Edit shared settings") }
                TextButton(onClick = { editMenu = false; editTarget = Stage.PROFILE_FIRST }) { Text("Edit ${s.first.name}'s preferences") }
                TextButton(onClick = { editMenu = false; editTarget = Stage.PROFILE_SECOND }) { Text("Edit ${s.second.name}'s preferences") }
            }
        }, confirmButton = { TextButton(onClick = { editMenu = false }) { Text("Cancel") } })
    editTarget?.let { target ->
        AlertDialog(onDismissRequest = { editTarget = null }, title = { Text("Start a fresh round?") },
            text = { Text("Changing settings or preferences rebuilds the suggestions and clears both people's choices. Both profiles and your shared settings are kept for editing.") },
            confirmButton = { TextButton(enabled = !busy, onClick = { editTarget = null; vm.edit(s.id, target) }) { Text("Edit and reset round") } },
            dismissButton = { TextButton(onClick = { editTarget = null }) { Text("Keep this round") } })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable private fun <T> Chips(label: String, values: List<T>, selected: (T) -> Boolean, name: (T) -> String, onClick: (T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            values.forEach { value -> FilterChip(selected(value), { onClick(value) }, label = { Text(name(value)) }) }
        }
    }
}

@Composable
private fun SetupScreen(s: Session, busy: Boolean, back: () -> Unit, update: (SetupDraft) -> Unit, next: () -> Unit) {
    var draft by remember(s.id) { mutableStateOf(s.draft) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    fun change(value: SetupDraft) { draft = value; update(value) }
    val timeError = draft.minutes.trim().toIntOrNull()?.let { it > 0 } != true
    val budgetError = budgetCents(draft.budget) == null
    Page(if (s.editing) "Edit session" else "New session", back = back, footer = {
        Primary(if (s.editing) "Rebuild plans" else "Continue", !busy) {
            submitted = true
            if (!timeError && !budgetError) next()
        }
    }) {
        Heading("What works for\nboth of you?", "Start with your shared time and total budget.")
        OutlinedTextField(draft.minutes, { change(draft.copy(minutes = it)) }, label = { Text("Available minutes") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, isError = submitted && timeError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            supportingText = { Text(if (submitted && timeError) "Enter a positive whole number of minutes." else "Time for the activity, excluding travel.") })
        Chips("Quick time", listOf("30", "60", "90"), { draft.minutes == it }, { "$it min" }) { change(draft.copy(minutes = it)) }
        OutlinedTextField(draft.budget, { change(draft.copy(budget = it)) }, label = { Text("Total budget for two · EUR") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, isError = submitted && budgetError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            supportingText = { Text(if (submitted && budgetError) "Enter zero or a positive EUR amount with up to two decimals." else "The full amount for both people, not per person.") })
        Chips("Setting", Setting.entries, { draft.setting == it }, { it.label }) { change(draft.copy(setting = it)) }
        Notice("Currency: EUR. Catalogue costs and durations are estimates, not live prices. Free plans assume you already have the listed materials.")
    }
}

@Composable
private fun ProfileScreen(s: Session, person: Int, busy: Boolean, back: () -> Unit, update: (Profile) -> Unit, next: () -> Unit) {
    var profile by remember(s.id, person) { mutableStateOf(s.profile(person)) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    fun change(p: Profile) { profile = p; update(p) }
    val duplicate = profile.name.isNotBlank() && profile.name.trim().equals(s.profile(1 - person).name.trim(), true)
    Page("Person ${person + 1} preferences", back = back, footer = {
        Primary(if (s.editing) "Save and rebuild plans" else "Save preferences", !busy) {
            submitted = true
            if (profile.name.isNotBlank() && !duplicate) next()
        }
    }) {
        Heading("Make room for\nwhat you enjoy.", "Choose a few interests, or leave them open. Your limits always come first.")
        OutlinedTextField(profile.name, { change(profile.copy(name = it.take(40))) }, label = { Text("Your display name") },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            isError = submitted && (profile.name.isBlank() || duplicate), supportingText = {
                Text(when { submitted && duplicate -> "Use a different name from the other participant."
                    submitted && profile.name.isBlank() -> "Enter a name for your handovers."
                    else -> "Shown when it's your turn with the phone." })
            })
        Chips("Your interests · optional", Interest.entries, { it in profile.interests }, { it.label }) {
            change(profile.copy(interests = if (it in profile.interests) profile.interests - it else profile.interests + it))
        }
        Chips("Maximum activity intensity", Intensity.entries, { profile.intensity == it }, { it.label }) { change(profile.copy(intensity = it)) }
        Text("Gentle: seated or relaxed. Light: easy walking. Moderate: more active movement.", style = MaterialTheme.typography.bodySmall)
        Chips("Exclude categories · optional", Category.entries, { it in profile.exclusions }, { it.label }) {
            change(profile.copy(exclusions = if (it in profile.exclusions) profile.exclusions - it else profile.exclusions + it))
        }
        Notice("Excluded categories are never suggested. Interests help order the activities that fit both people's limits.")
    }
}

@Composable
private fun Handover(name: String, task: String, description: String, busy: Boolean, back: () -> Unit, ready: () -> Unit) {
    Page("Pass the phone", back = back, footer = { Primary("I'm $name · I'm ready", !busy, ready) }) {
        Spacer(Modifier.height(20.dp))
        Surface(Modifier.size(80.dp).align(Alignment.CenterHorizontally), shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.primaryContainer) {
            Box(contentAlignment = Alignment.Center) { Text(name.take(1).uppercase(), style = MaterialTheme.typography.headlineLarge) }
        }
        Heading("Over to you,\n$name.", task)
        Text(description)
        Notice("Hand the phone over before continuing. Earlier private choices are hidden.")
    }
}

@Composable
private fun PlanCard(candidate: Candidate, selected: Boolean? = null, enabled: Boolean = true, toggle: (() -> Unit)? = null) {
    val a = candidate.template
    var expanded by rememberSaveable(a.id) { mutableStateOf(false) }
    OutlinedCard(Modifier.fillMaxWidth(), colors = CardDefaults.outlinedCardColors(
        containerColor = if (selected == true) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (selected != null && toggle != null) {
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(selected, enabled, Role.Checkbox) { toggle() },
                    verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(selected, onCheckedChange = null, enabled = enabled)
                    Text(a.title, Modifier.padding(start = 12.dp).weight(1f), style = MaterialTheme.typography.titleLarge)
                }
                Text(if (selected) "Selected" else "Not selected", style = MaterialTheme.typography.labelMedium)
            } else Text(a.title, style = MaterialTheme.typography.titleLarge)
            Text("Est. ${a.minutes} min · ${euros(a.costCents)} total\n${a.setting.label} · ${a.intensity.label}",
                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(a.description)
            candidate.personalisation?.let { Notice(it) }
            Text(candidate.relevance, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Hide steps" else "View steps") }
            if (expanded) a.steps.forEachIndexed { index, step -> Text("${index + 1}. $step", style = MaterialTheme.typography.bodyMedium) }
            Text("Source: ${candidate.source}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun ExploreScreen(s: Session, busy: Boolean, personalising: Boolean, back: () -> Unit, edit: () -> Unit, choose: () -> Unit) {
    Page("Explore together", back, footer = {
        if (s.candidates.isNotEmpty()) Primary(if (personalising) "Continue with curated plans" else "Start private choices", !busy, choose)
        Secondary("Edit settings or preferences", !busy, edit)
    }) {
        Heading(if (s.candidates.isEmpty()) "No activities fit\nthese settings." else "A few possibilities,\nfor both of you.",
            "${s.first.name} + ${s.second.name} · ${s.draft.minutes} ${if (s.draft.minutes.trim().toIntOrNull() == 1) "minute" else "minutes"} available")
        val settings = s.draft.validated()
        Text("Budget ${settings?.let { euros(it.budgetCents) } ?: "EUR —"} total · ${s.draft.setting.label}")
        if (personalising) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Notice("Checking personalisation… You can continue now with your curated plans.")
        } else s.personalisationNotice?.let { Notice(it) }
        when (s.eligibleCount) {
            0 -> Notice("Try more time, a different setting or updated preferences. We keep your inputs; your exclusions are never relaxed automatically.")
            1, 2 -> Notice("Only ${s.eligibleCount} ${if (s.eligibleCount == 1) "activity fits" else "activities fit"} all your limits. You can continue with these or adjust your inputs.")
            else -> Text("Three distinct plans from ${s.eligibleCount} eligible activities. Explore the steps together, then choose privately.")
        }
        s.candidates.forEach { key(it.template.id) { PlanCard(it) } }
        Text("Activity facts and steps stay curated. Time and cost are estimates; no live venue or price data.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ChoicesScreen(s: Session, person: Int, busy: Boolean, back: () -> Unit, toggle: (String) -> Unit, finish: () -> Unit) {
    var confirmEmpty by rememberSaveable { mutableStateOf(false) }
    val selected = s.choices(person)
    Page("${s.profile(person).name}'s turn", back, footer = {
        Text("${selected.size} ${if (selected.size == 1) "plan" else "plans"} selected", Modifier.align(Alignment.CenterHorizontally))
        Primary("Finish my choices", !busy) { if (selected.isEmpty()) confirmEmpty = true else finish() }
    }) {
        Heading("${s.profile(person).name},\nwhat would you enjoy?", "Choose any plans you like. Your selections stay private until the shared reveal.")
        s.candidates.forEach { candidate -> key(candidate.template.id) {
            PlanCard(candidate, candidate.template.id in selected, !busy) { toggle(candidate.template.id) }
        } }
    }
    if (confirmEmpty) AlertDialog(onDismissRequest = { confirmEmpty = false }, title = { Text("Finish without choosing?") },
        text = { Text("You haven't selected any plans. This round will have no mutual favourites. You can still finish or go back and choose.") },
        confirmButton = { TextButton(enabled = !busy, onClick = { confirmEmpty = false; finish() }) { Text("Finish with no choices") } },
        dismissButton = { TextButton(onClick = { confirmEmpty = false }) { Text("Keep choosing") } })
}

@Composable
private fun RevealScreen(s: Session, busy: Boolean, back: () -> Unit, edit: () -> Unit, again: () -> Unit, save: (String) -> Unit) {
    val mutual = mutualSelections(s.firstSelections, s.secondSelections)
    var picked by rememberSaveable(s.id) { mutableStateOf<String?>(null) }
    Page("Reveal together", back, footer = {
        if (mutual.isNotEmpty()) Primary("Save chosen plan", !busy && picked in mutual) { picked?.let(save) }
        Secondary("Choose again", !busy, again)
        TextButton(onClick = edit, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Adjust settings or preferences") }
    }) {
        Heading(if (mutual.isEmpty()) "No shared favourites\nthis time." else "You both said yes.",
            if (mutual.isEmpty()) "Try another private round or change your inputs together."
            else "${s.first.name} + ${s.second.name} · ${mutual.size} mutual ${if (mutual.size == 1) "favourite" else "favourites"}")
        if (mutual.isEmpty()) Notice("Choosing again keeps these plans and clears both people's choices. No activity will be chosen for you.")
        else {
            Text("Pick the plan you'd like to save together.")
            s.candidates.filter { it.template.id in mutual }.forEach { candidate ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PlanCard(candidate)
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .toggleable(picked == candidate.template.id, !busy, Role.RadioButton) { picked = candidate.template.id },
                        verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(picked == candidate.template.id, onClick = null, enabled = !busy)
                        Text("Save ${candidate.template.title}", Modifier.padding(start = 12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedScreen(saved: SavedPlan, busy: Boolean, home: () -> Unit, toggle: (Int) -> Unit, complete: () -> Unit) {
    val a = saved.candidate.template
    Page(if (saved.completed) "Completed plan" else "Saved plan", home, footer = {
        if (!saved.completed) Primary("Mark completed", !busy, complete)
        Secondary("Back to sessions", !busy, home)
    }) {
        Text(if (saved.completed) "COMPLETED TOGETHER" else "SAVED ON THIS DEVICE", color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelMedium)
        Heading(a.title, saved.participants.joinToString(" + "))
        Text("Est. ${a.minutes} min · ${euros(a.costCents)} total\n${a.setting.label} · ${a.intensity.label}")
        Text(a.description)
        saved.candidate.personalisation?.let { Notice(it) }
        Text("Your checklist", style = MaterialTheme.typography.titleLarge)
        a.steps.forEachIndexed { index, step ->
            val checked = saved.stepId(index) in saved.checkedStepIds
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).toggleable(checked, !busy, Role.Checkbox) { toggle(index) },
                verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked, onCheckedChange = null, enabled = !busy)
                Text(step, Modifier.weight(1f).padding(start = 12.dp, top = 8.dp, bottom = 8.dp))
            }
            HorizontalDivider()
        }
        Text("${saved.checkedStepIds.size} of ${a.steps.size} steps checked")
        Notice(if (saved.completed) "You did it. Uncheck a step to reopen this plan."
            else "Your checklist is saved as you go. Marking completed checks all steps. Reopen this plan from Sessions.")
        Text(saved.candidate.relevance, style = MaterialTheme.typography.bodyMedium)
        Text("Source: ${saved.candidate.source}. Time and cost are estimates.", style = MaterialTheme.typography.bodySmall)
    }
}
