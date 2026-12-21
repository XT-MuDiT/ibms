package com.example.ui.components

import com.example.ui.util.tx
import android.content.Intent
import android.provider.ContactsContract
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.ui.theme.NeoSun
import com.example.ui.theme.neoInk
import com.example.ui.util.PhoneUtil

/**
 * Opens the phone's contact list and hands back the chosen name and number, already cleaned
 * (+91, spaces and dashes removed). The system picker grants read access to just that one
 * contact, so the app does not need the Contacts permission.
 */
@Composable
fun rememberPhoneContactPicker(onPicked: (name: String, phone: String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val latest by rememberUpdatedState(onPicked)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                null,
                null,
                null
            )?.use { c ->
                if (c.moveToFirst()) {
                    val name = c.getString(0).orEmpty().trim()
                    val number = PhoneUtil.forStorage(c.getString(1))
                    latest(name, number)
                }
            }
        }.onFailure {
            Toast.makeText(context, tx("Contact nahi padh paye, number khud likho", "Could not read contact, type the number"), Toast.LENGTH_SHORT).show()
        }
    }
    return remember(launcher) {
        {
            runCatching {
                launcher.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI))
            }.onFailure {
                Toast.makeText(context, tx("Phone me contacts app nahi mila", "No contacts app on this phone"), Toast.LENGTH_SHORT).show()
            }
        }
    }
}

/** Small contacts button for the end of a phone field. */
@Composable
fun ContactPickIcon(onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    IconButton(onClick = onClick, modifier = modifier.testTag("pick_contact_button")) {
        Icon(
            Icons.Default.Contacts,
            contentDescription = tx("Contact se number lo", "Pick number from contacts"),
            tint = if (tint == Color.Unspecified) neoInk(NeoSun) else tint
        )
    }
}
