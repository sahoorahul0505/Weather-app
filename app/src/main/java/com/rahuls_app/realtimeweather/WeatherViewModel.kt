package com.rahuls_app.realtimeweather

import android.Manifest
import android.app.Application
import android.content.Context
import android.location.Geocoder
import android.util.Log
import android.util.Log.e
import androidx.annotation.RequiresPermission
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.intl.Locale
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.rahuls_app.realtimeweather.api.Constant
import com.rahuls_app.realtimeweather.api.NetworkResponse
import com.rahuls_app.realtimeweather.api.RetrofitInstance
import com.rahuls_app.realtimeweather.api.WeatherModel
import kotlinx.coroutines.launch

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val weatherApi = RetrofitInstance.weatherApi
    private val _weatherResult = MutableLiveData<NetworkResponse<WeatherModel>>()
    val weatherResult: MutableLiveData<NetworkResponse<WeatherModel>> = _weatherResult


    fun getData(city: String) {
        _weatherResult.value = NetworkResponse.Loading
        viewModelScope.launch {

            try {
                val response = weatherApi.getWeather(Constant.apikey, city)
                if (response.isSuccessful) {
                    response.body()?.let {
                        _weatherResult.value = NetworkResponse.Success(it)
                    }
                } else {
                    _weatherResult.value = NetworkResponse.Error("Failed to load data")
                }
            } catch (e: Exception) {
                _weatherResult.value = NetworkResponse.Error("Failed to load data")
            }

        }

    }


    //    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    fun fetchCurrentCityAndLoadWeather() {
        val applicationContext = getApplication<Application>()
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(applicationContext)
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val geocoder = Geocoder(applicationContext, java.util.Locale.getDefault())
                    val address = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                    val city = address?.firstOrNull()?.locality ?: "India"
                    getData(city)
                } else {
                    getData("India") // fallback
                }
            }
        } catch (e: SecurityException) {
            getData("India") // fallback if no permission
        }
    }
}