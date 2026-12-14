package com.kuliner.msme.admin

import com.kuliner.msme.admin.data.api.ApiService
import com.kuliner.msme.admin.data.api.TokenSessionStore
import com.kuliner.msme.admin.data.model.*
import com.kuliner.msme.admin.ui.viewmodel.CashierOrderViewModel
import com.kuliner.msme.admin.ui.viewmodel.OrdersViewModel
import com.kuliner.msme.admin.ui.viewmodel.PaymentsViewModel
import com.kuliner.msme.admin.ui.viewmodel.SessionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class PosViewModelsTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun sampleProduct(id: String = "p1", price: Int = 25000, available: Boolean = true) = Product(
        id = id,
        categoryId = "cat-1",
        category = Category("cat-1", "Makanan", null),
        name = "Ayam Goreng Lengkuas",
        description = "Gurih rempah",
        price = price,
        image = null,
        isAvailable = available
    )

    private fun sampleOrder(
        id: String = "ord-1",
        paymentStatus: String = "PENDING",
        orderStatus: String = "MENUNGGU_PEMBAYARAN"
    ) = Order(
        id = id,
        orderNumber = "ORD-20261214-AA11BB",
        customerName = "Rina",
        orderType = "DINE_IN",
        tableId = "tbl-1",
        table = Table("tbl-1", "Meja 01", "https://aroma-ayam-goreng-lengkuas.vercel.app/?table=Meja+01", true),
        paymentMethod = "QRIS",
        paymentStatus = paymentStatus,
        orderStatus = orderStatus,
        subtotal = 50000,
        total = 50000,
        notes = null,
        createdAt = "2026-12-14T08:00:00Z"
    )

    @Test
    fun `CashierOrderViewModel updates cart totals, blocks sold-out items, and submits PAID order`() = runTest {
        val fakeApi = FakeApiService()
        val vm = CashierOrderViewModel(fakeApi)

        val soldOut = sampleProduct(id = "p-sold", price = 15000, available = false)
        val available = sampleProduct(id = "p-ok", price = 25000, available = true)

        vm.addToCart(soldOut)
        assertEquals(0, vm.uiState.value.totalCount)

        vm.addToCart(available)
        vm.addToCart(available)
        vm.updateNote("p-ok", "  Sambal dipisah  ")
        assertEquals(2, vm.uiState.value.totalCount)
        assertEquals(50000, vm.uiState.value.totalPrice)
        assertEquals("Sambal dipisah", vm.uiState.value.cartItems[0].notes)

        var submitted = false
        vm.submitOrder(
            orderType = "TAKE_AWAY",
            selectedTable = null,
            customerName = "Dina",
            paymentMethod = "CASH",
            markPaidImmediately = true
        ) { submitted = true }

        assertTrue(submitted)
        assertEquals(0, vm.uiState.value.totalCount)
        assertEquals("PAID", fakeApi.lastCashierPayload?.paymentStatus)
        assertNull(fakeApi.lastCashierPayload?.tableId)
    }

    @Test
    fun `OrdersViewModel advances paid kitchen order and blocks cancelling paid orders`() = runTest {
        val fakeApi = FakeApiService().apply {
            ordersList = listOf(sampleOrder(id = "ord-paid", paymentStatus = "PAID", orderStatus = "MENUNGGU_DIPROSES"))
        }
        val vm = OrdersViewModel(fakeApi)
        vm.loadOrders()
        assertEquals(1, vm.uiState.value.orders.size)

        vm.advanceOrder(vm.uiState.value.orders[0])
        assertEquals("DIPROSES", fakeApi.lastUpdatedStatus?.orderStatus)

        vm.cancelOrder(vm.uiState.value.orders[0])
        assertFalse(fakeApi.cancelCalled)
        assertNotNull(vm.uiState.value.toastMessage)
    }

    @Test
    fun `PaymentsViewModel confirms payment and handles server rejection cleanly`() = runTest {
        val fakeApi = FakeApiService().apply {
            unpaidList = listOf(sampleOrder(id = "ord-unpaid"))
        }
        val vm = PaymentsViewModel(fakeApi)
        vm.loadTab(0)
        assertEquals(1, vm.uiState.value.unpaidOrders.size)

        var confirmed = false
        vm.confirmPayment("ord-unpaid", selectedTab = 0) { confirmed = true }
        assertTrue(confirmed)
        assertFalse(vm.uiState.value.isFeedbackError)

        fakeApi.failNextConfirm = true
        vm.confirmPayment("ord-unpaid", selectedTab = 0) {}
        assertTrue(vm.uiState.value.isFeedbackError)
    }

    @Test
    fun `SessionViewModel persists token on login and reports error on invalid credentials`() = runTest {
        val fakeApi = FakeApiService()
        val store = InMemoryTokenStore()
        val vm = SessionViewModel(fakeApi, store)

        var loggedIn = false
        vm.login("admin@kuliner.com", "admin123") { loggedIn = true }
        assertTrue(loggedIn)
        assertEquals("jwt-123", store.getToken())
        assertEquals("admin@kuliner.com", store.getUserEmail())

        fakeApi.failLogin = true
        var secondLogin = false
        vm.login("admin@kuliner.com", "wrong") { secondLogin = true }
        assertFalse(secondLogin)
        assertNotNull(vm.uiState.value.loginError)
    }

    private class InMemoryTokenStore : TokenSessionStore {
        private var token: String? = null
        private var email: String? = null
        override fun saveToken(token: String) { this.token = token }
        override fun getToken(): String? = token
        override fun saveUserEmail(email: String) { this.email = email }
        override fun getUserEmail(): String? = email
        override fun clear() { token = null; email = null }
    }

    private class FakeApiService : ApiService {
        var lastCashierPayload: CreateOrderPayload? = null
        var lastUpdatedStatus: UpdateOrderStatusRequest? = null
        var cancelCalled = false
        var failNextConfirm = false
        var failLogin = false
        var ordersList: List<Order> = emptyList()
        var unpaidList: List<Order> = emptyList()

        override suspend fun login(request: LoginRequest): Response<LoginResponse> {
            return if (failLogin) {
                Response.error(401, "{}".toResponseBody("application/json".toMediaType()))
            } else {
                Response.success(
                    LoginResponse(
                        message = "ok",
                        token = "jwt-123",
                        user = User("u1", request.email, "Kasir AROMA", "ADMIN")
                    )
                )
            }
        }

        override suspend fun getMe(): Response<User> =
            Response.success(User("u1", "admin@kuliner.com", "Kasir AROMA", "ADMIN"))

        override suspend fun getCategories(): Response<List<Category>> = Response.success(emptyList())
        override suspend fun createCategory(request: CreateCategoryRequest): Response<Category> =
            Response.success(Category("c1", request.name, request.description))
        override suspend fun updateCategory(id: String, request: CreateCategoryRequest): Response<Category> =
            Response.success(Category(id, request.name, request.description))
        override suspend fun deleteCategory(id: String): Response<Any> = Response.success(emptyMap<String, Any>())

        override suspend fun getProducts(categoryId: String?, search: String?): Response<List<Product>> =
            Response.success(emptyList())
        override suspend fun uploadProductImage(file: MultipartBody.Part): Response<ImageUploadResponse> =
            Response.success(ImageUploadResponse("/uploads/test.jpg"))
        override suspend fun createProduct(request: CreateProductRequest): Response<Product> =
            Response.success(Product("p1", request.categoryId, null, request.name, request.description, request.price, request.image, request.isAvailable))
        override suspend fun updateProduct(id: String, request: CreateProductRequest): Response<Product> =
            Response.success(Product(id, request.categoryId, null, request.name, request.description, request.price, request.image, request.isAvailable))
        override suspend fun toggleAvailability(id: String, request: ToggleAvailabilityRequest): Response<Product> =
            Response.success(Product(id, "c1", null, "Test", null, 1000, null, request.isAvailable))
        override suspend fun reorderProducts(request: ReorderProductsRequest): Response<Any> =
            Response.success(emptyMap<String, Any>())
        override suspend fun deleteProduct(id: String): Response<Any> = Response.success(emptyMap<String, Any>())

        override suspend fun getTables(): Response<List<Table>> = Response.success(emptyList())
        override suspend fun createTable(request: CreateTableRequest): Response<Table> =
            Response.success(Table("t1", request.tableNumber, "https://example.com", request.isAvailable))
        override suspend fun updateTable(id: String, request: CreateTableRequest): Response<Table> =
            Response.success(Table(id, request.tableNumber, "https://example.com", request.isAvailable))
        override suspend fun deleteTable(id: String): Response<Any> = Response.success(emptyMap<String, Any>())

        override suspend fun createCashierOrder(payload: CreateOrderPayload): Response<Order> {
            lastCashierPayload = payload
            return Response.success(
                Order(
                    id = "ord-new",
                    orderNumber = "ORD-20261214-NEW1",
                    customerName = payload.customerName,
                    orderType = payload.orderType,
                    tableId = payload.tableId,
                    table = null,
                    paymentMethod = payload.paymentMethod,
                    paymentStatus = payload.paymentStatus ?: "PENDING",
                    orderStatus = if (payload.paymentStatus == "PAID") "MENUNGGU_DIPROSES" else "MENUNGGU_PEMBAYARAN",
                    subtotal = 50000,
                    total = 50000,
                    notes = payload.notes,
                    createdAt = "2026-12-14T08:00:00Z"
                )
            )
        }

        override suspend fun getOrders(status: String?, paymentStatus: String?, date: String?): Response<List<Order>> =
            Response.success(ordersList)
        override suspend fun getOrderById(id: String): Response<Order> = Response.success(ordersList.first())
        override suspend fun updateOrderStatus(id: String, request: UpdateOrderStatusRequest): Response<Order> {
            lastUpdatedStatus = request
            return Response.success(ordersList.first().copy(orderStatus = request.orderStatus))
        }
        override suspend fun cancelOrder(id: String): Response<Order> {
            cancelCalled = true
            return Response.success(ordersList.first().copy(orderStatus = "DIBATALKAN", paymentStatus = "CANCELLED"))
        }
        override suspend fun getReceipt(id: String): Response<ReceiptInfo> =
            Response.success(
                ReceiptInfo(
                    ReceiptStoreInfo("Aroma", "Serang", "0821"),
                    "ORD-1", "2026-12-14T08:00:00Z", "Rina", "TAKE_AWAY", null, "CASH", "PAID", emptyList(), 50000
                )
            )

        override suspend fun confirmPayment(request: ConfirmPaymentRequest): Response<Any> {
            return if (failNextConfirm) {
                Response.error(400, "{}".toResponseBody("application/json".toMediaType()))
            } else {
                Response.success(mapOf("message" to "ok"))
            }
        }
        override suspend fun getUnpaidOrders(): Response<List<Order>> = Response.success(unpaidList)
        override suspend fun getPaymentHistory(): Response<List<Payment>> = Response.success(emptyList())

        override suspend fun getExpenses(date: String?): Response<List<Expense>> = Response.success(emptyList())
        override suspend fun createExpense(request: CreateExpenseRequest): Response<Expense> =
            Response.success(Expense("e1", request.description, request.amount, request.category, "2026-12-14", request.notes))
        override suspend fun updateExpense(id: String, request: CreateExpenseRequest): Response<Expense> =
            Response.success(Expense(id, request.description, request.amount, request.category, "2026-12-14", request.notes))
        override suspend fun deleteExpense(id: String): Response<Any> = Response.success(emptyMap<String, Any>())

        override suspend fun getDashboardSummary(): Response<DashboardSummary> =
            Response.success(DashboardSummary(0, 0, 0, 0, 0))
        override suspend fun getFinancialReport(period: String, date: String?): Response<FinancialReport> =
            Response.success(FinancialReport(period, 0, 0, 0, 0, "ok", emptyList()))
    }
}
