package fisei.uta.ec.bookapp;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.widget.Toolbar;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.snackbar.Snackbar;

import fisei.uta.ec.bookapp.data.DatabaseDescription;

public class MainActivity extends AppCompatActivity
    implements ContactsFragment.ContactsFragmentListener,
    DetailFragment.DetailFragmentListener,
    AddEditFragment.AddEditFragmentListener {

    public static final String CONTACT_URI = "contact_uri";
    private ContactsFragment contactsFragment;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (savedInstanceState == null && findViewById(R.id.fragmentContainer) != null) {
            contactsFragment = new ContactsFragment();
            FragmentTransaction transaction =
                    getSupportFragmentManager().beginTransaction();
            transaction.add(R.id.fragmentContainer, contactsFragment);
            transaction.commit();
        } else if (findViewById(R.id.fragmentContainer) != null) {
            contactsFragment = (ContactsFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.fragmentContainer);
        }
    }

    @Override
    public void onBackPressed() {
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        
        if (currentFragment instanceof AddEditFragment) {
            AddEditFragment addEditFragment = (AddEditFragment) currentFragment;
            if (addEditFragment.hasChanges()) {
                showUnsavedChangesDialog();
                return;
            }
        }
        super.onBackPressed();
    }

    private void showUnsavedChangesDialog() {
        new AlertDialog.Builder(this)
            .setTitle(R.string.unsaved_changes_title)
            .setMessage(R.string.unsaved_changes_message)
            .setPositiveButton(R.string.action_exit, (dialog, which) -> {
                getSupportFragmentManager().popBackStack();
            })
            .setNegativeButton(R.string.action_continue, null)
            .show();
    }

    @Override
    public void onContactSelected(Uri contactUri){
        if (findViewById(R.id.fragmentContainer) != null)
            displayContact(contactUri, R.id.fragmentContainer);
        else {
            getSupportFragmentManager().popBackStack();
            displayContact(contactUri, R.id.rightPaneContainer);
        }
    }

    @Override
    public void onAddContact(){
        if(findViewById(R.id.fragmentContainer) != null)
            displayAddEditFragment(R.id.fragmentContainer, null);
        else
            displayAddEditFragment(R.id.rightPaneContainer, null);
    }

    private void displayContact(Uri contactUri, int viewID){
        DetailFragment detailFragment = new DetailFragment();

        Bundle arguments = new Bundle();
        arguments.putParcelable(CONTACT_URI, contactUri);
        detailFragment.setArguments(arguments);

        FragmentTransaction transaction =
                getSupportFragmentManager().beginTransaction();
        transaction.replace(viewID, detailFragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    private void displayAddEditFragment(int viewID, Uri contactUri) {
        AddEditFragment addEditFragment = new AddEditFragment();

        if (contactUri != null) {
            Bundle arguments = new Bundle();
            arguments.putParcelable(CONTACT_URI, contactUri);
            addEditFragment.setArguments(arguments);
        }
        FragmentTransaction transaction =
                getSupportFragmentManager().beginTransaction();
        transaction.replace(viewID, addEditFragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    @Override
    public void onContactDeleted(ContentValues deletedContactValues){
        getSupportFragmentManager().popBackStack();
        ensureContactsFragmentVisible();
        if (contactsFragment != null) contactsFragment.updateContractList();

        Snackbar.make(findViewById(R.id.main), R.string.snackbar_contact_deleted, Snackbar.LENGTH_LONG)
                .setAction(R.string.snackbar_undo, view -> {
                    getContentResolver().insert(DatabaseDescription.Contact.CONTENT_URI, deletedContactValues);
                    if (contactsFragment != null) contactsFragment.updateContractList();
                })
                .show();
    }

    @Override
    public void onEditContact(Uri contactUri){
        if(findViewById(R.id.fragmentContainer) != null)
            displayAddEditFragment(R.id.fragmentContainer,contactUri);
        else
            displayAddEditFragment(R.id.rightPaneContainer, contactUri);
    }

    @Override
    public void onAddEditComplete(Uri contactUri){
        getSupportFragmentManager().popBackStack(); 
        ensureContactsFragmentVisible();

        if (contactsFragment != null) {
            contactsFragment.updateContractList();
        }

        if(findViewById(R.id.fragmentContainer) == null){
            getSupportFragmentManager().popBackStack();
            displayContact(contactUri, R.id.rightPaneContainer);
        }
    }

    private void ensureContactsFragmentVisible() {
        if (contactsFragment == null) {
            contactsFragment = (ContactsFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.fragmentContainer);
        }
    }
}
