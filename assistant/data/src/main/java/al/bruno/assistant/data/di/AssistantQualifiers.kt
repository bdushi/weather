package al.bruno.assistant.data.di

import org.koin.core.annotation.Named

/** What belongs to the assistant, next to the app's own client and settings. */
@Named
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.VALUE_PARAMETER)
annotation class Assistant
