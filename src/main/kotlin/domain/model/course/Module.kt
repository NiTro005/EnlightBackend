package domain.model.course

data class Module(
    val id: Int,
    val title: String,
    val description: String,
    val serialNumber: Int,
    val workHours: Int,
)