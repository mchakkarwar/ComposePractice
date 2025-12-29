import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

fun fetchTitlesForAuthors(apiUrl: String): List<String> {
    val url = URL(apiUrl)
    val conn = url.openConnection() as HttpsURLConnection
    conn.requestMethod = "GET"
    conn.connect()

    val response = conn.inputStream.bufferedReader().readText()
    val json = JSONObject(response)
    val dataArray = json.getJSONArray("data")

    val authorTitles = mutableListOf<String>()
    for (i in 0 until dataArray.length()) {
        val item = dataArray.getJSONObject(i)
        val author = item.getString("author")
        val title = item.getString("title")
        authorTitles.add(title)
    }
    conn.disconnect()
    return authorTitles
}

fun main(args: Array<String>) {
    val apiUrl = "https://jsonmock.hackerrank.com/api/articles?author=epaga&page=1"
    val result = fetchTitlesForAuthors(apiUrl)
}

