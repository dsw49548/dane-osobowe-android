package pl.dsw.daneosobowe

data class Person(
    val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val birthDate: String,
    val phone: String,
    val email: String,
    val address: String
)
