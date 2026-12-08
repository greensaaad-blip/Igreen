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

    private enum class Kind { NONE, UNIT, TEEN, TENS, HUNDRED, THOUSAND }

    private fun kindOf(w: String) = when {
        w in units && units.getValue(w) < 10 -> Kind.UNIT
        w in units -> Kind.TEEN
        w in tens -> Kind.TENS
        w == "hundred" -> Kind.HUNDRED
        else -> Kind.THOUSAND
    }

    /** Whether word kind [k] can continue a number whose last word was [last] (value so far [current]). */
    private fun continues(last: Kind, k: Kind, current: Int): Boolean = when (k) {
        Kind.UNIT -> last == Kind.NONE || last == Kind.HUNDRED || last == Kind.THOUSAND ||
            (last == Kind.TENS && current % 10 == 0)
        Kind.TEEN, Kind.TENS -> last == Kind.NONE || last == Kind.HUNDRED || last == Kind.THOUSAND
        Kind.HUNDRED -> last == Kind.NONE || last == Kind.UNIT || last == Kind.TEEN || last == Kind.TENS
        Kind.THOUSAND -> last != Kind.THOUSAND
        Kind.NONE -> false
    }

    private fun joinNumbers(words: List<String>): List<String> {
        val out = mutableListOf<String>()
        var i = 0
        while (i < words.size) {
            if (!isNumberWord(words[i])) { out += words[i]; i++; continue }
            var total = 0
            var current = 0
            var last = Kind.NONE
            while (i < words.size) {
                val w = words[i]
                if (w == "and" && (last == Kind.HUNDRED || last == Kind.THOUSAND) &&
                    i + 1 < words.size && isNumberWord(words[i + 1])) { i++; continue }
                if (!isNumberWord(w)) break
                val k = kindOf(w)
                if (!continues(last, k, current)) break
                when (k) {
                    Kind.UNIT, Kind.TEEN -> current += units.getValue(w)
                    Kind.TENS -> current += tens.getValue(w)
                    Kind.HUNDRED -> current = (if (current == 0) 1 else current) * 100
                    Kind.THOUSAND -> { total += (if (current == 0) 1 else current) * 1000; current = 0 }
                    Kind.NONE -> Unit
                }
                last = k
                i++
            }
            var number = (total + current).toString()
            // "point" followed by spoken digits makes a decimal: "zero point four two" is 0.42
            if (i + 1 < words.size && words[i] == "point" && isDigitWord(words[i + 1])) {
                i++
                val digits = StringBuilder()
                while (i < words.size && isDigitWord(words[i])) {
                    digits.append(if (words[i] in units) units.getValue(words[i]) else words[i])
                    i++
                }
                number = "$number.$digits"
            }
            out += number
        }
        return joinLetters(out)
    }

    private fun isDigitWord(w: String) = (w in units && units.getValue(w) < 10) || (w.length == 1 && w[0].isDigit())

    /** "e c" spoken letter by letter becomes "ec". */
    private fun joinLetters(words: List<String>): List<String> {
        val out = mutableListOf<String>()
        var run = StringBuilder()
        fun flush() {
            if (run.isNotEmpty()) out += run.toString()
            run = StringBuilder()
        }
        for (w in words) {
            if (w.length == 1 && w[0] in 'a'..'z') run.append(w) else { flush(); out += w }
        }
        flush()
        return out
    }
}
