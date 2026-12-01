package pl.dsw.daneosobowe

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

@Composable
fun AddPersonScreen(db: DatabaseHelper) {
    val context = LocalContext.current

    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var birthDate by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }

    var firstNameError by rememberSaveable { mutableStateOf("") }
    var lastNameError by rememberSaveable { mutableStateOf("") }
    var birthDateError by rememberSaveable { mutableStateOf("") }
    var phoneError by rememberSaveable { mutableStateOf("") }
    var emailError by rememberSaveable { mutableStateOf("") }
    var addressError by rememberSaveable { mutableStateOf("") }

    fun save() {
        val person = Person(
            firstName = firstName.trim(),
            lastName = lastName.trim(),
            birthDate = birthDate.trim(),
            phone = phone.trim().replace(" ", ""),
            email = email.trim(),
            address = address.trim()
        )

        firstNameError = validateName(person.firstName)
        lastNameError = validateName(person.lastName)
        birthDateError = validateBirthDate(person.birthDate)
        phoneError = validatePhone(person.phone)
        emailError = validateEmail(person.email)
        addressError = validateAddress(person.address)

        if (emailError.isEmpty() && db.emailExists(person.email)) {
            emailError = "Osoba z tym adresem e-mail już istnieje"
        }

        val errors = listOf(
            firstNameError, lastNameError, birthDateError, phoneError, emailError, addressError
        )
        if (errors.any { it.isNotEmpty() }) {
            return
        }

        if (db.addPerson(person)) {
            Toast.makeText(context, "Dodano osobę", Toast.LENGTH_SHORT).show()
            firstName = ""
            lastName = ""
            birthDate = ""
            phone = ""
            email = ""
            address = ""
        } else {
            Toast.makeText(context, "Nie udało się zapisać osoby", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FormField(
            value = firstName,
            onValueChange = { firstName = it },
            label = "Imię",
            error = firstNameError,
            tag = "input_first_name",
            capitalization = KeyboardCapitalization.Words
        )
        FormField(
            value = lastName,
            onValueChange = { lastName = it },
            label = "Nazwisko",
            error = lastNameError,
            tag = "input_last_name",
            capitalization = KeyboardCapitalization.Words
        )
        FormField(
            value = birthDate,
            onValueChange = { birthDate = it },
            label = "Data urodzenia (DD.MM.RRRR)",
            error = birthDateError,
            tag = "input_birth_date"
        )
        FormField(
            value = phone,
            onValueChange = { phone = it },
            label = "Numer telefonu",
            error = phoneError,
            tag = "input_phone",
            keyboardType = KeyboardType.Phone
        )
        FormField(
            value = email,
            onValueChange = { email = it },
            label = "E-mail",
            error = emailError,
            tag = "input_email",
            keyboardType = KeyboardType.Email
        )
        FormField(
            value = address,
            onValueChange = { address = it },
            label = "Adres",
            error = addressError,
            tag = "input_address",
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done
        )
        Button(
            onClick = { save() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .testTag("button_save")
        ) {
            Text("Zapisz")
        }
    }
}

@Composable
fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String,
    tag: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Next
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error.isNotEmpty(),
        supportingText = {
            if (error.isNotEmpty()) {
                Text(error, modifier = Modifier.testTag(tag.replace("input_", "error_")))
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = capitalization,
            imeAction = imeAction
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    )
}

fun validateName(name: String): String {
    if (name.isEmpty()) {
        return "Pole jest wymagane"
    }
    if (name.length < 2 || name.length > 50) {
        return "Wymagane od 2 do 50 znaków"
    }
    if (!name.matches(Regex("\\p{L}+([ -]\\p{L}+)*"))) {
        return "Tylko litery, w środku pojedyncza spacja lub myślnik"
    }
    return ""
}

fun validateBirthDate(birthDate: String): String {
    if (birthDate.isEmpty()) {
        return "Pole jest wymagane"
    }
    if (!birthDate.matches(Regex("[0-9]{2}\\.[0-9]{2}\\.[0-9]{4}"))) {
        return "Podaj datę w formacie DD.MM.RRRR"
    }
    try {
        val formatter = DateTimeFormatter.ofPattern("dd.MM.uuuu")
            .withResolverStyle(ResolverStyle.STRICT)
        val date = LocalDate.parse(birthDate, formatter)
        if (date.isAfter(LocalDate.now())) {
            return "Data nie może być z przyszłości"
        }
        if (date.isBefore(LocalDate.of(1900, 1, 1))) {
            return "Data nie może być wcześniejsza niż 01.01.1900"
        }
    } catch (e: DateTimeParseException) {
        return "Taka data nie istnieje"
    }
    return ""
}

fun validatePhone(phone: String): String {
    if (phone.isEmpty()) {
        return "Pole jest wymagane"
    }
    if (!phone.matches(Regex("\\+?[0-9]{9,15}"))) {
        return "Podaj od 9 do 15 cyfr, opcjonalnie z + na początku"
    }
    return ""
}

fun validateEmail(email: String): String {
    if (email.isEmpty()) {
        return "Pole jest wymagane"
    }
    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
        return "Niepoprawny adres e-mail"
    }
    return ""
}

fun validateAddress(address: String): String {
    if (address.isEmpty()) {
        return "Pole jest wymagane"
    }
    if (address.length < 5 || address.length > 100) {
        return "Wymagane od 5 do 100 znaków"
    }
    return ""
}
