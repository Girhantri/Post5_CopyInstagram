package com.example.posttest5

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class PostAdapter(
    private var posts: List<PostEntity>,
    private val onDeleteClicked: (PostEntity) -> Unit,
    private val onEditClicked: (PostEntity) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    inner class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgProfile: ImageView = itemView.findViewById(R.id.imgProfile)
        val tvUsername: TextView = itemView.findViewById(R.id.tvUsername)
        val imgPost: ImageView = itemView.findViewById(R.id.ivPostImage)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvCaption: TextView = itemView.findViewById(R.id.tvCaption)
        val btnMore: ImageButton = itemView.findViewById(R.id.btnMore)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]

        holder.tvUsername.text = post.username
        holder.tvTitle.text = post.title
        holder.tvCaption.text = post.caption

        // Load foto postingan pakai Glide
        Glide.with(holder.itemView.context)
            .load(post.imageUri)
            .placeholder(R.drawable.ic_launcher_foreground)
            .centerCrop()
            .into(holder.imgPost)

        // Klik tombol garis tiga (menu)
        holder.btnMore.setOnClickListener { view ->
            val popupMenu = PopupMenu(view.context, view)
            popupMenu.menuInflater.inflate(R.menu.menu_post_options, popupMenu.menu)
            popupMenu.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.menu_edit -> {
                        onEditClicked(post)
                        true
                    }
                    R.id.menu_delete -> {
                        onDeleteClicked(post)
                        true
                    }
                    else -> false
                }
            }
            popupMenu.show()
        }
    }

    override fun getItemCount(): Int = posts.size

    // Update list data dari ViewModel
    fun submitList(newList: List<PostEntity>) {
        posts = newList
        notifyDataSetChanged()
    }
}
