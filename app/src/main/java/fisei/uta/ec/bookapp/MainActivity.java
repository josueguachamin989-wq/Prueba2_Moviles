package fisei.uta.ec.bookapp;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.widget.Toolbar;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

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

        // Si es la primera vez que se crea, instanciamos el fragmento
        if (savedInstanceState == null && findViewById(R.id.fragmentContainer) != null) {
            contactsFragment = new ContactsFragment();
            FragmentTransaction transaction =
                    getSupportFragmentManager().beginTransaction();
            transaction.add(R.id.fragmentContainer, contactsFragment);
            transaction.commit();
        } else if (findViewById(R.id.fragmentContainer) != null) {
            // Si ya existe (recreación), intentamos encontrarlo en el contenedor
            contactsFragment = (ContactsFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.fragmentContainer);
        }
    }

    @Override
    public void onContactSelected(Uri contactUri){
        if (findViewById(R.id.fragmentContainer) != null)
            displayContact(contactUri, R.id.fragmentContainer);
        else{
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
        getSupportFragmentManager().popBackStack(); // Elimina el AddEditFragment
        ensureContactsFragmentVisible();

        if (contactsFragment != null) {
            contactsFragment.updateContractList();
        }

        if(findViewById(R.id.fragmentContainer) == null){
            getSupportFragmentManager().popBackStack();
            displayContact(contactUri, R.id.rightPaneContainer);
        }
    }

    // Método auxiliar para asegurar que la referencia al fragmento de lista no sea nula
    private void ensureContactsFragmentVisible() {
        if (contactsFragment == null) {
            contactsFragment = (ContactsFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.fragmentContainer);
        }
    }

}
