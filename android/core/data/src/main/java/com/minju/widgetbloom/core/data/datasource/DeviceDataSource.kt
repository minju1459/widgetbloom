package com.minju.widgetbloom.core.data.datasource

/** 이 기기를 구분하는 값. */
internal interface DeviceDataSource {
    /** 처음 부를 때 UUID를 만들어 저장하고, 이후에는 같은 값을 돌려준다. */
    suspend fun getDeviceId(): String
}
