# MviViewModel finds the previous run of a Latest command by its class, so R8 must not merge them.
-keep,allowshrinking,allowobfuscation class * implements al.bruno.weather.core.viewmodel.Latest
