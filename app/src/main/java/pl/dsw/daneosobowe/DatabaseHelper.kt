package pl.dsw.daneosobowe

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.Collator
import java.util.Locale

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "persons.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE persons (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                first_name TEXT NOT NULL,
                last_name TEXT NOT NULL,
                birth_date TEXT NOT NULL,
                phone TEXT NOT NULL,
                email TEXT NOT NULL,
                address TEXT NOT NULL
            )
            """
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS persons")
        onCreate(db)
    }

    fun addPerson(person: Person): Boolean {
        val values = ContentValues()
        values.put("first_name", person.firstName)
        values.put("last_name", person.lastName)
        values.put("birth_date", person.birthDate)
        values.put("phone", person.phone)
        values.put("email", person.email)
        values.put("address", person.address)
        return writableDatabase.insert("persons", null, values) != -1L
    }

    fun getAllPersons(): List<Person> {
        val persons = mutableListOf<Person>()
        val cursor = readableDatabase.rawQuery(
            "SELECT id, first_name, last_name, birth_date, phone, email, address FROM persons",
            null
        )
        while (cursor.moveToNext()) {
            persons.add(
                Person(
                    id = cursor.getLong(0),
                    firstName = cursor.getString(1),
                    lastName = cursor.getString(2),
                    birthDate = cursor.getString(3),
                    phone = cursor.getString(4),
                    email = cursor.getString(5),
                    address = cursor.getString(6)
                )
            )
        }
        cursor.close()

        val collator = Collator.getInstance(Locale("pl", "PL"))
        collator.strength = Collator.SECONDARY
        return persons.sortedWith(
            compareBy<Person, String>(collator) { it.lastName }
                .thenBy(collator) { it.firstName }
        )
    }

    fun deletePerson(id: Long): Boolean {
        return writableDatabase.delete("persons", "id = ?", arrayOf(id.toString())) > 0
    }

    fun emailExists(email: String): Boolean {
        val cursor = readableDatabase.rawQuery(
            "SELECT id FROM persons WHERE email = ? COLLATE NOCASE",
            arrayOf(email)
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }
}
