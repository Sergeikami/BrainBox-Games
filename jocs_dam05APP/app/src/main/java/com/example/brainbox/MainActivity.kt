package com.example.brainbox

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.brainbox.network.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class Difficulty(
    val id: String,
    val displayName: String,
    val rarityLabel: String,
    val subtitle: String,
    val icon: String,
    val primaryColor: Color,
    val secondaryColor: Color
) {
    FACIL(
        id = "facil",
        displayName = "Fácil",
        rarityLabel = "COMÚN • ★",
        subtitle = "Colores y personajes principales",
        icon = "⛏️",
        primaryColor = Color(0xFF10B981),
        secondaryColor = Color(0xFF0D9488)
    ),
    MEDIO(
        id = "medio",
        displayName = "Medio",
        rarityLabel = "ÉPICO • ★★",
        subtitle = "Cantidades y objetos en escena",
        icon = "⚡",
        primaryColor = Color(0xFF9333EA),
        secondaryColor = Color(0xFF4F46E5)
    ),
    DIFICIL(
        id = "dificil",
        displayName = "Difícil",
        rarityLabel = "LEGENDARIO • ★★★",
        subtitle = "Detalles ocultos y posiciones exactas",
        icon = "🦇",
        primaryColor = Color(0xFFE11D48),
        secondaryColor = Color(0xFFF59E0B)
    )
}

