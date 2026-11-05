package com.plantogether.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.plantogether.R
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
                        open = { model.lockChoices(); nav.navigate("session/$it") }, retry = model::observe,
                        settings = { model.lockChoices(); nav.navigate("settings") { launchSingleTop = true } })
                }
                composable("settings") {
                    SettingsScreen(state, back = { nav.popBackStack() }, delete = model::deleteLocalData)
                }
                composable("session/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    val session = state.sessions.firstOrNull { it.id == entry.arguments?.getString("id") }
                    when {
                        state.loading -> LoadingScreen()
                        session == null -> Page("Session unavailable", back = { nav.popBackStack() }) {
                            Heading("Let's try opening that again.", "Go back and reopen your plan. Your saved details are still on this phone.")
                        }
                        else -> SessionScreen(session, state, model) { model.lockChoices(); nav.popBackStack() }
                    }
                }
            }
            state.error?.let { message ->
                AlertDialog(onDismissRequest = model::clearError, title = { Text("Let's try that again") },
                    text = { Text(message) }, confirmButton = {
                        TextButton(onClick = { model.clearError(); model.observe() }) { Text("Reload saved plans") }
                    }, dismissButton = { TextButton(onClick = model::clearError) { Text("Close") } })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Page(
    title: String, back: (() -> Unit)? = null, footer: (@Composable ColumnScope.() -> Unit)? = null,
    backEnabled: Boolean = true, actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(topBar = {
        TopAppBar(title = { Text(title, style = MaterialTheme.typography.titleMedium) },
            navigationIcon = {
                if (back != null) IconButton(onClick = back, enabled = backEnabled) {
                    Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back")
                }
            }, actions = actions)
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
            CircularProgressIndicator(); Text("Opening your plans…")
        }
    }
}

@Composable
private fun SessionsScreen(
    state: AppState, newSession: () -> Unit, open: (String) -> Unit, retry: () -> Unit, settings: () -> Unit
) {
    if (state.loading) { LoadingScreen(); return }
    Page("Plan Together", footer = { Primary("Plan time together", !state.busy && state.error == null, newSession) }, actions = {
        IconButton(onClick = settings, enabled = !state.busy) {
            Icon(painterResource(R.drawable.ic_settings), contentDescription = "Settings")
        }
    }) {
        Text("Make time for each other", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        Text("Grow closer through small moments you both enjoy.",
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (state.error != null) Secondary("Try loading again", action = retry)
        if (state.sessions.isNotEmpty()) {
            state.sessions.forEach { s ->
                OutlinedCard(onClick = { open(s.id) }, modifier = Modifier.fillMaxWidth(), enabled = !state.busy) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(s.saved?.candidate?.template?.title ?: "${s.first.name.ifBlank { "Person 1" }} + ${s.second.name.ifBlank { "Person 2" }}",
                            style = MaterialTheme.typography.titleMedium)
                        Text(when {
                            s.saved?.completed == true -> "Completed together · tap to revisit"
                            s.saved != null -> "Saved plan · ${s.saved.checkedStepIds.size} of ${s.saved.candidate.template.steps.size} steps"
                            s.stage in setOf(Stage.CHOOSE_FIRST, Stage.CHOOSE_SECOND, Stage.HANDOVER_FIRST, Stage.HANDOVER_SECOND) -> "Private choices in progress"
                            s.stage == Stage.REVEAL -> "Your shared favourites are ready"
                            s.stage == Stage.EXPLORE -> "Ideas ready to explore together"
                            else -> "Planning your time together"
                        }, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${s.draft.minutes.ifBlank { "—" }} min available · EUR ${s.draft.budget.ifBlank { "—" }} total",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(state: AppState, back: () -> Unit, delete: (() -> Unit) -> Unit) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var deleted by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = state.busy) { }
    Page("Settings", back = back, backEnabled = !state.busy) {
        Text("Your data", style = MaterialTheme.typography.titleLarge)
        Text("Your sessions, preferences, choices and saved plans are stored on this phone.")
        Text("Personalisation shares interests and activity details with the service. Names, private choices and checklists stay on your phone.")
        HorizontalDivider()
        Text("Delete local data", style = MaterialTheme.typography.titleMedium)
        Text("Remove all sessions and saved plans, including preferences, choices and checklist progress.")
        OutlinedButton(onClick = { deleted = false; confirmDelete = true }, enabled = !state.busy && !state.loading,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(if (state.busy) "Deleting…" else "Delete all local data")
        }
        if (deleted) Notice("Your local data has been deleted.")
    }
    if (confirmDelete) AlertDialog(onDismissRequest = { confirmDelete = false },
        title = { Text("Delete all local data?") },
        text = { Text("This permanently deletes every session and saved plan, including both people's preferences, choices and checklist progress. This can't be undone.") },
        confirmButton = {
            TextButton(enabled = !state.busy, onClick = {
                confirmDelete = false
                delete { deleted = true }
            }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Delete all") }
        }, dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } })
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
        Stage.HANDOVER_PREFERENCES -> Handover(s.second.name.ifBlank { "Person 2" }, "Share what you enjoy",
            "Add your interests and what feels comfortable. Then explore ideas together.", busy, back) {
            vm.stage(s.id, Stage.PROFILE_SECOND)
        }
        Stage.EXPLORE -> ExploreScreen(s, busy, s.id in state.personalising, back, edit) { vm.startChoices(s.id) }
        Stage.HANDOVER_FIRST, Stage.HANDOVER_SECOND -> {
            val person = if (effectiveStage == Stage.HANDOVER_FIRST) 0 else 1
            Handover(s.profile(person).name, "Choose what feels right for you",
                "Pick anything you'd look forward to, or finish with none. You'll see only the plans you both choose.", busy, back) {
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
    if (editMenu) AlertDialog(onDismissRequest = { editMenu = false }, title = { Text("Find a better fit") },
        text = {
            Column {
                Text("Keep what works for you and change the rest.")
                TextButton(onClick = { editMenu = false; editTarget = Stage.SETUP }) { Text("Edit shared settings") }
                TextButton(onClick = { editMenu = false; editTarget = Stage.PROFILE_FIRST }) { Text("Edit ${s.first.name}'s preferences") }
                TextButton(onClick = { editMenu = false; editTarget = Stage.PROFILE_SECOND }) { Text("Edit ${s.second.name}'s preferences") }
            }
        }, confirmButton = { TextButton(onClick = { editMenu = false }) { Text("Cancel") } })
    editTarget?.let { target ->
        AlertDialog(onDismissRequest = { editTarget = null }, title = { Text("Refresh your ideas?") },
            text = { Text("Updating your settings or preferences replaces these ideas and clears both people's choices. Your shared settings and both profiles are kept for editing.") },
            confirmButton = { TextButton(enabled = !busy, onClick = { editTarget = null; vm.edit(s.id, target) }) { Text("Edit and start fresh") } },
            dismissButton = { TextButton(onClick = { editTarget = null }) { Text("Keep these ideas") } })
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
    Page(if (s.editing) "Your shared time" else "Plan time together", back = back, backEnabled = !busy, footer = {
        Primary(if (s.editing) "Update our ideas" else "Add our interests", !busy) {
            submitted = true
            if (!timeError && !budgetError) next()
        }
    }) {
        Heading("Make a little\ntime for two.", "A few shared limits help us find something you'll both enjoy.")
        OutlinedTextField(draft.minutes, { change(draft.copy(minutes = it)) }, label = { Text("Available minutes") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, isError = submitted && timeError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            supportingText = { Text(if (submitted && timeError) "Enter a positive whole number of minutes." else "Time for the activity, excluding travel.") })
        Chips("Quick picks", listOf("30", "60", "90"), { draft.minutes == it }, { "$it min" }) { change(draft.copy(minutes = it)) }
        OutlinedTextField(draft.budget, { change(draft.copy(budget = it)) }, label = { Text("Total budget for two · EUR") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, isError = submitted && budgetError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            supportingText = { Text(if (submitted && budgetError) "Enter zero or a positive EUR amount with up to two decimals." else "The full amount for both people, not per person.") })
        Chips("Where would you like to be?", Setting.entries, { draft.setting == it }, { it.label }) { change(draft.copy(setting = it)) }
        Notice("Prices are in EUR. Time and cost are estimates. Free plans assume you already have the listed materials.")
    }
}

@Composable
private fun ProfileScreen(s: Session, person: Int, busy: Boolean, back: () -> Unit, update: (Profile) -> Unit, next: () -> Unit) {
    var profile by remember(s.id, person) { mutableStateOf(s.profile(person)) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    fun change(p: Profile) { profile = p; update(p) }
    val duplicate = profile.name.isNotBlank() && profile.name.trim().equals(s.profile(1 - person).name.trim(), true)
    Page("Person ${person + 1} preferences", back = back, backEnabled = !busy, footer = {
        Primary(when { s.editing -> "Update our ideas"; person == 0 -> "Save and pass the phone"; else -> "Find ideas for us" }, !busy) {
            submitted = true
            if (profile.name.isNotBlank() && !duplicate) next()
        }
    }) {
        Heading("What makes\nyou smile?", "Share a few interests so we can find something for both of you. You can leave them open, too.")
        OutlinedTextField(profile.name, { change(profile.copy(name = it.take(40))) }, label = { Text("Your display name") },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            isError = submitted && (profile.name.isBlank() || duplicate), supportingText = {
                Text(when { submitted && duplicate -> "Choose a different name so we can tell your turns apart."
                    submitted && profile.name.isBlank() -> "Add a name so we know whose turn it is."
                    else -> "So we know whose turn it is." })
            })
        Chips("What you enjoy · optional", Interest.entries, { it in profile.interests }, { it.label }) {
            change(profile.copy(interests = if (it in profile.interests) profile.interests - it else profile.interests + it))
        }
        Chips("Your comfortable activity level", Intensity.entries, { profile.intensity == it }, { it.label }) { change(profile.copy(intensity = it)) }
        Text("Gentle: seated or relaxed. Light: easy walking. Moderate: more active movement.", style = MaterialTheme.typography.bodySmall)
        Chips("Anything you'd like to skip? · optional", Category.entries, { it in profile.exclusions }, { it.label }) {
            change(profile.copy(exclusions = if (it in profile.exclusions) profile.exclusions - it else profile.exclusions + it))
        }
        Notice("Anything you skip stays out of your suggestions. Your interests help us find a good fit within both people's limits.")
    }
}

@Composable
private fun Handover(name: String, task: String, description: String, busy: Boolean, back: () -> Unit, ready: () -> Unit) {
    Page("Pass the phone", back = back, backEnabled = !busy, footer = { Primary("I'm $name · I'm ready", !busy, ready) }) {
        Spacer(Modifier.height(20.dp))
        Surface(Modifier.size(80.dp).align(Alignment.CenterHorizontally), shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.primaryContainer) {
            Box(contentAlignment = Alignment.Center) { Text(name.take(1).uppercase(), style = MaterialTheme.typography.headlineLarge) }
        }
        Heading("Your turn,\n$name.", task)
        Text(description)
        Notice("Pass the phone to $name before continuing. Earlier private choices stay hidden.")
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
            if (expanded) {
                a.steps.forEachIndexed { index, step -> Text("${index + 1}. $step", style = MaterialTheme.typography.bodyMedium) }
                Text("Source: ${candidate.source}", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ExploreScreen(s: Session, busy: Boolean, personalising: Boolean, back: () -> Unit, edit: () -> Unit, choose: () -> Unit) {
    Page("Explore together", back, backEnabled = !busy, footer = {
        if (s.candidates.isNotEmpty()) Primary(if (personalising) "Choose these plans now" else "Choose our favourites", !busy, choose)
        Secondary("Adjust time or preferences", !busy, edit)
    }) {
        Heading(if (s.candidates.isEmpty()) "No plans fit\njust yet." else "A few ideas\nfor the two of you.",
            "${s.first.name} + ${s.second.name} · ${s.draft.minutes} ${if (s.draft.minutes.trim().toIntOrNull() == 1) "minute" else "minutes"} available")
        val settings = s.draft.validated()
        Text("Budget ${settings?.let { euros(it.budgetCents) } ?: "EUR —"} total · ${s.draft.setting.label}")
        if (personalising) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Notice("Adding a personal touch… You can start choosing now.")
        } else s.personalisationNotice?.let { Notice(it) }
        when (s.eligibleCount) {
            0 -> Notice("A little more time or a different setting may open up more ideas. Your preferences are kept, and anything you've excluded stays out.")
            1, 2 -> Notice("We found ${s.eligibleCount} ${if (s.eligibleCount == 1) "idea that fits" else "ideas that fit"} your shared limits. Explore ${if (s.eligibleCount == 1) "it" else "them"}, or adjust your preferences.")
            else -> Text("Three ideas to explore together. Then take turns choosing your favourites.")
        }
        s.candidates.forEach { key(it.template.id) { PlanCard(it) } }
        Text("Time and cost are estimates for two. No live venue or price information.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ChoicesScreen(s: Session, person: Int, busy: Boolean, back: () -> Unit, toggle: (String) -> Unit, finish: () -> Unit) {
    var confirmEmpty by rememberSaveable { mutableStateOf(false) }
    val selected = s.choices(person)
    Page("${s.profile(person).name}'s turn", back, backEnabled = !busy, footer = {
        Text("${selected.size} ${if (selected.size == 1) "plan" else "plans"} selected", Modifier.align(Alignment.CenterHorizontally))
        Primary("I'm done choosing", !busy) { if (selected.isEmpty()) confirmEmpty = true else finish() }
    }) {
        Heading("${s.profile(person).name},\nwhat would you enjoy?", "Choose anything you'd look forward to. Only the ideas you both pick will be revealed.")
        s.candidates.forEach { candidate -> key(candidate.template.id) {
            PlanCard(candidate, candidate.template.id in selected, !busy) { toggle(candidate.template.id) }
        } }
    }
    if (confirmEmpty) AlertDialog(onDismissRequest = { confirmEmpty = false }, title = { Text("Finish without choosing?") },
        text = { Text("That's okay. Finishing with no choices means there won't be a shared favourite this round. You can still go back and choose.") },
        confirmButton = { TextButton(enabled = !busy, onClick = { confirmEmpty = false; finish() }) { Text("Finish without choosing") } },
        dismissButton = { TextButton(onClick = { confirmEmpty = false }) { Text("Keep exploring") } })
}

@Composable
private fun RevealScreen(s: Session, busy: Boolean, back: () -> Unit, edit: () -> Unit, again: () -> Unit, save: (String) -> Unit) {
    val mutual = mutualSelections(s.firstSelections, s.secondSelections)
    var picked by rememberSaveable(s.id) { mutableStateOf<String?>(null) }
    Page("Reveal together", back, backEnabled = !busy, footer = {
        if (mutual.isNotEmpty()) Primary("Save our plan", !busy && picked in mutual) { picked?.let(save) }
        Secondary("Choose again", !busy, again)
        TextButton(onClick = edit, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Explore different ideas") }
    }) {
        Heading(if (mutual.isEmpty()) "No shared favourites\nthis time." else "You both said yes.",
            if (mutual.isEmpty()) "That's okay. Try another round or explore different ideas together."
            else "${s.first.name} + ${s.second.name} · ${mutual.size} shared ${if (mutual.size == 1) "favourite" else "favourites"}")
        if (mutual.isEmpty()) Notice("Choosing again keeps these ideas and clears both people's choices, so you can start fresh. The choice is always yours.")
        else {
            Text("Choose the one you'd like to make time for together.")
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
    Page(if (saved.completed) "Completed plan" else "Saved plan", home, backEnabled = !busy, footer = {
        if (!saved.completed) Primary("Mark completed", !busy, complete)
    }) {
        Text(if (saved.completed) "COMPLETED TOGETHER" else "SAVED ON THIS DEVICE", color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelMedium)
        Heading(a.title, saved.participants.joinToString(" + "))
        Text("Est. ${a.minutes} min · ${euros(a.costCents)} total\n${a.setting.label} · ${a.intensity.label}")
        Text(a.description)
        saved.candidate.personalisation?.let { Notice(it) }
        Text("Your steps together", style = MaterialTheme.typography.titleLarge)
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
        Notice(if (saved.completed) "A shared moment to look back on. Uncheck a step to reopen this plan."
            else "Enjoy it at your own pace. Your progress is saved as you go. Mark completed checks all steps.")
        Text(saved.candidate.relevance, style = MaterialTheme.typography.bodyMedium)
        Text("Source: ${saved.candidate.source}. Time and cost are estimates.", style = MaterialTheme.typography.bodySmall)
    }
}
