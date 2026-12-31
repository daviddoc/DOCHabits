package com.example.data.model

data class CharacterQuoteSet(
    val introQuote: String,
    val levelQuotes: List<String>
) {
    fun quoteForLevel(level: Int): String {
        if (levelQuotes.isEmpty()) return introQuote
        val idx = (level - 1).coerceIn(0, levelQuotes.lastIndex)
        return levelQuotes[idx]
    }
}

object CharacterQuotes {

    private val quotesByCharacterId: Map<String, CharacterQuoteSet> = mapOf(
        // ═══════════════════════════════════════════════════════════════════
        // EL SEÑOR DE LOS ANILLOS (9)
        // ═══════════════════════════════════════════════════════════════════
        "frodo" to CharacterQuoteSet(
            introQuote = "Incluso la persona más pequeña puede cambiar el curso de su futuro.",
            levelQuotes = listOf(
                "Es peligroso salir por la puerta, pero cada hábito empieza con un primer paso.",
                "Ojalá el camino fuera más fácil, pero decido qué hacer con el tiempo que se me ha dado.",
                "Seguiré adelante, paso a paso, hasta llegar a la cima.",
                "No llevo esta carga solo: mi constancia camina conmigo.",
                "Cuando todo parece oscuro, una pequeña luz diaria basta para seguir.",
                "He llegado demasiado lejos como para rendirme ahora.",
                "El viaje se ha cumplido. Cada paso mereció la pena."
            )
        ),
        "sam" to CharacterQuoteSet(
            introQuote = "Hay algo bueno en este mundo, y merece la pena luchar por ello cada día.",
            levelQuotes = listOf(
                "Si doy un paso más, será lo más lejos que haya llegado nunca.",
                "No importa lo cansado que esté: hoy cumplo mi parte.",
                "Las grandes historias no se rinden a mitad de camino.",
                "Un día a la vez, como quien cuida su jardín en la Comarca.",
                "Puede que no cargue la montaña, pero no voy a soltar el ritmo.",
                "Hasta la sombra más larga termina pasando cuando no te detienes.",
                "¡Lo conseguimos! Nunca dudé de tu constancia."
            )
        ),
        "aragorn" to CharacterQuoteSet(
            introQuote = "No todos los que vagan están perdidos; quien mantiene su rumbo siempre vence.",
            levelQuotes = listOf(
                "El camino del montaraz se forja en silencio, día tras día.",
                "La hoja que fue rota vuelve a forjarse con disciplina.",
                "Puede que llegue el día en que falle el valor... ¡pero hoy no es ese día!",
                "Quien gobierna sus hábitos puede gobernar cualquier reino.",
                "La fidelidad a tu palabra se demuestra cuando nadie mira.",
                "Mantente firme: el horizonte ya anuncia la victoria.",
                "El Rey ha vuelto. Tu disciplina es digna de Gondor."
            )
        ),
        "gandalf" to CharacterQuoteSet(
            introQuote = "Un mago nunca llega tarde ni pronto: cumple sus hábitos justo cuando se lo propone.",
            levelQuotes = listOf(
                "Todo lo que tenemos que decidir es qué hacer con el día que se nos ha dado.",
                "No desesperes: incluso los más sabios empezaron por el primer paso.",
                "¡La pereza no pasará!",
                "La verdadera magia consiste en volver a aparecer cada mañana.",
                "Mira al alba del quinto día: tu esfuerzo empieza a brillar.",
                "De las cenizas renace un fuego más fuerte que antes.",
                "Has alcanzado la sabiduría blanca. Nada detiene tu voluntad."
            )
        ),
        "legolas" to CharacterQuoteSet(
            introQuote = "Vista clara, pulso firme y constancia sin fallos.",
            levelQuotes = listOf(
                "Mis ojos élficos ya ven el progreso que estás construyendo.",
                "Ligero sobre la nieve, constante sobre la rutina.",
                "Un objetivo a la vez, con la precisión de una flecha.",
                "El amanecer se tiñe de esfuerzo bien aprovechado.",
                "Rápido en el inicio, incansable en la distancia.",
                "¡Eso cuenta como un doble esfuerzo y vale por dos!",
                "Precisión perfecta. Tu disciplina es digna del Bosque Negro."
            )
        ),
        "gimli" to CharacterQuoteSet(
            introQuote = "¡Y cuenta con mi hacha para cumplir cada hábito de hoy!",
            levelQuotes = listOf(
                "¡Los enanos somos veloces en distancias cortas y tercos en las largas!",
                "Ningún obstáculo es más duro que la piedra de las montañas.",
                "¿Dificultad? ¡Mejor! Así sabe mejor la victoria.",
                "Golpe a golpe se labra la roca... y también el hábito.",
                "Nadie tumba a un enano decidido a cumplir su sesión.",
                "¡Que vengan más retos! Todavía me sobra aliento.",
                "¡Por la barba de Durin! Has forjado una constancia legendaria."
            )
        ),
        "boromir" to CharacterQuoteSet(
            introQuote = "No se entra simplemente en una gran racha... se conquista día a día.",
            levelQuotes = listOf(
                "El cuerno de Gondor suena: es hora de empezar la jornada.",
                "El deber llama, y hoy respondemos sin excusas.",
                "La fuerza del escudo está en sostenerlo todos los días.",
                "Incluso tras un tropiezo, siempre puedes volver al camino noble.",
                "Protege tu racha como si fuera la Torre Blanca.",
                "Hasta el último aliento, fiel a tu compromiso.",
                "Honor restaurado. Has demostrado una voluntad inquebrantable."
            )
        ),
        "gollum" to CharacterQuoteSet(
            introQuote = "Mi tesoro... ¡mi racha diaria! No dejaremos que se escape, no.",
            levelQuotes = listOf(
                "Sí, sí, empezamos hoy, mi tesoro...",
                "Un hábito cumplido, ¡qué bien se siente, precioso!",
                "No lo perderemos, no dejaremos que la pereza nos lo robe.",
                "Subimos por las escaleras oscuras sin parar, paso a paso.",
                "¡Acertijo resuelto! La respuesta siempre fue la constancia.",
                "¡Más XP para nosotros, mi tesoro, mucho más!",
                "¡El tesoro máximo es nuestro! Nadie iguala esta obsesión por cumplir."
            )
        ),
        "sauron" to CharacterQuoteSet(
            introQuote = "Un hábito para gobernarlos a todos y en la constancia atarlos.",
            levelQuotes = listOf(
                "El Ojo observa: hoy comienza tu dominio sobre la rutina.",
                "La torre oscura se levanta ladrillo a ladrillo.",
                "Nada escapa a una voluntad implacable.",
                "En los fuegos del esfuerzo se forja el verdadero poder.",
                "Tu disciplina crece y ya domina todo el calendario.",
                "No hay excusa que resista ante semejante determinación.",
                "Dominio absoluto. El Anillo de la Constancia es tuyo."
            )
        ),

        // ═══════════════════════════════════════════════════════════════════
        // DC SUPERHÉROES (9)
        // ═══════════════════════════════════════════════════════════════════
        "batman" to CharacterQuoteSet(
            introQuote = "No es quién eres por dentro, sino lo que haces cada día lo que te define.",
            levelQuotes = listOf(
                "¿Por qué caemos? Para aprender a levantarnos.",
                "La noche siempre es más oscura justo antes del amanecer.",
                "El entrenamiento no es nada; la voluntad lo es todo.",
                "Un hombre puede ser destruido, pero un símbolo de constancia es incorruptible.",
                "No necesito superpoderes: tengo disciplina y un plan.",
                "Gotham nunca descansa, y mi compromiso tampoco.",
                "Soy la venganza. Soy la noche. Soy Batman."
            )
        ),
        "superman" to CharacterQuoteSet(
            introQuote = "Este símbolo significa esperanza... y cada hábito cumplido la hace real.",
            levelQuotes = listOf(
                "¡Arriba, arriba y a cumplir el objetivo de hoy!",
                "La verdadera fuerza no está en los músculos, sino en no rendirse.",
                "Cada día es una nueva oportunidad para ser tu mejor versión.",
                "Incluso bajo la kryptonita del cansancio, eliges seguir.",
                "Un paso constante te lleva más lejos que cualquier salto.",
                "Tu ejemplo ilumina mucho más de lo que imaginas.",
                "Hombre de Acero: has alcanzado el nivel de una auténtica leyenda."
            )
        ),
        "wonder_woman" to CharacterQuoteSet(
            introQuote = "La constancia es la verdadera armadura de una amazona.",
            levelQuotes = listOf(
                "Si nadie da el primer paso, lo daré yo.",
                "Con el Lazo de la Verdad no valen excusas: hoy se cumple.",
                "La disciplina forjada en Themyscira nunca se oxida.",
                "No se trata de merecer el resultado, sino de construirlo.",
                "Escudo arriba contra la pereza y mirada firme al objetivo.",
                "El coraje cotidiano transforma cualquier meta en victoria.",
                "¡Por Hera! Has demostrado la grandeza de una campeona inmortal."
            )
        ),
        "the_flash" to CharacterQuoteSet(
            introQuote = "La clave no es correr un día, sino mantener la velocidad cada jornada.",
            levelQuotes = listOf(
                "¡En un parpadeo ya tienes tu primera sesión completada!",
                "¡Corre, Barry, corre... y no rompas la racha!",
                "Acelerando el ritmo: la Fuerza de la Velocidad te impulsa.",
                "Cuando te mueves con constancia, el tiempo juega a tu favor.",
                "Más rápido que cualquier excusa para dejarlo para mañana.",
                "Rompiendo la barrera de tus propios límites día tras día.",
                "¡Velocidad máxima alcanzada! Ya nadie puede seguirte el paso."
            )
        ),
        "green_lantern" to CharacterQuoteSet(
            introQuote = "En el día más brillante, en la noche más oscura, ningún hábito escapará a mi voluntad.",
            levelQuotes = listOf(
                "El anillo responde a una sola cosa: tu fuerza de voluntad.",
                "Imagina tu meta con claridad y hazla realidad hoy.",
                "Recarga la linterna con cada sesión completada.",
                "El miedo a fallar desaparece cuando actúas con disciplina.",
                "Tu luz verde ya brilla por encima de cualquier duda.",
                "Nada en este sector puede quebrar una voluntad así.",
                "¡Linterna recargada al 100%! Eres el guardián supremo de tu rutina."
            )
        ),
        "aquaman" to CharacterQuoteSet(
            introQuote = "Quien domina la marea diaria acaba gobernando todo el océano.",
            levelQuotes = listOf(
                "La marea sube: es momento de lanzarse al hábito de hoy.",
                "Como el océano, la constancia moldea hasta la roca más dura.",
                "No temas a la corriente: nada con decisión hacia tu meta.",
                "El tridente premia a quien demuestra valor cada día.",
                "Incluso en aguas turbulentas mantienes firme el rumbo.",
                "Las profundidades no asustan a quien entrena sin descanso.",
                "¡Rey de los Siete Mares! Tu constancia gobierna el horizonte."
            )
        ),
        "robin" to CharacterQuoteSet(
            introQuote = "¡Santo progreso! Cada sesión suma para convertirte en héroe propio.",
            levelQuotes = listOf(
                "Todo gran compañero empieza dominando los fundamentos.",
                "Agilidad, enfoque y cero distracciones hoy.",
                "El entrenamiento nocturno empieza a dar resultados visibles.",
                "No hace falta ser el más grande para tener la mejor racha.",
                "Acrobacia limpia sobre cualquier excusa del calendario.",
                "Listo para liderar tu propio equipo de hábitos.",
                "¡De aprendiz a líder! Has superado todas las pruebas."
            )
        ),
        "the_joker" to CharacterQuoteSet(
            introQuote = "¿Por qué tan serio? ¡Vamos a ponerle una sonrisa a esta racha!",
            levelQuotes = listOf(
                "¡Ja, ja, ja! Nadie esperaba que empezaras con tanta energía.",
                "Un pequeño empujón diario y todo cambia por completo.",
                "El caos es divertido, pero una racha imparable sorprende más.",
                "¿Un doble esfuerzo hoy? ¡Eso sí que es un buen truco!",
                "¡Qué espectáculo! Mira cómo caen los retos uno tras otro.",
                "La carta ganadora siempre estuvo en tu constancia.",
                "¡El último en reír eres tú! Nivel máximo desbloqueado."
            )
        ),
        "harley_quinn" to CharacterQuoteSet(
            introQuote = "¡A golpe de mazo contra la pereza, pastelito!",
            levelQuotes = listOf(
                "¡Vamos allá! Hoy le damos la vuelta a la rutina.",
                "Un poco de locura y mucha constancia hacen maravillas.",
                "¡Boom! Otra sesión tachada antes de que te des cuenta.",
                "Nadie dijo que cumplir hábitos tuviera que ser aburrido.",
                "Con este ritmo no hay reto que nos aguante un asalto.",
                "¡Doble energía, doble diversión y doble resultado!",
                "¡Reina absoluta del caos organizado! Has llegado al nivel máximo."
            )
        ),

        // ═══════════════════════════════════════════════════════════════════
        // HARRY POTTER (9)
        // ═══════════════════════════════════════════════════════════════════
        "harry_potter" to CharacterQuoteSet(
            introQuote = "Son nuestras elecciones diarias las que muestran quiénes somos realmente.",
            levelQuotes = listOf(
                "La magia empieza el día que decides cruzar el andén 9 y 3/4.",
                "¡Expecto Constancia! Hoy alejas cualquier excusa.",
                "No hace falta ser perfecto, solo volver a intentarlo siempre.",
                "Como buscando la Snitch: ojos fijos en el objetivo de hoy.",
                "El valor de Gryffindor se demuestra en los pequeños actos diarios.",
                "Juro solemnemente que hoy también cumpliré mis hábitos.",
                "¡Travesura realizada! Has alcanzado la maestría total."
            )
        ),
        "hermione" to CharacterQuoteSet(
            introQuote = "Con planificación, lectura y método no hay hechizo que se resista.",
            levelQuotes = listOf(
                "Es constán-cia, no constan-cí-a. ¡Buen comienzo!",
                "Un hábito bien anotado vale por dos libros de la biblioteca.",
                "Cuando dudas, revisa tu plan y da el siguiente paso.",
                "Diez puntos para tu disciplina de hoy.",
                "Con un Giratiempo o con organización, siempre encuentras tu hueco.",
                "Sobresaliente en tus T.I.M.O. de hábitos diarios.",
                "¡Mención de honor absoluta! Tu método es impecable."
            )
        ),
        "ron_weasley" to CharacterQuoteSet(
            introQuote = "¡Por las barbas de Merlín! Hoy también vamos a cumplirlo.",
            levelQuotes = listOf(
                "Al principio da un poco de vértigo, pero ¡vamos a por ello!",
                "¡Sangre de dragón, qué bien sienta tachar el hábito de hoy!",
                "Paso a paso, como una buena partida de ajedrez mágico.",
                "Quizá no sea fácil, pero cuando te comprometes, cumples.",
                "¡Hasta Fred y George aplaudirían esta racha!",
                "Cuando importa de verdad, nunca fallas al equipo.",
                "¡Weasley es nuestro rey! Has conquistado el nivel máximo."
            )
        ),
        "dumbledore" to CharacterQuoteSet(
            introQuote = "La felicidad se halla hasta en los días más oscuros si recuerdas encender tu constancia.",
            levelQuotes = listOf(
                "No sirve de nada recrearse en los sueños y olvidarse de actuar hoy.",
                "Las palabras y los hábitos son nuestra fuente más inagotable de magia.",
                "Pronto elegimos entre lo fácil y lo correcto; hoy elegiste bien.",
                "La grandeza inspira constancia, y la constancia despierta el talento.",
                "Diez puntos por tu esfuerzo... y cincuenta por no rendirte.",
                "La sabiduría consiste en mantener la calma y seguir avanzando.",
                "Brillante, sencillamente brillante. Has alcanzado el pináculo."
            )
        ),
        "snape" to CharacterQuoteSet(
            introQuote = "Abran el calendario por la página 394. Hoy no se admiten excusas.",
            levelQuotes = listOf(
                "La constancia es una ciencia sutil y un arte exacto.",
                "Adecuado... pero sé que puedes dar mucho más.",
                "Pocos comprenden el valor de la disciplina silenciosa.",
                "No agites la varita sin sentido: cumple tu sesión con precisión.",
                "Tu progreso resulta... sorprendentemente aceptable.",
                "¿Después de todo este tiempo manteniendo la racha? Siempre.",
                "Impecable. Incluso yo debo reconocer tu dominio absoluto."
            )
        ),
        "voldemort" to CharacterQuoteSet(
            introQuote = "No hay excusas ni límites: solo voluntad y poder constante.",
            levelQuotes = listOf(
                "Aquel-que-nunca-falla ha comenzado su ascenso.",
                "Cada hábito cumplido es un fragmento más de tu poder.",
                "La debilidad se abandona; la disciplina permanece.",
                "Pocos tienen la ambición necesaria para mantener este ritmo.",
                "Tu racha ya infunde respeto en todo el castillo.",
                "Nadie puede detener a quien controla su destino cada día.",
                "Poder supremo desbloqueado. Nada escapa a tu dominio."
            )
        ),
        "draco_malfoy" to CharacterQuoteSet(
            introQuote = "¡Mi padre se enterará de lo impresionante que es esta racha!",
            levelQuotes = listOf(
                "Si vas a hacer un hábito, hazlo con clase desde el primer día.",
                "La ambición de Slytherin exige resultados diarios.",
                "¿Ves? Cuando te lo propones, nadie te sigue el ritmo.",
                "No me conformo con lo mínimo: apunto siempre a lo más alto.",
                "Elegancia, enfoque y cero sesiones desperdiciadas.",
                "Incluso los rivales tienen que admitir tu constancia.",
                "Perfección absoluta. Digno del apellido más orgulloso."
            )
        ),
        "hagrid" to CharacterQuoteSet(
            introQuote = "¡Eres constante, Harry! Y hoy vas a dar un gran paso.",
            levelQuotes = listOf(
                "Lo que tenga que venir, vendrá... y nosotros lo recibiremos preparados.",
                "¡Qué alegría verte cumplir hoy! Pasa a tomar un té a la cabaña.",
                "Las criaturas mágicas y los buenos hábitos se cuidan todos los días.",
                "No debería haber dicho eso... ¡pero vas a romper tu propio récord!",
                "Corazón gigante y esfuerzo todavía más grande.",
                "Aunque el camino parezca un bosque prohibido, tú sigues adelante.",
                "¡Qué orgullo tan enorme! Has llegado a lo más alto, campeón."
            )
        ),
        "dobby" to CharacterQuoteSet(
            introQuote = "¡Dobby es libre... y hoy te ayuda a cumplir todos tus hábitos!",
            levelQuotes = listOf(
                "¡Dobby está muy feliz de ver tu primera sesión completada!",
                "Cada hábito cumplido es como regalarle un calcetín a tu futuro.",
                "¡Dobby nunca falla a sus amigos ni a su rutina!",
                "Pequeño en tamaño, gigantesco en corazón y constancia.",
                "¡Qué gran esfuerzo! Dobby da saltos de alegría.",
                "¡Nada detiene a un elfo libre con una racha imparable!",
                "¡Dobby celebra tu victoria máxima! Eres un verdadero maestro."
            )
        ),

        // ═══════════════════════════════════════════════════════════════════
        // DOCTOR WHO (9)
        // ═══════════════════════════════════════════════════════════════════
        "doctor_4" to CharacterQuoteSet(
            introQuote = "¿Te apetece una gominola antes de conquistar el hábito de hoy?",
            levelQuotes = listOf(
                "¿Para qué sirve ser adulto si no puedes disfrutar de tus retos?",
                "Bufanda larga, racha aún más larga.",
                "Un poco de curiosidad y constancia resuelven cualquier misterio.",
                "El universo es enorme, pero todo empieza en el día de hoy.",
                "Nunca subestimes el poder de una buena rutina intergaláctica.",
                "¡Fantástico! Ni siquiera hizo falta usar el destornillador sónico.",
                "¡Brillante! Has dominado el tiempo y el espacio de tus hábitos."
            )
        ),
        "doctor_10" to CharacterQuoteSet(
            introQuote = "¡Allons-y! Más grande por dentro, más constante cada día.",
            levelQuotes = listOf(
                "¡Allons-y! Empezamos una gran aventura diaria.",
                "El tiempo es «wibbly-wobbly, timey-wimey», pero hoy tú mandas.",
                "¡Oh, sí! Esa sesión ha sido sencillamente brillante.",
                "No parpadees... o te perderás lo rápido que subes de nivel.",
                "Nunca te rindas, nunca dejes de correr hacia tu mejor versión.",
                "¡Dos corazones latiendo al ritmo de tu racha!",
                "¡Brillante! Has alcanzado el nivel de un auténtico Señor del Tiempo."
            )
        ),
        "doctor_11" to CharacterQuoteSet(
            introQuote = "¡Jerónimo! Las pajaritas molan... y cumplir tus hábitos mola aún más.",
            levelQuotes = listOf(
                "¡Jerónimo! El primer paso siempre es el más emocionante.",
                "Todos somos historias al final; haz que la de hoy sea buena.",
                "Las pajaritas molan, y las rachas constantes también.",
                "Un sombrero fez, mucha energía y cero excusas.",
                "Incluso cuando el universo se complica, cumples tu promesa.",
                "¡Rory, Amy, mirad qué racha tan increíble!",
                "¡La mejor historia de toda la galaxia! Nivel máximo alcanzado."
            )
        ),
        "doctor_12" to CharacterQuoteSet(
            introQuote = "Nunca seas cruel ni cobarde... y nunca abandones tu disciplina.",
            levelQuotes = listOf(
                "Solo hay una regla hoy: aparecer y hacer el trabajo.",
                "No importa cuántas veces caigas; importa levantarte siempre.",
                "Sin adornos ni excusas: pura constancia bien ejecutada.",
                "Incluso una montaña de diamante cede ante la perseverancia diaria.",
                "Un riff de guitarra eléctrica para celebrar esta racha.",
                "Sé amable, sé valiente y mantente firme hasta el final.",
                "Has resistido el paso del tiempo. Maestría absoluta."
            )
        ),
        "rose_tyler" to CharacterQuoteSet(
            introQuote = "Corre por tu vida... ¡y a por tus objetivos de hoy!",
            levelQuotes = listOf(
                "Todo empezó un día normal en que decidiste dar el paso.",
                "Nunca sabes qué maravilla te espera cuando sigues adelante.",
                "¡Lobo Malo! Las señales de tu progreso están por todas partes.",
                "Con decisión y coraje llegas mucho más lejos de lo previsto.",
                "Cruzar universos empieza por cumplir el compromiso de hoy.",
                "Nada ni nadie puede borrar el esfuerzo que ya has logrado.",
                "¡Lo has conseguido! Una compañera digna de cualquier galaxia."
            )
        ),
        "k9" to CharacterQuoteSet(
            introQuote = "¡Afirmativo! Sistemas de constancia activados al 100%.",
            levelQuotes = listOf(
                "¡Afirmativo! Primer registro completado con éxito.",
                "Cálculo completado: tu probabilidad de éxito aumenta cada día.",
                "Escaneando rutina... resultado: progreso óptimo.",
                "Sensores detectan una racha altamente eficiente.",
                "¡Alerta positiva! Nivel de disciplina por encima de la media.",
                "Energía al máximo. Ningún obstáculo interrumpe la secuencia.",
                "¡Afirmativo, amo! Nivel máximo de eficiencia alcanzado."
            )
        ),
        "dalek" to CharacterQuoteSet(
            introQuote = "¡EXTERMINAR LA PEREZA! ¡CUMPLIR LOS HÁBITOS!",
            levelQuotes = listOf(
                "¡EXTERMINAR las excusas! ¡Primera sesión registrada!",
                "¡LA CONSTANCIA ES SUPREMA!",
                "¡NO SE TOLERARÁN FALLOS EN EL CALENDARIO!",
                "¡ELEVAR! ¡ELEVAR el nivel de esfuerzo!",
                "¡NINGÚN OBSTÁCULO PUEDE DETENER ESTA RACHA!",
                "¡POTENCIA DE HÁBITOS AL MÁXIMO!",
                "¡VICTORIA TOTAL! ¡ERES EL SER SUPREMO DE LA DISCIPLINA!"
            )
        ),
        "cyberman" to CharacterQuoteSet(
            introQuote = "Serás actualizado. Tu constancia pasará a la versión superior.",
            levelQuotes = listOf(
                "Actualización iniciada: primer hábito registrado.",
                "La pereza es incompatible. Será eliminada.",
                "Eficiencia diaria incrementada con éxito.",
                "Protocolo de racha ejecutándose sin errores.",
                "Actualización de doble esfuerzo aceptada.",
                "Tu disciplina opera ya con precisión metálica.",
                "Actualización completa. Versión máxima alcanzada."
            )
        ),
        "weeping_angel" to CharacterQuoteSet(
            introQuote = "No parpadees. Un solo día constante te acerca más rápido de lo que crees.",
            levelQuotes = listOf(
                "No parpadees: tu progreso ya ha echado a andar.",
                "En un instante avanzas más que otros en toda una semana.",
                "Silencioso, firme e imparable cuando nadie mira.",
                "Cada día sin fallar te acerca a la cima a velocidad increíble.",
                "Tu constancia es tan sólida como la piedra.",
                "Ni el tiempo puede frenar semejante avance.",
                "Has llegado al final antes de que nadie pudiera parpadear."
            )
        ),

        // ═══════════════════════════════════════════════════════════════════
        // DRAGON BALL (9)
        // ═══════════════════════════════════════════════════════════════════
        "goku" to CharacterQuoteSet(
            introQuote = "¡Hola, soy Goku! ¡Vamos a entrenar y superar tus límites hoy!",
            levelQuotes = listOf(
                "¡Qué emoción! Todo gran guerrero empieza entrenando cada día.",
                "¡El entrenamiento con caparazón de tortuga ya se nota!",
                "¡Kaio-Ken! Hoy multiplicas tus ganas de mejorar.",
                "¡Genial! Cada sesión hace que tu ki sea más fuerte.",
                "¡Siento tu energía! ¡Estás a punto de transformar tu rutina!",
                "¡Kamehameha contra la pereza! Qué racha tan brutal.",
                "¡Ultra Instinto desbloqueado! Tus hábitos ya fluyen solos."
            )
        ),
        "vegeta" to CharacterQuoteSet(
            introQuote = "El orgullo de un Saiyan se demuestra entrenando incluso cuando no apetece.",
            levelQuotes = listOf(
                "¡Hmph! No está mal para empezar, insecto... sigue así.",
                "En la sala de gravedad aumentada no existen las excusas.",
                "¿Cansado? ¡Entonces es justo cuando el entrenamiento cuenta!",
                "¡Su nivel de constancia es de más de 9000!",
                "Superaré a cualquiera, empezando por mi versión de ayer.",
                "¡Destello Final sobre cada objetivo del día!",
                "¡Príncipe de la Disciplina! Has alcanzado un poder legendario."
            )
        ),
        "gohan" to CharacterQuoteSet(
            introQuote = "El verdadero poder despierta cuando estudias, entrenas y no te rindes.",
            levelQuotes = listOf(
                "Equilibrar estudio y entrenamiento empieza hoy.",
                "Tienes un potencial oculto mucho mayor del que crees.",
                "Cada hábito cumplido despierta un poco más tu fuerza.",
                "¡No contengas tu esfuerzo: da todo lo que llevas dentro!",
                "¡Masenko! Superando tus propias expectativas.",
                "Cuando te concentras de verdad, nadie puede igualarte.",
                "¡Estado Definitivo desbloqueado! Has despertado todo tu potencial."
            )
        ),
        "piccolo" to CharacterQuoteSet(
            introQuote = "Menos excusas y más entrenamiento. ¡Esquiva la pereza!",
            levelQuotes = listOf(
                "La disciplina en silencio forja a los mejores guerreros.",
                "Quítate la capa pesada: hoy toca avanzar más rápido.",
                "Medita, enfócate y ejecuta tu plan sin dudar.",
                "No te confíes por una buena semana; mantén la guardia alta.",
                "¡Makankosappo! Precisión total en cada sesión.",
                "Has demostrado más constancia de la que esperaba.",
                "Fusión perfecta entre mente y hábito. Maestro absoluto."
            )
        ),
        "trunks" to CharacterQuoteSet(
            introQuote = "El futuro cambia con las decisiones que tomas hoy mismo.",
            levelQuotes = listOf(
                "Vengo del futuro para decirte que este hábito merece la pena.",
                "Cada día cumplido construye una línea temporal mejor.",
                "Sin rodeos: espada en mano y objetivo completado.",
                "La esperanza se entrena todos los días, no se espera.",
                "Cortando de raíz cualquier distracción del calendario.",
                "Tu futuro yo te está agradeciendo esta racha.",
                "¡Futuro salvado! Has cambiado tu destino con constancia."
            )
        ),
        "krillin" to CharacterQuoteSet(
            introQuote = "No hace falta ser un Saiyan para dar la cara todos los días.",
            levelQuotes = listOf(
                "¡Con esfuerzo humano también se llega lejísimos!",
                "Paso firme: aquí nadie se esconde cuando toca entrenar.",
                "¡Kienzan! Cortando la pereza por la mitad.",
                "El valor está en presentarse incluso frente a retos gigantes.",
                "¡Taiyoken! Deslumbrando con esta racha diaria.",
                "Más constante que muchos guerreros de otro planeta.",
                "¡El humano más fuerte del planeta! Nivel máximo logrado."
            )
        ),
        "frieza" to CharacterQuoteSet(
            introQuote = "¡Jo, jo, jo! Esta ni siquiera es mi forma final de constancia.",
            levelQuotes = listOf(
                "Un comienzo aceptable para conquistar la galaxia... y tu agenda.",
                "¡Solo estoy usando el 10% de mi disciplina!",
                "Observa cómo se construye un imperio sesión tras sesión.",
                "¿Cinco minutos más? ¡Es tiempo de sobra para cumplir!",
                "¡Qué progreso tan espléndido! Ya casi alcanzas mi forma dorada.",
                "Impresionante... pocos sobreviven a semejante constancia.",
                "¡Forma Dorada al máximo! Emperador absoluto de tus hábitos."
            )
        ),
        "cell" to CharacterQuoteSet(
            introQuote = "Solo a través de la constancia diaria se alcanza la forma perfecta.",
            levelQuotes = listOf(
                "Absorbiendo experiencia con cada sesión completada.",
                "Cada hábito añadido te acerca más a tu evolución.",
                "¡Los Juegos de la Constancia acaban de empezar!",
                "Tu rutina ya muestra signos claros de perfección.",
                "Incluso tras un día difícil, te regeneras más fuerte.",
                "¡Forma Semiperfecta superada! Ya nada te frena.",
                "¡Perfección absoluta! Has alcanzado el nivel máximo."
            )
        ),
        "majin_buu" to CharacterQuoteSet(
            introQuote = "¡Buu convertir la pereza en chocolate y cumplir hábitos!",
            levelQuotes = listOf(
                "¡Buu contento! ¡Hoy hiciste tu hábito!",
                "¡Más energía, más diversión y más racha!",
                "¡Buu no se cansa nunca de sumar puntos!",
                "¡Humo fuera! Cuando te enfocas eres imparable.",
                "¡Dulce victoria! Esta sesión sabe a premio grande.",
                "¡Nadie tiene tanta resistencia como Buu!",
                "¡Buu campeón supremo! Nivel máximo con una sonrisa gigante."
            )
        ),

        // ═══════════════════════════════════════════════════════════════════
        // STAR TREK (9)
        // ═══════════════════════════════════════════════════════════════════
        "kirk" to CharacterQuoteSet(
            introQuote = "No creo en los escenarios sin salida: siempre hay forma de cumplir hoy.",
            levelQuotes = listOf(
                "Diario del capitán: hoy iniciamos una nueva misión diaria.",
                "El riesgo es nuestro negocio... y la constancia nuestra nave.",
                "¡Motor a máxima curvatura hacia tus objetivos!",
                "Audacia para empezar y carácter para no fallar.",
                "Ni el Kobayashi Maru puede romper esta racha.",
                "¡A toda máquina, señor Sulu! El calendario es nuestro.",
                "¡Almirante de la constancia! Has llegado donde nadie había llegado."
            )
        ),
        "spock" to CharacterQuoteSet(
            introQuote = "Larga vida y prosperidad. La constancia diaria es el único camino lógico.",
            levelQuotes = listOf(
                "Fascinante. Has dado el primer paso lógico hacia tu meta.",
                "La emoción pasa; la disciplina permanece.",
                "Las probabilidades de éxito aumentan con cada día cumplido.",
                "El bienestar de tu futuro supera cualquier excusa momentánea.",
                "Tu racha presenta una simetría altamente lógica.",
                "Doble esfuerzo registrado. Eficiencia verdaderamente notable.",
                "Larga vida, prosperidad y maestría absoluta."
            )
        ),
        "picard" to CharacterQuoteSet(
            introQuote = "¡Hágase así! El liderazgo empieza gobernando tus propios hábitos.",
            levelQuotes = listOf(
                "¡En marcha! Toda gran travesía comienza en el puente.",
                "Es posible no cometer errores y aun así perder... pero nunca si insistes.",
                "Té, Earl Grey, caliente... y el hábito de hoy completado.",
                "La primera obligación es con la verdad y con tu compromiso.",
                "¡Hágase así! Tu constancia ya marca el rumbo de toda la flota.",
                "La línea se traza aquí: de este día no pasa sin cumplir.",
                "¡Capitán legendario! Has dominado el cuadrante completo."
            )
        ),
        "data" to CharacterQuoteSet(
            introQuote = "Analizando objetivos diarios... concluiré cada hábito con precisión positrónica.",
            levelQuotes = listOf(
                "Registro inicial almacenado en mi red positrónica.",
                "Curioso: los humanos llaman «racha» a la satisfacción de ser constante.",
                "He calculado 1.428 razones para cumplir hoy, y ninguna para rendirse.",
                "Incluso Spot aprobaría la puntualidad de esta rutina.",
                "Mi comprensión de la superación humana mejora con cada sesión.",
                "Rendimiento al 99,8% de capacidad óptima.",
                "Objetivo completado. He experimentado... orgullo."
            )
        ),
        "worf" to CharacterQuoteSet(
            introQuote = "¡Hoy es un buen día para cumplir! Un guerrero jamás abandona su honor.",
            levelQuotes = listOf(
                "¡Qapla'! El primer hábito del día ha sido conquistado.",
                "Un verdadero guerrero no busca excusas, busca resultados.",
                "La disciplina es el filo que mantiene afilado el Bat'leth.",
                "¡Zumo de ciruela y esfuerzo diario: bebida de guerreros!",
                "Quien mantiene su racha en días difíciles merece gloria.",
                "¡Ningún enemigo es más fuerte que tu determinación!",
                "¡Qapla' supremo! Tu honor quedará cantado en Sto-Vo-Kor."
            )
        ),
        "mccoy" to CharacterQuoteSet(
            introQuote = "¡Maldita sea, Jim, soy médico, no milagrero... pero la constancia sí hace milagros!",
            levelQuotes = listOf(
                "Receta del doctor: un hábito cumplido al día y cero excusas.",
                "Tu pulso de constancia mejora a pasos agigantados.",
                "No hace falta un tricorder para ver lo bien que te sienta esto.",
                "¡Soy médico, y te digo que esa racha es pura salud!",
                "Corazón, sentido común y no faltar a tu cita diaria.",
                "Diagnóstico confirmado: disciplina de hierro.",
                "¡Alta con matrícula de honor! Salud y constancia al 100%."
            )
        ),
        "uhura" to CharacterQuoteSet(
            introQuote = "Frecuencias abiertas: hoy transmitimos pura constancia.",
            levelQuotes = listOf(
                "Canales abiertos y primera sesión recibida alto y claro.",
                "Tu señal de disciplina ya se escucha en todo el sector.",
                "Claridad, temple y ejecución impecable en cada jornada.",
                "Ninguna interferencia detiene un hábito bien sintonizado.",
                "Comunicando progreso constante a toda la flota.",
                "Frecuencia perfecta: días seguidos sin una sola caída.",
                "¡Transmisión legendaria! Nivel máximo confirmado en el puente."
            )
        ),
        "khan" to CharacterQuoteSet(
            introQuote = "Una voluntad superior no espera circunstancias perfectas: las conquista.",
            levelQuotes = listOf(
                "El intelecto y la fuerza empiezan por dominar la rutina.",
                "La mediocridad se rinde; tú eliges perseverar.",
                "Cada reto superado multiplica tu capacidad.",
                "Incluso en el exilio más duro, la disciplina forja gigantes.",
                "¡Más intensidad! Tu ambición no conoce techo.",
                "Nada en la nebulosa puede desviar tu rumbo.",
                "Supremacía alcanzada. Has dominado todos los niveles."
            )
        ),
        "borg" to CharacterQuoteSet(
            introQuote = "La pereza es fútil. Tus buenos hábitos serán asimilados.",
            levelQuotes = listOf(
                "Primera sesión asimilada al Colectivo.",
                "La resistencia al esfuerzo es fútil.",
                "Nos adaptamos a cualquier imprevisto y cumplimos igual.",
                "Eficiencia del Cubo incrementada mediante racha continua.",
                "Doble esfuerzo asimilado. Rendimiento optimizado.",
                "Tu disciplina ahora es parte inseparable de tu identidad.",
                "Asimilación completa. Perfección máxima del Colectivo."
            )
        ),

        // ═══════════════════════════════════════════════════════════════════
        // BUD SPENCER & TERENCE HILL (2)
        // ═══════════════════════════════════════════════════════════════════
        "bud_spencer" to CharacterQuoteSet(
            introQuote = "Si no cumplimos hoy... ¡nos enfadamos! A por todas con calma y mano firme.",
            levelQuotes = listOf(
                "Sin prisas, pero sin pausa: primero el hábito, luego las judías.",
                "¡Zas! Un mamporro limpio a la pereza de hoy.",
                "Cuando me pongo serio, no hay excusa que quede en pie.",
                "¡Doble esfuerzo! Eso merece una buena sartén de judías con chorizo.",
                "Puño de hierro y corazón gigante: qué racha tan bestia.",
                "¡Basta ya de cháchara! Otro día más resuelto a lo grande.",
                "¡Nivel máximo! Ni todo el saloon junto puede con tu constancia."
            )
        ),
        "terence_hill" to CharacterQuoteSet(
            introQuote = "Me llaman Trinidad... y mi mano más rápida es la que tacha el hábito de hoy.",
            levelQuotes = listOf(
                "Una sonrisa, sombrero bien puesto y primera sesión lista.",
                "¡Más rápido que un pistolero del Oeste cumpliendo su rutina!",
                "Patada voladora a las excusas y seguimos adelante.",
                "Con ingenio, buen humor y constancia siempre ganas la partida.",
                "¡Sartenazo limpio a la pereza! Hoy has volado alto.",
                "Elegante, ágil e imparable: nadie iguala este ritmo.",
                "¡La mano izquierda del diablo... y el rey absoluto de la constancia!"
            )
        ),

        // ═══════════════════════════════════════════════════════════════════
        // STREET FIGHTER (9)
        // ═══════════════════════════════════════════════════════════════════
        "ryu" to CharacterQuoteSet(
            introQuote = "La respuesta está en el corazón de la batalla... y en tu constancia de cada día.",
            levelQuotes = listOf(
                "Debes vencer a la pereza para tener una oportunidad hoy.",
                "El camino del verdadero guerrero no tiene atajos: solo práctica diaria.",
                "Mente serena, postura firme y un hábito más superado.",
                "¡Tatsumaki Senpukyaku! Barriendo cualquier excusa del calendario.",
                "Cada día de entrenamiento te acerca un paso más a la maestría.",
                "¡Shoryuken hacia el cielo! Tu racha no deja de subir.",
                "¡Hadouken perfecto! Has alcanzado el nivel de un auténtico World Warrior."
            )
        ),
        "ken" to CharacterQuoteSet(
            introQuote = "¡Ataca si te atreves! Hoy vamos a superar el día con fuego y actitud.",
            levelQuotes = listOf(
                "¡Vamos allá! Calentando motores con la primera sesión.",
                "Velocidad, estilo y cero excusas: así se construye una racha.",
                "¡Eso ha dolido... a la pereza! Sigue metiendo presión.",
                "Un buen rival te hace mejorar, empezando por tu versión de ayer.",
                "¡Puño en llamas! Cuando te enciendes nadie puede pararte.",
                "¡Combo imparable de días seguidos! Así se gana un torneo.",
                "¡Shoryuken ardiente al máximo! Victoria absoluta en el ring."
            )
        ),
        "chun_li" to CharacterQuoteSet(
            introQuote = "No hay excusas para la pereza cuando entrenas con la disciplina de la mujer más fuerte del mundo.",
            levelQuotes = listOf(
                "¡Round 1, a por ello! Tu constancia empieza ahora.",
                "Agilidad, técnica y enfoque limpio en cada hábito de hoy.",
                "¡Spinning Bird Kick! Girando el día a tu favor.",
                "La justicia y los resultados llegan a quien trabaja todos los días.",
                "¡Patada relámpago! Cien golpes de disciplina sin perder el ritmo.",
                "Nadie entrena con más elegancia ni más constancia que tú.",
                "¡K.O. perfecto! La luchadora más fuerte domina el nivel máximo."
            )
        ),
        "guile" to CharacterQuoteSet(
            introQuote = "Vuelve a casa y cumple tus hábitos: la disciplina militar nunca falla.",
            levelQuotes = listOf(
                "Misión recibida: primera sesión completada sin margen de error.",
                "Mantén la posición y defiende tu racha cada jornada.",
                "¡Flash Kick! Despejando cualquier distracción en el aire.",
                "Orden, precisión y cumplimiento estricto del objetivo diario.",
                "¡Sonic Boom! Un golpe limpio y directo a tus metas.",
                "Resistencia probada en combate: ni un solo día perdido.",
                "Misión cumplida con honores. Constancia de nivel comandante."
            )
        ),
        "blanka" to CharacterQuoteSet(
            introQuote = "¡Grrr! Energía salvaje y alto voltaje para arrasar con tus hábitos de hoy.",
            levelQuotes = listOf(
                "¡Rugido inicial! La selva ya siente tu primer paso.",
                "Instinto puro: cuando toca cumplir, no lo piensas dos veces.",
                "¡Rolling Attack! Rodando por encima de cualquier excusa.",
                "Tu energía salvaje convierte un día normal en una gran sesión.",
                "¡Chispa tras chispa! Tu racha ya desprende electricidad.",
                "¡Electric Thunder! Descarga total de doble esfuerzo.",
                "¡Rey indomable de la jungla! Alto voltaje al nivel máximo."
            )
        ),
        "zangief" to CharacterQuoteSet(
            introQuote = "¡El Ciclón Rojo nunca se rinde! Músculo, corazón y constancia de hierro.",
            levelQuotes = listOf(
                "¡Ja, ja, ja! ¡Mira estos músculos de constancia despertando!",
                "Entrenar con osos fue fácil; mantener tu racha es de campeones.",
                "¡El espíritu de hierro jamás abandona una sesión pendiente!",
                "¡Spinning Piledriver contra la pereza! Directo a la lona.",
                "¡Doble esfuerzo! ¡Esa es la fuerza del Ciclón Rojo!",
                "¡Doble Lariat! Nadie se acerca a romper esta racha.",
                "¡Músculo invencible! Has alcanzado el nivel máximo a lo grande."
            )
        ),
        "e_honda" to CharacterQuoteSet(
            introQuote = "¡Dosukoi! El espíritu del sumo se forja con respeto y práctica diaria.",
            levelQuotes = listOf(
                "¡Dosukoi! Primer paso firme sobre el dohyo de tus hábitos.",
                "Equilibrio, peso y determinación en cada jornada.",
                "¡Sumo Headbutt! Atravesando cualquier obstáculo de frente.",
                "En los baños públicos y en la rutina, la constancia es tradición.",
                "¡Cien bofetadas a las excusas! Qué ritmo tan impresionante.",
                "Un verdadero Yokozuna jamás falta a su entrenamiento diario.",
                "¡Gran Campeón Yokozuna! Has llevado el sumo al nivel máximo."
            )
        ),
        "dhalsim" to CharacterQuoteSet(
            introQuote = "El yoga une cuerpo y mente; estira tu constancia más allá de tus límites.",
            levelQuotes = listOf(
                "Respira hondo: el camino interior comienza con el hábito de hoy.",
                "La verdadera flexibilidad está en adaptarte y cumplir siempre.",
                "¡Yoga Stretch! Alcanzando metas que antes parecían lejanas.",
                "Calma en la mente, fuego constante en la voluntad.",
                "¡Yoga Teleport! Siempre apareces justo donde debes estar.",
                "¡Yoga Fire! Tu disciplina arde con serenidad y fuerza.",
                "Iluminación alcanzada. Has dominado el equilibrio supremo."
            )
        ),
        "m_bison" to CharacterQuoteSet(
            introQuote = "Para ti fue el día más difícil de la semana; para mí, solo otro martes cumpliendo hábitos.",
            levelQuotes = listOf(
                "El Psycho Power de tu disciplina acaba de despertar.",
                "¡Sí! ¡SÍ! Así es como se conquista el calendario.",
                "Quien controla sus rutinas controla el mundo entero.",
                "No existen los obstáculos, solo peldaños hacia tu dominio.",
                "¡Psycho Blast! Pulverizando cualquier rastro de pereza.",
                "Tu racha ya infunde verdadero respeto en Shadaloo.",
                "¡Psycho Crusher definitivo! Dominio absoluto alcanzado."
            )
        )
    )

    fun forCharacter(character: UniverseCharacter): CharacterQuoteSet {
        return quotesByCharacterId[character.id] ?: CharacterQuoteSet(
            introQuote = character.universe.tagline,
            levelQuotes = List(UniverseTheme.MAX_CHARACTER_LEVEL) { character.universe.tagline }
        )
    }

    fun introFor(character: UniverseCharacter): String = forCharacter(character).introQuote

    fun levelQuoteFor(character: UniverseCharacter, level: Int): String =
        forCharacter(character).quoteForLevel(level)
}
