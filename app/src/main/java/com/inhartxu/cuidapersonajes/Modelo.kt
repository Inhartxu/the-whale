package com.inhartxu.cuidapersonajes

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

enum class Especie(val nombre: String) {
    POLLITO("Gallina"),
    DRAGON("Dragón rosa"),
    DRAGON_AZUL("Dragón azul"),
    BALLENA("Ballena morada"),
    CONEJO("Conejito"),
    RENO("Reno"),
    RATON_CHEF("Ratón chef"),
    GATO_GAMBA("Gato gamba"),
    SUSHI_PEZ("Pez sushi"),
    PERRO_SALCHICHA("Perrito salchicha"),
    TORTUGA("Tortuga"),
    RAYA_CREPE("Raya crepe"),
    SERPIENTE_DONUT("Serpiente dona"),
    AJOLOTE_ROSA("Ajolote rosa"),
    DRAGON_AMARILLO("Dragón amarillo"),
    DRAGON_VERDE("Dragón verde"),
    DRAGON_ROJO("Dragón rojo"),
    DRAGON_MORADO("Dragón morado"),
    VACA_VERDE("Vaca verde"),
    MONSTRUO_AZUL("Monstruo azul"),
    GATO_NARANJA("Gato naranja"),
    OSO_NAVIDAD("Oso Papá Noel"),
    CACTUS_LAZO("Cactus con lazo"),
    POLLITO_AMARILLO("Pollito amarillo"),
    PATO_GAFAS("Pato con gafas"),
    ERIZO("Erizo"),
    DINO_AZUL("Dinosaurio azul"),
    TIBURON_NINO("Niño tiburón"),
    UNICORNIO_PANDA("Unicornio panda"),
    PANDA_TE("Panda con té")
}

enum class Animo { NORMAL, FELIZ, TRISTE, ENFERMO, DORMIDO, MUERTO }

// Habitaciones de la casa. Cada cuidado se hace en su sitio, como en Tom 2.
enum class Habitacion(val nombre: String, val destino: String, val emoji: String) {
    SALON("Salón", "el salón", "🛋️"),
    PARQUE("Parque", "el parque", "🛝"),
    COCINA("Cocina", "la cocina", "🍳"),
    BANO("Baño", "el baño", "🚿"),
    DORMITORIO("Dormitorio", "el dormitorio", "🛏️")
}

val ETAPAS = listOf("Huevo", "Bebé", "Joven", "Adulto")
// Tiempos "base" en minutos. Con estadísticas medias (50 %) el huevo tarda un día (1440 min);
// con todo al 100 % tarda unas 14 horas. Las estadísticas también aceleran el crecimiento.
const val META_HUEVO = 1440.0
const val JOVEN_MIN = 2880.0
const val ADULTO_MIN = 5760.0
const val MAX_PERSONAJES = 12
// Toques con el kit médico para empezar a revivir a un personaje
const val TOQUES_KIT = 10
private const val CLAVE_GUARDADO = "estado"

private fun cl(v: Double) = v.coerceIn(0.0, 100.0)

