package ca.edung.nearbuddy.features.home.users

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ca.edung.nearbuddy.databinding.ItemUserListBinding
import ca.edung.nearbuddy.R
import ca.edung.nearbuddy.features.userdetails.UserDetailsActivity
import ca.edung.nearbuddy.models.User
import com.bumptech.glide.Glide

class UserListAdapter(
    private var users: List<User>
) : RecyclerView.Adapter<UserListAdapter.ViewHolder>() {

    fun updateUsers(newUsers: List<User>) {
        users = newUsers
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemUserListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = users.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(users[position])
        holder.binding.root.setOnClickListener {
            val intent = Intent(holder.binding.root.context, UserDetailsActivity::class.java)
            intent.putExtra("user", users[position])
            holder.binding.root.context.startActivity(intent)
        }
    }

    class ViewHolder(val binding: ItemUserListBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(user: User) {
            binding.userNameTv.text = user.displayName
            binding.statusTv.text = user.status.value

            if (!user.profilePhoto.isNullOrEmpty()) {
                Glide.with(binding.root.context)
                    .load(user.profilePhoto)
                    .placeholder(R.drawable.baseline_account_circle_24)
                    .circleCrop()
                    .into(binding.profilePicture)
            } else {
                binding.profilePicture.setImageResource(R.drawable.baseline_account_circle_24)
            }

            val flagResId = when (user.country?.value?.lowercase()) {
                "nigeria" -> R.drawable.nigeria
                "canada" -> R.drawable.canada
                "ghana" -> R.drawable.ghana
                "india" -> R.drawable.india
                else -> R.drawable.nigeria
            }
            binding.countryFlag.setImageResource(flagResId)
        }
    }
}
