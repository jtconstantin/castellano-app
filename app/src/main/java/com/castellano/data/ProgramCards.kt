package com.castellano.data

/**
 * The topics that take the program from A2 to B1 (added 2026-12-23). Same rules as MoreCards.kt.
 * "Don't" and "that you..." forms use the everyday standard (no vayas), though you'll also hear no vayás.
 */
internal val programCards: List<Card> = listOf(
    Card("x-mas", Topic.Compare, "My brother is taller than me.", "Mi hermano es más alto que yo.", "Más ... que: more ... than. Que yo, not que mí."),
    Card("x-menos", Topic.Compare, "This one is less expensive.", "Este es menos caro.", "Más barato works too."),
    Card("x-tan", Topic.Compare, "It's not as hard as it looks.", "No es tan difícil como parece.", "Tan ... como: as ... as."),
    Card("x-mejor", Topic.Compare, "This one is better than the other one.", "Este es mejor que el otro.", "Mejor already means better. Never más mejor."),
    Card("x-peor", Topic.Compare, "The traffic is worse than yesterday.", "El tránsito está peor que ayer."),
    Card("x-mayor", Topic.Compare, "My sister is older than me.", "Mi hermana es mayor que yo.", "You'll also hear es más grande que yo, meaning age."),
    Card("x-lindo", Topic.Compare, "It's the nicest neighborhood in the city.", "Es el barrio más lindo de la ciudad.", "The nicest in: el más lindo de, not en."),
    Card("x-antes", Topic.Compare, "I walk more than before.", "Camino más que antes."),
    Card("x-tanto", Topic.Compare, "I don't have as much time as you. (vos)", "No tengo tanto tiempo como vos.", "Tanto goes with things, tan with descriptions."),
    Card("x-mismo", Topic.Compare, "I have the same phone as you. (vos)", "Tengo el mismo celular que vos.", "El mismo ... que: the same ... as."),

    // Two pasts in one sentence: the imperfect sets the scene, the preterite is what happened.
    Card("z-lluvia", Topic.TwoPasts, "It was raining when I went out.", "Llovía cuando salí.", "Estaba lloviendo works too. Salí is the event."),
    Card("z-durmiendo", Topic.TwoPasts, "I was sleeping when you arrived. (vos)", "Estaba durmiendo cuando llegaste."),
    Card("z-hambre", Topic.TwoPasts, "I ate because I was hungry.", "Comí porque tenía hambre.", "The reason is background, so tenía."),
    Card("z-conoci", Topic.TwoPasts, "I was twenty when I met her.", "Tenía veinte años cuando la conocí.", "Ages in the past: tenía. Conocí: I met."),
    Card("z-volvia", Topic.TwoPasts, "I was going home when I saw him.", "Volvía a casa cuando lo vi.", "Iba a casa works too."),
    Card("z-mientras", Topic.TwoPasts, "While I was cooking, the phone rang.", "Mientras cocinaba, sonó el teléfono."),
    Card("z-cerrado", Topic.TwoPasts, "I went, but it was closed.", "Fui, pero estaba cerrado."),
    Card("z-temprano", Topic.TwoPasts, "I went to bed early because I was tired.", "Me acosté temprano porque estaba cansado."),
    Card("z-queria", Topic.TwoPasts, "I wanted to go, but I couldn't.", "Quería ir, pero no pude."),
    Card("z-gente", Topic.TwoPasts, "There were a lot of people, so I left.", "Había mucha gente, así que me fui.", "Así que: so. Irse: to leave."),

    // Había + -ado or -ido: one step further back than the rest of the story.
    Card("hd-empezado", Topic.HadDone, "When I arrived, the movie had already started.", "Cuando llegué, la peli ya había empezado.", "Había + empezado: it happened before you arrived."),
    Card("hd-probado", Topic.HadDone, "I had never tried mate.", "Nunca había probado el mate."),
    Card("hd-comido", Topic.HadDone, "I wasn't hungry because I had already eaten.", "No tenía hambre porque ya había comido."),
    Card("hd-ido", Topic.HadDone, "They had already left.", "Ya se habían ido.", "Se stays in front of había."),
    Card("hd-dicho", Topic.HadDone, "You had told me that. (vos)", "Me habías dicho eso.", "Decir is irregular: dicho. Also visto, hecho, vuelto."),
    Card("hd-olvidado", Topic.HadDone, "I had forgotten the keys.", "Me había olvidado las llaves.", "Había olvidado las llaves works too. Olvidarse is more common here."),
    Card("hd-visto", Topic.HadDone, "I had already seen it. (the movie)", "Ya la había visto."),
    Card("hd-vuelto", Topic.HadDone, "She hadn't come back yet.", "Todavía no había vuelto."),
    Card("hd-estuviste", Topic.HadDone, "Have you ever been to Córdoba? (vos)", "¿Estuviste alguna vez en Córdoba?", "Simple past here, not has estado. ¿Fuiste alguna vez a Córdoba? works too."),
    Card("hd-nieve", Topic.HadDone, "I've never seen snow.", "Nunca vi la nieve.", "Nunca he visto is right too, just less common here."),

    // Si + present. The -rá future is mostly for guessing.
    Card("if-puedo", Topic.IfThen, "If I can, I'll go.", "Si puedo, voy.", "Si + present, then the present again. No future needed."),
    Card("if-llueve", Topic.IfThen, "If it rains, we'll stay home.", "Si llueve, nos quedamos en casa."),
    Card("if-queres", Topic.IfThen, "If you want, we'll go together. (vos)", "Si querés, vamos juntos."),
    Card("if-enteras", Topic.IfThen, "If you hear anything, let me know. (vos)", "Si te enterás de algo, avisame.", "Enterarse: to find out, to hear news."),
    Card("if-tiempo", Topic.IfThen, "If I have time, I'll call you. (vos)", "Si tengo tiempo, te llamo."),
    Card("if-hora", Topic.IfThen, "What time could it be?", "¿Qué hora será?", "Será here is a guess, not the future."),
    Card("if-estara", Topic.IfThen, "He's probably at work.", "Estará en el trabajo.", "A guess again. Debe estar works just as well."),
    Card("if-tendra", Topic.IfThen, "How old could he be?", "¿Cuántos años tendrá?"),
    Card("if-capaz", Topic.IfThen, "Maybe I'll go tomorrow.", "Capaz que voy mañana.", "Capaz: maybe, very Argentine. Quizás works too."),
    Card("if-dudas", Topic.IfThen, "Take an umbrella, just in case. (vos)", "Llevá un paraguas, por las dudas.", "Por las dudas: just in case."),

    Card("w-podrias", Topic.Would, "Could you help me? (vos)", "¿Me podrías ayudar?", "-ías: softer than ¿me podés ayudar?"),
    Card("w-aprender", Topic.Would, "I'd like to learn to cook.", "Me gustaría aprender a cocinar."),
    Card("w-descansar", Topic.Would, "You should rest. (vos)", "Tendrías que descansar.", "Tendrías que: friendly advice. Deberías works too."),
    Card("w-queVos", Topic.Would, "If I were you, I'd go. (vos)", "Yo que vos, iría.", "Yo que vos: if I were you. No si needed."),
    Card("w-dormir", Topic.Would, "I should sleep more.", "Debería dormir más.", "Tendría que dormir más works too."),
    Card("w-harias", Topic.Would, "What would you do? (vos)", "¿Qué harías?", "Hacer shortens to har-: haría, harías."),
    Card("w-encantaria", Topic.Would, "I'd love to go.", "Me encantaría ir."),
    Card("w-pizza", Topic.Would, "I'd eat a pizza right now.", "Me comería una pizza ahora.", "The me adds gusto. Comería una pizza is right too."),
    Card("w-vendria", Topic.Would, "He said he would come.", "Dijo que vendría.", "Dijo que iba a venir is just as common."),
    Card("w-esperar", Topic.Would, "It would be better to wait.", "Sería mejor esperar."),

    // No + the present subjunctive. These same forms come back in the next two topics.
    Card("n-vayas", Topic.Donts, "Don't go there. (vos)", "No vayas ahí.", "Ir becomes vayas. Some people stress the end: no vayás."),
    Card("n-olvides", Topic.Donts, "Don't forget. (vos)", "No te olvides.", "-ar verbs flip to e: olvidar, olvides."),
    Card("n-digas", Topic.Donts, "You don't say! (vos)", "¡No me digas!", "Literally \"don't tell me\". Real surprise, or teasing."),
    Card("n-toques", Topic.Donts, "Don't touch it. (the screen, vos)", "No la toques.", "With no, the pronoun goes in front."),
    Card("n-seas", Topic.Donts, "Don't be mean. (vos)", "No seas malo."),
    Card("n-hagas", Topic.Donts, "Don't do that. (vos)", "No hagas eso.", "-er and -ir verbs flip to a: hacer, hagas."),
    Card("n-comas", Topic.Donts, "Don't eat everything. (vos)", "No te comas todo."),
    Card("n-llegues", Topic.Donts, "Don't be late. (vos)", "No llegues tarde.", "The u keeps the hard g sound."),
    Card("n-tengas", Topic.Donts, "Don't be afraid. (vos)", "No tengas miedo."),
    Card("n-compres", Topic.Donts, "Don't buy it yet. (the phone, vos)", "No lo compres todavía."),

    // One person wants, another person does: que + the forms from "Don't do that".
    Card("qs-vengas", Topic.Wanting, "I want you to come. (vos)", "Quiero que vengas.", "Two people, so que + vengas. Never quiero vos venir."),
    Card("qs-verdad", Topic.Wanting, "I need you to tell me the truth. (vos)", "Necesito que me digas la verdad."),
    Card("qs-vaya", Topic.Wanting, "I hope it goes well for you. (vos)", "Espero que te vaya bien.", "What you say before an exam or an interview."),
    Card("qs-llueva", Topic.Wanting, "I hope it doesn't rain.", "Ojalá no llueva.", "Ojalá: I hope, always with these forms. Espero que no llueva works too."),
    Card("qs-ganemos", Topic.Wanting, "I hope we win.", "Ojalá ganemos.", "Espero que ganemos works too."),
    Card("qs-mejores", Topic.Wanting, "Get well soon. (vos)", "Que te mejores.", "Que + this form on its own is a wish."),
    Card("qs-ayude", Topic.Wanting, "Do you want me to help you? (vos)", "¿Querés que te ayude?"),
    Card("qs-irme", Topic.Wanting, "I want to leave.", "Me quiero ir.", "Quiero irme works too. Same person, so plain verb, no que."),
    Card("qs-espere", Topic.Wanting, "He wants me to wait.", "Quiere que espere."),
    Card("qs-guste", Topic.Wanting, "I'm glad you like it. (vos)", "Me alegra que te guste.", "How you feel about something: que + this form."),

    // Cuando about the future takes the same forms. Cuando about habits doesn't.
    Card("wt-llegue", Topic.WhenThen, "I'll call you when I get there. (vos)", "Te llamo cuando llegue.", "It hasn't happened yet, so llegue, not llego."),
    Card("wt-puedas", Topic.WhenThen, "Let me know when you can. (vos)", "Avisame cuando puedas."),
    Card("wt-plata", Topic.WhenThen, "When I have money, I'm going to travel.", "Cuando tenga plata, voy a viajar.", "Plata: money, the everyday word."),
    Card("wt-hasta", Topic.WhenThen, "Wait until I come back. (vos)", "Esperá hasta que vuelva."),
    Card("wt-antes", Topic.WhenThen, "Let's go before it rains.", "Vamos antes de que llueva."),
    Card("wt-para", Topic.WhenThen, "I'll explain it so that you understand. (vos)", "Te lo explico para que entiendas."),
    Card("wt-mate", Topic.WhenThen, "When I get home, I drink mate. (every day)", "Cuando llego a casa, tomo mate.", "A habit, so the normal present."),
    Card("wt-termine", Topic.WhenThen, "As soon as I finish, I'm leaving.", "Apenas termine, me voy.", "Apenas: as soon as."),
    Card("wt-quieras", Topic.WhenThen, "Come whenever you want. (vos)", "Vení cuando quieras."),
    Card("wt-sepa", Topic.WhenThen, "I'll tell you when I know. (vos)", "Te digo cuando sepa.", "Saber is irregular: sepa."),

    Card("op-razon", Topic.Opinions, "I think you're right. (vos)", "Creo que tenés razón.", "Creo que + the normal present."),
    Card("op-caro", Topic.Opinions, "It seems expensive to me.", "Me parece caro."),
    Card("op-venga", Topic.Opinions, "I don't think he'll come.", "No creo que venga.", "No creo que flips the verb: viene, venga."),
    Card("op-paraMi", Topic.Opinions, "If you ask me, it's a bad idea.", "Para mí, es mala idea.", "Para mí: in my opinion. Es una mala idea is fine too."),
    Card("op-acuerdo", Topic.Opinions, "I don't agree.", "No estoy de acuerdo.", "Estar de acuerdo: to agree."),
    Card("op-facil", Topic.Opinions, "I like it because it's easy.", "Me gusta porque es fácil."),
    Card("op-porEso", Topic.Opinions, "That's why I'm learning Spanish.", "Por eso estoy aprendiendo español."),
    Card("op-aunque", Topic.Opinions, "Although it's expensive, it's worth it.", "Aunque es caro, vale la pena.", "Valer la pena: to be worth it."),
    Card("op-ademas", Topic.Opinions, "It's cheap, and it's also close.", "Es barato y además queda cerca."),
    Card("op-parecio", Topic.Opinions, "What did you think of it? (vos)", "¿Qué te pareció?"),

    // One story in order. By the end you can tell all of it.
    Card("st-paso", Topic.TellStory, "Do you know what happened to me yesterday? (vos)", "¿Sabés qué me pasó ayer?", "How a story starts. Then tell yours."),
    Card("st-primero", Topic.TellStory, "First, I missed the bus.", "Primero, perdí el colectivo.", "Perder: to lose, and to miss a bus."),
    Card("st-despues", Topic.TellStory, "Then it started to rain.", "Después empezó a llover."),
    Card("st-repente", Topic.TellStory, "Suddenly, a car stopped.", "De repente, paró un auto."),
    Card("st-vecino", Topic.TellStory, "It was my neighbor, who was going downtown.", "Era mi vecino, que iba al centro."),
    Card("st-dije", Topic.TellStory, "I told him I was in a hurry.", "Le dije que estaba apurado.", "Reporting what you said: the verb moves back, estaba."),
    Card("st-dijo", Topic.TellStory, "He told me he could take me.", "Me dijo que me podía llevar."),
    Card("st-entonces", Topic.TellStory, "So we went down another street.", "Entonces fuimos por otra calle.", "Entonces: so, then. Así que works too."),
    Card("st-final", Topic.TellStory, "In the end, I got there on time.", "Al final, llegué a tiempo."),
    Card("st-creer", Topic.TellStory, "Can you believe it? (vos)", "¿Podés creer?", "How a story ends. ¿Lo podés creer? works too."),
)