class Pet(
    val id: Long,
    val especie: Especie,
    nombre: String,
    edad: Double = 0.0,
    saciedad: Double = 80.0,
    felicidad: Double = 80.0,
    energia: Double = 100.0,
    limpieza: Double = 100.0,
    salud: Double = 100.0,
    dormido: Boolean = false,
    muerto: Boolean = false,
    habitacion: Habitacion = Habitacion.SALON,
    huevoMin: Double = 0.0,
    eclosionado: Boolean = false,
    revivirA: Long = 0L,
    toquesKit: Int = 0
) {
    var nombre by mutableStateOf(nombre)
    var edadMin by mutableDoubleStateOf(edad)
    var saciedad by mutableDoubleStateOf(saciedad)
    var felicidad by mutableDoubleStateOf(felicidad)
    var energia by mutableDoubleStateOf(energia)
    var limpieza by mutableDoubleStateOf(limpieza)
    var salud by mutableDoubleStateOf(salud)
    var dormido by mutableStateOf(dormido)
    var muerto by mutableStateOf(muerto)
    var habitacion by mutableStateOf(habitacion)
    var huevoMin by mutableDoubleStateOf(huevoMin)
    var eclosionado by mutableStateOf(eclosionado)
    // Kit médico: toques acumulados y momento (ms) en que revive; 0 = no está revivindo
    var revivirA by mutableLongStateOf(revivirA)
    var toquesKit by mutableIntStateOf(toquesKit)

    fun etapa(): Int = when {
        !eclosionado -> 0
        edadMin >= ADULTO_MIN -> 3
        edadMin >= JOVEN_MIN -> 2
        else -> 1
    }

    // Calidad de los cuidados entre 0 y 1, según las cinco estadísticas
    fun calidad(): Double = (saciedad + felicidad + energia + limpieza + salud) / 500.0

    // Velocidad del tiempo: 0.5 con todo a 0, 1 con la media al 50 %, 1.715 con todo al 100 %
    fun factorTiempo(): Double {
        val c = calidad()
        return if (c < 0.5) 0.5 + c else 1.0 + (c - 0.5) * 1.43
    }

    // Minutos reales que faltan para que eclosione
    fun minutosParaEclosionar(): Double =
        ((META_HUEVO - huevoMin) / factorTiempo()).coerceAtLeast(0.0)

    fun animo(): Animo = when {
        muerto -> Animo.MUERTO
        dormido -> Animo.DORMIDO
        salud < 40 -> Animo.ENFERMO
        felicidad < 25 -> Animo.TRISTE
        felicidad > 60 -> Animo.FELIZ
        else -> Animo.NORMAL
    }

    // Simula el paso del tiempo (en minutos) para este personaje
    fun avanzar(min: Double) {
        if (muerto) return
        val f = factorTiempo()
        if (!eclosionado) {
            huevoMin += min * f
            if (huevoMin >= META_HUEVO) eclosionado = true
        } else {
            edadMin += min * f
        }
        // Sucio del todo (limpieza 0): todo baja el doble de rápido, para obligar a ducharlo
        val prisa = if (limpieza <= 0.0) 2.0 else 1.0
        if (dormido) {
            // Durmiendo: solo recupera energía; hambre, felicidad, limpieza y salud quedan congeladas
            energia = cl(energia + 4 * min)
        } else {
            saciedad = cl(saciedad - 1.2 * prisa * min)
            felicidad = cl(felicidad - 0.8 * prisa * min)
            energia = cl(energia - 0.6 * prisa * min)
            limpieza = cl(limpieza - 0.7 * min)
            val descuidado = saciedad < 20 || limpieza < 20 || energia < 10
            if (descuidado) {
                salud = cl(salud - 1.5 * prisa * min)
            } else if (saciedad > 50 && limpieza > 50 && energia > 30) {
                salud = cl(salud + 0.3 * min)
            }
        }
        if (salud <= 0.0) {
            salud = 0.0
            muerto = true
            dormido = false
        }
        // Dormido: sigue durmiendo aunque tenga la energía al máximo (se despierta a mano)
    }

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("especie", especie.name)
        .put("nombre", nombre)
        .put("edad", edadMin)
        .put("saciedad", saciedad)
        .put("felicidad", felicidad)
        .put("energia", energia)
        .put("limpieza", limpieza)
        .put("salud", salud)
        .put("dormido", dormido)
        .put("muerto", muerto)
        .put("habitacion", habitacion.name)
        .put("huevoMin", huevoMin)
        .put("eclosionado", eclosionado)
        .put("revivirA", revivirA)
        .put("toquesKit", toquesKit)

    companion object {
        fun fromJson(o: JSONObject) = Pet(
            id = o.getLong("id"),
            especie = Especie.valueOf(o.getString("especie")),
            nombre = o.getString("nombre"),
            edad = o.getDouble("edad"),
            saciedad = o.getDouble("saciedad"),
            felicidad = o.getDouble("felicidad"),
            energia = o.getDouble("energia"),
            limpieza = o.getDouble("limpieza"),
            salud = o.getDouble("salud"),
            dormido = o.getBoolean("dormido"),
            muerto = o.getBoolean("muerto"),
            habitacion = Habitacion.valueOf(o.optString("habitacion", Habitacion.SALON.name)),
            huevoMin = o.optDouble("huevoMin", META_HUEVO),
            eclosionado = o.optBoolean("eclosionado", true),
            revivirA = o.optLong("revivirA", 0L),
            toquesKit = o.optInt("toquesKit", 0)
        )
    }
}

enum class Comida(val nombre: String, val emoji: String, val precio: Int = 1) {
    MANZANA("Manzana", "🍎"),
    PLATANO("Plátano", "🍌"),
    PIZZA("Pizza", "🍕"),
    TARTA("Tarta", "🍰"),
    ZANAHORIA("Zanahoria", "🥕"),
    SUSHI("Sushi", "🍣"),
    TORTITAS("Tortitas", "🥞"),
    DONUT("Donut", "🍩"),
    HELADO("Helado", "🍦"),
    GALLETA("Galleta", "🍪"),
    FRESA("Fresas", "🍓"),
    UVA("Uvas", "🍇"),
    SANDIA("Sandía", "🍉"),
    HAMBURGUESA("Hamburguesa", "🍔"),
    PAN("Pan", "🍞"),
    QUESO("Queso", "🧀")
}

