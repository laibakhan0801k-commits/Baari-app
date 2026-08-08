package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import com.example.data.model.MohallaLocation
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale

sealed class LocationResult {
    data class Success(val location: MohallaLocation) : LocationResult()
    object PermissionDenied : LocationResult()
    object ServicesDisabled : LocationResult()
    data class Error(val message: String) : LocationResult()
}

class LocationHelper(private val context: Context) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    fun isLocationServicesEnabled(): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        return locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true ||
                locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): LocationResult {
        if (!isLocationServicesEnabled()) {
            return LocationResult.ServicesDisabled
        }

        return try {
            val cancellationTokenSource = CancellationTokenSource()
            
            // Attempt to obtain current high-accuracy GPS fix with a 10 second timeout
            var location: Location? = withTimeoutOrNull(10000L) {
                fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cancellationTokenSource.token
                ).await()
            }

            // Fall back to last known location if getCurrentLocation times out or returns null
            if (location == null) {
                location = fusedLocationClient.lastLocation.await()
            }

            if (location != null) {
                val lat = location.latitude
                val lng = location.longitude
                
                var addressName = "GPS Location (${"%.4f".format(lat)}, ${"%.4f".format(lng)})"
                var cityName = "Coordinates (${"%.4f".format(lat)}, ${"%.4f".format(lng)})"

                try {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(lat, lng, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        val subLocality = addr.subLocality ?: addr.thoroughfare ?: addr.featureName
                        val locality = addr.locality ?: addr.subAdminArea ?: addr.adminArea
                        
                        if (!locality.isNullOrBlank()) {
                            cityName = locality
                        }
                        
                        addressName = if (!subLocality.isNullOrBlank() && !locality.isNullOrBlank()) {
                            "$subLocality, $locality"
                        } else if (!subLocality.isNullOrBlank()) {
                            subLocality
                        } else if (!locality.isNullOrBlank()) {
                            locality
                        } else {
                            "GPS Sector (${"%.4f".format(lat)}, ${"%.4f".format(lng)})"
                        }
                    }
                } catch (e: Exception) {
                    addressName = "GPS Sector (${"%.4f".format(lat)}, ${"%.4f".format(lng)})"
                }

                val detectedLocation = MohallaLocation(
                    mohallaBlock = addressName,
                    city = cityName,
                    latitude = lat,
                    longitude = lng,
                    isGpsDetected = true,
                    customLocalityLabel = addressName
                )
                LocationResult.Success(detectedLocation)
            } else {
                LocationResult.Error("GPS location fix timed out or unavailable. Please check GPS signal and try again.")
            }
        } catch (e: SecurityException) {
            LocationResult.PermissionDenied
        } catch (e: Exception) {
            LocationResult.Error("Location error: ${e.localizedMessage ?: "Unable to acquire GPS location"}")
        }
    }
}

