
import java.io.BufferedReader
import java.io.BufferedWriter

data class Maestre(
    val id: Int,
    val proceso: Process,
    val entrada: BufferedWriter,
    val salida: BufferedReader
)
