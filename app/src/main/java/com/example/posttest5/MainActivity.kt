package com.example.posttest5

import android.app.AlertDialog
import android.content.Intent
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private val viewModel: PostViewModel by viewModels()
    private lateinit var postAdapter: PostAdapter
    private var selectedImageUri: Uri? = null
    private var currentDialogImageView: ImageView? = null

    // launcher untuk pilih gambar dari galeri
    @RequiresApi(Build.VERSION_CODES.P)
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            // ambil izin jangka panjang untuk URI
            val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            contentResolver.takePersistableUriPermission(it, takeFlags)

            selectedImageUri = it

            // Set gambar di ImageView dengan aman
            try {
                val source = ImageDecoder.createSource(contentResolver, it)
                val bitmap = ImageDecoder.decodeBitmap(source)
                currentDialogImageView?.setImageBitmap(bitmap)
            } catch (e: Exception) {
                e.printStackTrace()
                currentDialogImageView?.setImageResource(R.drawable.ic_launcher_foreground)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // === SETUP STORY (Horizontal RecyclerView) ===
        val recyclerViewStory = findViewById<RecyclerView>(R.id.recyclerViewStory)
        val storyList = listOf(
            Story("FotoBaru", "android.resource://${packageName}/${R.drawable.story1}"),
            Story("FotoBaru", "android.resource://${packageName}/${R.drawable.story1}"),
            Story("FotoBaru", "android.resource://${packageName}/${R.drawable.story1}"),
            Story("FotoBaru", "android.resource://${packageName}/${R.drawable.story1}"),
            Story("FotoBaru", "android.resource://${packageName}/${R.drawable.story1}"),
            Story("FotoBaru", "android.resource://${packageName}/${R.drawable.story1}"),
            Story("FotoBaru", "android.resource://${packageName}/${R.drawable.story1}"),
            Story("FotoBaru", "android.resource://${packageName}/${R.drawable.story1}"),
            Story("FotoBaru", "android.resource://${packageName}/${R.drawable.story1}")

        )


        val storyAdapter = StoryAdapter(storyList)
        recyclerViewStory.adapter = storyAdapter
        recyclerViewStory.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        // === SETUP POST (Vertical RecyclerView) ===
        val recyclerViewPost = findViewById<RecyclerView>(R.id.recyclerViewPost)

        postAdapter = PostAdapter(
            posts = listOf(), // Awalnya list kosong
            onDeleteClicked = { post ->
                viewModel.delete(post)
                Toast.makeText(this, "Postingan dihapus: ${post.title}", Toast.LENGTH_SHORT).show()
            },
            onEditClicked = { post ->
                showEditPostDialog(post)
            }
        )

        recyclerViewPost.adapter = postAdapter
        recyclerViewPost.layoutManager = LinearLayoutManager(this)

        // === OBSERVE DATA DARI VIEWMODEL ===
        viewModel.allPosts.observe(this, Observer { posts ->
            postAdapter.submitList(posts)
        })

        // === FAB TAMBAH POST ===
        val btnAdd = findViewById<FloatingActionButton>(R.id.btnAdd)
        btnAdd.setOnClickListener {
            showAddPostDialog()
        }
    }

    private fun showAddPostDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_post, null)
        val titleInput = dialogView.findViewById<EditText>(R.id.etTitle)
        val captionInput = dialogView.findViewById<EditText>(R.id.etCaption)
        val imgPreview = dialogView.findViewById<ImageView>(R.id.imgPreview)
        val btnPick = dialogView.findViewById<ImageView>(R.id.btnPickImage)

        btnPick.setOnClickListener {
            currentDialogImageView = imgPreview
            galleryLauncher.launch(arrayOf("image/*"))
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setTitle("Tambah Postingan")
            .setPositiveButton("Simpan") { d, _ ->
                val title = titleInput.text.toString()
                val caption = captionInput.text.toString()
                val imageUri = selectedImageUri?.toString() ?: ""

                if (title.isNotEmpty() && caption.isNotEmpty() && imageUri.isNotEmpty()) {
                    val post = PostEntity(
                        id = 0,
                        username = "Andra",
                        title = title,
                        caption = caption,
                        imageUri = imageUri
                    )
                    viewModel.insert(post)
                    Toast.makeText(this, "Postingan ditambahkan!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Lengkapi semua field!", Toast.LENGTH_SHORT).show()
                }

                selectedImageUri = null
                currentDialogImageView = null
                d.dismiss()
            }
            .setNegativeButton("Batal") { d, _ ->
                selectedImageUri = null
                currentDialogImageView = null
                d.dismiss()
            }
            .create()

        dialog.show()
    }

    private fun showEditPostDialog(post: PostEntity) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_post, null)
        val titleInput = dialogView.findViewById<EditText>(R.id.etTitle)
        val captionInput = dialogView.findViewById<EditText>(R.id.etCaption)
        val imgPreview = dialogView.findViewById<ImageView>(R.id.imgPreview)
        val btnPick = dialogView.findViewById<ImageView>(R.id.btnPickImage)

        // Isi data lama
        titleInput.setText(post.title)
        captionInput.setText(post.caption)
        selectedImageUri = Uri.parse(post.imageUri)

        // Set gambar lama dengan aman
        selectedImageUri?.let { uri ->
            try {
                val source = ImageDecoder.createSource(contentResolver, uri)
                val bitmap = ImageDecoder.decodeBitmap(source)
                imgPreview.setImageBitmap(bitmap)
            } catch (e: Exception) {
                e.printStackTrace()
                imgPreview.setImageResource(R.drawable.ic_launcher_foreground)
            }
        }

        btnPick.setOnClickListener {
            currentDialogImageView = imgPreview
            galleryLauncher.launch(arrayOf("image/*"))
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setTitle("Edit Postingan")
            .setPositiveButton("Simpan") { d, _ ->
                val newTitle = titleInput.text.toString()
                val newCaption = captionInput.text.toString()
                val newImageUri = selectedImageUri?.toString() ?: post.imageUri

                if (newTitle.isNotEmpty() && newCaption.isNotEmpty()) {
                    val updatedPost = post.copy(
                        title = newTitle,
                        caption = newCaption,
                        imageUri = newImageUri
                    )
                    viewModel.update(updatedPost)
                    Toast.makeText(this, "Postingan diperbarui!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Semua field harus diisi!", Toast.LENGTH_SHORT).show()
                }

                selectedImageUri = null
                currentDialogImageView = null
                d.dismiss()
            }
            .setNegativeButton("Batal") { d, _ ->
                selectedImageUri = null
                currentDialogImageView = null
                d.dismiss()
            }
            .create()

        dialog.show()
    }

}
