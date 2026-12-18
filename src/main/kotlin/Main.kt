

import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

fun resolverCasa(linea: String): String {

    val partes = linea.trim().split(Regex("\\s+"))

    if (partes.size != 2 || partes[0] != "CASA") {
        return "ERROR peticion incorrecta"
    }

    return when (partes[1]) {
        "Stark" -> "OK Winter is Coming"
        "Lannister" -> "OK Hear Me Roar"
        "Targaryen" -> "OK Fire and Blood"
        "Baratheon" -> "OK Ours is the Fury"
        "Greyjoy" -> "OK We Do Not Sow"
        else -> "ERROR casa desconocida"
    }
}

fun ejecutarMaestre(id: Int) {

    var correctos = 0
    var errores = 0

    while (true) {

        val linea = readlnOrNull() ?: break

        when (linea.trim()) {

            "FIN" -> {
                println("STATS $id $correctos $errores")
                exitProcess(0)
            }

            "TRAICION" -> {
                System.err.println("[T$id] El maestre ha sido ejecutado por traicion")
                exitProcess(7)
            }

            else -> {

                val respuesta = resolverCasa(linea)

                if (respuesta.startsWith("OK")) {
                    correctos++
                } else {
                    errores++
                }

                System.err.println("[T$id] $linea -> $respuesta")
                println(respuesta)
            }
        }
    }
}

fun lanzarMaestre(id: Int): Maestre {

    val directorioLogs = File("logs")
    directorioLogs.mkdirs()

    val java = System.getProperty("java.home") + "/bin/java"
    val classpath = System.getProperty("java.class.path")

    val processBuilder = ProcessBuilder(
        java,
        "-cp",
        classpath,
        "MainKt",
        "maestre",
        id.toString()
    )

    processBuilder.redirectError(
        ProcessBuilder.Redirect.appendTo(
            File(directorioLogs, "maestre-$id.log")
        )
    )

    val proceso = processBuilder.start()

    return Maestre(
        id,
        proceso,
        proceso.outputStream.bufferedWriter(),
        proceso.inputStream.bufferedReader()
    )
}

fun enviar(maestre: Maestre, mensaje: String): String? {

    return try {

        maestre.entrada.write(mensaje)
        maestre.entrada.newLine()
        maestre.entrada.flush()

        maestre.salida.readLine()

    } catch (e: IOException) {
        null
    }
}

fun cerrar(maestre: Maestre): String {

    val error = "ERROR sin estadisticas"

    return try {

        maestre.entrada.write("FIN")
        maestre.entrada.newLine()
        maestre.entrada.flush()

        // Esperamos un maximo de dos segundos
        if (!maestre.proceso.waitFor(2, TimeUnit.SECONDS)) {

            // Forzamos el cierre si supera el tiempo
            maestre.proceso.destroyForcibly()
            maestre.proceso.waitFor()

            error

        } else {

            // Recuperamos las estadisticas
            maestre.salida.readLine() ?: error
        }

    } catch (e: IOException) {

        if (maestre.proceso.isAlive) {
            maestre.proceso.destroyForcibly()
        }

        error

    } finally {

        // Cerramos los canales de comunicacion
        runCatching { maestre.entrada.close() }
        runCatching { maestre.salida.close() }
    }
}

fun ejecutarComandante(fichero: String, numMaestres: Int) {

    val archivo = File(fichero)

    if (!archivo.isFile) {
        println("ERROR: El fichero no existe")
        return
    }

    if (numMaestres <= 0) {
        println("ERROR: Debe haber al menos un maestre")
        return
    }

    val maestres = mutableListOf<Maestre>()

    var ordenesLeidas = 0
    var maestresCaidos = 0
    var turno = 0

    for (id in 1..numMaestres) {
        maestres.add(lanzarMaestre(id))
    }

    println("Fichero utilizado: $fichero")
    println("Lanzados $numMaestres maestres")

    for (orden in archivo.readLines()) {

        ordenesLeidas++

        // Distribucion mediante Round Robin
        val posicion = turno % numMaestres
        var maestre = maestres[posicion]

        if (!maestre.proceso.isAlive) {

            val codigo = maestre.proceso.exitValue()
            maestresCaidos++

            runCatching { maestre.entrada.close() }
            runCatching { maestre.salida.close() }

            maestre = lanzarMaestre(maestre.id)
            maestres[posicion] = maestre

            println("[T${maestre.id}] Maestre caido (codigo $codigo), relanzado PID ${maestre.proceso.pid()}")
        }

        if (orden.trim() == "FIN") {

            val estadisticas = cerrar(maestre)

            println("[T${maestre.id}] FIN -> $estadisticas")

            maestres[posicion] = lanzarMaestre(maestre.id)

        } else {

            val respuesta = enviar(maestre, orden)

            if (respuesta == null) {

                if (!maestre.proceso.waitFor(2, TimeUnit.SECONDS)) {
                    maestre.proceso.destroyForcibly()
                    maestre.proceso.waitFor()
                }

                val codigo = maestre.proceso.exitValue()
                maestresCaidos++

                runCatching { maestre.entrada.close() }
                runCatching { maestre.salida.close() }

                // Lanzamos un sustituto
                val sustituto = lanzarMaestre(maestre.id)
                maestres[posicion] = sustituto

                println("[T${maestre.id}] $orden -> maestre caido (codigo $codigo), relanzado PID ${sustituto.proceso.pid()}")

            } else {

                println("[T${maestre.id}] $orden -> $respuesta")
            }
        }

        turno++
    }

    println()
    println("Resumen:")

    for (maestre in maestres) {

        val estadisticas = cerrar(maestre)

        val codigo = if (!maestre.proceso.isAlive) {
            maestre.proceso.exitValue().toString()
        } else {
            "desconocido"
        }

        println("$estadisticas (codigo $codigo)")
    }

    println("Ordenes leidas: $ordenesLeidas")
    println("Maestres caidos: $maestresCaidos")
}

fun main(args: Array<String>) {

    when (args.firstOrNull()) {

        "maestre" -> {

            val id = args.getOrNull(1)?.toIntOrNull()

            if (id == null || id <= 0) {
                System.err.println("ERROR: Identificador incorrecto")
                exitProcess(1)
            }

            ejecutarMaestre(id)
        }

        "comandar" -> {

            val fichero = args.getOrNull(1)
            val numMaestres = args.getOrNull(2)?.toIntOrNull()

            if (fichero == null || numMaestres == null) {
                println("Uso: comandar <fichero> <numMaestres>")
                exitProcess(1)
            }

            ejecutarComandante(fichero, numMaestres)
        }

        else -> {
            ejecutarComandante("pruebas/ordenes.txt", 3)
        }
    }
}