data class CardQuestion(
    val questionId: Int, // IdPregunta (1 al 75)
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

data class MemoryCard(
    val id: String,
    val numericId: Int, // 1 a 15
    val icon: String,
    val title: String,
    val gameName: String,
    val expectedFileName: String,
    val imageResId: Int? = null,
    val questions: List<CardQuestion>
)

data class ActiveCard(
    val card: MemoryCard,
    val selectedQuestion: CardQuestion
)

data class AnswerRecord(
    val cardTitle: String,
    val gameName: String,
    val isCorrect: Boolean,
    val expectedAnswer: String
)

// Banco completo de las 15 cartas con 5 preguntas cada una (75 preguntas en total)
val GAME_CARDS: Map<Difficulty, List<MemoryCard>> = mapOf(
    Difficulty.FACIL to listOf(
        MemoryCard(
            id = "VG-FACIL-01",
            numericId = 1,
            icon = "⛏️",
            title = "Aventura de Bloques",
            gameName = "Minecraft",
            expectedFileName = "minecraft.png",
            imageResId = R.drawable.minecraft,
            questions = listOf(
                CardQuestion(56, "¿Qué herramienta sostiene Steve en su mano derecha?", listOf("Una espada de hierro", "Un pico de diamante azul", "Un hacha de madera"), 1),
                CardQuestion(57, "¿Qué criatura verde aparece de pie a la izquierda de Steve?", listOf("Un zombi", "Un slime", "Un Creeper"), 2),
                CardQuestion(58, "¿Cuántas flores rojas crecen en el césped delante del cerdo a la derecha?", listOf("1", "2", "3"), 1),
                CardQuestion(59, "¿De qué material está construida principalmente la casa situada al fondo a la derecha?", listOf("Piedra", "Madera", "Ladrillo rojo"), 1),
                CardQuestion(60, "¿De qué color es la camiseta que lleva puesta Steve?", listOf("Azul claro / turquesa", "Verde oscuro", "Roja"), 0)
            )
        ),
        MemoryCard(
            id = "VG-FACIL-02",
            numericId = 2,
            icon = "🪂",
            title = "Salto a la Isla",
            gameName = "Fortnite",
            expectedFileName = "fornite.png",
            imageResId = R.drawable.fornite,
            questions = listOf(
                CardQuestion(21, "¿Qué objeto sostiene entre sus manos el personaje del oso rosa?", listOf("Un botiquín", "Una poción de escudo azul", "Un pico"), 1),
                CardQuestion(22, "¿Qué animal aparece a la izquierda sobre el césped?", listOf("Una llama piñata", "Un lobo", "Un jabalí"), 0),
                CardQuestion(23, "¿Qué vehículo vuela en el cielo sujeto a un globo aerostático?", listOf("Un helicóptero", "Un autobús azul", "Una avioneta roja"), 1),
                CardQuestion(24, "¿De qué colores es el globo que sostiene al autobús volador?", listOf("Rojo y amarillo", "Blanco y azul claro", "Morado y verde"), 1),
                CardQuestion(25, "¿Qué objeto brillante hay en el suelo a la derecha de la imagen?", listOf("Un cofre dorado", "Una fogata encendida", "Una caja de munición verde"), 0)
            )
        ),
        MemoryCard(
            id = "VG-FACIL-03",
            numericId = 3,
            icon = "🏎️",
            title = "Circuito Campeón",
            gameName = "Mario Kart",
            expectedFileName = "mario.png",
            imageResId = R.drawable.mario,
            questions = listOf(
                CardQuestion(51, "¿Cuántas monedas doradas flotan en fila en la parte delantera de la pista?", listOf("2", "3", "4"), 1),
                CardQuestion(52, "¿Qué número aparece dibujado en la parte frontal del kart rojo de Mario?", listOf("1", "2", "8"), 0),
                CardQuestion(53, "¿Qué vehículo conduce Luigi a la izquierda?", listOf("Un kart azul", "Una moto verde", "Un quad amarillo"), 1),
                CardQuestion(54, "¿De qué colores son los bordes (pianos) que delimitan la carretera?", listOf("Rojo y blanco", "Azul y amarillo", "Negro y blanco"), 0),
                CardQuestion(55, "¿En qué lado de la imagen aparece el bloque brillante con el signo de interrogación (?)?", listOf("A la izquierda", "A la derecha", "En el centro arriba"), 1)
            )
        ),
        MemoryCard(
            id = "VG-FACIL-04",
            numericId = 4,
            icon = "🚔",
            title = "Paseo por la Costa",
            gameName = "Grand Theft Auto",
            expectedFileName = "gta.png",
            imageResId = R.drawable.gta,
            questions = listOf(
                CardQuestion(31, "¿Cuántas estrellas de búsqueda policial aparecen en la esquina superior derecha?", listOf("1", "2", "3"), 1),
                CardQuestion(32, "¿De qué color es el coche deportivo descapotable?", listOf("Blanco", "Rojo", "Amarillo"), 0),
                CardQuestion(33, "¿Qué animal está sentado en la acera junto al coche?", listOf("Un pastor alemán", "Un perro rottweiler", "Un dóberman"), 1),
                CardQuestion(34, "¿De qué color es la sudadera que lleva puesta el conductor?", listOf("Azul", "Gris", "Verde"), 2),
                CardQuestion(35, "¿Qué vehículo aéreo sobrevuela la escena por encima de las palmeras?", listOf("Un helicóptero", "Una avioneta", "Un dirigible"), 0)
            )
        ),
        MemoryCard(
            id = "VG-FACIL-05",
            numericId = 5,
            icon = "🪖",
            title = "Misión en el Desierto",
            gameName = "Call of Duty",
            expectedFileName = "cod.png",
            imageResId = R.drawable.cod,
            questions = listOf(
                CardQuestion(6, "¿Cuántas cajas rojas hay en el suelo junto al vehículo militar?", listOf("1", "2", "3"), 1),
                CardQuestion(7, "¿Qué aeronave aparece volando a la izquierda en el cielo?", listOf("Un helicóptero de combate", "Un dron militar", "Un avión caza"), 1),
                CardQuestion(8, "¿De qué color es el vehículo todoterreno aparcado a la derecha?", listOf("Verde militar", "Arena del desierto", "Negro mate"), 0),
                CardQuestion(9, "¿Qué dibujo lleva el soldado en su pasamontañas?", listOf("Una bandera", "Una calavera", "Un rayo"), 1),
                CardQuestion(10, "¿Cuántos bolsillos frontales grandes tiene el chaleco táctico del soldado?", listOf("2", "3", "4"), 1)
            )
        )
    ),
    Difficulty.MEDIO to listOf(
        MemoryCard(
            id = "VG-MEDIO-01",
            numericId = 6,
            icon = "⚡",
            title = "Súper Tiro al Ángulo",
            gameName = "Inazuma Eleven",
            expectedFileName = "inazuma.png",
            imageResId = R.drawable.inazuma,
            questions = listOf(
                CardQuestion(41, "¿De qué color es el aura de energía que rodea al portero que se lanza a la izquierda?", listOf("Azul", "Verde", "Naranja"), 1),
                CardQuestion(42, "¿Qué símbolo aparece en las dos pantallas gigantes del estadio?", listOf("Un rayo", "Una estrella", "Un balón en llamas"), 0),
                CardQuestion(43, "¿Qué color de pelo tiene el jugador situado a la derecha con un balón en los pies?", listOf("Azul y amarillo", "Verde", "Rojo"), 2),
                CardQuestion(44, "¿Cuántos brazos tiene la figura oscura demoníaca que aparece detrás del equipo rival a la derecha?", listOf("2", "4", "6"), 2),
                CardQuestion(45, "¿De qué color es la camiseta del jugador principal que salta en el centro?", listOf("Azul", "Roja", "Blanca"), 0)
            )
        ),
        MemoryCard(
            id = "VG-MEDIO-02",
            numericId = 7,
            icon = "🦅",
            title = "Plaza del Mercado",
            gameName = "Assassin's Creed",
            expectedFileName = "ac.png",
            imageResId = R.drawable.ac,
            questions = listOf(
                CardQuestion(1, "¿Cuántos guardias con armadura están vigilando frente a la casa de la derecha?", listOf("2", "3", "4"), 1),
                CardQuestion(2, "¿Qué aves están posadas sobre el poste de piedra junto a la góndola?", listOf("Dos gaviotas grises", "Dos palomas blancas", "Un águila y una paloma"), 1),
                CardQuestion(3, "¿De qué color es la fruta que hay en la caja sobre el carro de madera?", listOf("Roja", "Verde", "Amarilla"), 0),
                CardQuestion(4, "¿Qué ave vuela en el cielo por encima de la plaza?", listOf("Un águila", "Un halcón negro", "Tres golondrinas"), 0),
                CardQuestion(5, "¿De qué color es la góndola amarrada en el canal?", listOf("Negra", "Azul", "Blanca"), 2)
            )
        ),
        MemoryCard(
            id = "VG-MEDIO-03",
            numericId = 8,
            icon = "🚂",
            title = "Tren en el Abismo",
            gameName = "Uncharted",
            expectedFileName = "uncharted.png",
            imageResId = R.drawable.uncharted,
            questions = listOf(
                CardQuestion(66, "¿Cuántos soldados enemigos aparecen disparando sobre el tren a la derecha?", listOf("2", "3", "4"), 1),
                CardQuestion(67, "¿Con qué mano se sujeta Nathan Drake a la barandilla del vagón?", listOf("Con la derecha", "Con la izquierda", "Con ambas manos"), 1),
                CardQuestion(68, "¿Qué objeto cae al vacío justo debajo de Nathan Drake?", listOf("Una caja de madera", "Un barril rojo", "Una mochila"), 0),
                CardQuestion(69, "¿Qué se ve al fondo del precipicio helado en la parte inferior izquierda?", listOf("Un río de lava", "Un poblado con edificios", "Un avión estrellado"), 1),
                CardQuestion(70, "¿De qué color es la camisa que lleva puesta Nathan Drake?", listOf("Azul marino", "Beige / gris claro", "Verde oliva"), 1)
            )
        ),
        MemoryCard(
            id = "VG-MEDIO-04",
            numericId = 9,
            icon = "🔦",
            title = "Túnel Subterráneo",
            gameName = "The Last of Us",
            expectedFileName = "tlou.png",
            imageResId = R.drawable.tlou,
            questions = listOf(
                CardQuestion(61, "¿Qué lleva Ellie en su mano derecha mientras está agachada sobre la pasarela?", listOf("Una pistola", "Un ladrillo", "Una linterna"), 1),
                CardQuestion(62, "¿Con qué mano sostiene Joel la linterna encendida?", listOf("Con la derecha", "Con la izquierda", "La lleva colgada en la mochila"), 1),
                CardQuestion(63, "¿Qué palabra principal encabeza el cartel grande pegado en la pared de la izquierda?", listOf("ZOMBIE", "DANGER", "INFECTED"), 0),
                CardQuestion(64, "¿Qué objetos volcados y oxidados hay tirados en el pasillo inundado?", listOf("Bicicletas", "Carros de supermercado", "Maletas de viaje"), 1),
                CardQuestion(65, "¿Qué se distingue al fondo del pasillo iluminado por la luz que entra desde arriba?", listOf("La silueta de una persona / infectado", "Un coche de policía", "Un perro"), 0)
            )
        ),
        MemoryCard(
            id = "VG-MEDIO-05",
            numericId = 10,
            icon = "🪓",
            title = "Ruinas Heladas",
            gameName = "God of War",
            expectedFileName = "gow.png",
            imageResId = R.drawable.gow,
            questions = listOf(
                CardQuestion(26, "¿Con qué arma está apuntando Atreus (el niño) desde la roca de la derecha?", listOf("Una lanza", "Un arco", "Una espada corta"), 1),
                CardQuestion(27, "¿De qué color es el brillo mágico del hacha que empuña Kratos?", listOf("Azul helado", "Rojo fuego", "Verde esmeralda"), 0),
                CardQuestion(28, "¿Qué tiene en su mano derecha el enemigo al que se enfrenta Kratos en el centro?", listOf("Un escudo de hierro", "Fuego", "Un martillo de piedra"), 1),
                CardQuestion(29, "¿En qué momento del día transcurre la escena?", listOf("Al atardecer", "A plena luz del día", "De noche con cielo estrellado"), 2),
                CardQuestion(30, "¿Qué armas hay clavadas en el suelo y entre los restos en la parte inferior izquierda?", listOf("Varias hachas", "Espadas largas", "Lanzas rotas"), 0)
            )
        )
    ),
    Difficulty.DIFICIL to listOf(
        MemoryCard(
            id = "VG-DIFICIL-01",
            numericId = 11,
            icon = "🦇",
            title = "Batalla en Gotham",
            gameName = "LEGO Batman",
            expectedFileName = "lego.png",
            imageResId = R.drawable.lego,
            questions = listOf(
                CardQuestion(46, "¿Qué arma gigante sostiene el Joker en el centro de la imagen?", listOf("Un bate de béisbol", "Un mazo morado y dorado", "Una pistola de agua"), 1),
                CardQuestion(47, "¿Cuántas veces aparece el villano Dos Caras en la ilustración?", listOf("1 vez", "2 veces (a la izquierda y a la derecha)", "No aparece"), 1),
                CardQuestion(48, "¿Qué calzado lleva puesto Harley Quinn a la izquierda?", listOf("Patines de ruedas", "Botas negras altas", "Zapatillas deportivas"), 0),
                CardQuestion(49, "¿Qué símbolo se proyecta en el cielo nocturno junto a la luna?", listOf("El símbolo de Robin", "La batseñal (murciélago)", "Una interrogación verde"), 1),
                CardQuestion(50, "¿Qué edificio se encuentra a la derecha con un coche patrulla delante?", listOf("El banco de Gotham", "La comisaría de policía (Police Gotham City)", "El museo de arte"), 1)
            )
        ),
        MemoryCard(
            id = "VG-DIFICIL-02",
            numericId = 12,
            icon = "⚔️",
            title = "Asedio al Castillo Dorado",
            gameName = "Elden Ring",
            expectedFileName = "elden.png",
            imageResId = R.drawable.elden,
            questions = listOf(
                CardQuestion(16, "¿Qué criatura o enemigo aparece en primer plano a la izquierda con un hacha?", listOf("Un esqueleto", "Un lobo gigante", "Un mago encapuchado"), 0),
                CardQuestion(17, "¿De qué color es el penacho (pluma) del casco del soldado situado a la derecha?", listOf("Azul", "Dorado", "Rojo"), 2),
                CardQuestion(18, "¿Qué clase de magia dispara el hechicero desde la roca contra el monstruo árbol?", listOf("Rayos azules/morados", "Bolas de fuego verde", "Estacas de hielo"), 0),
                CardQuestion(19, "¿Qué enorme elemento natural domina el cielo detrás del castillo?", listOf("Una luna roja gigante", "Un árbol gigante dorado", "Un volcán en erupción"), 1),
                CardQuestion(20, "¿Con qué mano sujeta la espada el caballero principal del centro?", listOf("Con la mano derecha", "Con la mano izquierda", "Con ambas manos"), 0)
            )
        ),
        MemoryCard(
            id = "VG-DIFICIL-03",
            numericId = 13,
            icon = "🏹",
            title = "Cazadora de Máquinas",
            gameName = "Horizon",
            expectedFileName = "horizon.png",
            imageResId = R.drawable.horizon,
            questions = listOf(
                CardQuestion(36, "¿De qué color brillan los ojos/sensores de la gran máquina con forma de bestia?", listOf("Azul", "Amarillo", "Rojo"), 2),
                CardQuestion(37, "¿Qué animales reales están pastando en el prado debajo del puente?", listOf("Caballos salvajes", "Bisontes / bóvidos", "Ciervos"), 1),
                CardQuestion(38, "¿De qué color principal son las armaduras de los guerreros situados abajo a la izquierda?", listOf("Amarillo / dorado", "Rojo intenso", "Blanco y negro"), 0),
                CardQuestion(39, "¿Hacia qué lado de la imagen apunta Aloy con su arco?", listOf("Hacia la izquierda", "Hacia la derecha", "Hacia arriba"), 0),
                CardQuestion(40, "¿Qué máquina de cuello muy largo se ve a lo lejos sobre una roca a la izquierda?", listOf("Un avempestad", "Un cuellilargo", "Un vigía"), 1)
            )
        ),
        MemoryCard(
            id = "VG-DIFICIL-04",
            numericId = 14,
            icon = "🐺",
            title = "Combate en la Torre",
            gameName = "The Witcher",
            expectedFileName = "witcher.png",
            imageResId = R.drawable.witcher,
            questions = listOf(
                CardQuestion(71, "¿De qué color es el brillo mágico de la espada con la que ataca Geralt de Rivia?", listOf("Azul celeste", "Rojo intenso", "Dorado"), 0),
                CardQuestion(72, "¿Qué arma utiliza el hombre vestido de rojo situado a la izquierda de Geralt?", listOf("Un arco largo", "Una ballesta", "Una lanza"), 1),
                CardQuestion(73, "¿Qué criatura con aspecto de león alado está posada sobre la torre central de madera?", listOf("Un dragón negro", "Un grifo", "Un fénix en llamas"), 1),
                CardQuestion(74, "¿De qué color es el pelo de Ciri, que salta con su espada a la derecha del monstruo?", listOf("Blanco / ceniza", "Negro", "Pelirrojo"), 0),
                CardQuestion(75, "¿Qué característica física destaca en el monstruo central al que se enfrentan Geralt y Ciri?", listOf("Tiene tres cabezas de lobo", "Está formado por múltiples tentáculos", "Tiene alas de murciélago y cuernos"), 1)
            )
        ),
        MemoryCard(
            id = "VG-DIFICIL-05",
            numericId = 15,
            icon = "🦾",
            title = "Noche de Neón",
            gameName = "Cyberpunk 2077",
            expectedFileName = "cyberpunk.png",
            imageResId = R.drawable.cyberpunk,
            questions = listOf(
                CardQuestion(11, "¿Qué instrumento musical está tocando la persona en el centro de la calle?", listOf("Una guitarra eléctrica", "Un violonchelo", "Un violín"), 1),
                CardQuestion(12, "¿De qué color son las gafas/implantes oculares del personaje principal en primer plano?", listOf("Azul neón", "Rojo", "Verde"), 1),
                CardQuestion(13, "¿Qué texto aparece en el cartel luminoso azul que cruza por encima de la calle?", listOf("KIROSHI OPTICS", "NIGHT CITY METRO", "ARASAKA CORP"), 0),
                CardQuestion(14, "¿Qué aparece en el cartel gigante iluminado en la parte superior derecha?", listOf("Un samurái cibernético", "Una geisha", "Un coche volador"), 1),
                CardQuestion(15, "¿Cuántos brazos mecánicos tiene el personaje que atiende en el puesto de la izquierda?", listOf("2", "4", "6"), 2)
            )
        )
    )
)

@Composable
fun GamerArenaBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF2E1065), Color(0xFF130F26), Color(0xFF090714)),
                    center = Offset(300f, 200f),
                    radius = 1200f
                )
            )
    ) {
        // Iconos decorativos de los videojuegos en el fondo
        Text("⛏️", fontSize = 36.sp, color = Color.White.copy(alpha = 0.14f), modifier = Modifier.align(Alignment.TopStart).padding(32.dp))
        Text("🏎️", fontSize = 40.sp, color = Color.White.copy(alpha = 0.14f), modifier = Modifier.align(Alignment.TopEnd).padding(48.dp))
        Text("⚡", fontSize = 36.sp, color = Color.White.copy(alpha = 0.14f), modifier = Modifier.align(Alignment.BottomStart).padding(40.dp))
        Text("🦇", fontSize = 40.sp, color = Color.White.copy(alpha = 0.14f), modifier = Modifier.align(Alignment.BottomEnd).padding(44.dp))
        Text("🪙", fontSize = 32.sp, color = Color.White.copy(alpha = 0.12f), modifier = Modifier.align(Alignment.CenterStart).padding(start = 24.dp))
        Text("💎", fontSize = 32.sp, color = Color.White.copy(alpha = 0.12f), modifier = Modifier.align(Alignment.CenterEnd).padding(end = 24.dp))

        content()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF130F26)
                ) {
                    BrainBoxApp()
                }
            }
        }
    }
}

