package com.minju.widgetbloom.core.data.datasource.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.minju.widgetbloom.core.data.datasource.DeviceDataSource
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** DataStore에 기기 ID(UUID)를 한 번 만들어 두고 계속 쓴다. */
internal class DeviceDataSourceImpl
@Inject
constructor(
    private val dataStore: DataStore<Preferences>
) : DeviceDataSource {
    // 서버가 기기당 하루 한도를 이 값으로 센다
    override suspend fun getDeviceId(): String {
        dataStore.data.first()[KEY_DEVICE_ID]?.let { return it }
        var id = ""
        dataStore.edit { prefs ->
            id =
                prefs[KEY_DEVICE_ID]
                    ?: UUID.randomUUID().toString().also { prefs[KEY_DEVICE_ID] = it }
        }
        return id
    }

    private companion object {
        val KEY_DEVICE_ID = stringPreferencesKey("device_id")
    }
}
