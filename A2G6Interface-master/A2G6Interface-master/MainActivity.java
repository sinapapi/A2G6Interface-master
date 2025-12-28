package com.example.instance;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private EditText editTextFirstName, editTextLastName, editTextPhone;
    private Button buttonAdd, buttonUpdate, buttonDelete;
    private RecyclerView recyclerView;
    private ContactAdapter adapter;
    private ContactViewModel contactViewModel;
    private Contact selectedContact = null;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // اتصال ویوها
        editTextFirstName = findViewById(R.id.edit_text_first_name);
        editTextLastName = findViewById(R.id.edit_text_last_name);
        editTextPhone = findViewById(R.id.edit_text_phone);

        buttonAdd = findViewById(R.id.button_add);
        buttonUpdate = findViewById(R.id.button_update);
        buttonDelete = findViewById(R.id.button_delete);

        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        adapter = new ContactAdapter();
        recyclerView.setAdapter(adapter);

        // ViewModel رو می‌گیریم
        contactViewModel = new ViewModelProvider(this).get(ContactViewModel.class);

        // مشاهده تغییرات داده‌ها
        contactViewModel.getAllContacts().observe(this, new Observer<List<Contact>>() {
            @Override
            public void onChanged(List<Contact> contacts) {
                adapter.setContacts(contacts);
            }
        });

        // کلیک روی آیتم RecyclerView
        adapter.setOnItemClickListener(new ContactAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Contact contact) {
                selectedContact = contact;
                editTextFirstName.setText(contact.firstName);
                editTextLastName.setText(contact.lastName);
                editTextPhone.setText(contact.phoneNumber);
            }
        });

        // دکمه افزودن
        buttonAdd.setOnClickListener(v -> {
            String firstName = editTextFirstName.getText().toString().trim();
            String lastName = editTextLastName.getText().toString().trim();
            String phone = editTextPhone.getText().toString().trim();

            if (TextUtils.isEmpty(firstName) || TextUtils.isEmpty(lastName) || TextUtils.isEmpty(phone)) {
                Toast.makeText(MainActivity.this, "لطفا همه فیلدها را پر کنید", Toast.LENGTH_SHORT).show();
                return;
            }

            Contact contact = new Contact(firstName, lastName, phone);
            contactViewModel.insert(contact);
            clearFields();
            Toast.makeText(MainActivity.this, "مخاطب اضافه شد", Toast.LENGTH_SHORT).show();
        });

        // دکمه ویرایش
        buttonUpdate.setOnClickListener(v -> {
            if (selectedContact == null) {
                Toast.makeText(MainActivity.this, "ابتدا یک مخاطب را انتخاب کنید", Toast.LENGTH_SHORT).show();
                return;
            }

            String firstName = editTextFirstName.getText().toString().trim();
            String lastName = editTextLastName.getText().toString().trim();
            String phone = editTextPhone.getText().toString().trim();

            if (TextUtils.isEmpty(firstName) || TextUtils.isEmpty(lastName) || TextUtils.isEmpty(phone)) {
                Toast.makeText(MainActivity.this, "لطفا همه فیلدها را پر کنید", Toast.LENGTH_SHORT).show();
                return;
            }

            selectedContact.firstName = firstName;
            selectedContact.lastName = lastName;
            selectedContact.phoneNumber = phone;

            contactViewModel.update(selectedContact);
            clearFields();
            selectedContact = null;
            Toast.makeText(MainActivity.this, "مخاطب ویرایش شد", Toast.LENGTH_SHORT).show();
        });

        // دکمه حذف
        buttonDelete.setOnClickListener(v -> {
            if (selectedContact == null) {
                Toast.makeText(MainActivity.this, "ابتدا یک مخاطب را انتخاب کنید", Toast.LENGTH_SHORT).show();
                return;
            }

            contactViewModel.delete(selectedContact);
            clearFields();
            selectedContact = null;
            Toast.makeText(MainActivity.this, "مخاطب حذف شد", Toast.LENGTH_SHORT).show();
        });
    }

    private void clearFields() {
        editTextFirstName.setText("");
        editTextLastName.setText("");
        editTextPhone.setText("");
    }
}