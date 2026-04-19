package com.kumarnishith.aistudyassistantapp

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle

fun parseMarkdownToAnnotatedString(text: String): AnnotatedString {
    return buildAnnotatedString {
        var currentIndex = 0
        while (currentIndex < text.length) {
            val boldIndex = text.indexOf("**", currentIndex)
            val italicIndex = text.indexOf("*", currentIndex)
            
            // Check if bold is the closest tag
            if (boldIndex != -1 && (italicIndex == -1 || boldIndex <= italicIndex)) {
                // Append text before bold
                append(text.substring(currentIndex, boldIndex))
                val endBoldIndex = text.indexOf("**", boldIndex + 2)
                
                if (endBoldIndex != -1) {
                    val boldText = text.substring(boldIndex + 2, endBoldIndex)
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    append(boldText)
                    pop()
                    currentIndex = endBoldIndex + 2
                } else {
                    // Malformed bold tag, just append the rest
                    append(text.substring(boldIndex))
                    break
                }
            } else if (italicIndex != -1) {
                // Check if it's actually bold we caught with italic index
                if (text.length > italicIndex + 1 && text[italicIndex + 1] == '*') {
                    currentIndex = italicIndex // Let the next loop handle bold
                    continue
                }
                
                // Append text before italic
                append(text.substring(currentIndex, italicIndex))
                val endItalicIndex = text.indexOf("*", italicIndex + 1)
                
                if (endItalicIndex != -1 && (text.length <= endItalicIndex + 1 || text[endItalicIndex + 1] != '*')) {
                    val italicText = text.substring(italicIndex + 1, endItalicIndex)
                    pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                    append(italicText)
                    pop()
                    currentIndex = endItalicIndex + 1
                } else {
                    // Malformed italic tag
                    append(text.substring(italicIndex))
                    break
                }
            } else {
                // No more tags, append the rest
                append(text.substring(currentIndex))
                break
            }
        }
    }
}
