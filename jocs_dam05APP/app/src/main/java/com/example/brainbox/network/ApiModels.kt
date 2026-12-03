package com.example.brainbox.network

import com.google.gson.annotations.SerializedName
import com.google.gson.JsonParser

// 1. Registro de nuevo usuario (POST /api/users/register)
data class RegisterRequest(
    @SerializedName("NombreUsuario")
    val nombreUsuarioPascal: String,

    @SerializedName("nombreUsuario")
    val nombreUsuario: String,

    @SerializedName("Contrasena")
    val contrasenaPascal: String,

    @SerializedName("contrasena")
    val contrasena: String,

    @SerializedName("claveHash")
    val claveHash: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("IdRol")
    val idRolPascal: Int = 2,

    @SerializedName("idRol")
    val idRol: Int = 2
) {
    constructor(user: String, passHash: String, role: Int = 2) : this(
        nombreUsuarioPascal = user,
        nombreUsuario = user,
        contrasenaPascal = passHash,
        contrasena = passHash,
        claveHash = passHash,
        password = passHash,
        idRolPascal = role,
        idRol = role
    )
}

// 2. Inicio de Sesión (POST /api/users/login)
data class LoginRequest(
    @SerializedName("NombreUsuario")
    val nombreUsuarioPascal: String,

    @SerializedName("nombreUsuario")
    val nombreUsuario: String,

    @SerializedName("Contrasena")
    val contrasenaPascal: String,

    @SerializedName("contrasena")
    val contrasena: String,

    @SerializedName("claveHash")
    val claveHash: String,

    @SerializedName("password")
    val password: String
) {
    constructor(user: String, passHash: String) : this(
        nombreUsuarioPascal = user,
        nombreUsuario = user,
        contrasenaPascal = passHash,
        contrasena = passHash,
        claveHash = passHash,
        password = passHash
    )
}

data class UserResponse(
    @SerializedName("IdUsuario", alternate = ["idUsuario", "userId", "id"])
    val idUsuario: Int,

    @SerializedName("NombreUsuario", alternate = ["nombreUsuario", "username"])
    val nombreUsuario: String? = null,

    @SerializedName("IdRol", alternate = ["idRol", "roleId"])
    val idRol: Int? = 2
)

/**
 * Función auxiliar para parsear respuestas de usuario independientemente de si la API
 * devuelve un número primitivo (ej: 5), un JSON con IdUsuario/idUsuario/id/userId o un string.
 */
fun parseUserResponse(rawJson: String, defaultUsername: String): UserResponse {
    if (rawJson.isBlank()) return UserResponse(idUsuario = 1, nombreUsuario = defaultUsername)
    try {
        val element = JsonParser.parseString(rawJson)
        if (element.isJsonPrimitive) {
            val prim = element.asJsonPrimitive
            val id = if (prim.isNumber) prim.asInt else prim.asString.toIntOrNull() ?: 1
            return UserResponse(idUsuario = id, nombreUsuario = defaultUsername)
        } else if (element.isJsonObject) {
            val obj = element.asJsonObject
            val idKeys = listOf("IdUsuario", "idUsuario", "userId", "id", "Id")
            var extractedId: Int? = null
            for (key in idKeys) {
                if (obj.has(key) && !obj.get(key).isJsonNull) {
                    val field = obj.get(key)
                    if (field.isJsonPrimitive) {
                        extractedId = if (field.asJsonPrimitive.isNumber) field.asInt else field.asString.toIntOrNull()
                        if (extractedId != null) break
                    }
                }
            }
            val nameKeys = listOf("NombreUsuario", "nombreUsuario", "username", "name")
            var extractedName: String? = null
            for (key in nameKeys) {
                if (obj.has(key) && !obj.get(key).isJsonNull) {
                    extractedName = obj.get(key).asString
                    if (!extractedName.isNullOrBlank()) break
                }
            }
            return UserResponse(
                idUsuario = extractedId ?: 1,
                nombreUsuario = extractedName ?: defaultUsername
            )
        }
    } catch (ignored: Exception) {}
    
    val numberMatch = Regex("\\d+").find(rawJson)
    val foundId = numberMatch?.value?.toIntOrNull() ?: 1
    return UserResponse(idUsuario = foundId, nombreUsuario = defaultUsername)
}

// 3. Guardar Partida (POST /api/sessions)
data class SessionRequest(
    @SerializedName("IdUsuario", alternate = ["idUsuario", "userId"])
    val idUsuario: Int,

    @SerializedName("FechaPartida", alternate = ["fechaPartida", "gameDate"])
    val fechaPartida: String, // Formato ISO 8601

    @SerializedName("Duracion", alternate = ["duracion", "durationSeconds"])
    val duracion: Int, // En segundos

    @SerializedName("Estrellas", alternate = ["estrellas", "stars"])
    val estrellas: Int // 0 a 5
)

data class SessionResponse(
    @SerializedName("IdPartida", alternate = ["idPartida", "sessionId", "id"])
    val idPartida: Int
)

fun parseSessionResponse(rawJson: String): Int {
    if (rawJson.isBlank()) return 1
    try {
        val element = JsonParser.parseString(rawJson)
        if (element.isJsonPrimitive) {
            val prim = element.asJsonPrimitive
            return if (prim.isNumber) prim.asInt else prim.asString.toIntOrNull() ?: 1
        } else if (element.isJsonObject) {
            val obj = element.asJsonObject
            val keys = listOf("IdPartida", "idPartida", "sessionId", "id", "Id")
            for (key in keys) {
                if (obj.has(key) && !obj.get(key).isJsonNull) {
                    val field = obj.get(key)
                    if (field.isJsonPrimitive) {
                        val parsed = if (field.asJsonPrimitive.isNumber) field.asInt else field.asString.toIntOrNull()
                        if (parsed != null) return parsed
                    }
                }
            }
        }
    } catch (ignored: Exception) {}
    
    val numberMatch = Regex("\\d+").find(rawJson)
    return numberMatch?.value?.toIntOrNull() ?: 1
}

// 4. Detalle de Pregunta (POST /api/preguntas-partidas)
data class QuestionDetailRequest(
    @SerializedName("IdPartida", alternate = ["idPartida", "sessionId"])
    val idPartida: Int,

    @SerializedName("IdPregunta", alternate = ["idPregunta", "questionId"])
    val idPregunta: Int,

    @SerializedName("Acierto", alternate = ["acierto", "isCorrect"])
    val acierto: Int // 1 = Acierto, 0 = Fallo
)

// 5. Actualizar estadísticas globales de la pregunta (PUT /api/questions/{id})
data class QuestionStatsUpdate(
    @SerializedName("Acierto", alternate = ["acierto", "isCorrect"])
    val acierto: Boolean
)