/** Harder clips, held back until the later stages. */
internal val laterClips: List<Card> = listOf(
    Card("l-drama", Topic.Listen, "No te hagas drama.", "Don't worry about it.", "Hacerse drama: to make a big deal of something."),
    Card("l-queOnda", Topic.Listen, "¿Qué onda con Juan?", "What's the deal with Juan?", "¿Qué onda?: what's up?, what's going on?"),
    Card("l-plantado", Topic.Listen, "Me dejó plantado.", "He stood me up.", "Dejar plantado: to leave someone waiting."),
    Card("l-bancame", Topic.Listen, "Bancame un minuto.", "Hold on a minute.", "Bancar: here, to wait for someone."),
    Card("l-ojo", Topic.Listen, "¡Ojo con el escalón!", "Watch the step!", "Ojo: careful. Literally \"eye\"."),
    Card("l-barbaro", Topic.Listen, "Me vino bárbaro.", "It was just what I needed.", "Bárbaro: great. Venir bien: to suit you."),
    Card("l-alToque", Topic.Listen, "Te contesto al toque.", "I'll answer you right away.", "Al toque: right away."),
    Card("l-manos", Topic.Listen, "Estoy hasta las manos.", "I'm swamped.", "Hasta las manos: up to your neck in work."),
    Card("l-tarde", Topic.Listen, "Uy, se me hizo tarde.", "Oh no, I'm running late.", "Se me hizo tarde: the time got away from me."),
    Card("l-cosa", Topic.Listen, "Me da cosa pedirle.", "I feel awkward asking him.", "Me da cosa: it makes me uneasy."),
    Card("l-yaFue", Topic.Listen, "Ya fue, vamos igual.", "Forget it, let's go anyway.", "Ya fue: never mind. Igual: anyway."),
    Card("l-cualquiera", Topic.Listen, "Dijo cualquiera.", "He was talking nonsense.", "Cualquiera: nonsense, something way off."),
    Card("l-noDoy", Topic.Listen, "No doy más.", "I'm exhausted.", "Literally \"I can't give any more\"."),
    Card("l-tipo", Topic.Listen, "Nos vemos tipo ocho.", "See you around eight.", "Tipo: around, like."),
    Card("l-segunda", Topic.Listen, "¿Me hacés la segunda?", "Will you back me up?", "Hacer la segunda: to go along with someone's plan."),
    Card("l-pilas", Topic.Listen, "Dale, ponete las pilas.", "Come on, get your act together.", "Literally \"put your batteries in\"."),
)
