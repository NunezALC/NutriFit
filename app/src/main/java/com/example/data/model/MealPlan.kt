package com.example.data.model

data class MealItem(
    val id: String,
    val weekNumber: Int, // 1 to 4
    val dayNumber: Int,  // 1 to 30
    val title: String,
    val mealType: MealType, // CAFE, ALMOCO, JANTA
    val calories: Int,
    val proteinG: Int,
    val carbG: Int,
    val fatG: Int,
    val prepTimeMin: Int,
    val cookTimeMin: Int,
    val cookingMethod: String, // "Air Fryer 180°C", "Fogão 1 Boca", "Preparo Frio"
    val isWorkLunchbox: Boolean = false,
    val marinadeName: String? = null,
    val marinadeRecipe: String? = null,
    val ingredients: List<String>,
    val instructions: List<String>
)

enum class MealType(val label: String) {
    CAFE("Café da Manhã"),
    ALMOCO("Almoço (Marmita de Trabalho)"),
    JANTA("Jantar / Ceia")
}

data class MarinadeInfo(
    val title: String,
    val meatType: String, // Frango, Carne Bovina, Porco, Peixe
    val ingredients: String,
    val prepInstructions: String,
    val airFryerTemp: String,
    val airFryerTime: String
)

object DefaultData {
    val MARINADES = listOf(
        MarinadeInfo(
            title = "Marinada 1: Ervas & Limão Fresco",
            meatType = "Frango (Peito / Coxa)",
            ingredients = "Suco de 1 limão, 1 colher (sopa) de azeite, 2 dentes de alho picados, 1 colher (chá) de orégano, tomilho e pimenta-do-reino.",
            prepInstructions = "Misture os temperos e marine o peito de frango por pelo menos 30 minutos na geladeira antes de assar.",
            airFryerTemp = "180°C",
            airFryerTime = "18 a 20 minutos (virar na metade do tempo)"
        ),
        MarinadeInfo(
            title = "Marinada 2: Páprica Defumada & Alho",
            meatType = "Frango (Iscas / Cubos)",
            ingredients = "1 colher (sopa) de páprica defumada, 1 colher (chá) de alho em pó, 1 colher (chá) de mostarda, 1 colher de azeite e pitada de pimenta caiena.",
            prepInstructions = "Esfregue o tempero em todos os cubos de frango. Ideal para grelhar rápido ou fazer espetinhos.",
            airFryerTemp = "190°C",
            airFryerTime = "15 a 18 minutos"
        ),
        MarinadeInfo(
            title = "Marinada 3: Iogurte, Curry & Ervas",
            meatType = "Frango (Peito em Bifes)",
            ingredients = "3 colheres (sopa) de iogurte natural desnatado, 1 colher (chá) de curry em pó, suco de meio limão e pitada de sal marinho.",
            prepInstructions = "O iogurte amacia as fibras do frango deixando a carne extremamente suculenta na Air Fryer.",
            airFryerTemp = "180°C",
            airFryerTime = "18 minutos"
        ),
        MarinadeInfo(
            title = "Marinada 4: Alho & Shoyu Fit",
            meatType = "Carne Bovina (Patinho / Alcatra)",
            ingredients = "2 colheres (sopa) de shoyu baixo sódio, 2 dentes de alho amassados, 1 colher (chá) de gengibre ralado e 1 colher de azeite.",
            prepInstructions = "Deixe as tiras de patinho descansando na marinada por 20 min. Ótimo para salteados.",
            airFryerTemp = "200°C",
            airFryerTime = "12 a 15 minutos"
        ),
        MarinadeInfo(
            title = "Marinada 5: Ervas Finas & Vinagre de Maçã",
            meatType = "Carne Bovina (Bifes)",
            ingredients = "1 colher (sopa) de vinagre de maçã, 1 colher de azeite, alecrim fresco, tomilho picado e 1 dente de alho.",
            prepInstructions = "O vinagre de maçã ajuda a amaciar cortes magros de carne bovina.",
            airFryerTemp = "200°C",
            airFryerTime = "12 minutos (ponto médio)"
        ),
        MarinadeInfo(
            title = "Marinada 6: Chimichurri do Chefe",
            meatType = "Carne Bovina (Maminha / Alcatra)",
            ingredients = "1 colher (sopa) de chimichurri seco, 1 colher (sopa) de azeite de oliva, 1 colher (chá) de vinagre tinto e sal moído.",
            prepInstructions = "Hidrate o chimichurri no azeite e vinagre por 10 min antes de passar na carne.",
            airFryerTemp = "190°C",
            airFryerTime = "15 a 18 minutos"
        ),
        MarinadeInfo(
            title = "Marinada Suína: Limão & Páprica Doce",
            meatType = "Lombo de Porco",
            ingredients = "Suco de 1 limão taiti, 2 dentes de alho amassados, 1 colher (chá) de páprica doce e 1 colher de azeite.",
            prepInstructions = "Corte o lombo em bifes médios e marine por 30 min.",
            airFryerTemp = "180°C",
            airFryerTime = "22 a 25 minutos (bem assado)"
        ),
        MarinadeInfo(
            title = "Tempero de Peixe: Cítrico com Alho em Pó",
            meatType = "Filé de Tilápia / Salmão",
            ingredients = "Suco de 1 limão, 1 colher (chá) de alho em pó, pimenta-do-reino e pitada de sal.",
            prepInstructions = "Tempere o peixe 10 min antes do preparo (não marinar por muito tempo para não desmanchar).",
            airFryerTemp = "180°C",
            airFryerTime = "12 a 14 minutos (ou 4 min cada lado na frigideira)"
        )
    )

