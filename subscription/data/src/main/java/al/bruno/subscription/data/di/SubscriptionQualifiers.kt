package al.bruno.subscription.data.di

import org.koin.core.annotation.Named

/** What belongs to the subscription, next to the app's other clients. */
@Named
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.VALUE_PARAMETER)
annotation class SubscriptionServer
