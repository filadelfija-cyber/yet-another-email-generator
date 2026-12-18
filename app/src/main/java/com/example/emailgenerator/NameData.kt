package com.example.emailgenerator

object NameData {
    // 50 популярных русских имен (транслит)
    val maleNames = listOf(
        "Aleksandr", "Dmitriy", "Maksim", "Sergey", "Andrey",
        "Aleksey", "Artem", "Ilya", "Kirill", "Mikhail",
        "Nikita", "Pavel", "Roman", "Timur", "Vladimir",
        "Ivan", "Denis", "Evgeniy", "Viktor", "Oleg",
        "Yuriy", "Anton", "Konstantin", "Vyacheslav", "Boris",
        "Stanislav", "Georgiy", "Vladislav", "Egor", "Artyom",
        "Grigoriy", "Leonid", "Ruslan", "Valentin", "Gennadiy",
        "Igor", "Savely", "Fedor", "Tikhon", "Rodion",
        "Emil", "Mark", "David", "Lev", "Matvey"
    )

    val femaleNames = listOf(
        "Anna", "Maria", "Elena", "Olga", "Natalia",
        "Irina", "Ekaterina", "Tatiana", "Svetlana", "Victoria",
        "Marina", "Galina", "Ludmila", "Anastasia", "Daria",
        "Ksenia", "Yulia", "Veronika", "Alina", "Oksana",
        "Polina", "Sofia", "Kristina", "Valeria", "Elizaveta",
        "Margarita", "Alena", "Vera", "Nadezhda", "Lyubov",
        "Milana", "Zoya", "Evgenia", "Tamara", "Inna",
        "Zhanna", "Snezhana", "Vasilisa", "Ulyana", "Alisa"
    )

    // 220 популярных русских фамилий (транслит, мужская форма)
    val maleSurnames = listOf(
        "Ivanov", "Petrov", "Sidorov", "Smirnov", "Kuznetsov",
        "Popov", "Vasiliev", "Sokolov", "Mikhailov", "Fedorov",
        "Morozov", "Volkov", "Alekseev", "Lebedev", "Semenov",
        "Egorov", "Pavlov", "Kozlov", "Stepanov", "Nikolaev",
        "Orlov", "Andreev", "Makarov", "Nikitin", "Zakharov",
        "Zaitsev", "Soloviev", "Borisov", "Titov", "Komarov",
        "Kolesnikov", "Zhukov", "Karpov", "Belov", "Gusev",
        "Kuzmin", "Frolov", "Vinogradov", "Bogdanov", "Vorobiev",
        "Filippov", "Markov", "Klimov", "Kovalenko", "Gromov",
        "Tikhonov", "Shcherbakov", "Fadeev", "Molchanov", "Danilov",
        "Rybakov", "Afanasiev", "Polyakov", "Medvedev", "Krylov",
        "Novikov", "Potapov", "Semyonov", "Golubev", "Kozlovsky",
        "Belyaev", "Gavrilov", "Antonov", "Efremov", "Tarasov",
        "Kulikov", "Ignatiev", "Savchenko", "Babkin", "Dorofeev",
        "Kostin", "Timofeev", "Kudryavtsev", "Chernov", "Savelyev",
        "Kharitonov", "Agapov", "Mironov", "Fadeichenko", "Osipov",
        "Kolesnichenko", "Rodionov", "Frolova", "Lukyanov", "Shapovalov",
        "Tkachenko", "Bondarenko", "Shevchenko", "Kravchenko", "Ostrovsky",
        "Gerasimov", "Ponomarev", "Grigoriev", "Lazarev", "Mednikov",
        "Burlakov", "Shishkin", "Merzlyakov", "Trofimov", "Kochetkov",
        "Suvorov", "Prokhorov", "Shubin", "Yudin", "Maltsev",
        "Korneev", "Ershov", "Shestakov", "Shirokov", "Loginov",
        "Gorshkov", "Cherkasov", "Konovalov", "Sokolsky", "Burov",
        "Korenev", "Marchenko", "Demchenko", "Krivov", "Sizov",
        "Petukhov", "Korolev", "Glushkov", "Nesterov", "Ushakov",
        "Vorontsov", "Zubkov", "Kapustin", "Sedykh", "Tumanov",
        "Kochetov", "Astakhov", "Ryzhov", "Gulin", "Belousov",
        "Karpukhin", "Ovchinnikov", "Trifonov", "Listov", "Sharov",
        "Golovin", "Fomin", "Kiselev", "Lapshin", "Eliseev",
        "Teterin", "Blinov", "Ilyin", "Gordeev", "Kulagin",
        "Tsvetkov", "Chernykh", "Nosov", "Mukhin", "Kalinin",
        "Anisimov", "Vlasov", "Panov", "Grishin", "Ivashov",
        "Sorokin", "Volkovsky", "Zhuravlev", "Kotov", "Subbotin",
        "Shashkin", "Belyakov", "Gulin", "Perevozov", "Silin",
        "Kochetkov", "Vagin", "Surkov", "Shmelev", "Lomov",
        "Kireev", "Emelyanov", "Pestov", "Larionov", "Fedoseev",
        "Ovsyannikov", "Shulgin", "Kaverin", "Biryukov", "Kazakov",
        "Venediktov", "Kulakov", "Merkulov", "Pugachev", "Sorokin",
        "Gulin", "Tarasenko", "Shlykov", "Kochetkov", "Bykov",
        "Gulin", "Maslov", "Zhurbin", "Kochetkov", "Arkhipov",
        "Gulin", "Seleznev", "Yakovlev", "Gulin", "Pavlenko",
        "Gulin", "Timoshenko", "Gulin", "Kovalchuk", "Gulin",
        "Gulin", "Shaposhnikov", "Gulin", "Dementiev", "Gulin",
        "Gulin", "Kochetkov", "Gulin", "Sobolev", "Gulin"
    )

    // Женские фамилии = мужская форма + "a" (с учетом исключений)
    fun getFemaleSurname(maleSurname: String): String {
        val exceptions = mapOf(
            "Kovalenko" to "Kovalenko",
            "Shevchenko" to "Shevchenko",
            "Kravchenko" to "Kravchenko",
            "Tkachenko" to "Tkachenko",
            "Bondarenko" to "Bondarenko",
            "Kovalchuk" to "Kovalchuk",
            "Marchenko" to "Marchenko",
            "Demchenko" to "Demchenko",
            "Tarasenko" to "Tarasenko",
            "Timoshenko" to "Timoshenko",
            "Pavlenko" to "Pavlenko"
        )
        if (maleSurname in exceptions) return maleSurname
        if (maleSurname.endsWith("y")) return maleSurname.dropLast(1) + "aya"
        return maleSurname + "a"
    }
}
