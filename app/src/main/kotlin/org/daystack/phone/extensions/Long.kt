package org.daystack.phone.extensions

import org.daystack.commons.extensions.toDayCode

fun Long.getDayCode(): String {
    return toDayCode("yyyy-MM-dd") // format helps with sorting in call log
}
