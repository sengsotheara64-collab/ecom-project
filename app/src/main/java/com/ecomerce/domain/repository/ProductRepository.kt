package com.ecomerce.domain.repository

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.MutableLiveData
import com.ecomerce.data.dto.BannerDto
import com.ecomerce.data.dto.BrandDto
import com.ecomerce.data.dto.ProductDto
import com.ecomerce.data.dto.TabDto
import com.ecomerce.domain.model.data.Address
import com.ecomerce.domain.model.data.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Singleton
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import dagger.hilt.android.scopes.ViewModelScoped

@ViewModelScoped
class ProductRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseFirestore: FirebaseFirestore,
    @ApplicationContext val appContext: Context
) {

    private val productsRef = firebaseFirestore.collection("products")
    private val brandsRef = firebaseFirestore.collection("brands")

    private val bannersRef = firebaseFirestore.collection("home_banners")
    private val tabsRef = firebaseFirestore.collection("home_tabs")

    // ---------------- HOME PAGE ----------------

    fun getHomeBanners(list: MutableLiveData<List<BannerDto>>) =
        bannersRef.addSnapshotListener { snapshot, e ->

            if (e != null) {
                Log.e("Banner Error", e.message.orEmpty())
                return@addSnapshotListener
            }

            list.postValue(snapshot?.toObjects(BannerDto::class.java) ?: emptyList())
        }

    fun getHomeTabs(list: MutableLiveData<List<TabDto>>) =
        tabsRef.addSnapshotListener { snapshot, e ->

            if (e != null) {
                Log.e("Tab Error", e.message.orEmpty())
                return@addSnapshotListener
            }

            list.postValue(snapshot?.toObjects(TabDto::class.java) ?: emptyList())
        }

    // ---------------- PRODUCTS ----------------

    fun getNewest(list: MutableLiveData<List<ProductDto>>) =
        productsRef.addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.e("Newest Error", e.message.orEmpty())
                return@addSnapshotListener
            }
            list.postValue(snapshot?.toObjects(ProductDto::class.java) ?: emptyList())
        }

    fun getCosmetic(list: MutableLiveData<List<ProductDto>>) =
        getByCategory("cosmetic", list)

    fun getElectronic(list: MutableLiveData<List<ProductDto>>) =
        getByCategory("electronic", list)

    fun getFashion(list: MutableLiveData<List<ProductDto>>) =
        getByCategory("fashion", list)

    fun getHousehold(list: MutableLiveData<List<ProductDto>>) =
        getByCategory("household", list)

    fun getMan(list: MutableLiveData<List<ProductDto>>) =
        getByCategory("man", list)

    fun getWoman(list: MutableLiveData<List<ProductDto>>) =
        getByCategory("woman", list)

    private fun getByCategory(category: String, list: MutableLiveData<List<ProductDto>>) =
        productsRef.whereEqualTo("category", category)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Log.e("Category Error", e.message.orEmpty())
                    return@addSnapshotListener
                }
                list.postValue(snapshot?.toObjects(ProductDto::class.java) ?: emptyList())
            }

    fun searchProducts(productName: String, list: MutableLiveData<List<ProductDto>>) =
        productsRef.orderBy("productName")
            .startAt(productName)
            .endAt(productName + "\uf8ff")
            .get()
            .addOnSuccessListener {
                list.postValue(it.toObjects(ProductDto::class.java))
            }

    fun updateStock(product_id: String, product_stock: Int) =
        productsRef.whereEqualTo("id", product_id)
            .get()
            .addOnSuccessListener {
                it.documents.forEach { doc ->
                    doc.reference.update("stock", product_stock)
                }
            }

    // ---------------- BRANDS ----------------

    fun getBrands(list: MutableLiveData<List<BrandDto>>) =
        brandsRef.addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.e("Brand Error", e.message.orEmpty())
                return@addSnapshotListener
            }
            list.postValue(snapshot?.toObjects(BrandDto::class.java) ?: emptyList())
        }

    // ---------------- FAVORITES ----------------

    suspend fun addToFavorites(productDto: ProductDto, hashMap: HashMap<Any, Any>) =
        userRef().collection("favorites")
            .document(productDto.productName)
            .set(hashMap).await()

    suspend fun deleteFromFavorites(productDto: ProductDto) =
        userRef().collection("favorites")
            .document(productDto.productName)
            .delete().await()

    fun getFavorites(list: MutableLiveData<List<ProductDto>>) =
        userRef().collection("favorites")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Toast.makeText(appContext, e.message, Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }
                list.postValue(snapshot?.toObjects(ProductDto::class.java) ?: emptyList())
            }

    // ---------------- USER ----------------

    fun getUser(_user: MutableLiveData<User>) =
        userRef().get()
            .addOnSuccessListener {
                if (it.exists()) {
                    _user.postValue(it.toObject<User>())
                }
            }.addOnFailureListener {
                Log.e("Get User Exception", it.message.orEmpty())
            }

    fun signOut() = firebaseAuth.signOut()

    suspend fun updateUser(hashMap: HashMap<String, Any>) =
        userRef().update(hashMap).await()

    // ---------------- BASKET ----------------

    suspend fun addToBasket(productDto: ProductDto, hashMap: HashMap<Any, Any>) =
        userRef().collection("basket")
            .document(productDto.productName)
            .set(hashMap).await()

    fun getBasket(list: MutableLiveData<List<ProductDto>>) =
        userRef().collection("basket")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Toast.makeText(appContext, e.message, Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }
                list.postValue(snapshot?.toObjects(ProductDto::class.java) ?: emptyList())
            }

    suspend fun updateBasketItem(productDto: ProductDto, data: Any, path: String) =
        userRef().collection("basket")
            .document(productDto.productName)
            .update(path, data).await()

    suspend fun deleteFromBasket(product_name: String) =
        userRef().collection("basket")
            .document(product_name).delete().await()

    // ---------------- ORDERS ----------------

    suspend fun addToOrders(product_name: String, hashMap: HashMap<Any, Any>) =
        userRef().collection("orders")
            .document(product_name)
            .set(hashMap).await()

    fun getOrders(orderList: MutableLiveData<List<ProductDto>>) =
        userRef().collection("orders")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Toast.makeText(appContext, e.message, Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }
                orderList.postValue(snapshot?.toObjects(ProductDto::class.java) ?: emptyList())
            }

    // ---------------- ADDRESS ----------------

    suspend fun addAddress(address: HashMap<Any, Any>, addressName: String) =
        userRef().collection("address")
            .document(addressName)
            .set(address).await()

    suspend fun deleteAddress(addressName: String) =
        userRef().collection("address")
            .document(addressName).delete().await()

    fun getAllAddress(addressList: MutableLiveData<List<Address>>) =
        userRef().collection("address")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Toast.makeText(appContext, e.message, Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }
                addressList.postValue(snapshot?.toObjects(Address::class.java) ?: emptyList())
            }

    suspend fun updateAddress(addressName: String, path: String, data: Any) =
        userRef().collection("address")
            .document(addressName)
            .update(path, data).await()

    // ---------------- PRIVATE ----------------

    private fun userRef() =
        firebaseFirestore.collection("users")
            .document(firebaseAuth.currentUser?.email.toString())


    fun seedProducts() {
        val products = listOf(
            ProductDto(
                id = "1",
                productName = "iPhone 15 Pro",
                price = 1299,
                brand = "Apple",
                category = "electronic",
                picUrl = "https://dummyimage.com/300",
                description = "Latest Apple flagship smartphone",
                rate = 5,
                stock = 25
            ),
            ProductDto(
                id = "2",
                productName = "Samsung Galaxy S24",
                price = 1099,
                brand = "Samsung",
                category = "electronic",
                picUrl = "https://dummyimage.com/300",
                description = "New premium Samsung phone",
                rate = 5,
                stock = 20
            ),
            ProductDto(
                id = "3",
                productName = "Nike Air Force 1",
                price = 129,
                brand = "Nike",
                category = "fashion",
                picUrl = "https://dummyimage.com/300",
                description = "Classic sneaker",
                rate = 5,
                stock = 40
            ),
            ProductDto(
                id = "4",
                productName = "L’Oreal Lipstick",
                price = 25,
                brand = "Loreal",
                category = "cosmetic",
                picUrl = "https://dummyimage.com/300",
                description = "Long lasting lipstick",
                rate = 4,
                stock = 60
            ),
            ProductDto(
                id = "5",
                productName = "Philips Blender",
                price = 99,
                brand = "Philips",
                category = "household",
                picUrl = "https://dummyimage.com/300",
                description = "Kitchen blender",
                rate = 4,
                stock = 15
            )
        )

        products.forEach {
            productsRef.document(it.id).set(it)
        }

        Log.d("Firestore", "Products seeded successfully")
    }

    fun seedBrands() {
        val banners = listOf(
            BannerDto(
                "1",
                "https://static.vecteezy.com/system/resources/thumbnails/004/707/493/small/online-shopping-on-phone-buy-sell-business-digital-web-banner-application-money-advertising-payment-ecommerce-illustration-search-vector.jpg"
            ),
            BannerDto(
                "2",
                "https://static.vecteezy.com/system/resources/thumbnails/004/707/502/small/online-shopping-on-phone-buy-sell-business-digital-web-banner-application-money-advertising-payment-ecommerce-illustration-search-vector.jpg"
            ),
            BannerDto(
                "3",
                "https://img.pikbest.com/origin/10/01/82/867pIkbEsTAIq.png!w700wp"
            ),
        )

        banners.forEach {
            firebaseFirestore.collection("home_banners")
                .document(it.id)
                .set(it)
        }
        Log.d("Firestore", "Banners seeded successfully")
    }

    fun seedTabs() {
        val tabs = listOf(
            TabDto("1", "Newest🔥"),
            TabDto("2", "Man"),
            TabDto("3", "Woman"),
            TabDto("4", "Fashion"),
            TabDto("5", "Electronics"),
            TabDto("6", "Home & Furniture"),
            TabDto("7", "Cosmetics")
        )

        tabs.forEach {
            firebaseFirestore.collection("home_tabs")
                .document(it.id)
                .set(it)
        }

        Log.d("Firestore", "Tabs seeded successfully")
    }
}

