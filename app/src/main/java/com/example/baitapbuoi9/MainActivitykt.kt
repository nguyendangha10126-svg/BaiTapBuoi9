package com.example.baitapbuoi9

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapbuoi9.databinding.ActivityMainBinding
import com.example.baitapbuoi9.databinding.ItemContactBinding

data class ContactModel(val name: String, val phone: String)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val contactList = mutableListOf<ContactModel>()

    private val requestLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) fetchContacts()
        else Toast.makeText(this, "Vui lòng cấp quyền danh bạ!", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvContacts.layoutManager = LinearLayoutManager(this)
        binding.rvContacts.adapter = ContactAdapter(contactList)

        // Sự kiện nút tải danh bạ
        binding.btnLoadContacts.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                fetchContacts()
            } else {
                requestLauncher.launch(Manifest.permission.READ_CONTACTS)
            }
        }
    }

    @SuppressLint("Range")
    private fun fetchContacts() {
        contactList.clear()
        // ĐÚNG YÊU CẦU: Truy vấn vào URI ContactsContract.Contacts.CONTENT_URI
        val cursor = contentResolver.query(ContactsContract.Contacts.CONTENT_URI, null, null, null, ContactsContract.Contacts.DISPLAY_NAME + " ASC")

        cursor?.use { main ->
            while (main.moveToNext()) {
                val id = main.getString(main.getColumnIndex(ContactsContract.Contacts._ID))
                val name = main.getString(main.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)) ?: "Unknown"
                var phoneNo = "N/A"

                // Bước 2: Truy xuất SĐT từ bảng Phone dựa trên ID của Contact
                if (main.getInt(main.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER)) > 0) {
                    val pCursor = contentResolver.query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null,
                        ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?", arrayOf(id), null
                    )
                    pCursor?.use { if (it.moveToFirst()) phoneNo = it.getString(it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)) }
                }
                // Xuất Logcat theo yêu cầu bài Lab
                Log.d("LAB9_LOG", "Name: $name | Phone: $phoneNo")
                contactList.add(ContactModel(name, phoneNo))
            }
        }
        binding.rvContacts.adapter?.notifyDataSetChanged()
        Toast.makeText(this, "Đã cập nhật ${contactList.size} liên hệ", Toast.LENGTH_SHORT).show()
    }

    inner class ContactAdapter(private val list: List<ContactModel>) : RecyclerView.Adapter<ContactAdapter.VH>() {
        inner class VH(val b: ItemContactBinding) : RecyclerView.ViewHolder(b.root)
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(ItemContactBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = list[position]
            holder.b.tvName.text = item.name
            holder.b.tvPhone.text = item.phone

            // Vẽ Avatar tròn chuyên nghiệp
            val char = item.name.take(1).uppercase()
            holder.b.tvAvatar.text = if(char.isNotEmpty()) char else "?"
            val gd = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor(if(position % 2 == 0) "#1A73E8" else "#34A853"))
            }
            holder.b.tvAvatar.background = gd

            // CHỨC NĂNG: Bấm vào để thực hiện cuộc gọi
            holder.itemView.setOnClickListener {
                if (item.phone != "N/A") {
                    val intent = Intent(Intent.ACTION_DIAL)
                    intent.data = Uri.parse("tel:${item.phone}")
                    startActivity(intent)
                }
            }
        }
        override fun getItemCount() = list.size
    }
}