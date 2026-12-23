package com.castellano.data

/**
 * The checkpoint sentences: eight per stage. They are never practised, only used to see whether a
 * stage's patterns carry over to a sentence you haven't seen. Each belongs to a topic, so a miss
 * says what to go back to.
 */
internal val checkCards: List<Card> = listOf(
    Card("ck-1a", Topic.Vos, "Do you have coffee? (vos)", "¿Tenés café?"),
    Card("ck-1b", Topic.Vos, "What do you want to do? (vos)", "¿Qué querés hacer?"),
    Card("ck-1c", Topic.SerEstar, "Where are you? (vos)", "¿Dónde estás?"),
    Card("ck-1d", Topic.SerEstar, "My friend is from Argentina.", "Mi amigo es de Argentina."),
    Card("ck-1e", Topic.Past, "Yesterday I talked a lot.", "Ayer hablé mucho."),
    Card("ck-1f", Topic.Past, "What did you eat last night? (vos)", "¿Qué comiste anoche?"),
    Card("ck-1g", Topic.Time, "I arrived two days ago.", "Llegué hace dos días.", "Hace dos días que llegué is fine too."),
    Card("ck-1h", Topic.Time, "The party is next week.", "La fiesta es la semana que viene."),

    Card("ck-2a", Topic.Unstuck, "How do you say this in Spanish?", "¿Cómo se dice esto en español?"),
    Card("ck-2b", Topic.Unstuck, "What does this mean?", "¿Qué significa esto?", "¿Qué quiere decir esto? is fine too."),
    Card("ck-2c", Topic.Plans, "I'm going to go out on Saturday.", "Voy a salir el sábado."),
    Card("ck-2d", Topic.Plans, "Do you have to work tomorrow? (vos)", "¿Tenés que trabajar mañana?"),
    Card("ck-2e", Topic.Plans, "I don't feel like studying.", "No tengo ganas de estudiar."),
    Card("ck-2f", Topic.Likes, "Do you like this song? (vos)", "¿Te gusta esta canción?"),
    Card("ck-2g", Topic.Likes, "I like movies.", "Me gustan las películas."),
    Card("ck-2h", Topic.Likes, "She likes tea.", "Le gusta el té."),

    Card("ck-3a", Topic.Food, "Can you bring me a water? (vos)", "¿Me traés un agua?"),
    Card("ck-3b", Topic.Food, "How much is the coffee?", "¿Cuánto sale el café?"),
    Card("ck-3c", Topic.Daily, "What time do you go to bed? (vos)", "¿A qué hora te acostás?"),
    Card("ck-3d", Topic.Daily, "On Sundays I get up late.", "Los domingos me levanto tarde."),
    Card("ck-3e", Topic.Orders, "Wait for me here. (vos)", "Esperame acá."),
    Card("ck-3f", Topic.Orders, "Tell me what you want. (vos)", "Decime qué querés."),
    Card("ck-3g", Topic.Around, "Turn right. (vos)", "Doblá a la derecha."),
    Card("ck-3h", Topic.Around, "The station is two blocks away.", "La estación está a dos cuadras."),

    Card("ck-4a", Topic.ItThem, "Did you see it? (the game, vos)", "¿Lo viste?"),
    Card("ck-4b", Topic.ItThem, "I can't find it. (the phone)", "No lo encuentro."),
    Card("ck-4c", Topic.MorePast, "I couldn't sleep.", "No pude dormir."),
    Card("ck-4d", Topic.MorePast, "Yesterday I was at the stadium.", "Ayer estuve en la cancha."),
    Card("ck-4e", Topic.MorePast, "Where did you put it? (the charger, vos)", "¿Dónde lo pusiste?"),
    Card("ck-4f", Topic.Football, "We tied one all.", "Empatamos uno a uno."),
    Card("ck-4g", Topic.Football, "Who plays tomorrow?", "¿Quién juega mañana?"),
    Card("ck-4h", Topic.Free, "I'm listening to music.", "Estoy escuchando música."),

    Card("ck-5a", Topic.BackThen, "When I was a kid, I played here.", "Cuando era chico, jugaba acá."),
    Card("ck-5b", Topic.BackThen, "There was a lot of work.", "Había mucho trabajo.", "Laburo works too."),
    Card("ck-5c", Topic.Compare, "The coffee is better than the tea.", "El café es mejor que el té."),
    Card("ck-5d", Topic.Compare, "I'm not as tired as yesterday.", "No estoy tan cansado como ayer."),
    Card("ck-5e", Topic.Compare, "It's the most expensive one in the city.", "Es el más caro de la ciudad."),
    Card("ck-5f", Topic.TwoPasts, "I was eating when he called.", "Estaba comiendo cuando llamó."),
    Card("ck-5g", Topic.TwoPasts, "I left because I was sleepy.", "Me fui porque tenía sueño."),
    Card("ck-5h", Topic.TwoPasts, "I went, but there were a lot of people.", "Fui, pero había mucha gente."),

    Card("ck-6a", Topic.HadDone, "When I called, he had already left.", "Cuando llamé, ya se había ido."),
    Card("ck-6b", Topic.HadDone, "I had never seen that.", "Nunca había visto eso."),
    Card("ck-6c", Topic.IfThen, "If you can, come. (vos)", "Si podés, vení."),
    Card("ck-6d", Topic.IfThen, "If it's expensive, I won't buy it. (the phone)", "Si es caro, no lo compro."),
    Card("ck-6e", Topic.IfThen, "Maybe she's at home.", "Capaz que está en casa.", "Capaz está, quizás esté: all fine."),
    Card("ck-6f", Topic.Would, "Could you repeat that? (vos)", "¿Podrías repetir?"),
    Card("ck-6g", Topic.Would, "If I were you, I'd wait. (vos)", "Yo que vos, esperaría."),
    Card("ck-6h", Topic.Would, "You should sleep more. (vos)", "Tendrías que dormir más.", "Deberías dormir más is fine too."),

    Card("ck-7a", Topic.Donts, "Don't tell him that. (vos)", "No le digas eso."),
    Card("ck-7b", Topic.Donts, "Don't come tomorrow. (vos)", "No vengas mañana."),
    Card("ck-7c", Topic.Wanting, "I want you to help me. (vos)", "Quiero que me ayudes."),
    Card("ck-7d", Topic.Wanting, "I hope he comes.", "Ojalá venga.", "Espero que venga is fine too."),
    Card("ck-7e", Topic.Wanting, "Do you want me to wait? (vos)", "¿Querés que espere?"),
    Card("ck-7f", Topic.WhenThen, "Call me when you arrive. (vos)", "Llamame cuando llegues."),
    Card("ck-7g", Topic.WhenThen, "I'll wait until you finish. (vos)", "Espero hasta que termines.", "Te espero hasta que termines is fine too."),
    Card("ck-7h", Topic.WhenThen, "When I have time, I'll go.", "Cuando tenga tiempo, voy."),

    Card("ck-8a", Topic.Opinions, "I think it's a good idea.", "Creo que es buena idea.", "Es una buena idea is fine too."),
    Card("ck-8b", Topic.Opinions, "I don't think he knows.", "No creo que sepa.", "No creo que lo sepa is fine too."),
    Card("ck-8c", Topic.Opinions, "I agree, but it's expensive.", "Estoy de acuerdo, pero es caro."),
    Card("ck-8d", Topic.Opinions, "That's why I didn't go.", "Por eso no fui."),
    Card("ck-8e", Topic.TellStory, "He told me he was tired.", "Me dijo que estaba cansado."),
    Card("ck-8f", Topic.TellStory, "First we ate, and then we left.", "Primero comimos y después nos fuimos."),
    Card("ck-8g", Topic.TellStory, "Suddenly, the phone rang.", "De repente, sonó el teléfono."),
    Card("ck-8h", Topic.TellStory, "In the end, we didn't go.", "Al final, no fuimos."),
)