    fun getInitialGroceryItems(month: Int = 1): List<Triple<String, String, Double>> {
        // Returned triples: Category, Item Name + Quantity, Price (0.0 zerado por padrão)
        return listOf(
            // CORREDOR 1: Hortifruti & Produtos Frescos
            Triple("1. Hortifruti & Produtos Frescos", "Banana Prata (3 kg)", 0.0),
            Triple("1. Hortifruti & Produtos Frescos", "Maçã Fuji (2.5 kg)", 0.0),
            Triple("1. Hortifruti & Produtos Frescos", "Batata Doce Roxa (4 kg)", 0.0),
            Triple("1. Hortifruti & Produtos Frescos", "Mandioca Descascada (3 kg)", 0.0),
            Triple("1. Hortifruti & Produtos Frescos", "Brócolis Ninja Fresco (4 maços)", 0.0),
            Triple("1. Hortifruti & Produtos Frescos", "Cenoura Fresca (2 kg)", 0.0),
            Triple("1. Hortifruti & Produtos Frescos", "Tomate Italiano (3 kg)", 0.0),
            Triple("1. Hortifruti & Produtos Frescos", "Almofada de Alface & Rúcula (4 un)", 0.0),
            Triple("1. Hortifruti & Produtos Frescos", "Limão Taiti (2 kg)", 0.0),
            Triple("1. Hortifruti & Produtos Frescos", "Cebola e Alho (Pacote Família 1.5kg)", 0.0),

            // CORREDOR 2: Mercearia & Grãos
            Triple("2. Mercearia & Grãos", "Arroz Integral (3 kg)", 0.0),
            Triple("2. Mercearia & Grãos", "Feijão Preto / Carioca (2 kg)", 0.0),
            Triple("2. Mercearia & Grãos", "Aveia em Flocos Finos (1 kg)", 0.0),
            Triple("2. Mercearia & Grãos", "Pão Integral 100% Grãos (3 pacotes)", 0.0),
            Triple("2. Mercearia & Grãos", "Goma de Tapioca Hidratada (1 kg)", 0.0),
            Triple("2. Mercearia & Grãos", "Azeite de Oliva Extra Virgem (500ml)", 0.0),
            Triple("2. Mercearia & Grãos", "Shoyu Baixo Sódio & Vinagre de Maçã", 0.0),

            // CORREDOR 3: Carnes & Proteínas
            Triple("3. Carnes & Proteínas", "Peito de Frango sem Osso (8 kg)", 0.0),
            Triple("3. Carnes & Proteínas", "Patinho Moído Magro (4 kg)", 0.0),
            Triple("3. Carnes & Proteínas", "Bifes de Alcatra / Maminha (3 kg)", 0.0),
            Triple("3. Carnes & Proteínas", "Filé de Tilápia Fresco/Descongelado (2.5 kg)", 0.0),
            Triple("3. Carnes & Proteínas", "Lombo Suíno em Bifes (2 kg)", 0.0),
            Triple("3. Carnes & Proteínas", "Ovos Caipiras (4 cartelas de 30 un - 120 ovos)", 0.0),

            // CORREDOR 4: Temperos & Laticínios Magros
            Triple("4. Temperos & Laticínios Magros", "Iogurte Natural Desnatado (12 potes)", 0.0),
            Triple("4. Temperos & Laticínios Magros", "Queijo Cottage Magro (1 kg)", 0.0),
            Triple("4. Temperos & Laticínios Magros", "Kit Ervas, Páprica, Curry & Chimichurri", 0.0),

            // CORREDOR 5: Frios e Congelados
            Triple("5. Frios e Congelados", "Peito de Peru Magro Fatiado (500g)", 0.0),
            Triple("5. Frios e Congelados", "Legumes Variados Congelados p/ Air Fryer (2 kg)", 0.0),
            Triple("5. Frios e Congelados", "Polpa de Açaí Zero Açúcar (1 kg)", 0.0)
        )
    }