class Juego(private val prefs: SharedPreferences?) {
    val pets = mutableStateListOf<Pet>()
    var activo by mutableIntStateOf(0)
    var aviso by mutableStateOf("")
    var monedas by mutableIntStateOf(0)
    // Caja sorpresa: aparece cada hora; este es el momento en que estará lista
    var proximaCaja by mutableLongStateOf(System.currentTimeMillis() + 3600_000L)
    // Grieta del huevo: momento en que se abre (0 = no hay grieta activa)
    var grietaHasta by mutableLongStateOf(0L)
    // Último bocado: se usa para animar al personaje comiendo
    var bocadoComida by mutableStateOf<Comida?>(null)
    var bocadoId by mutableIntStateOf(0)
    // Comida guardada por tipo; cada tipo empieza con una unidad
    val inventario = mutableStateMapOf<Comida, Int>()
    val alimentos: Int get() = inventario.values.sum()

    private var avisoHasta = 0L
    private var ultimo = System.currentTimeMillis()
    private var contador = 0

    val actual: Pet?
        get() = pets.getOrNull(activo)

    init {
        Comida.entries.forEach { inventario[it] = 1 }
        cargar()
    }

    private fun cargar() {
        val s = prefs?.getString(CLAVE_GUARDADO, null) ?: return
        try {
            val obj = JSONObject(s)
            val arr = obj.getJSONArray("pets")
            for (i in 0 until arr.length()) pets.add(Pet.fromJson(arr.getJSONObject(i)))
            activo = obj.optInt("activo", 0).coerceIn(0, max(0, pets.lastIndex))
            ultimo = obj.optLong("ultimo", ultimo)
            monedas = obj.optInt("monedas", 0)
            proximaCaja = obj.optLong("proximaCaja", System.currentTimeMillis() + 3600_000L)
            grietaHasta = obj.optLong("grietaHasta", 0L)
            obj.optJSONObject("comidas")?.let { o ->
                Comida.entries.forEach { c -> if (o.has(c.name)) inventario[c] = o.optInt(c.name, 0) }
            }
        } catch (e: Exception) {
            pets.clear()
        }
    }

    fun guardar() {
        val arr = JSONArray()
        pets.forEach { arr.put(it.toJson()) }
        val obj = JSONObject()
            .put("pets", arr)
            .put("activo", activo)
            .put("ultimo", ultimo)
            .put("monedas", monedas)
            .put("proximaCaja", proximaCaja)
            .put("grietaHasta", grietaHasta)
            .put("comidas", JSONObject().also { j -> Comida.entries.forEach { c -> j.put(c.name, inventario[c] ?: 0) } })
        prefs?.edit()?.putString(CLAVE_GUARDADO, obj.toString())?.apply()
    }

    // Llamado cada segundo: avanza el tiempo también mientras la app estaba cerrada (máximo 8 h)
    fun tick(ahora: Long) {
        var min = (ahora - ultimo) / 60000.0
        ultimo = ahora
        if (min <= 0.0) return
        min = min.coerceAtMost(480.0)
        pets.forEach { p ->
            val estabaHuevo = !p.eclosionado
            p.avanzar(min)
            if (estabaHuevo && p.eclosionado) avisar("¡${p.nombre} ha eclosionado! 🐣")
        }
        pets.forEach { p -> if (p.muerto && p.revivirA > 0 && ahora >= p.revivirA) revivir(p) }
        contador++
        if (contador % 10 == 0) guardar()
    }

    fun avisar(texto: String) {
        aviso = texto
        avisoHasta = System.currentTimeMillis() + 4000
    }

