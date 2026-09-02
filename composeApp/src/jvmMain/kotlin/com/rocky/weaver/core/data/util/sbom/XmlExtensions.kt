package com.rocky.weaver.core.data.util.sbom

import org.w3c.dom.Element

fun Element.firstChildText(tagName: String): String =
    getElementsByTagNameNS("*", tagName).item(0)?.textContent.orEmpty()

fun Element.childElements(tagName: String): List<Element> {
    val nodes = getElementsByTagNameNS("*", tagName)
    return buildList {
        for (i in 0 until nodes.length) {
            val item = nodes.item(i)
            if (item.parentNode == this@childElements && item is Element) add(item)
        }
    }
}
