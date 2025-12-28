package com.example.instance;
import android.app.Application;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ContactRepository {

    private ContactDao contactDao;
    private LiveData<List<Contact>> allContacts;
    private ExecutorService executorService;

    public ContactRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        contactDao = database.contactDao();
        allContacts = contactDao.getAllContacts();
        executorService = Executors.newSingleThreadExecutor();
    }

    public void insert(Contact contact) {
        executorService.execute(() -> contactDao.insert(contact));
    }

    public void update(Contact contact) {
        executorService.execute(() -> contactDao.update(contact));
    }

    public void delete(Contact contact) {
        executorService.execute(() -> contactDao.delete(contact));
    }

    public LiveData<List<Contact>> getAllContacts() {
        return allContacts;
    }
}
