package org.setu.stocktrack

import android.app.Activity
import android.os.Bundle
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import android.content.Intent

class MapsActivity : Activity(), OnMapReadyCallback {

    private lateinit var mapView: MapView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_maps)

        mapView = findViewById(R.id.mapView)

        mapView.onCreate(savedInstanceState)
        InventoryStore.loadSuppliers(this)
        mapView.getMapAsync(this)
    }



    override fun onMapReady(googleMap: GoogleMap) {

        val warehouse = LatLng(52.2593, -7.1101)

        // Warehouse marker
        googleMap.addMarker(
            MarkerOptions()
                .position(warehouse)
                .title("StockTrack Warehouse")
                .snippet("Main storage location")
        )

        // Load suppliers from saved JSON data
        InventoryStore.suppliers.forEach { supplier ->

            val location = LatLng(
                supplier.latitude,
                supplier.longitude
            )

            val marker = googleMap.addMarker(
                MarkerOptions()
                    .position(location)
                    .title(supplier.name)
                    .snippet(supplier.category)
            )

            // Store supplier ID against the marker
            marker?.tag = supplier.id
        }

        // Open supplier details when information window is tapped
        googleMap.setOnInfoWindowClickListener { marker ->

            val supplierId = marker.tag as? String

            if (supplierId != null) {

                val supplier = InventoryStore.suppliers
                    .find { it.id == supplierId }

                if (supplier != null) {

                    val intent = Intent(
                        this,
                        SupplierDetailsActivity::class.java
                    )

                    intent.putExtra("supplierName", supplier.name)
                    intent.putExtra("supplierDescription", supplier.category)
                    intent.putExtra("supplierPhone", supplier.phone)
                    intent.putExtra("supplierEmail", supplier.email)

                    startActivity(intent)
                }
            }
        }

        // Centre map around warehouse
        googleMap.moveCamera(
            CameraUpdateFactory.newLatLngZoom(warehouse, 13f)
        )
    }



    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        mapView.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView.onLowMemory()
    }
}