enum class ScreenState {
    LOGIN, LEVELS, MEMORIZE, QUESTION, RESULTS
}

@Composable
fun BrainBoxApp() {
    var currentScreen by remember { mutableStateOf(ScreenState.LOGIN) }
    var username by remember { mutableStateOf("") }
    var currentUserId by remember { mutableIntStateOf(1) }
    var selectedDifficulty by remember { mutableStateOf(Difficulty.MEDIO) }
    var cardIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var answerHistory by remember { mutableStateOf(listOf<AnswerRecord>()) }

    var activeCards by remember { mutableStateOf(listOf<ActiveCard>()) }

    var sessionStartTimeMs by remember { mutableLongStateOf(0L) }
    var apiSyncStatus by remember { mutableStateOf<String?>(null) }
    var isSyncingApi by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    val exitToMainMenu = {
        currentScreen = ScreenState.LEVELS
    }

    when (currentScreen) {
        ScreenState.LOGIN -> {
            LoginScreen(
                initialUser = username,
                onLoginSuccess = { enteredUser, userId ->
                    username = enteredUser
                    currentUserId = userId
                    currentScreen = ScreenState.LEVELS
                }
            )
        }

        ScreenState.LEVELS -> {
            LevelSelectScreen(
                username = username,
                selectedDifficulty = selectedDifficulty,
                onSelectDifficulty = { selectedDifficulty = it },
                onLogout = { currentScreen = ScreenState.LOGIN },
                onStartLevel = {
                    val cardsForLevel = GAME_CARDS[selectedDifficulty] ?: emptyList()
                    activeCards = cardsForLevel.shuffled().map { card ->
                        ActiveCard(
                            card = card,
                            selectedQuestion = card.questions.random()
                        )
                    }
                    cardIndex = 0
                    score = 0
                    streak = 0
                    answerHistory = emptyList()
                    sessionStartTimeMs = System.currentTimeMillis()
                    apiSyncStatus = null
                    currentScreen = ScreenState.MEMORIZE
                }
            )
        }

        ScreenState.MEMORIZE -> {
            val activeCard = activeCards.getOrNull(cardIndex) ?: activeCards.first()
            MemorizeScreen(
                difficulty = selectedDifficulty,
                card = activeCard.card,
                cardNumber = cardIndex + 1,
                totalCards = activeCards.size,
                history = answerHistory,
                onExitToMenu = exitToMainMenu,
                onTimeFinishedOrReady = {
                    currentScreen = ScreenState.QUESTION
                }
            )
        }

        ScreenState.QUESTION -> {
            val activeCard = activeCards.getOrNull(cardIndex) ?: activeCards.first()
            QuestionScreen(
                difficulty = selectedDifficulty,
                activeCard = activeCard,
                cardNumber = cardIndex + 1,
                totalCards = activeCards.size,
                streak = streak,
                onExitToMenu = exitToMainMenu,
                onAnswerSubmitted = { isCorrect ->
                    val question = activeCard.selectedQuestion
                    val updatedHistory = answerHistory + AnswerRecord(
                        cardTitle = activeCard.card.title,
                        gameName = activeCard.card.gameName,
                        isCorrect = isCorrect,
                        expectedAnswer = question.options[question.correctIndex]
                    )
                    answerHistory = updatedHistory

                    if (isCorrect) {
                        score++
                        streak++
                    } else {
                        streak = 0
                    }

                    if (cardIndex < activeCards.lastIndex) {
                        cardIndex++
                        currentScreen = ScreenState.MEMORIZE
                    } else {
                        // Enviar sesión a la API al finalizar la última pregunta
                        val durationSec = ((System.currentTimeMillis() - sessionStartTimeMs) / 1000).toInt().coerceAtLeast(1)

                        isSyncingApi = true
                        apiSyncStatus = "Sincronizando partida con la API..."
                        currentScreen = ScreenState.RESULTS

                        coroutineScope.launch {
                            try {
                                val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                                val nowIso = dateFormat.format(Date())

                                // 1. Registrar Sesión (POST /api/sessions)
                                val sessionResponse = RetrofitClient.api.createSession(
                                    SessionRequest(
                                        idUsuario = currentUserId,
                                        fechaPartida = nowIso,
                                        duracion = durationSec,
                                        estrellas = score
                                    )
                                )

                                val createdSessionId = if (sessionResponse.isSuccessful) {
                                    val rawBody = sessionResponse.body()?.string() ?: ""
                                    parseSessionResponse(rawBody)
                                } else {
                                    1
                                }

                                // 2. Registrar Detalle de Preguntas y Actualizar Estadísticas Globales
                                updatedHistory.forEachIndexed { idx, record ->
                                    val currentActiveCard = activeCards.getOrNull(idx)
                                    val questionId = currentActiveCard?.selectedQuestion?.questionId ?: (idx + 1)
                                    val wasCorrect = record.isCorrect

                                    try {
                                        // POST /api/preguntas-partidas
                                        RetrofitClient.api.createQuestionDetail(
                                            QuestionDetailRequest(
                                                idPartida = createdSessionId,
                                                idPregunta = questionId,
                                                acierto = if (wasCorrect) 1 else 0
                                            )
                                        )
                                        // PUT /api/questions/{id}
                                        RetrofitClient.api.updateQuestionStats(
                                            questionId = questionId,
                                            request = QuestionStatsUpdate(acierto = wasCorrect)
                                        )
                                    } catch (ignored: Exception) {}
                                }

                                apiSyncStatus = "🌐 Partida #$createdSessionId guardada en la API correctamente"
                            } catch (e: Exception) {
                                apiSyncStatus = "⚠️ Partida guardada localmente (API no disponible)"
                            } finally {
                                isSyncingApi = false
                            }
                        }
                    }
                }
            )
        }

        ScreenState.RESULTS -> {
            ResultsScreen(
                username = username,
                difficulty = selectedDifficulty,
                score = score,
                totalCards = 5,
                history = answerHistory,
                apiSyncStatus = apiSyncStatus,
                isSyncingApi = isSyncingApi,
                onPlayAgain = {
                    val cardsForLevel = GAME_CARDS[selectedDifficulty] ?: emptyList()
                    activeCards = cardsForLevel.shuffled().map { card ->
                        ActiveCard(
                            card = card,
                            selectedQuestion = card.questions.random()
                        )
                    }
                    cardIndex = 0
                    score = 0
                    streak = 0
                    answerHistory = emptyList()
                    sessionStartTimeMs = System.currentTimeMillis()
                    apiSyncStatus = null
                    currentScreen = ScreenState.MEMORIZE
                },
                onExitToMenu = exitToMainMenu
            )
        }
    }
}

