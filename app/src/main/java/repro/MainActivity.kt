package repro

import android.app.Activity
import android.os.Bundle
import android.util.Log
import kotlinx.datetime.TimeZoneContext

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val zone = TimeZoneContext.System.get("Europe/Berlin")
        Log.i("Repro", "id: ${zone.id}")
        Log.i("Repro", "toString: $zone")
    }
}
