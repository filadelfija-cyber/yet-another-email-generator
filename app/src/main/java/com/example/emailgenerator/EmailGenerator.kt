package com.example.emailgenerator

import kotlin.random.Random

class EmailGenerator {
    private val random = Random(System.currentTimeMillis())
    private val domains = listOf("gmail.com", "googlemail.com", "yandex.ru")

    // 25 шаблонов генерации
    private val templates: List<(String, String, String) -> String> = listOf(
        // 1. имя.фамилия
        { name, surname, _ -> "$name.$surname" },
        // 2. имя_фамилия
        { name, surname, _ -> "${name}_$surname" },
        // 3. первая буква имени + фамилия
        { name, surname, _ -> "${name.first()}$surname" },
        // 4. имя + первая буква фамилии
        { name, surname, _ -> "$name${surname.first()}" },
        // 5. имя + год рождения (1950-2005)
        { name, surname, _ -> "$name$surname${random.nextInt(1950, 2006)}" },
        // 6. первая буква имени + фамилия + год
        { name, surname, _ -> "${name.first()}$surname${random.nextInt(1950, 2006)}" },
        // 7. имя + номер (1-999)
        { name, surname, _ -> "$name$surname${random.nextInt(1, 1000)}" },
        // 8. имя.первая буква фамилии + год
        { name, surname, _ -> "$name.${surname.first()}${random.nextInt(1950, 2006)}" },
        // 9. фамилия.имя
        { name, surname, _ -> "$surname.$name" },
        // 10. фамилия + инициал имени
        { name, surname, _ -> "$surname${name.first()}" },
        // 11. имя + день рождения (01-31)
        { name, surname, _ -> "$name$surname${random.nextInt(1, 32).toString().padStart(2, '0')}" },
        // 12. имя + месяц + год (последние 2 цифры)
        { name, surname, _ -> "$name$surname${random.nextInt(1, 13).toString().padStart(2, '0')}${random.nextInt(50, 100)}" },
        // 13. имя.фамилия + две цифры
        { name, surname, _ -> "$name.$surname${random.nextInt(10, 100)}" },
        // 14. имя-фамилия
        { name, surname, _ -> "$name-$surname" },
        // 15. имя + год + фамилия
        { name, surname, _ -> "$name${random.nextInt(1950, 2006)}$surname" },
        // 16. имя + номер телефона (сокращенный)
        { name, surname, _ -> "$name$surname${random.nextInt(100, 1000)}${random.nextInt(100, 1000)}" },
        // 17. имя + точка + номер
        { name, surname, _ -> "$name.${random.nextInt(1, 10000)}" },
        // 18. фамилия + имя (без разделителя)
        { name, surname, _ -> "$surname$name" },
        // 19. имя + подчеркивание + год
        { name, surname, _ -> "${name}_${random.nextInt(1950, 2006)}" },
        // 20. инициал + подчеркивание + фамилия
        { name, surname, _ -> "${name.first()}_$surname" },
        // 21. имя + фамилия + дата (день+месяц)
        { name, surname, _ -> "$name$surname${random.nextInt(1, 32).toString().padStart(2, '0')}${random.nextInt(1, 13).toString().padStart(2, '0')}" },
        // 22. имя + номер + фамилия
        { name, surname, _ -> "$name${random.nextInt(1, 100)}$surname" },
        // 23. имя + год (4 цифры) + фамилия
        { name, surname, _ -> "$name${random.nextInt(1950, 2006)}$surname" },
        // 24. имя + точка + фамилия + год (2 цифры)
        { name, surname, _ -> "$name.$surname${random.nextInt(50, 100)}" },
        // 25. имя + фамилия + случайное слово
        { name, surname, _ -> "$name$surname${listOf("mail", "email", "box", "post", "inbox").random(random)}" }
    )

    fun generate(count: Int = 500, excludeEmails: Set<String> = emptySet()): List<String> {
        val emails = mutableSetOf<String>()
        val allNames = NameData.maleNames + NameData.femaleNames
        
        while (emails.size < count) {
            val isMale = random.nextBoolean()
            val name = if (isMale) NameData.maleNames.random(random) 
                       else NameData.femaleNames.random(random)
            val maleSurname = NameData.maleSurnames.random(random)
            val surname = if (isMale) maleSurname 
                         else NameData.getFemaleSurname(maleSurname)
            val domain = domains.random(random)
            
            val template = templates.random(random)
            val localPart = template(name, surname, "")
            
            // Очистка от недопустимых символов и приведение к нижнему регистру
            val cleanLocal = localPart
                .replace(Regex("[^a-zA-Z0-9._-]"), "")
                .lowercase()
            
            if (cleanLocal.isNotEmpty() && cleanLocal.length >= 3) {
                val email = "$cleanLocal@$domain"
                // Проверяем, не отправлялось ли уже письмо на этот адрес
                if (email !in excludeEmails) {
                    emails.add(email)
                }
            }
        }
        return emails.toList()
    }
}
