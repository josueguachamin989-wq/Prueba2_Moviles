package fisei.uta.ec.bookapp;

import android.content.ContentValues;
import android.content.Context;
import androidx.loader.content.CursorLoader;
import androidx.loader.content.Loader;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;

import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.fragment.app.Fragment;
import androidx.loader.app.LoaderManager;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

import fisei.uta.ec.bookapp.data.DatabaseDescription;

public class AddEditFragment extends Fragment implements LoaderManager.LoaderCallbacks<Cursor> {

    public interface AddEditFragmentListener {
        void onAddEditComplete(Uri contactUri);
    }

    private static final int CONTACT_LOADER = 0;
    private AddEditFragmentListener listener;
    private Uri contactUri;
    private boolean addingNewContact = true;

    private TextInputLayout nameTextInputLayout;
    private TextInputLayout phoneTextInputLayout;
    private TextInputLayout emailTextInputLayout;
    private TextInputLayout streetTextInputLayout;
    private TextInputLayout cityTextInputLayout;
    private TextInputLayout stateTextInputLayout;
    private TextInputLayout zipTextInputLayout;
    private FloatingActionButton saveContactFAB;

    private CoordinatorLayout coordinatorLayout;

    private String originalName = "";
    private String originalPhone = "";
    private String originalEmail = "";
    private String originalStreet = "";
    private String originalCity = "";
    private String originalState = "";
    private String originalZip = "";

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        listener = (AddEditFragmentListener) context;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        setHasOptionsMenu(true);

        View view = inflater.inflate(R.layout.fragment_add_edit, container, false);
        coordinatorLayout = view.findViewById(R.id.coordinator_layout);

        nameTextInputLayout = view.findViewById(R.id.nameTextInputLayout);
        phoneTextInputLayout = view.findViewById(R.id.phoneTextInputLayout);
        emailTextInputLayout = view.findViewById(R.id.emailTextInputLayout);
        streetTextInputLayout = view.findViewById(R.id.streetTextInputLayout);
        cityTextInputLayout = view.findViewById(R.id.cityTextInputLayout);
        stateTextInputLayout = view.findViewById(R.id.stateTextInputLayout);
        zipTextInputLayout = view.findViewById(R.id.zipTextInputLayout);

        nameTextInputLayout.getEditText().addTextChangedListener(textWatcher);
        phoneTextInputLayout.getEditText().addTextChangedListener(textWatcher);
        emailTextInputLayout.getEditText().addTextChangedListener(textWatcher);
        streetTextInputLayout.getEditText().addTextChangedListener(textWatcher);
        cityTextInputLayout.getEditText().addTextChangedListener(textWatcher);
        stateTextInputLayout.getEditText().addTextChangedListener(textWatcher);
        zipTextInputLayout.getEditText().addTextChangedListener(textWatcher);

        saveContactFAB = view.findViewById(R.id.saveFloatingActionButton);
        saveContactFAB.setOnClickListener(saveContactButtonClicked);
        updateSaveButtonFAB();

        Bundle arguments = getArguments();
        if (arguments != null) {
            addingNewContact = false;
            contactUri = arguments.getParcelable(MainActivity.CONTACT_URI);
        }

        if (contactUri != null)
            LoaderManager.getInstance(this).initLoader(CONTACT_LOADER, null, this);
            
