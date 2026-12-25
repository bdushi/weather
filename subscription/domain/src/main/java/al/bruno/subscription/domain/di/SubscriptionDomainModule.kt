package al.bruno.subscription.domain.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module

@Module
@ComponentScan("al.bruno.subscription.domain")
@Configuration
class SubscriptionDomainModule
