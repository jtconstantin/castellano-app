package com.castellano.data

/**
 * The starter deck, pitched at upper A1 (placement test, 2026-12-16). Units come in the order the
 * test found gaps: vos forms first, then ser vs estar, the past tense, and time phrases. Slang
 * comes as listening clips rather than drills. The units after that are in MoreCards.kt
 * and ProgramCards.kt, and Program.kt says which stage each topic belongs to.
 *
 * Most cards are production cards: an English cue, and you say the Spanish before you look.
 * Saying it is the part the test found hardest, and recalling it is what makes it stick.
 */
enum class Topic(val title: String) {
    Vos("Vos forms"),
    SerEstar("Ser or estar"),
    Past("The past"),
    Time("Time phrases"),
    Unstuck("Getting unstuck"),
    Plans("Making plans"),
    Likes("Likes"),
    Food("Eating out"),
    Daily("Daily life"),
    Football("Football"),
    Orders("Vos commands"),
    Around("Getting around"),
    MorePast("More past"),
    ItThem("It and them"),
    Free("Free time"),
    BackThen("Back then"),
    Compare("Comparing"),
    TwoPasts("Two pasts together"),
    HadDone("Have and had done"),
    IfThen("If and maybe"),
    Would("Would and should"),
    Donts("Don't do that"),
    Wanting("Hopes and wants"),
    WhenThen("When it happens"),
    Opinions("Opinions and why"),
    TellStory("Telling a story"),
    Listen("Listening"),
}

data class Card(
    val id: String,
    val unit: Topic,
    /** What you see first. English for production cards, the Spanish sentence for a listening clip. */
    val front: String,
    /** The answer. For a clip, its English meaning. */
    val back: String,
    /** One short line on why, or what to notice. */
    val note: String = "",
) {
    val isClip get() = unit == Topic.Listen
    /** The Spanish to say aloud: the answer on a production card, the front on a clip. */
    val spanish get() = if (isClip) front else back
}

/** A word of the day for the widget: Argentinian words you won't find in a textbook. */
data class Word(val word: String, val meaning: String, val example: String, val exampleEn: String)