        return view;
    }

    private final TextWatcher textWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            updateSaveButtonFAB();
        }
        @Override
        public void afterTextChanged(Editable s) {}
    };

    private void updateSaveButtonFAB() {
        String input = nameTextInputLayout.getEditText().getText().toString();
        if (input.trim().length() != 0)
            saveContactFAB.show();
        else
            saveContactFAB.hide();
    }

    private final View.OnClickListener saveContactButtonClicked = v -> {
        ((InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(getView().getWindowToken(), 0);
        saveContact();
    };

    private boolean validateInputs() {
        boolean isValid = true;

        String name = nameTextInputLayout.getEditText().getText().toString().trim();
        if (name.isEmpty()) {
            nameTextInputLayout.setError(getString(R.string.error_name_required));
            isValid = false;
        } else {
            nameTextInputLayout.setError(null);
        }

        // Ejercicio 1: Normalización y Validación de 10 dígitos
        String phoneInput = phoneTextInputLayout.getEditText().getText().toString();
        String normalizedPhone = phoneInput.replaceAll("[\\s-]", "");

        if (normalizedPhone.length() != 10 || !normalizedPhone.matches("\\d+")) {
            phoneTextInputLayout.setError(getString(R.string.error_phone_invalid));
            isValid = false;
        } else {
            phoneTextInputLayout.setError(null);
        }

        return isValid;
    }

    public boolean hasChanges() {
        return !nameTextInputLayout.getEditText().getText().toString().equals(originalName) ||
               !phoneTextInputLayout.getEditText().getText().toString().equals(originalPhone) ||
               !emailTextInputLayout.getEditText().getText().toString().equals(originalEmail) ||
               !streetTextInputLayout.getEditText().getText().toString().equals(originalStreet) ||
               !cityTextInputLayout.getEditText().getText().toString().equals(originalCity) ||
               !stateTextInputLayout.getEditText().getText().toString().equals(originalState) ||
               !zipTextInputLayout.getEditText().getText().toString().equals(originalZip);
    }

    private void saveContact() {
        if (!validateInputs()) {
            return;
        }

        String phoneInput = phoneTextInputLayout.getEditText().getText().toString();
        String normalizedPhone = phoneInput.replaceAll("[\\s-]", "");

        ContentValues contentValues = new ContentValues();
        contentValues.put(DatabaseDescription.Contact.COLUMN_NAME, nameTextInputLayout.getEditText().getText().toString());
        contentValues.put(DatabaseDescription.Contact.COLUMN_PHONE, normalizedPhone);
        contentValues.put(DatabaseDescription.Contact.COLUMN_EMAIL, emailTextInputLayout.getEditText().getText().toString());
        contentValues.put(DatabaseDescription.Contact.COLUMN_STREET, streetTextInputLayout.getEditText().getText().toString());
        contentValues.put(DatabaseDescription.Contact.COLUMN_CITY, cityTextInputLayout.getEditText().getText().toString());
        contentValues.put(DatabaseDescription.Contact.COLUMN_STATE, stateTextInputLayout.getEditText().getText().toString());
        contentValues.put(DatabaseDescription.Contact.COLUMN_ZIP, zipTextInputLayout.getEditText().getText().toString());

        if (addingNewContact) {
            Uri newContactUri = getActivity().getContentResolver().insert(DatabaseDescription.Contact.CONTENT_URI, contentValues);
            if (newContactUri != null) {
                resetOriginalValues(); 
                listener.onAddEditComplete(newContactUri);
            }
        } else {
            int updateRows = getActivity().getContentResolver().update(contactUri, contentValues, null, null);
            if (updateRows > 0) {
                resetOriginalValues();
                listener.onAddEditComplete(contactUri);
            }
        }
    }

    private void resetOriginalValues() {
        originalName = nameTextInputLayout.getEditText().getText().toString();
        originalPhone = phoneTextInputLayout.getEditText().getText().toString();
        originalEmail = emailTextInputLayout.getEditText().getText().toString();
        originalStreet = streetTextInputLayout.getEditText().getText().toString();
        originalCity = cityTextInputLayout.getEditText().getText().toString();
        originalState = stateTextInputLayout.getEditText().getText().toString();
        originalZip = zipTextInputLayout.getEditText().getText().toString();
    }

    @Override
    public Loader<Cursor> onCreateLoader(int id, Bundle args) {
        return new CursorLoader(getActivity(), contactUri, null, null, null, null);
    }

    @Override
    public void onLoadFinished(Loader<Cursor> loader, Cursor data) {
        if (data != null && data.moveToFirst()) {
            int nameIdx = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_NAME);
            int phoneIdx = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_PHONE);
            int emailIdx = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_EMAIL);
            int streetIdx = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_STREET);
            int cityIdx = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_CITY);
            int stateIdx = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_STATE);
            int zipIdx = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_ZIP);

            originalName = data.getString(nameIdx);
            originalPhone = data.getString(phoneIdx);
            originalEmail = data.getString(emailIdx);
            originalStreet = data.getString(streetIdx);
            originalCity = data.getString(cityIdx);
            originalState = data.getString(stateIdx);
            originalZip = data.getString(zipIdx);

            nameTextInputLayout.getEditText().setText(originalName);
            phoneTextInputLayout.getEditText().setText(originalPhone);
            emailTextInputLayout.getEditText().setText(originalEmail);
            streetTextInputLayout.getEditText().setText(originalStreet);
            cityTextInputLayout.getEditText().setText(originalCity);
            stateTextInputLayout.getEditText().setText(originalState);
            zipTextInputLayout.getEditText().setText(originalZip);

            updateSaveButtonFAB();
        }
    }

    @Override
    public void onLoaderReset(Loader<Cursor> loader) {}
}
