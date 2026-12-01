package pl.dsw.daneosobowe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun PersonListScreen(db: DatabaseHelper) {
    val persons = remember { db.getAllPersons() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Liczba osób: ${persons.size}",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .padding(vertical = 12.dp)
                .testTag("text_person_count")
        )
        if (persons.isEmpty()) {
            Text("Brak zapisanych osób", modifier = Modifier.testTag("text_empty_list"))
        } else {
            LazyColumn(
                modifier = Modifier.testTag("person_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(persons) { person ->
                    PersonCard(person)
                }
            }
        }
    }
}

@Composable
fun PersonCard(person: Person) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("person_item_${person.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${person.firstName} ${person.lastName}",
                style = MaterialTheme.typography.titleMedium
            )
            Text("Data urodzenia: ${person.birthDate}")
            Text("Telefon: ${person.phone}")
            Text("E-mail: ${person.email}")
            Text("Adres: ${person.address}")
        }
    }
}
