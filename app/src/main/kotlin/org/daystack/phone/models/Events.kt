package org.daystack.phone.models

sealed class Events {
    data object RefreshCallLog : Events()
}