    fun textoEstado(p: Pet): String {
        if (System.currentTimeMillis() < avisoHasta && aviso.isNotEmpty()) return aviso
        return when {
            p.muerto && p.revivirA > 0 -> "${p.nombre} revive en ${textoEspera(p.revivirA)}."
            p.muerto && p.habitacion == Habitacion.BANO -> "Usa el kit médico: toca (${p.toquesKit}/$TOQUES_KIT)."
            p.muerto -> "${p.nombre} se ha ido. Llévalo al baño con el kit médico."
            !p.eclosionado -> "${p.nombre} está dentro del huevo. Cuídalo para que eclosione."
            p.dormido -> "Zzz..."
            p.salud < 40 -> "${p.nombre} está malito. Dale medicina."
            p.saciedad < 30 && p.habitacion == Habitacion.COCINA -> "${p.nombre} tiene hambre. Dale de comer."
            p.saciedad < 30 -> "${p.nombre} tiene hambre. Llévalo a la cocina."
            p.limpieza < 30 && p.habitacion == Habitacion.BANO -> "${p.nombre} necesita una ducha."
            p.limpieza < 30 -> "${p.nombre} necesita una ducha. Llévalo al baño."
            p.energia < 20 && p.habitacion == Habitacion.DORMITORIO -> "${p.nombre} tiene sueño."
            p.energia < 20 -> "${p.nombre} tiene sueño. Llévalo al dormitorio."
            p.felicidad < 30 -> "${p.nombre} está aburrido. Llévalo al salón a jugar."
            else -> "${p.nombre} está contento."
        }
    }

    // Kit médico en el baño: cada toque cuenta; al llegar a TOQUES_KIT empieza la cuenta de 15 horas
    fun tocarKit() = accion(permiteMuerto = true) { p ->
        when {
            !p.muerto -> avisar("${p.nombre} no necesita el kit.")
            p.habitacion != Habitacion.BANO -> avisar("Llévalo al baño para usar el kit médico.")
            p.revivirA > 0 -> avisar("El kit ya está puesto. Espera a que revive.")
            else -> {
                p.toquesKit++
                if (p.toquesKit >= TOQUES_KIT) {
                    p.revivirA = System.currentTimeMillis() + 15L * 3600_000L
                    avisar("🧰 Kit médico puesto. Revivirá en 15 horas.")
                }
            }
        }
    }

    private fun revivir(p: Pet) {
        p.muerto = false
        p.revivirA = 0L
        p.toquesKit = 0
        p.salud = 40.0
        p.saciedad = 50.0
        p.felicidad = 50.0
        p.energia = 60.0
        p.limpieza = 60.0
        avisar("¡${p.nombre} ha revivido! 💚")
    }

    private fun textoEspera(hasta: Long): String {
        val min = ((hasta - System.currentTimeMillis()) / 60000L).coerceAtLeast(0L)
        return "${min / 60} h ${min % 60} min"
    }

    private fun accion(permiteMuerto: Boolean = false, fn: (Pet) -> Unit) {
        val p = actual ?: return
        if (p.muerto && !permiteMuerto) return
        fn(p)
        guardar()
    }

    // Comprueba que el personaje está en la habitación necesaria para un cuidado
    private fun exige(p: Pet, h: Habitacion): Boolean {
        if (p.habitacion == h) return true
        avisar("Llévalo a ${h.destino} primero.")
        return false
    }

    fun irA(h: Habitacion) = accion(permiteMuerto = true) { p ->
        when {
            p.dormido -> avisar("Está durmiendo. Despiértalo primero.")
            p.habitacion == h -> avisar("Ya está en ${h.destino}.")
            else -> {
                p.habitacion = h
                avisar("${p.nombre} va a ${h.destino}.")
            }
        }
    }

    // Da de comer una comida concreta: consume una unidad y da 1000 monedas
    fun alimentar(c: Comida) = accion { p ->
        if (exige(p, Habitacion.COCINA)) {
            val cantidad = inventario[c] ?: 0
            when {
                p.dormido -> avisar("${p.nombre} está durmiendo, shh...")
                cantidad <= 0 -> avisar("No te quedan ${c.nombre.lowercase()}. Compra en la tienda 🛒")
                p.saciedad >= 95 -> avisar("${p.nombre} ya está lleno.")
                else -> {
                    inventario[c] = cantidad - 1
                    monedas += 1000
                    p.saciedad = cl(p.saciedad + 30)
                    p.limpieza = cl(p.limpieza - 5)
                    bocadoComida = c
                    bocadoId++
                    avisar("¡Qué rico! ${c.emoji} +1000 monedas")
                }
            }
        }
    }

    // Comer con lo primero que haya en la nevera (botón principal de la cocina)
    fun comer() {
        val c = Comida.entries.firstOrNull { (inventario[it] ?: 0) > 0 }
        if (c == null) {
            avisar("No te quedan alimentos. Compra en la tienda 🛒")
        } else {
            alimentar(c)
        }
    }

    // Cada unidad cuesta 1 moneda
    fun comprar(c: Comida, cantidad: Int) {
        if (monedas >= c.precio * cantidad) {
            val coste = c.precio * cantidad
            monedas -= coste
            inventario[c] = (inventario[c] ?: 0) + cantidad
            avisar("Has comprado $cantidad ${c.emoji} por $coste 🪙")
        } else {
            avisar("No tienes monedas suficientes.")
        }
        guardar()
    }

