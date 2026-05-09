package com.example.numberbook;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private Button btnLoadContacts;
    private EditText etKeyword;
    private RecyclerView recyclerViewContacts;
    private ContactAdapter adapter;
    private List<Contact> contactList = new ArrayList<>();
    private List<Contact> filteredList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnLoadContacts = findViewById(R.id.btnLoadContacts);
        etKeyword = findViewById(R.id.etKeyword);
        recyclerViewContacts = findViewById(R.id.recyclerViewContacts);

        recyclerViewContacts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContactAdapter(filteredList);
        recyclerViewContacts.setAdapter(adapter);

        btnLoadContacts.setOnClickListener(v -> checkPermissionAndLoadContacts());

        // Real-time local search
        etKeyword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Show mock data at startup for demonstration
        addMockData();
    }

    private void addMockData() {
        contactList.clear();
        contactList.add(new Contact("Alice Smith (Demo)", "0612345678"));
        contactList.add(new Contact("Bob Johnson (Demo)", "0698765432"));
        contactList.add(new Contact("Charlie Brown (Demo)", "0655443322"));
        contactList.add(new Contact("David Wilson (Demo)", "0611223344"));
        contactList.add(new Contact("Eva Green (Demo)", "0677889900"));
        filter(""); // Update filtered list
        Toast.makeText(this, "Mode Frontend : Données locales uniquement", Toast.LENGTH_SHORT).show();
    }

    private void filter(String text) {
        filteredList.clear();
        if (text.isEmpty()) {
            filteredList.addAll(contactList);
        } else {
            for (Contact contact : contactList) {
                if (contact.getName().toLowerCase().contains(text.toLowerCase()) ||
                    contact.getPhone().contains(text)) {
                    filteredList.add(contact);
                }
            }
        }
        adapter.updateData(filteredList);
    }

    private void checkPermissionAndLoadContacts() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED) {
            loadContacts();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.READ_CONTACTS);
        }
    }

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    loadContacts();
                } else {
                    Toast.makeText(this, "Permission refusée", Toast.LENGTH_SHORT).show();
                }
            });

    private void loadContacts() {
        contactList.clear();

        Cursor cursor = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                null,
                null,
                null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
                        )
                );

                String phone = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                ContactsContract.CommonDataKinds.Phone.NUMBER
                        )
                );

                contactList.add(new Contact(name, phone));
            }
            cursor.close();
        }

        if (contactList.isEmpty()) {
            Toast.makeText(this, "Aucun contact trouvé sur le téléphone", Toast.LENGTH_SHORT).show();
            addMockData();
        } else {
            filter(etKeyword.getText().toString());
            Toast.makeText(this, "Contacts chargés : " + contactList.size(), Toast.LENGTH_SHORT).show();
        }
    }
}
