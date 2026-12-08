package app.igreen.core.match

object Normalizer {
    private val contractions = mapOf(
        "i'm" to "i am", "you're" to "you are", "we're" to "we are", "they're" to "they are",
        "it's" to "it is", "that's" to "that is", "what's" to "what is", "there's" to "there is",
        "let's" to "let us", "i'll" to "i will", "we'll" to "we will", "you'll" to "you will",
        "i'd" to "i would", "we'd" to "we would", "you'd" to "you would", "i've" to "i have",
        "we've" to "we have", "can't" to "can not", "cannot" to "can not", "won't" to "will not",
        "don't" to "do not", "doesn't" to "does not", "didn't" to "did not", "isn't" to "is not",
        "aren't" to "are not", "wasn't" to "was not", "weren't" to "were not", "haven't" to "have not",
        "hasn't" to "has not", "wouldn't" to "would not", "couldn't" to "could not", "shouldn't" to "should not",
    )

    private val units = listOf(
        "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
        "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen",
    ).withIndex().associate { it.value to it.index }
    private val tens = mapOf(
        "twenty" to 20, "thirty" to 30, "forty" to 40, "fifty" to 50,
        "sixty" to 60, "seventy" to 70, "eighty" to 80, "ninety" to 90,
    )

    fun normalize(text: String): List<String> {
        var s = text.lowercase().replace('’', '\'').replace("%", " percent ").replace('-', ' ')
        s = s.replace(Regex("(\\d),(\\d{3})"), "$1$2")
        val words = s.split(Regex("\\s+")).filter { it.isNotBlank() }.flatMap { w ->
            val clean = w.trim { !it.isLetterOrDigit() && it != '\'' }
            (contractions[clean] ?: clean).split(' ')
        }.map { it.replace(Regex("[^a-z0-9.]"), "").trimEnd('.') }.filter { it.isNotEmpty() }
        return joinNumbers(words)
    }

    private fun isNumberWord(w: String) = w in units || w in tens || w == "hundred" || w == "thousand"

    private fun joinNumbers(words: List<String>): List<String> {
        val out = mutableListOf<String>()
        var i = 0
        while (i < words.size) {
            if (!isNumberWord(words[i])) { out += words[i]; i++; continue }
            var total = 0
            var current = 0
            while (i < words.size) {
                val w = words[i]
                when {
                    w in units -> current += units.getValue(w)
                    w in tens -> current += tens.getValue(w)
                    w == "hundred" -> current = (if (current == 0) 1 else current) * 100
                    w == "thousand" -> { total += (if (current == 0) 1 else current) * 1000; current = 0 }
                    w == "and" && i + 1 < words.size && isNumberWord(words[i + 1]) -> Unit
                    else -> break
                }
                i++
            }
            out += (total + current).toString()
        }
        return out
    }
}
