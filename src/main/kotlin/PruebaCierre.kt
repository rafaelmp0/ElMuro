fun main() {


    val proceso = ProcessBuilder(
        "cmd.exe",
        "/c",
        "ping -n 10 127.0.0.1 > nul"
    ).start()

    val maestre = Maestre(
        99,
        proceso,
        proceso.outputStream.bufferedWriter(),
        proceso.inputStream.bufferedReader()
    )

    val inicio = System.currentTimeMillis()

    val resultado = cerrar(maestre)

    val tiempo = System.currentTimeMillis() - inicio

    println("Resultado: $resultado")
    println("Tiempo de espera: $tiempo ms")
    println("Proceso activo: ${proceso.isAlive}")
}
