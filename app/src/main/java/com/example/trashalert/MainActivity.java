package com.example.trashalert;
// import packeg
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {
    //camera permission
    private static final int CAMERA_PERMISSION_CODE = 100;
    private static final int LOCATION_PERMISSION_CODE = 101;
    private static final String TAG = "MainActivity";
    // fronthand connecter
    private ImageView imageView;
    private TextView locationTextView;
    private Uri photoUri;
    private LocationManager locationManager;
    private String latitude;
    private String longitude;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imageView = findViewById(R.id.imageView);
        locationTextView = findViewById(R.id.locationTextView);
        Button captureButton = findViewById(R.id.captureButton);
        Button nextButton = findViewById(R.id.nextButton);

        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        //capturing photo

        captureButton.setOnClickListener(view -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
            }
        });

        nextButton.setOnClickListener(view -> {
            if (photoUri != null) {
                sendEmailWithPhotoAndLocation();
            } else {
                Toast.makeText(this, "Capture a photo first", Toast.LENGTH_SHORT).show();
            }
        });
    }
    //camera opener
    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            try {
                File photoFile = createImageFile();
                photoUri = FileProvider.getUriForFile(this, "com.example.trashalert.fileprovider", photoFile);
                intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
                cameraLauncher.launch(intent);
            } catch (IOException e) {
                Log.e(TAG, "Error creating file for photo capture", e);
                Toast.makeText(this, "Error creating file", Toast.LENGTH_SHORT).show();
            }
        }
    }
    //lat long show
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    imageView.setImageURI(photoUri);
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        fetchLocation();
                    } else {
                        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_CODE);
                    }
                } else {
                    Toast.makeText(this, "Photo capture failed", Toast.LENGTH_SHORT).show();
                }
            }
    );

    private void fetchLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                latitude = String.valueOf(location.getLatitude());
                longitude = String.valueOf(location.getLongitude());
                locationTextView.setText("Lat: " + latitude + ", Lon: " + longitude);
                Toast.makeText(MainActivity.this, "Location: " + latitude + ", " + longitude, Toast.LENGTH_SHORT).show();
                locationManager.removeUpdates(this);
            }
        });
    }

    private File createImageFile() throws IOException {
        String imageFileName = "JPEG_" + System.currentTimeMillis() + "_";
        File storageDir = getExternalFilesDir("Pictures");
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }
    //tost
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission is required", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchLocation();
            } else {
                Toast.makeText(this, "Location permission is required to fetch location", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void sendEmailWithPhotoAndLocation() {
        if (photoUri != null) {
            String recipientEmail = null; // Initialize recipient email as null

            // Debug: Log latitude and longitude values
            Log.d("Debug", "Latitude: " + latitude + ", Longitude: " + longitude);

            if (latitude != null && longitude != null) {
                try {
                    double lat = Double.parseDouble(latitude.trim());
                    double lon = Double.parseDouble(longitude.trim());

                    // Debug: Log parsed latitude and longitude
                    Log.d("Debug", "Parsed Latitude: " + lat + ", Parsed Longitude: " + lon);

                    // Check each range and set the recipient email accordingly
                    if (lat >= 13.1200 && lat <= 13.1900 && lon >= 77.4800 && lon <= 77.7900) {
                        recipientEmail = "mahalakshmi822004@gmail.com";
                    } else if (lat >= 13.2600 && lat <= 13.4800 && lon >= 77.8000 && lon <= 77.9000) { // Updated range
                        recipientEmail = "pallavishivanna0123@gmail.com";
                    } else if (lat >= 13.0900 && lat <= 13.1300 && lon >= 77.5700 && lon <= 77.6200) {
                        recipientEmail = "ananyareddy576@gmail.com";
                    } else if (lat >= 13.0100 && lat <= 13.0400 && lon >= 77.5800 && lon <= 77.6200) {
                        recipientEmail = "ii5084652@gmail.com";
                    }

                } catch (NumberFormatException e) {
                    Log.e("Error", "Invalid latitude or longitude format: " + e.getMessage());
                    Toast.makeText(this, "Invalid location data", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
//tost code

            if (recipientEmail != null) {
                Intent emailIntent = new Intent(Intent.ACTION_SEND);
                emailIntent.setType("image/jpeg");
                emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{recipientEmail});
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Trash Alert Photo");

                String emailBody = "Attached is the photo captured for Trash Alert.\n\n";
                if (latitude != null && longitude != null) {
                    emailBody += "Location:\nLatitude: " + latitude + "\nLongitude: " + longitude;
                } else {
                    emailBody += "Location: Not available";
                }
                emailIntent.putExtra(Intent.EXTRA_TEXT, emailBody);
                emailIntent.putExtra(Intent.EXTRA_STREAM, photoUri);

                if (emailIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(Intent.createChooser(emailIntent, "Send email..."));
                } else {
                    Toast.makeText(this, "No email clients installed", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Show a message if the location does not fall into any specified range
                Toast.makeText(this, "Location does not match any specified range", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Photo URI is null", Toast.LENGTH_SHORT).show();
        }
    }    }