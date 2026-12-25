package al.bruno.subscription.data.store

/** A release can't be tricked into selling for no money. */
internal fun testStore(): StoreDataSource = ClosedStore
