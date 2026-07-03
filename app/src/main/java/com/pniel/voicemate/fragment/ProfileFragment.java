package com.pniel.voicemate.fragment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.pniel.voicemate.R;
import com.pniel.voicemate.database.DatabaseClient;
import com.pniel.voicemate.entity.EmergencyContact;

public class ProfileFragment extends Fragment {

    private TextInputEditText edtContactName;
    private TextInputEditText edtPhone;
    private MaterialButton btnSaveContact;
    private MaterialButton btnCall;

    private EmergencyContact contact;

    public ProfileFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_profile,
                container,
                false);

        edtContactName = view.findViewById(R.id.edtContactName);
        edtPhone = view.findViewById(R.id.edtPhone);
        btnSaveContact = view.findViewById(R.id.btnSaveContact);
        btnCall = view.findViewById(R.id.btnCall);

        DatabaseClient.getInstance(requireContext())
                .getDatabase()
                .emergencyContactDao()
                .getContact()
                .observe(getViewLifecycleOwner(), new Observer<EmergencyContact>() {
                    @Override
                    public void onChanged(EmergencyContact emergencyContact) {

                        contact = emergencyContact;

                        if (contact != null) {

                            edtContactName.setText(contact.getName());
                            edtPhone.setText(contact.getPhone());

                        }

                    }
                });

        btnSaveContact.setOnClickListener(v -> saveContact());

        btnCall.setOnClickListener(v -> callContact());

        return view;
    }

    private void saveContact() {

        String name = edtContactName.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone))
            return;

        new Thread(() -> {

            if (contact == null) {

                EmergencyContact emergencyContact =
                        new EmergencyContact(name, phone);

                DatabaseClient.getInstance(requireContext())
                        .getDatabase()
                        .emergencyContactDao()
                        .insert(emergencyContact);

            } else {

                contact.setName(name);
                contact.setPhone(phone);

                DatabaseClient.getInstance(requireContext())
                        .getDatabase()
                        .emergencyContactDao()
                        .update(contact);

            }

            if (isAdded()) {

                requireActivity().runOnUiThread(() ->

                        android.widget.Toast.makeText(
                                requireContext(),
                                "Kontak darurat berhasil disimpan",
                                android.widget.Toast.LENGTH_SHORT
                        ).show()

                );

            }

        }).start();

    }

    private void callContact() {

        String phone = edtPhone.getText().toString().trim();

        if (phone.isEmpty())
            return;

        Intent intent = new Intent(
                Intent.ACTION_DIAL,
                Uri.parse("tel:" + phone));

        startActivity(intent);

    }

}