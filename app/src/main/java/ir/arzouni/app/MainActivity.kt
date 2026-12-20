package ir.arzouni.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection

private val Green = Color(0xFF087F5B)
private val GreenDark = Color(0xFF056044)
private val Mint = Color(0xFFE7F5EF)
private val Page = Color(0xFFF5F7F6)
private val Ink = Color(0xFF202824)
private val Muted = Color(0xFF77827D)
private val Orange = Color(0xFFFF9F43)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ArzouniApp() }
    }
}

private data class Product(
    val name: String,
    val category: String,
    val price: String,
    val oldPrice: String,
    val store: String,
    val city: String,
    val badge: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val sampleProducts = listOf(
    Product("برنج ایرانی هاشمی ۱۰ کیلو", "مواد غذایی", "۱٬۲۸۰٬۰۰۰", "۱٬۴۵۰٬۰۰۰", "هایپر مهر", "تهران", "ارزان‌ترین", Icons.Default.Inventory2),
    Product("روغن مایع ۱.۸ لیتری", "مواد غذایی", "۱۷۸٬۰۰۰", "۱۹۹٬۰۰۰", "فروشگاه بهار", "کرج", "تخفیف ویژه", Icons.Default.WaterDrop),
    Product("هدفون بی‌سیم بلوتوثی", "دیجیتال", "۸۹۰٬۰۰۰", "۹۹۰٬۰۰۰", "دیجیتال‌سنتر", "اصفهان", "پرفروش", Icons.Default.Headphones),
    Product("مایع لباسشویی ۲.۷ لیتری", "خانه و آشپزخانه", "۲۱۵٬۰۰۰", "۲۴۵٬۰۰۰", "خانه‌مارکت", "شیراز", "قیمت مناسب", Icons.Default.CleaningServices),
    Product("گوشی هوشمند ۱۲۸ گیگابایت", "دیجیتال", "۸٬۹۹۰٬۰۰۰", "۹٬۴۹۰٬۰۰۰", "موبایل‌لند", "مشهد", "پیشنهاد روز", Icons.Default.Smartphone)
)

private val categories = listOf(
    "همه", "مواد غذایی", "دیجیتال", "خانه و آشپزخانه", "زیبایی", "پوشاک", "ابزار"
)

@Composable
private fun ArzouniApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf("همه") }
    var query by remember { mutableStateOf("") }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var city by remember { mutableStateOf("تهران") }
    var showCities by remember { mutableStateOf(false) }
    var favorites by remember { mutableStateOf(setOf<String>()) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = Green,
                onPrimary = Color.White,
                secondary = Orange,
                background = Page,
                surface = Color.White,
                onSurface = Ink
            )
        ) {
            Scaffold(
                containerColor = Page,
                bottomBar = {
                    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                        val tabs = listOf(
                            Triple("خانه", Icons.Default.Home, 0),
                            Triple("جست‌وجو", Icons.Default.Search, 1),
                            Triple("علاقه‌مندی", Icons.Default.FavoriteBorder, 2),
                            Triple("حساب من", Icons.Default.Person, 3)
                        )
                        tabs.forEach { item ->
                            NavigationBarItem(
                                selected = selectedTab == item.third,
                                onClick = { selectedTab = item.third; selectedProduct = null },
                                icon = { Icon(item.second, contentDescription = item.first) },
                                label = { Text(item.first, fontSize = 10.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Green,
                                    selectedTextColor = Green,
                                    indicatorColor = Mint,
                                    unselectedIconColor = Muted
                                )
                            )
                        }
                    }
                }
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    when {
                        selectedProduct != null -> ProductDetails(
                            product = selectedProduct!!,
                            isFavorite = favorites.contains(selectedProduct!!.name),
                            onBack = { selectedProduct = null },
                            onFavorite = {
                                val name = selectedProduct!!.name
                                favorites = if (favorites.contains(name)) favorites - name else favorites + name
                            }
                        )
                        selectedTab == 0 -> HomeScreen(
                            city = city,
                            onCityClick = { showCities = true },
                            query = query,
                            onQueryChange = { query = it; selectedTab = 1 },
                            category = selectedCategory,
                            onCategoryChange = { selectedCategory = it },
                            favorites = favorites,
                            onFavorite = { name -> favorites = if (favorites.contains(name)) favorites - name else favorites + name },
                            onProductClick = { selectedProduct = it },
                            onSearch = { selectedTab = 1 }
                        )
                        selectedTab == 1 -> SearchScreen(
                            query = query,
                            onQueryChange = { query = it },
                            category = selectedCategory,
                            onCategoryChange = { selectedCategory = it },
                            favorites = favorites,
                            onFavorite = { name -> favorites = if (favorites.contains(name)) favorites - name else favorites + name },
                            onProductClick = { selectedProduct = it }
                        )
                        selectedTab == 2 -> FavoritesScreen(
                            favorites = favorites,
                            onProductClick = { selectedProduct = it }
                        )
                        else -> AccountScreen()
                    }
                }
                if (showCities) {
                    CityPicker(
                        current = city,
                        onDismiss = { showCities = false },
                        onSelect = { city = it; showCities = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    city: String,
    onCityClick: () -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    category: String,
    onCategoryChange: (String) -> Unit,
    favorites: Set<String>,
    onFavorite: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onSearch: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 22.dp)
    ) {
        item {
            Column(
                Modifier.fillMaxWidth()
                    .background(GreenDark)
                    .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ارزونی", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                        Text("هوشمندانه بخر، کمتر هزینه کن", color = Color(0xFFD8F1E5), fontSize = 12.sp)
                    }
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.NotificationsNone, contentDescription = "اعلان‌ها", tint = Color.White)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onCityClick() }
                ) {
                    Row(Modifier.padding(horizontal = 13.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("محدوده جست‌وجو: $city", color = Color.White, modifier = Modifier.weight(1f), fontSize = 13.sp)
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.White)
                    }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("نام کالا یا برند را جست‌وجو کن...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Green) },
                    trailingIcon = { Icon(Icons.Default.QrCodeScanner, contentDescription = "بارکد", tint = Green) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White
                    )
                )
                Spacer(Modifier.height(10.dp))
                Text("قیمت‌ها را مقایسه کن و ارزان‌تر بخر", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickTile("مقایسه قیمت", "چند فروشگاه، یک انتخاب", Icons.Default.CompareArrows, Modifier.weight(1f))
                QuickTile("کاهش قیمت", "از تخفیف‌ها باخبر شو", Icons.Default.TrendingDown, Modifier.weight(1f))
            }
        }
        item {
            SectionHeader("دسته‌بندی کالاها", "مشاهده همه")
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                listOf(
                    "خوراکی" to Icons.Default.Restaurant,
                    "دیجیتال" to Icons.Default.PhoneAndroid,
                    "خانه" to Icons.Default.Chair,
                    "زیبایی" to Icons.Default.Face,
                    "پوشاک" to Icons.Default.Checkroom
                ).forEach { (label, icon) ->
                    CategoryBubble(label, icon) {
                        onCategoryChange(when (label) {
                            "خوراکی" -> "مواد غذایی"
                            "خانه" -> "خانه و آشپزخانه"
                            else -> label
                        })
                        onSearch()
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(20.dp))
            SectionHeader("فرصت‌های خرید امروز", "مشاهده همه")
        }
        items(sampleProducts.take(3)) { product ->
            ProductCard(
                product = product,
                isFavorite = favorites.contains(product.name),
                onFavorite = { onFavorite(product.name) },
                onClick = { onProductClick(product) }
            )
        }
        item {
            Spacer(Modifier.height(12.dp))
            Surface(
                color = Mint,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    .clickable { onSearch() }
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Storefront, contentDescription = null, tint = Green, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("فروشنده هستی؟", fontWeight = FontWeight.Bold, color = GreenDark)
                        Text("فروشگاهت را در ارزونی ثبت کن", fontSize = 11.sp, color = Muted)
                    }
                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Green)
                }
            }
        }
    }
}

