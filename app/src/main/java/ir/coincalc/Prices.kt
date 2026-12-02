package ir.coincalc

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Downloads tgju.org and extracts the 18k gold gram price (in Rial). */
object Prices {

    private const val HOME = "https://www.tgju.org/"

    private fun download(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000
        c.readTimeout = 20000
        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36")
        c.setRequestProperty("Accept-Language", "fa,en;q=0.8")
        return c.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    /** HTML -> "|cell|cell|" text with ASCII digits and Persian letters. */
    private fun flatten(html: String): String {
        val t = html
            .replace(Regex("(?is)<(script|style)[^>]*>.*?</\\1>"), " ")
            .replace(Regex("<[^>]+>"), "|")
            .replace("&nbsp;", " ")
            .replace('ي', 'ی').replace('ك', 'ک')
        val fa = "۰۱۲۳۴۵۶۷۸۹"
        val sb = StringBuilder()
        for (ch in t) { val i = fa.indexOf(ch); sb.append(if (i >= 0) ('0' + i) else ch) }
        return sb.toString().replace(Regex("\\s+"), " ").replace(Regex("( ?\\|)+ ?"), "|")
    }

    fun fetch(): JSONObject {
        val home = flatten(download(HOME))
        val m = Regex("طلای? ?18( عیار)?\\|([0-9,]{8,})\\|").find(home)
            ?: throw Exception("قیمت طلای ۱۸ عیار در صفحه پیدا نشد")
        return JSONObject().put("gold18", m.groupValues[2].replace(",", "").toLong())
    }
}
