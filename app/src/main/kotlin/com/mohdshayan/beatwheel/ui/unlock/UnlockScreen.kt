package com.mohdshayan.beatwheel.ui.unlock

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mohdshayan.beatwheel.R
import com.mohdshayan.beatwheel.di.ServiceLocator
import com.mohdshayan.beatwheel.ui.components.GroupLabel
import com.mohdshayan.beatwheel.ui.components.PrimaryButton
import com.mohdshayan.beatwheel.ui.components.SecondaryButton
import com.mohdshayan.beatwheel.ui.components.findActivity
import com.mohdshayan.beatwheel.ui.theme.Beatwheel

/**
 * The one place the full unlock is sold and restored. Opened only from a locked control or Settings, never
 * on launch or on a timer. The price is always Google Play's own; where Play cannot sell, it says so and the
 * free tier carries on.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnlockScreen(onBack: () -> Unit, vm: UnlockViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val failed by vm.failed.collectAsStateWithLifecycle()
    val checking by vm.checking.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val colors = Beatwheel.colors
    // While Try again waits for Google Play, the Unavailable copy gives way to the Loading row.
    val view = state.view().let { if (checking && it == UnlockView.UNAVAILABLE) UnlockView.LOADING else it }
    val unlocked = view == UnlockView.PURCHASED || view == UnlockView.PRIOR
    val supportEmail = stringResource(R.string.support_email)
    // The buy button and Not now are the same size: declining is as easy as buying.
    val wide = Modifier.fillMaxWidth()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Full unlock", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Text(
                    "Everything in Beatwheel, for one payment",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    state.price?.let { "$it, once. No subscription, no ads, no account." }
                        ?: "No subscription, no ads, no account.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.graphite,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Feature(
                    "Tune against the drone",
                    "The meter keeps measuring while the drone plays. On the speaker, Beatwheel takes its own drone out of " +
                        "what it hears, and near unison it counts the beats per second for you.",
                )
                Feature("Rehearsal-length drift sessions", "Record a held note for up to 60 minutes instead of 5.")
                Feature(
                    "Your own temperaments",
                    "Enter twelve cents offsets, or start from a built-in table and change a few notes. The meter and the drone follow it.",
                )
                Feature(
                    "Your own profiles",
                    "Copy any instrument to keep separate setups, such as a baroque oboe at A 415 and a modern one at 442.",
                )

                GroupLabel("Free, with or without it", start = 0.dp)
                Text(
                    "Strobe disc and needle, all fifteen instruments with transposition, A from 415 to 466 Hz, six temperaments " +
                        "on any tonic, the drone on any note, drift sessions up to 5 minutes with CSV, Stand mode and backup.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.graphite,
                )

                Column(Modifier.padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (view) {
                        UnlockView.LOADING -> {
                            PrimaryButton("Buy", {}, modifier = wide, enabled = false)
                            Text("Getting the price from Google Play", style = MaterialTheme.typography.bodyMedium, color = colors.graphite)
                        }
                        UnlockView.AVAILABLE -> {
                            val activity = context.findActivity()
                            PrimaryButton("Buy for ${state.price}", { activity?.let(vm::buy) }, modifier = wide, enabled = activity != null)
                        }
                        UnlockView.UNAVAILABLE -> {
                            Text(
                                "Google Play cannot sell the full unlock on this phone right now. Check that the Play Store app is " +
                                    "installed, up to date and signed in, then try again. Everything free keeps working.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            SecondaryButton("Try again", vm::retry, modifier = wide)
                        }
                        UnlockView.PENDING -> Text(
                            "Your payment is pending. The full unlock turns on when Google Play confirms it. " +
                                "You do not need to keep this screen open.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        UnlockView.PURCHASED -> Done("Bought through Google Play on this Google account. Thank you.", onBack)
                        UnlockView.PRIOR -> Done("You bought Beatwheel before it became free, so it is already yours. Thank you.", onBack)
                    }
                    if (!unlocked) {
                        if (failed) {
                            Text(
                                "The purchase did not finish. If Google Play charged you, the unlock turns on the next time you open Beatwheel.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        SecondaryButton("Not now", onBack, modifier = wide)
                    }
                }
                if (!unlocked) {
                    TextButton(onClick = vm::restore, modifier = Modifier.padding(top = 8.dp).heightIn(min = 48.dp)) {
                        Text("Restore purchase")
                    }
                }
                Text(
                    if (view == UnlockView.PRIOR) {
                        // An earlier purchase of the paid app is not a Google Play in-app purchase: it does not come
                        // back on its own after a reinstall, so say what does and offer the code route below.
                        "Your earlier purchase is kept on this phone and moves to a new phone with a phone-to-phone transfer. " +
                            "After a reinstall, email us your Google Play order number and we will send a code. " +
                            "Beatwheel never deletes what you make."
                    } else {
                        "Bought through Google Play, the full unlock belongs to the Google account that bought it, so it comes back " +
                            "after a reinstall or on a new phone signed in to that account. Beatwheel never deletes what you make, " +
                            "with or without the unlock."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.graphite,
                    modifier = Modifier.padding(top = 12.dp),
                )
                if (view == UnlockView.PRIOR) {
                    TextButton(onClick = { emailDeveloper(context, supportEmail) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Email the developer")
                    }
                }
                if (!unlocked) {
                    Text(
                        "Bought Beatwheel before it became free? Then the full unlock is yours. If this phone does not show it, " +
                            "email us your Google Play order number and we will send a code, so you never pay twice.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.graphite,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                    TextButton(onClick = { emailDeveloper(context, supportEmail) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Email the developer")
                    }
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun Feature(title: String, body: String) {
    Column(Modifier.padding(top = 16.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = Beatwheel.colors.graphite, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun Done(body: String, onBack: () -> Unit) {
    Text("The full unlock is on", style = MaterialTheme.typography.titleLarge)
    Text(body, style = MaterialTheme.typography.bodyMedium, color = Beatwheel.colors.graphite)
    PrimaryButton("Done", onBack, modifier = Modifier.fillMaxWidth())
}

private fun emailDeveloper(context: Context, address: String) {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
        .putExtra(Intent.EXTRA_EMAIL, arrayOf(address))
        .putExtra(Intent.EXTRA_SUBJECT, "Beatwheel earlier purchase")
        .putExtra(Intent.EXTRA_TEXT, "My Google Play order number: ")
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        ServiceLocator.messages.show("No email app is set up. Write to $address.")
    }
}
