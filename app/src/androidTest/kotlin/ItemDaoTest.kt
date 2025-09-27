import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.inventory.data.InventoryDatabase
import com.example.inventory.data.Item
import com.example.inventory.data.ItemDao
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class ItemDaoTest {

    private var item1 = Item(1, "Apples", 10.0, 20)
    private var item2 = Item(2, "Bananas", 15.0, 97)

    private lateinit var itemDao: ItemDao
    private lateinit var inventoryDatabase: InventoryDatabase

    @Before
    fun createDB(){
        val context: Context = ApplicationProvider.getApplicationContext()

        // Using an in-memory database because the information stored here disappears when the
        // process is killed.

        /*
        you use an in-memory database and do not persist it on the disk. To do so, you use the inMemoryDatabaseBuilder() function.
        You do this because the information need not be persisted, but rather, needs to be deleted when the process is killed
         */

        inventoryDatabase = Room.inMemoryDatabaseBuilder(context, InventoryDatabase::class.java)
        //  Allowing main thread queries, just for testing.
            .allowMainThreadQueries()
            .build()

        itemDao = inventoryDatabase.itemDao()
    }


    @After
    @Throws(IOException::class)
    fun closeDB(){
        inventoryDatabase.close()
    }

    suspend fun addOneItemToDB(){
        itemDao.insert(item1)
    }

    suspend fun addTwoItemsToDB(){
        itemDao.insert(item1)
        itemDao.insert(item2)
    }

    // Write a test for inserting a single item into the database, insert()
    /*
    In this test, you use the utility function addOneItemToDb()to add one item to the database.
    Then, you read the first item in the database. With assertEquals(), you compare the expected value with the actual value.
     You run the test in a new coroutine with runBlocking{}.
     This setup is the reason you mark the utility functions as suspend.
     */

    @Test
    @Throws(Exception::class)
    fun daoInsert_insertsItemIntoDB() = runBlocking {
        addOneItemToDB()
        val allItems = itemDao.getAllItems().first()
        assertEquals(allItems[0], item1)
    }

    /*
    In the below test, you add two items to the database inside a coroutine.
    Then you read the two items and compare them with the expected values.
     */

    @Test
    @Throws(Exception::class)
    fun daoGetAllItems_returnsAllItemsFromDB() = runBlocking {
        addTwoItemsToDB()
        val allItems = itemDao.getAllItems().first()
        assertEquals(allItems[0], item1)
        assertEquals(allItems[1], item2)
    }

    @Test
    @Throws(Exception::class)
    fun daoUpdateItems_updatesItemsInDB() = runBlocking {
        addTwoItemsToDB()
        // Update the two entities with different values
        val local_item1= Item(1, "Apples", 15.0, 25)
        val local_item2 = Item(2, "Bananas", 5.0, 45)
        itemDao.update(local_item1)
        itemDao.update(local_item2)
        val allItems = itemDao.getAllItems().first()
        assertEquals(allItems[0],local_item1)
        assertEquals(allItems[1],local_item2)

    }

    @Test
    @Throws(Exception::class)
    fun daoDeleteItems_deleteAllItemsFromDB() = runBlocking {
        addTwoItemsToDB()
        itemDao.delete(item1)
        itemDao.delete(item2)
        val allItems = itemDao.getAllItems().first()
        assertTrue(allItems.isEmpty())

    }

    @Test
    @Throws
    fun daoGetItem_returnsItemFromDB() = runBlocking {
        addOneItemToDB()
        val item = itemDao.getItem(1)
        assertEquals(item.first(),item1)
    }

}