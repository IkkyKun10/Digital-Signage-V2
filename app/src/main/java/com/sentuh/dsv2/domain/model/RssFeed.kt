package com.sentuh.dsv2.domain.model

/**
 * @author riezky maisyar
 */

data class RssFeed(
    val title: String? = null,
    val link: String? = null,
    val description: String? = null,
    val atomLinkHref: String? = null, // optional channel-level atom:link href
    val items: List<RssItem> = emptyList()
)

data class RssItem(
    val title: String? = null,
    val link: String? = null,
    val description: String? = null,         // raw CDATA HTML (contains <img .../>)
    val pubDate: String? = null,
    val enclosureUrl: String? = null,        // from <enclosure url="..."/>
    val guid: String? = null,                // from <guid>...</guid>
    val imageFromDescription: String? = null // extracted src from CDATA <img />
)