object Deck {
    val cards: List<Card> = listOf(
        // Vos: Argentina uses vos instead of tú. Same meaning, its own verb forms.
        Card("vos-sos", Topic.Vos, "You are my friend. (vos)", "Vos sos mi amigo.", "Sos mi amigo is just as right. Sos is the vos form of ser: tú eres, vos sos."),
        Card("vos-tenes", Topic.Vos, "Do you have time? (vos)", "¿Tenés tiempo?", "The stress moves to the end: tenés, not tienes."),
        Card("vos-queres", Topic.Vos, "What do you want? (vos)", "¿Qué querés?", "Querés, not quieres. No stem change with vos."),
        Card("vos-vivis", Topic.Vos, "Where do you live? (vos)", "¿Dónde vivís?", "-ir verbs end in -ís: vivís, escribís."),
        Card("vos-podes", Topic.Vos, "Can you help me? (vos)", "¿Me podés ayudar?", "Podés, not puedes. ¿Podés ayudarme? works too."),
        Card("vos-hablas", Topic.Vos, "You speak very fast. (vos)", "Hablás muy rápido.", "-ar verbs end in -ás: hablás, trabajás."),
        Card("vos-veni", Topic.Vos, "Come here! (vos)", "¡Vení acá!", "Vos commands: drop the -r and stress the end. Venir becomes vení."),
        Card("vos-mira", Topic.Vos, "Look! (vos)", "¡Mirá!", "Mirar becomes mirá. You'll hear it all the time."),
        Card("vos-haces", Topic.Vos, "What are you doing? (vos)", "¿Qué hacés?", "Also a greeting, like \"what's up?\" ¿Qué estás haciendo? works too."),
        Card("vos-deDonde", Topic.Vos, "Where are you from? (vos)", "¿De dónde sos?", "Origin uses ser, so it's sos."),

        // Ser is what something is. Estar is how or where it is right now.
        Card("se-cansado", Topic.SerEstar, "I'm tired. (right now)", "Estoy cansado.", "A state, not what you're like: estar. \"Soy cansado\" isn't said here."),
        Card("se-alta", Topic.SerEstar, "She is tall.", "Ella es alta.", "What she's like: ser. Es alta, without ella, is right too."),
        Card("se-bien", Topic.SerEstar, "Are you okay? (vos)", "¿Estás bien?", "How you are right now: estar. Vos form: estás."),
        Card("se-frio", Topic.SerEstar, "The coffee is cold.", "El café está frío.", "Its temperature right now: estar."),
        Card("se-estudiante", Topic.SerEstar, "I'm a student.", "Soy estudiante.", "Jobs and identity: ser. No \"un\" before the job."),
        Card("se-casa", Topic.SerEstar, "We're at home.", "Estamos en casa.", "Where someone is: estar."),
        Card("se-fiesta", Topic.SerEstar, "The party is on Saturday.", "La fiesta es el sábado.", "Events use ser, even for when and where."),
        Card("se-onda", Topic.SerEstar, "You're really nice. (vos, with \"buena onda\")", "Sos re buena onda.", "Buena onda: a good-vibes person. Re means very."),

        // The past (preterite): finished actions. Ayer and anoche are your clue.
        Card("p-comi", Topic.Past, "Yesterday I ate pizza.", "Ayer comí pizza.", "-er and -ir verbs: comí, viví."),
        Card("p-fui", Topic.Past, "Yesterday I went to the corner store.", "Ayer fui al almacén.", "Almacén: a small grocery store. Fui means both \"I went\" and \"I was\"."),
        Card("p-viste", Topic.Past, "Did you see the game? (vos)", "¿Viste el partido?", "\"¿Viste?\" on its own means \"you know?\""),
        Card("p-hablamos", Topic.Past, "We talked a lot.", "Hablamos mucho.", "Same as the present. Words like ayer show it's past."),
        Card("p-trabaje", Topic.Past, "I worked all day.", "Trabajé todo el día.", "-ar verbs: trabajé, hablé. Stress on the end."),
        Card("p-hiciste", Topic.Past, "What did you do last night? (vos)", "¿Qué hiciste anoche?", "Hacer is irregular: hice, hiciste, hizo."),
        Card("p-llego", Topic.Past, "She arrived late.", "Ella llegó tarde.", "Llegó tarde, without ella, is right too. Llegó: she arrived. Llego: I arrive."),
        Card("p-tuve", Topic.Past, "I had a lot of work. (yesterday)", "Tuve mucho laburo.", "Tener becomes tuve. Laburo is slang for work, and trabajo is right too."),

        // Time phrases.
        Card("t-semanaQueViene", Topic.Time, "next week", "la semana que viene", "Literally \"the week that's coming\". La próxima semana works too."),
        Card("t-semanaPasada", Topic.Time, "last week", "la semana pasada"),
        Card("t-pasado", Topic.Time, "the day after tomorrow", "pasado mañana"),
        Card("t-rato", Topic.Time, "in a little while", "en un rato", "\"Te llamo en un rato\": I'll call you in a bit."),
        Card("t-manana", Topic.Time, "tomorrow morning", "mañana a la mañana", "Argentina usually says a la mañana. Mañana por la mañana is right too."),
        Card("t-todos", Topic.Time, "every day", "todos los días"),
        Card("t-haceRato", Topic.Time, "a little while ago", "hace un rato"),
        Card("t-haceAnios", Topic.Time, "two years ago", "hace dos años", "Hace + time = ago."),

        // Clips: hear it, understand it, then check.
        Card("l-mates", Topic.Listen, "Che, ¿vamos a tomar unos mates?", "Hey, shall we have some mate?", "Che: hey, to get someone's attention."),
        Card("l-laburo", Topic.Listen, "Tengo que ir al laburo.", "I have to go to work.", "Laburo: work, a job."),
        Card("l-bondi", Topic.Listen, "El bondi viene lleno.", "The bus is coming, and it's full.", "Bondi: city bus."),
        Card("l-birome", Topic.Listen, "¿Me prestás una birome?", "Can you lend me a pen?", "Birome: ballpoint pen. Prestás is vos."),
        Card("l-fiaca", Topic.Listen, "Hoy tengo fiaca.", "I feel lazy today.", "Fiaca: can't-be-bothered laziness."),
        Card("l-re", Topic.Listen, "Esa película está re buena.", "That movie is really good.", "Re: really, very."),
        Card("l-quilombo", Topic.Listen, "¡Qué quilombo!", "What a mess!", "Quilombo: a mess, chaos. A bit rude, so keep it for friends."),
        Card("l-copada", Topic.Listen, "Mi profe es re copada.", "My teacher is really cool.", "Copado, copada: cool, great."),
        Card("l-dale", Topic.Listen, "Dale, nos vemos.", "Okay, see you.", "Dale: okay, sure, go ahead."),
        Card("l-mango", Topic.Listen, "No tengo un mango.", "I'm broke.", "Mango: a peso. Not one mango = no money."),
    ) + moreCards + programCards + moreClips + laterClips

