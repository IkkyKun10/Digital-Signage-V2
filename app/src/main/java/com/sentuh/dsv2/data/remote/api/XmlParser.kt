package com.sentuh.dsv2.data.remote.api

import android.content.Context
import android.util.Log
import com.ketch.Ketch
import com.ketch.NotificationConfig
import com.ketch.Status
import com.sentuh.dsv2.R
import com.sentuh.dsv2.data.utils.FileUtils
import com.sentuh.dsv2.domain.model.RssFeed
import com.sentuh.dsv2.domain.model.RssItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.InputStream
import java.io.InputStreamReader
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

/**
 * @author riezky maisyar
 */

@Singleton
class XmlParser @Inject constructor(
    @ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient,
    private val ketch: Ketch
) {

    suspend fun fetchAndParseRss(url: String): RssFeed? = withContext(Dispatchers.IO) {
        val req = Request.Builder().url(url).get().build()
        okHttpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                Log.e("XmlParser", "fetchAndParseRss: HTTP ${resp.code}")
                resp.body?.close()
                throw Exception("HTTP ${resp.code}: ${resp.message}")
            }

            val respBody = resp.peekBody(Long.MAX_VALUE)
            Log.d("XmlParser", "fetchAndParseRss: ${respBody.string()}")

            val stream = resp.body?.byteStream() ?: throw Exception("Empty response body")
            parseRssFromStream(stream)
        }
    }

    private fun safeNextText(parser: XmlPullParser): String? {
        return try {
            val txt = parser.nextText()
            txt?.takeIf { it.isNotBlank() }?.trim()
        } catch (e: Exception) {
            // fallback: try to read text from following TEXT event
            try {
                var eType = parser.eventType
                if (eType == XmlPullParser.START_TAG) {
                    eType = parser.next()
                }
                if (eType == XmlPullParser.TEXT) {
                    val t = parser.text
                    parser.nextTag() // move to end tag
                    t?.trim()
                } else null
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun parseRssFromStream(input: InputStream): RssFeed {
        val factory = XmlPullParserFactory.newInstance()
        factory.isNamespaceAware = true
        val parser = factory.newPullParser()
        parser.setInput(InputStreamReader(input, Charsets.UTF_8))

        var event = parser.eventType
        var currentTag: String? = null

        var channelTitle: String? = null
        var channelLink: String? = null
        var channelDescription: String? = null
        var channelAtomLinkHref: String? = null

        val items = mutableListOf<RssItem>()
        var insideItem = false

        // temp holders for item
        var tTitle: String? = null
        var tLink: String? = null
        var tDescription: String? = null
        var tPubDate: String? = null
        var tEnclosure: String? = null
        var tGuid: String? = null

        // regex to extract src attr from <img ... src="...">
        val imgSrcRegex = Pattern.compile("""src\s*=\s*["']([^"']+)["']""", Pattern.CASE_INSENSITIVE)

        fun resetTempItem() {
            tTitle = null
            tLink = null
            tDescription = null
            tPubDate = null
            tEnclosure = null
            tGuid = null
        }

        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    currentTag = parser.name?.lowercase()

                    // Channel-level atom:link handling - atom:link is a link tag in atom namespace
                    if (!insideItem && currentTag == "link") {
                        // try attribute "href" (could be in no-namespace or atom ns)
                        val hrefAttr = parser.getAttributeValue(null, "href")
                            ?: parser.getAttributeValue("http://www.w3.org/2005/Atom", "href")
                        if (hrefAttr != null) {
                            // this may be channel-level atom:link; store if channelAtomLinkHref not set
                            if (channelAtomLinkHref == null) channelAtomLinkHref = hrefAttr
                        }
                    }

                    if (currentTag == "item") {
                        insideItem = true
                        resetTempItem()
                    }

                    if (insideItem) {
                        when (currentTag) {
                            "enclosure" -> {
                                // enclosure often empty element with url attribute
                                val urlAttr = parser.getAttributeValue(null, "url")
                                if (urlAttr != null) tEnclosure = urlAttr
                            }

                            "title" -> {
                                // nextText() reads text or CDATA and advances parser to END_TAG
                                tTitle = safeNextText(parser)
                            }

                            "link" -> tLink = safeNextText(parser)
                            "pubdate" -> tPubDate = safeNextText(parser)
                            "description" -> tDescription = safeNextText(parser)
                            "guid" -> tGuid = safeNextText(parser)
                            // add other item-level tags here if needed
                        }
                    } else {
                        // channel-level tags
                        when (currentTag) {
                            "title" -> if (channelTitle == null) channelTitle = safeNextText(parser)
                            "link" -> if (channelLink == null) channelLink = safeNextText(parser)
                            "description" -> if (channelDescription == null) channelDescription = safeNextText(parser)
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    val name = parser.name?.lowercase()
                    if (name == "item") {
                        // extract image src from description CDATA
                        var imageFromDesc: String? = null
                        tDescription?.let { desc ->
                            val m = imgSrcRegex.matcher(desc)
                            if (m.find()) imageFromDesc = m.group(1)
                        }

                        items.add(
                            RssItem(
                                title = tTitle,
                                link = tLink,
                                description = tDescription,
                                pubDate = tPubDate,
                                enclosureUrl = tEnclosure,
                                guid = tGuid,
                                imageFromDescription = imageFromDesc
                            )
                        )
                        insideItem = false
                        resetTempItem()
                    }
                    currentTag = null
                }

                // We generally use nextText() at START_TAG so we can ignore TEXT events here.
            }
            event = parser.next()
        }

        return RssFeed(
            title = channelTitle,
            link = channelLink,
            description = channelDescription,
            atomLinkHref = channelAtomLinkHref,
            items = items
        )
    }

    suspend fun downloadRssFile(
        url: String,
        fileName: String,
        isCampaign: Boolean = false
    ) : Int = suspendCancellableCoroutine { continuation ->
        val filePath = if (isCampaign) {
            File(FileUtils.dirResourceCampaign, fileName)
        } else {
            File(FileUtils.dirResource, fileName)
        }

        if (filePath.exists()) {
            filePath.delete()
        }

        val id = ketch.download(
            url = url,
            path = filePath.parentFile?.absolutePath ?: filePath.absolutePath,
            fileName = fileName
        )

        continuation.resumeWith(Result.success(id))

        continuation.invokeOnCancellation {
            ketch.cancel(id)
        }
    }
}