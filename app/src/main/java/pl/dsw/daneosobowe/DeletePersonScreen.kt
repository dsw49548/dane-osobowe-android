package pl.dsw.daneosobowe

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DeletePersonScreen(db: DatabaseHelper) {
    val context = LocalContext.current
    var persons by remember { mutableStateOf(db.getAllPersons()) }
    var personToDelete by remember { mutableStateOf<Person?>(null) }

    if (persons.isEmpty()) {
        Text(
            text = "Brak osób do usunięcia",
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .testTag("text_empty_delete")
        )
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("delete_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(persons) { person ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_item_${person.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${person.firstName} ${person.lastName}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(person.email)
                        }
                        IconButton(
                            onClick = { personToDelete = person },
                            modifier = Modifier.testTag("button_delete_${person.id}")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Usuń osobę")
                        }
                    }
                }
            }
        }
    }

    personToDelete?.let { person ->
        AlertDialog(
            onDismissRequest = { personToDelete = null },
            modifier = Modifier
                .semantics { testTagsAsResourceId = true }
                .testTag("dialog_delete"),
            title = { Text("Usuwanie osoby") },
            text = {
                Text("Czy na pewno usunąć osobę ${person.firstName} ${person.lastName}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        db.deletePerson(person.id)
                        persons = db.getAllPersons()
                        personToDelete = null
                        Toast.makeText(context, "Usunięto osobę", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("button_confirm_delete")
                ) {
                    Text("Usuń")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { personToDelete = null },
                    modifier = Modifier.testTag("button_cancel_delete")
                ) {
                    Text("Anuluj")
                }
            }
        )
    }
}