    /** The checkpoint sentences. They join the reviews once their stage is cleared. */
    val checks: List<Card> = checkCards

    val byId = (cards + checks).associateBy { it.id }

    val words: List<Word> = listOf(
        Word("fiaca", "Laziness, that can't-be-bothered feeling.", "¿Tenés fiaca hoy?", "Do you feel lazy today?"),
        Word("laburo", "Work, a job.", "Mañana tengo laburo.", "I have work tomorrow."),
        Word("bondi", "A city bus.", "Tomé el bondi.", "I took the bus."),
        Word("che", "Hey! Said to get someone's attention.", "Che, ¿vos venís?", "Hey, are you coming?"),
        Word("dale", "Okay, sure, go ahead.", "¿Vamos? Dale.", "Shall we go? Sure."),
        Word("birome", "A ballpoint pen.", "¿Tenés una birome?", "Do you have a pen?"),
        Word("quilombo", "A mess, chaos. A bit rude, so keep it for friends.", "Mi cuarto es un quilombo.", "My room is a mess."),
        Word("copado", "Cool, great.", "Tu amigo es re copado.", "Your friend is really cool."),
        Word("re", "Really, very.", "Estoy re cansado.", "I'm really tired."),
        Word("mango", "A peso, money.", "No tengo un mango.", "I'm broke."),
        Word("pibe", "A kid, a guy.", "El pibe juega al fútbol.", "The kid plays soccer."),
        Word("morfar", "To eat. Very informal slang.", "¿Vamos a morfar?", "Shall we go eat?"),
        Word("posta", "For real, the truth.", "¿Posta? ¿En serio?", "For real? Seriously?"),
        Word("bancar", "To put up with, or to back someone.", "Yo te banco.", "I've got your back."),
        Word("chabón", "A dude, a guy.", "Ese chabón es re buena onda.", "That guy is really nice."),
        Word("buena onda", "Nice, good vibes.", "Sos re buena onda.", "You're really nice."),
        Word("birra", "A beer.", "¿Tomamos una birra?", "Shall we have a beer?"),
        Word("guita", "Money.", "No tengo guita.", "I don't have money."),
        Word("trucho", "Fake, dodgy.", "Ese reloj es trucho.", "That watch is fake."),
        Word("boliche", "A nightclub.", "¿Vamos al boliche?", "Shall we go to the club?"),
        Word("zarpado", "Wild, amazing. Said of a person, it can mean out of line.", "¡Qué zarpado!", "That's amazing!"),
    ) + moreWords

    /** The same word all day, a new one each day. */
    fun wordFor(epochDay: Long): Word = words[Math.floorMod(epochDay, words.size.toLong()).toInt()]
}
