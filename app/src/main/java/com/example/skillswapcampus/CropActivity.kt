package com.example.skillswapcampus

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileOutputStream

class CropActivity : AppCompatActivity() {

    private lateinit var ivCropSource: ImageView
    private lateinit var btnCancelCrop: Button
    private lateinit var btnConfirmCrop: Button

    private var imageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crop)

        ivCropSource = findViewById(R.id.ivCropSource)
        btnCancelCrop = findViewById(R.id.btnCancelCrop)
        btnConfirmCrop = findViewById(R.id.btnConfirmCrop)

        val uriStr = intent.getStringExtra("EXTRA_IMAGE_URI")
        if (uriStr != null) {
            imageUri = Uri.parse(uriStr)
            try {
                ivCropSource.setImageURI(imageUri)
            } catch (e: Exception) {
                Toast.makeText(this, "Gagal memuat gambar", Toast.LENGTH_SHORT).show()
                finish()
            }
        } else {
            finish()
        }

        btnCancelCrop.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        btnConfirmCrop.setOnClickListener {
            cropAndSaveImage()
        }
    }

    private fun cropAndSaveImage() {
        try {
            ivCropSource.isDrawingCacheEnabled = true
            ivCropSource.buildDrawingCache()
            val bitmap = Bitmap.createBitmap(ivCropSource.drawingCache)
            ivCropSource.isDrawingCacheEnabled = false

            // Crop central square 1:1
            val width = bitmap.width
            val height = bitmap.height
            val dimen = Math.min(width, height)
            val x = (width - dimen) / 2
            val y = (height - dimen) / 2
            val squareBitmap = Bitmap.createBitmap(bitmap, x, y, dimen, dimen)

            val scaledBitmap = Bitmap.createScaledBitmap(squareBitmap, 512, 512, true)
            val file = File(filesDir, "cropped_profile_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(file)
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
            outputStream.flush()
            outputStream.close()

            val resultIntent = Intent().apply {
                putExtra("EXTRA_CROPPED_PATH", file.absolutePath)
            }
            setResult(RESULT_OK, resultIntent)
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal memotong gambar: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