@Composable
private fun QuickTile(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Surface(modifier, color = Color.White, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Mint, shape = RoundedCornerShape(12.dp)) {
                Icon(icon, contentDescription = null, tint = Green, modifier = Modifier.padding(9.dp).size(22.dp))
            }
            Spacer(Modifier.width(9.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Ink)
                Text(subtitle, fontSize = 9.sp, color = Muted)
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, action: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink)
        Text(action, color = Green, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CategoryBubble(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Column(
        Modifier.width(68.dp).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(color = Color.White, shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp) {
            Icon(icon, contentDescription = null, tint = Green, modifier = Modifier.padding(15.dp).size(27.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 10.sp, color = Ink, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    onFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clickable(onClick = onClick),
        color = Color.White,
        shape = RoundedCornerShape(17.dp),
        shadowElevation = 1.dp
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Mint, shape = RoundedCornerShape(13.dp)) {
                Icon(product.icon, contentDescription = null, tint = Green, modifier = Modifier.size(58.dp).padding(14.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(product.badge, color = Green, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onFavorite, modifier = Modifier.size(28.dp)) {
                        Icon(
                            if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "علاقه‌مندی",
                            tint = if (isFavorite) Color(0xFFE65B69) else Muted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(product.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 2)
                Spacer(Modifier.height(5.dp))
                Text("${product.store} • ${product.city}", color = Muted, fontSize = 10.sp)
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${product.price} تومان", color = GreenDark, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Spacer(Modifier.width(7.dp))
                    Text(product.oldPrice, color = Muted, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
private fun SearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    category: String,
    onCategoryChange: (String) -> Unit,
    favorites: Set<String>,
    onFavorite: (String) -> Unit,
    onProductClick: (Product) -> Unit
) {
    val filtered = sampleProducts.filter {
        (query.isBlank() || it.name.contains(query.trim(), ignoreCase = true) || it.category.contains(query.trim(), ignoreCase = true)) &&
            (category == "همه" || it.category == category)
    }
    Column(Modifier.fillMaxSize()) {
        Text("جست‌وجو و مقایسه", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Ink, modifier = Modifier.padding(18.dp))
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            placeholder = { Text("مثلاً برنج، گوشی، روغن...", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Green) },
            trailingIcon = { Icon(Icons.Default.Tune, contentDescription = null, tint = Green) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { item ->
                FilterChip(
                    selected = category == item,
                    onClick = { onCategoryChange(item) },
                    label = { Text(item, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Mint, selectedLabelColor = Green)
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("${filtered.size} کالا پیدا شد", modifier = Modifier.weight(1f), color = Muted, fontSize = 11.sp)
            Text("مرتب‌سازی: ارزان‌ترین", color = Green, fontSize = 11.sp)
        }
        if (filtered.isEmpty()) {
            EmptyState("کالایی پیدا نشد", "نام کالا یا دسته‌بندی دیگری را امتحان کن.", Icons.Default.SearchOff)
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 18.dp)) {
                items(filtered) { product ->
                    ProductCard(product, favorites.contains(product.name), { onFavorite(product.name) }, { onProductClick(product) })
                }
            }
        }
    }
}

@Composable
private fun ProductDetails(
    product: Product,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onFavorite: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowForward, contentDescription = "بازگشت") }
            Text("جزئیات کالا", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = onFavorite) {
                Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = null, tint = Green)
            }
        }
        Surface(color = Color.White, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(color = Mint, shape = CircleShape) {
                    Icon(product.icon, contentDescription = null, tint = Green, modifier = Modifier.size(110.dp).padding(28.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text(product.name, fontSize = 19.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(product.category, color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(18.dp))
                Text("ارزان‌ترین قیمت ثبت‌شده", color = Muted, fontSize = 12.sp)
                Text("${product.price} تومان", color = GreenDark, fontSize = 25.sp, fontWeight = FontWeight.Black)
                Text("فروشنده: ${product.store} • ${product.city}", color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(18.dp))
                Button(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.Storefront, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("مشاهده فروشگاه")
                }
            }
        }
        Surface(color = Color.White, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("مقایسه فروشندگان", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(12.dp))
                PriceRow(product.store, product.price, true)
                PriceRow("فروشگاه نمونه دوم", product.oldPrice, false)
                PriceRow("فروشگاه نمونه سوم", "۱٬۵۲۰٬۰۰۰", false)
                Text("اطلاعات این بخش در نسخه نمایشی نمونه است و هنوز از فروشندگان واقعی دریافت نمی‌شود.", color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun PriceRow(store: String, price: String, cheapest: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Store, contentDescription = null, tint = if (cheapest) Green else Muted, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(store, modifier = Modifier.weight(1f), fontSize = 12.sp)
        Text("$price تومان", color = if (cheapest) Green else Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FavoritesScreen(favorites: Set<String>, onProductClick: (Product) -> Unit) {
    val saved = sampleProducts.filter { favorites.contains(it.name) }
    Column(Modifier.fillMaxSize()) {
        Text("علاقه‌مندی‌های من", fontSize = 22.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(18.dp))
        if (saved.isEmpty()) {
            EmptyState("هنوز کالایی ذخیره نکرده‌ای", "با زدن قلب کنار هر کالا، آن را اینجا نگه دار.", Icons.Default.FavoriteBorder)
        } else {
            LazyColumn { items(saved) { ProductCard(it, true, {}, { onProductClick(it) }) } }
        }
    }
}

@Composable
private fun AccountScreen() {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("حساب کاربری", fontSize = 22.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(18.dp))
        Surface(color = Color.White, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Green, modifier = Modifier.size(54.dp))
                Spacer(Modifier.height(10.dp))
                Text("به ارزونی خوش آمدی", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("برای ذخیره کالاها و دریافت هشدار قیمت وارد حساب خود شو.", color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(14.dp))
                Button(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("ورود / ثبت‌نام") }
            }
        }
        Spacer(Modifier.height(14.dp))
        AccountOption(Icons.Default.Storefront, "ثبت فروشگاه", "فروشگاهت را به ارزونی اضافه کن")
        AccountOption(Icons.Default.Notifications, "هشدارهای قیمت", "تغییر قیمت کالاهای مورد علاقه")
        AccountOption(Icons.Default.HelpOutline, "راهنما و پشتیبانی", "پاسخ به پرسش‌های شما")
    }
}

@Composable
private fun AccountOption(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Green)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(subtitle, color = Muted, fontSize = 10.sp)
            }
            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Muted)
        }
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(icon, contentDescription = null, tint = Green, modifier = Modifier.size(58.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(subtitle, color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun CityPicker(current: String, onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    val cities = listOf("تهران", "کرج", "مشهد", "اصفهان", "شیراز", "تبریز", "اهواز", "قم", "رشت", "کرمانشاه", "یزد", "ارومیه")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("انتخاب شهر") },
        text = {
            LazyColumn(Modifier.heightIn(max = 360.dp)) {
                items(cities) { city ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onSelect(city) }.padding(vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(city, modifier = Modifier.weight(1f))
                        if (city == current) Icon(Icons.Default.Check, contentDescription = null, tint = Green)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("بستن") } }
    )
}