    fun jugar() = accion { p ->
        if (exige(p, Habitacion.PARQUE)) {
            when {
                p.dormido -> avisar("Está durmiendo. Despiértalo primero.")
                p.energia < 15 -> avisar("Está muy cansado. Mejor que duerma.")
                else -> {
                    p.felicidad = cl(p.felicidad + 25)
                    p.energia = cl(p.energia - 12)
                    p.saciedad = cl(p.saciedad - 5)
                    avisar("¡Qué divertido! 🎾")
                }
            }
        }
    }

    fun dormirODespertar() = accion { p ->
        if (p.dormido) {
            p.dormido = false
            avisar("${p.nombre} se despierta.")
        } else if (exige(p, Habitacion.DORMITORIO)) {
            if (p.energia >= 95) {
                avisar("No tiene sueño ahora.")
            } else {
                p.dormido = true
                avisar("Buenas noches... 😴")
            }
        }
    }

    fun limpiar() = accion { p ->
        if (exige(p, Habitacion.BANO)) {
            if (p.dormido) {
                avisar("Mejor bañarlo cuando despierte.")
            } else {
                p.limpieza = 100.0
                p.felicidad = cl(p.felicidad + 5)
                avisar("¡Qué limpio y brillante! 🧼")
            }
        }
    }

    fun medicina() = accion { p ->
        if (p.salud >= 100) {
            avisar("${p.nombre} está sano.")
        } else {
            p.salud = cl(p.salud + 35)
            p.felicidad = cl(p.felicidad - 5)
            avisar("Puaj, pero ya se siente mejor. 💊")
        }
    }

    fun mimar() = accion { p ->
        p.felicidad = cl(p.felicidad + 15)
        avisar(if (p.dormido) "Le acaricias sin despertarlo 💗" else "¡Le encanta! 💗")
    }

    fun cajaLista(): Boolean = System.currentTimeMillis() >= proximaCaja

    // La grieta se abre 5 minutos después de aparecer
    fun empezarGrieta() {
        if (grietaHasta == 0L) {
            grietaHasta = System.currentTimeMillis() + 5 * 60_000L
            guardar()
        }
    }

    // Compra del supermercado: cobra el total y guarda la comida
    fun pagar(carrito: Map<Comida, Int>): Boolean {
        val total = carrito.entries.sumOf { it.key.precio * it.value }
        if (total <= 0) return false
        if (monedas < total) {
            avisar("No tienes monedas suficientes.")
            return false
        }
        monedas -= total
        carrito.forEach { (c, n) -> inventario[c] = (inventario[c] ?: 0) + n }
        guardar()
        avisar("¡Gracias por tu compra!")
        return true
    }

    // Poción de 500 monedas: el huevo activo se la come y eclosiona
    fun comprarPocion(): Boolean {
        val p = actual ?: return false
        if (p.eclosionado) {
            avisar("La poción solo sirve para un huevo.")
            return false
        }
        if (monedas < 500) {
            avisar("Te faltan monedas para la poción (500).")
            return false
        }
        monedas -= 500
        p.huevoMin = META_HUEVO
        p.eclosionado = true
        avisar("¡${p.nombre} ha eclosionado! 🐣")
        guardar()
        return true
    }

    // Cura al personaje (o al huevo) activo
    fun curar(): Boolean {
        val p = actual ?: return false
        if (p.muerto) return false
        p.salud = 100.0
        avisar("${p.nombre} está curado 💚")
        guardar()
        return true
    }

    // Tras abrir la caja, la siguiente aparece dentro de una hora
    fun gastarCaja() {
        proximaCaja = System.currentTimeMillis() + 3600_000L
        grietaHasta = 0L
        guardar()
    }

    fun adoptar(especie: Especie, nombre: String) {
        if (pets.size >= MAX_PERSONAJES) {
            avisar("Ya tienes $MAX_PERSONAJES personajes. Quita uno para adoptar otro.")
            return
        }
        val limpio = nombre.trim().ifEmpty { especie.nombre }.take(12)
        pets.add(Pet(System.currentTimeMillis(), especie, limpio))
        activo = pets.lastIndex
        avisar("¡Bienvenido, $limpio!")
        guardar()
    }

    fun quitar() {
        if (pets.isEmpty()) return
        pets.removeAt(activo)
        activo = activo.coerceIn(0, max(0, pets.lastIndex))
        guardar()
    }
}