    fun generate30DaysMealPlan(): List<MealItem> {
        val list = mutableListOf<MealItem>()
        var day = 1

        for (week in 1..4) {
            for (dayInWeek in 1..7) {
                if (day > 30) break

                // Café da manhã alternado
                val cafe = when (day % 3) {
                    1 -> MealItem(
                        id = "m_${day}_c",
                        weekNumber = week,
                        dayNumber = day,
                        title = "Ovomaltine Fit com Aveia & Banana",
                        mealType = MealType.CAFE,
                        calories = 480,
                        proteinG = 35,
                        carbG = 62,
                        fatG = 12,
                        prepTimeMin = 5,
                        cookTimeMin = 5,
                        cookingMethod = "Fogão 1 Boca (Ovos/Panqueca)",
                        ingredients = listOf("3 ovos inteiros", "40g de aveia em flocos", "1 banana prata amassada", "1 colher (chá) de cacau 100%"),
                        instructions = listOf("Misture os ovos, aveia e cacau em uma tigela.", "Despeje na frigideira untada em fogo baixo por 3 minutos de cada lado.", "Sirva com a banana fatiada por cima.")
                    )
                    2 -> MealItem(
                        id = "m_${day}_c",
                        weekNumber = week,
                        dayNumber = day,
                        title = "Tapioca Recheada com Queijo Cottage & Frango Desfiado",
                        mealType = MealType.CAFE,
                        calories = 460,
                        proteinG = 38,
                        carbG = 55,
                        fatG = 10,
                        prepTimeMin = 5,
                        cookTimeMin = 4,
                        cookingMethod = "Fogão 1 Boca",
                        ingredients = listOf("60g de goma de tapioca", "100g de frango desfiado temperado", "2 colheres (sopa) de queijo cottage"),
                        instructions = listOf("Peneire a goma de tapioca na frigideira aquecida.", "Quando firmar, adicione o frango e o cottage.", "Dobre ao meio e deixe aquecer por 1 minuto.")
                    )
                    else -> MealItem(
                        id = "m_${day}_c",
                        weekNumber = week,
                        dayNumber = day,
                        title = "Pão Integral com Ovos Mexidos & Iogurte com Maçã",
                        mealType = MealType.CAFE,
                        calories = 490,
                        proteinG = 36,
                        carbG = 58,
                        fatG = 13,
                        prepTimeMin = 5,
                        cookTimeMin = 5,
                        cookingMethod = "Fogão 1 Boca",
                        ingredients = listOf("2 fatias de pão 100% integral", "3 ovos mexidos no azeite", "1 pote de iogurte natural desnatado", "1 maçã picada"),
                        instructions = listOf("Prepare os ovos mexidos na frigideira com gota de azeite e sal.", "Toste as fatias de pão.", "Misture a maçã no iogurte para acompanhar.")
                    )
                }

                // Almoço (Marmita de trabalho na Air Fryer / Fogão)
                val almoco = when (day % 6) {
                    1 -> MealItem(
                        id = "m_${day}_a",
                        weekNumber = week,
                        dayNumber = day,
                        title = "Marmita: Frango na Marinada de Ervas & Batata Doce Assada",
                        mealType = MealType.ALMOCO,
                        calories = 720,
                        proteinG = 58,
                        carbG = 75,
                        fatG = 18,
                        prepTimeMin = 10,
                        cookTimeMin = 20,
                        cookingMethod = "Air Fryer 180°C",
                        isWorkLunchbox = true,
                        marinadeName = "Marinada 1: Ervas & Limão Fresco",
                        marinadeRecipe = "Suco de 1 limão, 1 colher (sopa) azeite, alho picado, orégano, tomilho e pimenta.",
                        ingredients = listOf("220g de peito de frango marinada de ervas", "200g de batata doce em rodelas", "100g de brócolis ninja", "1 colher de azeite"),
                        instructions = listOf("Coloque as rodelas de batata doce e o peito de frango na cesta da Air Fryer.", "Programe a 180°C por 20 minutos (virar na metade).", "Nos últimos 5 minutos adicione o brócolis para assar junto.", "Monte na sua marmita de trabalho. Excelente aquecido no micro-ondas!")
                    )
                    2 -> MealItem(
                        id = "m_${day}_a",
                        weekNumber = week,
                        dayNumber = day,
                        title = "Marmita: Patinho Salteado em Shoyu Fit com Arroz Integral & Feijão",
                        mealType = MealType.ALMOCO,
                        calories = 750,
                        proteinG = 62,
                        carbG = 78,
                        fatG = 19,
                        prepTimeMin = 10,
                        cookTimeMin = 15,
                        cookingMethod = "Air Fryer 200°C ou Frigideira",
                        isWorkLunchbox = true,
                        marinadeName = "Marinada 4: Alho & Shoyu Fit",
                        marinadeRecipe = "Shoyu baixo sódio, alho, gengibre ralado e gota de azeite.",
                        ingredients = listOf("200g de patinho moído/tiras na marinada de shoyu", "150g de arroz integral cozido", "100g de feijão preto", "Salada de tomate e alface"),
                        instructions = listOf("Salteie as tiras de patinho na Air Fryer a 200°C por 12-15 min.", "Monte a marmita dividindo: proteína, arroz integral e feijão.", "Leve a salada em recipiente separado.")
                    )
                    3 -> MealItem(
                        id = "m_${day}_a",
                        weekNumber = week,
                        dayNumber = day,
                        title = "Marmita: Frango Páprica Defumada com Mandioca Dourada",
                        mealType = MealType.ALMOCO,
                        calories = 730,
                        proteinG = 56,
                        carbG = 72,
                        fatG = 18,
                        prepTimeMin = 10,
                        cookTimeMin = 18,
                        cookingMethod = "Air Fryer 190°C",
                        isWorkLunchbox = true,
                        marinadeName = "Marinada 2: Páprica Defumada & Alho",
                        marinadeRecipe = "Páprica defumada, alho em pó, mostarda, azeite e pimenta caiena.",
                        ingredients = listOf("220g de cubos de frango com páprica", "180g de mandioca cozida e cortada", "Cenoura ralada e tomate"),
                        instructions = listOf("Coloque os cubos de frango e a mandioca na Air Fryer a 190°C por 18 minutos.", "A mandioca ficará crocante por fora e macia por dentro.", "Armazene na marmita hermética para o trabalho.")
                    )
                    4 -> MealItem(
                        id = "m_${day}_a",
                        weekNumber = week,
                        dayNumber = day,
                        title = "Marmita: Bife de Alcatra no Chimichurri & Batata Rústica",
                        mealType = MealType.ALMOCO,
                        calories = 760,
                        proteinG = 60,
                        carbG = 70,
                        fatG = 21,
                        prepTimeMin = 10,
                        cookTimeMin = 15,
                        cookingMethod = "Air Fryer 190°C",
                        isWorkLunchbox = true,
                        marinadeName = "Marinada 6: Chimichurri do Chefe",
                        marinadeRecipe = "Chimichurri seco, azeite de oliva, vinagre tinto e sal grosso.",
                        ingredients = listOf("200g de alcatra no chimichurri", "200g de batata em gomos com ervas", "100g de legumes cozidos"),
                        instructions = listOf("Asse a batata e a alcatra juntas na Air Fryer a 190°C por 15 minutos.", "Acomode na marmita de almoço. Cheiro incrível ao esquentar no trabalho!")
                    )
                    5 -> MealItem(
                        id = "m_${day}_a",
                        weekNumber = week,
                        dayNumber = day,
                        title = "Marmita: Tilápia Cítrica Grelhada com Purê de Batata Doce",
                        mealType = MealType.ALMOCO,
                        calories = 680,
                        proteinG = 54,
                        carbG = 68,
                        fatG = 16,
                        prepTimeMin = 10,
                        cookTimeMin = 14,
                        cookingMethod = "Air Fryer 180°C (ou Fogão 1 Boca)",
                        isWorkLunchbox = true,
                        marinadeName = "Tempero Cítrico com Alho em Pó",
                        marinadeRecipe = "Limão, alho em pó, pimenta-do-reino e pitada de sal marinho.",
                        ingredients = listOf("220g de filé de tilápia temperado", "200g de purê de batata doce", "Brócolis e cenoura no vapor"),
                        instructions = listOf("Grelhe a tilápia na Air Fryer a 180°C por 12-14 minutos com papel vegetal.", "Acompanhe com o purê e os legumes na marmita.")
                    )
                    else -> MealItem(
                        id = "m_${day}_a",
                        weekNumber = week,
                        dayNumber = day,
                        title = "Marmita: Lombo Suíno ao Limão & Páprica com Arroz & Feijão",
                        mealType = MealType.ALMOCO,
                        calories = 740,
                        proteinG = 59,
                        carbG = 74,
                        fatG = 20,
                        prepTimeMin = 10,
                        cookTimeMin = 22,
                        cookingMethod = "Air Fryer 180°C",
                        isWorkLunchbox = true,
                        marinadeName = "Marinada Suína: Limão & Páprica Doce",
                        marinadeRecipe = "Limão taiti, alho amassado, páprica doce e azeite.",
                        ingredients = listOf("200g de lombo suíno em bifes", "150g de arroz integral", "100g de feijão carioca", "Couve refogada"),
                        instructions = listOf("Asse os bifes de lombo na Air Fryer a 180°C por 22-25 min (virando no meio).", "Acomode o lombo com o arroz, feijão e couve na marmita.")
                    )
                }

                // Janta / Ceia
                val janta = when (day % 3) {
                    1 -> MealItem(
                        id = "m_${day}_j",
                        weekNumber = week,
                        dayNumber = day,
                        title = "Omeletão de Frango Iogurte-Curry & Legumes na Air Fryer",
                        mealType = MealType.JANTA,
                        calories = 580,
                        proteinG = 52,
                        carbG = 38,
                        fatG = 18,
                        prepTimeMin = 8,
                        cookTimeMin = 12,
                        cookingMethod = "Air Fryer / Fogão 1 Boca",
                        marinadeName = "Marinada 3: Iogurte, Curry & Ervas",
                        ingredients = listOf("180g de peito de frango em tiras (marinada de iogurte)", "3 ovos inteiros", "100g de legumes congelados", "Salada verde à vontade"),
                        instructions = listOf("Grelhe o frango na Air Fryer a 180°C por 12 min.", "Prepare os ovos mexidos/omelete no fogão com os legumes.", "Sirva tudo com salada verde fresca e azeite.")
                    )
                    2 -> MealItem(
                        id = "m_${day}_j",
                        weekNumber = week,
                        dayNumber = day,
                        title = "Escondidinho Fit de Patinho com Mandioca em Proteína",
                        mealType = MealType.JANTA,
                        calories = 610,
                        proteinG = 55,
                        carbG = 42,
                        fatG = 19,
                        prepTimeMin = 10,
                        cookTimeMin = 15,
                        cookingMethod = "Air Fryer 180°C",
                        ingredients = listOf("180g de patinho moído temperado", "150g de mandioca amassada com cottage", "1 colher de queijo cottage"),
                        instructions = listOf("Em um recipiente refratário pequeno, coloque o patinho moído cozido.", "Cubra com a mandioca misturada ao queijo cottage.", "Leve à Air Fryer a 180°C por 10 minutos para gratinar.")
                    )
                    else -> MealItem(
                        id = "m_${day}_j",
                        weekNumber = week,
                        dayNumber = day,
                        title = "Salada Proteica de Tilápia com Tapioca e Ovos",
                        mealType = MealType.JANTA,
                        calories = 560,
                        proteinG = 50,
                        carbG = 40,
                        fatG = 17,
                        prepTimeMin = 8,
                        cookTimeMin = 10,
                        cookingMethod = "Air Fryer / Fogão 1 Boca",
                        ingredients = listOf("180g de filé de tilápia assado", "2 ovos cozidos", "1 tapioca pequena (40g goma)", "Mix de folhas e tomate"),
                        instructions = listOf("Asse o peixe na Air Fryer por 10 min.", "Monte a salada com o peixe desfiado e os ovos fatiados.", "Acompanhe com a tapioca quentinha.")
                    )
                }

                list.add(cafe)
                list.add(almoco)
                list.add(janta)

                day++
            }
        }

        return list
    }
}