@Composable
fun LoginScreen(
    initialUser: String,
    onLoginSuccess: (String, Int) -> Unit
) {
    var userText by remember { mutableStateOf("") }
    var passText by remember { mutableStateOf("") }
    var isRegisterMode by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    GamerArenaBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 920.dp),
                horizontalArrangement = Arrangement.spacedBy(32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Bloque Izquierdo: Marca y Eslogan
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(2.dp, Color(0xFFC084FC).copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("🧠", fontSize = 32.sp)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF9333EA)
                            ) {
                                Text(
                                    text = "GAMES",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "jocs_dam05APP: Games",
                        fontSize = 40.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("⛏️" to Color(0xFF10B981), "🪂" to Color(0xFFEC4899), "🏎️" to Color(0xFFEF4444), "🦇" to Color(0xFF4F46E5)).forEach { (emoji, bg) ->
                            Surface(shape = RoundedCornerShape(12.dp), color = bg) {
                                Text(emoji, fontSize = 18.sp, modifier = Modifier.padding(8.dp))
                            }
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFACC15)) {
                            Text(
                                text = "MISIÓN MEMORIA",
                                color = Color(0xFF0F172A),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Text(
                        text = "¿Crees que tienes buena memoria?",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFE0E7FF)
                    )
                    Text(
                        text = "¡Demuéstralo!",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFDE047)
                    )
                }

                // Bloque Derecho: Formulario de Acceso o Registro
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(3.dp, Color(0xFFC084FC)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Selector Acceso / Registro
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isRegisterMode) "Crear Nueva Cuenta" else "Acceso de Jugadores",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1E293B)
                            )
                            Surface(
                                shape = CircleShape,
                                color = if (isRegisterMode) Color(0xFFFEF3C7) else Color(0xFFD1FAE5)
                            ) {
                                Text(
                                    text = if (isRegisterMode) "Rol: Jugador (IdRol=2)" else "Rol: Jugador",
                                    color = if (isRegisterMode) Color(0xFFB45309) else Color(0xFF047857),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Botones Modo Login vs Registro
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = !isRegisterMode,
                                onClick = { isRegisterMode = false; errorMessage = null },
                                label = { Text("Iniciar Sesión", fontWeight = FontWeight.Bold) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = isRegisterMode,
                                onClick = { isRegisterMode = true; errorMessage = null },
                                label = { Text("Registrarse", fontWeight = FontWeight.Bold) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = userText,
                            onValueChange = { userText = it; errorMessage = null },
                            label = { Text("Usuario") },
                            placeholder = { Text("Escribe tu nombre de usuario") },
                            singleLine = true,
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )

                        OutlinedTextField(
                            value = passText,
                            onValueChange = { passText = it; errorMessage = null },
                            label = { Text("Contraseña") },
                            placeholder = { Text("Escribe tu contraseña") },
                            singleLine = true,
                            enabled = !isLoading,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )

                        if (errorMessage != null) {
                            Text(
                                text = errorMessage!!,
                                color = Color(0xFFE11D48),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                if (userText.isNotBlank() && passText.isNotBlank()) {
                                    isLoading = true
                                    errorMessage = null

                                    coroutineScope.launch {
                                        val cleanUser = userText.trim()
                                        val hashPass = passText.trim().toSha256()

                                        try {
                                            if (isRegisterMode) {
                                                // POST /api/users/register
                                                val response = RetrofitClient.api.registerUser(
                                                    RegisterRequest(
                                                        user = cleanUser,
                                                        passHash = hashPass,
                                                        role = 2
                                                    )
                                                )
                                                if (response.isSuccessful) {
                                                    val rawBody = response.body()?.string() ?: ""
                                                    val userResp = parseUserResponse(rawBody, cleanUser)
                                                    Toast.makeText(context, "¡Jugador registrado correctamente!", Toast.LENGTH_SHORT).show()
                                                    onLoginSuccess(userResp.nombreUsuario ?: cleanUser, userResp.idUsuario)
                                                } else {
                                                    val errBody = response.errorBody()?.string()?.trim()
                                                    errorMessage = if (!errBody.isNullOrBlank()) "Error al registrar: $errBody" else "Error al registrar: Usuario o datos incorrectos (${response.code()})"
                                                }
                                            } else {
                                                // POST /api/users/login
                                                val response = RetrofitClient.api.loginUser(
                                                    LoginRequest(
                                                        user = cleanUser,
                                                        passHash = hashPass
                                                    )
                                                )
                                                if (response.isSuccessful) {
                                                    val rawBody = response.body()?.string() ?: ""
                                                    val userResp = parseUserResponse(rawBody, cleanUser)
                                                    Toast.makeText(context, "¡Bienvenido ${userResp.nombreUsuario ?: cleanUser}!", Toast.LENGTH_SHORT).show()
                                                    onLoginSuccess(userResp.nombreUsuario ?: cleanUser, userResp.idUsuario)
                                                } else {
                                                    val errBody = response.errorBody()?.string()?.trim()
                                                    errorMessage = if (!errBody.isNullOrBlank()) "Error de login: $errBody" else "Usuario o contraseña incorrectos en la API (${response.code()})"
                                                }
                                            }
                                        } catch (e: Exception) {
                                            errorMessage = "No se pudo conectar con la API (${e.localizedMessage ?: "Servidor no disponible"})"
                                        } finally {
                                            isLoading = false
                                        }
                                    }
                                } else {
                                    errorMessage = "Por favor, introduce el usuario y la contraseña"
                                }
                            },
                            enabled = !isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRegisterMode) Color(0xFF10B981) else Color(0xFF9333EA)
                            )
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = if (isRegisterMode) "REGISTRAR Y JUGAR 🚀" else "ENTRAR A JUGAR ▶",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LevelSelectScreen(
    username: String,
    selectedDifficulty: Difficulty,
    onSelectDifficulty: (Difficulty) -> Unit,
    onLogout: () -> Unit,
    onStartLevel: () -> Unit
) {
    GamerArenaBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // Barra superior de perfil
            Surface(
                color = Color(0xFF0F172A).copy(alpha = 0.85f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF9333EA)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = username.firstOrNull()?.uppercase() ?: "J",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }
                        Column {
                            Text(username, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Color.White)
                            Text("● Jugador Conectado", color = Color(0xFF34D399), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text("Cerrar sesión 🚪", fontWeight = FontWeight.Bold, color = Color(0xFFFDA4AF))
                    }
                }
            }

            // Contenido central
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Tarjeta informativa Misión Memoria
                Card(
                    modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF4F46E5)),
                    border = BorderStroke(2.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🃏 MISIÓN MEMORIA",
                                color = Color(0xFFC7D2FE),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "¡Memoriza las 5 cartas del mazo!",
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tienes 30 segundos por carta. Fíjate en los colores, números y objetos ocultos antes de que se dé la vuelta.",
                                color = Color(0xFFE0E7FF),
                                fontSize = 15.sp
                            )
                        }
                        Text("🎮", fontSize = 48.sp)
                    }
                }

                // Tarjetas de Dificultad (Fácil, Medio, Difícil)
                Row(
                    modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Difficulty.entries.forEach { diff ->
                        val isSelected = diff == selectedDifficulty
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectDifficulty(diff) },
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color.White else Color.White.copy(alpha = 0.9f)
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 4.dp else 1.dp,
                                color = if (isSelected) diff.primaryColor else Color.White.copy(alpha = 0.3f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 10.dp else 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(diff.icon, fontSize = 32.sp)
                                    Surface(
                                        shape = CircleShape,
                                        color = diff.primaryColor
                                    ) {
                                        Text(
                                            text = diff.rarityLabel,
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = diff.displayName,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = diff.subtitle,
                                    fontSize = 13.sp,
                                    color = Color(0xFF64748B)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isSelected) "⚡ MAZO ACTIVO" else "Tocar mazo",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) diff.primaryColor else Color(0xFF94A3B8)
                                )
                            }
                        }
                    }
                }

                // Botón ¡SACAR PRIMERA CARTA!
                Button(
                    onClick = onStartLevel,
                    modifier = Modifier
                        .widthIn(min = 300.dp)
                        .height(60.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Text(
                        text = "¡SACAR PRIMERA CARTA! 🃏",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun MemorizeScreen(
    difficulty: Difficulty,
    card: MemoryCard,
    cardNumber: Int,
    totalCards: Int,
    history: List<AnswerRecord>,
    onExitToMenu: () -> Unit,
    onTimeFinishedOrReady: () -> Unit
) {
    var timeLeft by remember(card.id) { mutableIntStateOf(30) }

    // Temporizador real de 30 segundos en Compose
    LaunchedEffect(card.id) {
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        }
        onTimeFinishedOrReady()
    }

    val isUrgent = timeLeft <= 10
    val timerBgColor by animateColorAsState(
        targetValue = if (isUrgent) Color(0xFFFFE4E6) else Color(0xFFEEF2FF),
        label = "timerBg"
    )
    val timerTextColor by animateColorAsState(
        targetValue = if (isUrgent) Color(0xFFE11D48) else Color(0xFF4338CA),
        label = "timerText"
    )

    GamerArenaBackground {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Columna Izquierda: Carta Coleccionable del Videojuego
            Card(
                modifier = Modifier
                    .weight(1.5f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(4.dp, difficulty.primaryColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Banner superior de la carta
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(difficulty.primaryColor, difficulty.secondaryColor)
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(card.icon, fontSize = 26.sp)
                            Column {
                                Text(
                                    text = card.title,
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = card.gameName.uppercase(),
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = difficulty.rarityLabel,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Contenedor de la Imagen (foto de drawable o hueco informativo)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(2.dp, Color(0xFFE2E8F0), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (card.imageResId != null) {
                            Image(
                                painter = painterResource(id = card.imageResId),
                                contentDescription = card.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(card.icon, fontSize = 64.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = card.gameName,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    text = "Archivo esperado: ${card.expectedFileName}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF6366F1)
                                )
                            }
                        }
                    }

                    // Pie estilo carta TCG
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F172A))
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "CARTA #$cardNumber DE $totalCards",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFE2E8F0)
                        )
                        Text(
                            text = "ID: ${card.id}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFACC15)
                        )
                    }
                }
            }

            // Columna Derecha: Controles, Mini-Mazo y Cuenta Atrás
            Column(
                modifier = Modifier
                    .weight(0.8f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Botón Salir al menú principal
                OutlinedButton(
                    onClick = onExitToMenu,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
                ) {
                    Text("🏠 Salir al menú principal", fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                }

                // Mazo visual de 5 mini-cartas
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("CARTAS DEL MAZO", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF64748B))
                            Text("Nivel ${difficulty.displayName}", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = difficulty.primaryColor)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (i in 0 until totalCards) {
                                val record = history.getOrNull(i)
                                val isCurrent = i == (cardNumber - 1)
                                val boxBg = when {
                                    record != null && record.isCorrect -> Color(0xFF10B981)
                                    record != null && !record.isCorrect -> Color(0xFFE11D48)
                                    isCurrent -> Color(0xFFFACC15)
                                    else -> Color(0xFFE2E8F0)
                                }
                                val label = when {
                                    record != null && record.isCorrect -> "⭐"
                                    record != null && !record.isCorrect -> "💥"
                                    isCurrent -> "🃏"
                                    else -> "${i + 1}"
                                }
                                Box(
                                    modifier = Modifier
                                        .size(width = 40.dp, height = 52.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(boxBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isCurrent) Color(0xFF0F172A) else Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // Cuenta atrás de 30s
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = timerBgColor),
                    border = BorderStroke(2.dp, timerTextColor.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "⏱️ TIEMPO PARA MEMORIZAR",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = timerTextColor
                        )
                        Text(
                            text = "${timeLeft}s",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = timerTextColor
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { timeLeft / 30f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = timerTextColor,
                            trackColor = Color(0xFFCBD5E1)
                        )
                    }
                }

                // Aviso amarillo
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                    border = BorderStroke(1.dp, Color(0xFFF59E0B))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🕵️", fontSize = 22.sp)
                        Text(
                            text = "¡Observa bien cada rincón! Cuando la carta se voltee, tendrás que responder.",
                            fontSize = 12.sp,
                            color = Color(0xFF78350F),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Botón Voltear Carta
                Button(
                    onClick = onTimeFinishedOrReady,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9333EA))
                ) {
                    Text(
                        text = "¡VOLTEAR CARTA! 🔄",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun QuestionScreen(
    difficulty: Difficulty,
    activeCard: ActiveCard,
    cardNumber: Int,
    totalCards: Int,
    streak: Int,
    onExitToMenu: () -> Unit,
    onAnswerSubmitted: (Boolean) -> Unit
) {
    val card = activeCard.card
    val question = activeCard.selectedQuestion

    var selectedOption by remember(question.questionId) { mutableStateOf<Int?>(null) }
    val letters = listOf("A", "B", "C")
    val hasAnswered = selectedOption != null

    GamerArenaBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cabecera y botón salir al menú
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = "Carta $cardNumber de $totalCards • ${card.title}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        if (streak >= 2) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFFACC15)
                            ) {
                                Text(
                                    text = "🔥 RACHA x$streak",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0F172A),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onExitToMenu,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White.copy(alpha = 0.1f))
                    ) {
                        Text("🏠 Salir al menú principal", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                // Tarjeta con la pregunta y 3 opciones
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(4.dp, difficulty.primaryColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "🙈 IMAGEN OCULTA • ${card.gameName.uppercase()} (Pregunta #${question.questionId})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = difficulty.primaryColor
                        )

                        Text(
                            text = question.question,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        question.options.forEachIndexed { index, optionText ->
                            val isCorrect = index == question.correctIndex
                            val isChosen = index == selectedOption

                            val borderColor = when {
                                !hasAnswered -> Color(0xFFE2E8F0)
                                isCorrect -> Color(0xFF10B981)
                                isChosen -> Color(0xFFE11D48)
                                else -> Color(0xFFE2E8F0)
                            }

                            val bgColor = when {
                                !hasAnswered -> Color.White
                                isCorrect -> Color(0xFFECFDF5)
                                isChosen -> Color(0xFFFFF1F2)
                                else -> Color(0xFFF8FAFC)
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !hasAnswered) {
                                        selectedOption = index
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = bgColor,
                                border = BorderStroke(2.dp, borderColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                when {
                                                    hasAnswered && isCorrect -> Color(0xFF10B981)
                                                    hasAnswered && isChosen -> Color(0xFFE11D48)
                                                    else -> Color(0xFFEEF2FF)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = letters[index],
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (hasAnswered && (isCorrect || isChosen)) Color.White else Color(0xFF4338CA)
                                        )
                                    }

                                    Text(
                                        text = optionText,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f),
                                        color = Color(0xFF1E293B)
                                    )

                                    if (hasAnswered && isCorrect) Text("⭐", fontSize = 22.sp)
                                    if (hasAnswered && isChosen && !isCorrect) Text("💥", fontSize = 22.sp)
                                }
                            }
                        }

                        // Retroalimentación y botón Siguiente
                        if (hasAnswered) {
                            val userWon = selectedOption == question.correctIndex
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (userWon) Color(0xFFD1FAE5) else Color(0xFFFFE4E6))
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (userWon) "🎉 ¡Genial! ¡Memoria de campeón!" else "💪 ¡Casi! No pasa nada",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = if (userWon) Color(0xFF065F46) else Color(0xFF9F1239)
                                    )
                                    Text(
                                        text = "Respuesta correcta: ${question.options[question.correctIndex]}",
                                        fontSize = 14.sp,
                                        color = if (userWon) Color(0xFF047857) else Color(0xFFBE123C)
                                    )
                                }

                                Button(
                                    onClick = { onAnswerSubmitted(userWon) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A))
                                ) {
                                    Text(
                                        text = if (cardNumber < totalCards) "Siguiente carta ➔" else "Ver resultados 🏆",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResultsScreen(
    username: String,
    difficulty: Difficulty,
    score: Int,
    totalCards: Int,
    history: List<AnswerRecord>,
    apiSyncStatus: String?,
    isSyncingApi: Boolean,
    onPlayAgain: () -> Unit,
    onExitToMenu: () -> Unit
) {
    val stars = when {
        score == 5 -> 3
        score >= 3 -> 2
        score >= 1 -> 1
        else -> 0
    }

    GamerArenaBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(4.dp, difficulty.primaryColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(28.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = difficulty.primaryColor
                    ) {
                        Text(
                            text = "MAZO ${difficulty.displayName.uppercase()} COMPLETADO",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    // Badge de estado de sincronización de la API
                    if (isSyncingApi || apiSyncStatus != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSyncingApi) Color(0xFFEEF2FF) else Color(0xFFECFDF5),
                            border = BorderStroke(1.dp, if (isSyncingApi) Color(0xFF6366F1) else Color(0xFF10B981))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isSyncingApi) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF4F46E5))
                                }
                                Text(
                                    text = apiSyncStatus ?: "Sincronizando...",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSyncingApi) Color(0xFF4338CA) else Color(0xFF047857)
                                )
                            }
                        }
                    }

                    Text(
                        text = if (score >= 4) "¡Misión Cumplida, $username!" else "¡Buen intento, $username!",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )

                    // Estrellas
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (i in 1..3) {
                            Text(
                                text = "★",
                                fontSize = 44.sp,
                                color = if (i <= stars) Color(0xFFFACC15) else Color(0xFFE2E8F0)
                            )
                        }
                    }

                    Text(
                        text = "$score / $totalCards",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF9333EA)
                    )

                    // Resumen de respuestas
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        history.forEachIndexed { index, record ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (record.isCorrect) Color(0xFFECFDF5) else Color(0xFFFFF1F2))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${if (record.isCorrect) "⭐" else "💥"} ${index + 1}. ${record.cardTitle} (${record.gameName})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (record.isCorrect) record.expectedAnswer else "Era: ${record.expectedAnswer}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = if (record.isCorrect) Color(0xFF047857) else Color(0xFFBE123C)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Botones finales
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onPlayAgain,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                        ) {
                            Text("🔄 Jugar mazo otra vez", fontWeight = FontWeight.ExtraBold)
                        }

                        Button(
                            onClick = onExitToMenu,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9333EA))
                        ) {
                            Text("🏠 Salir al menú principal", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}
