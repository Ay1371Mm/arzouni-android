package ir.arzouni.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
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

private data class Offer(val shop: String, val price: Long)
private data class Product(val id: Int, val name: String, val category: String, val offers: List<Offer>) {
    val lowestPrice: Long get() = offers.minOf { it.price }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ArzouniApp() }
    }
}

@Composable
private fun ArzouniApp() {
    val products = remember {
        listOf(
            Product(1, "گوشی سامسونگ Galaxy A55", "موبایل و دیجیتال", listOf(Offer("دیجی‌کالا", 18_900_000), Offer("فروشگاه همراه", 18_450_000), Offer("موبایل‌سنتر", 19_100_000))),
            Product(2, "هدفون بی‌سیم انکر", "موبایل و دیجیتال", listOf(Offer("دیجی‌کالا", 1_250_000), Offer("صوتی‌مارکت", 1_190_000))),
            Product(3, "کتانی روزمره مردانه", "پوشاک", listOf(Offer("پوشاک‌آنلاین", 2_480_000), Offer("کفش‌کده", 2_350_000))),
            Product(4, "قهوه یک کیلویی", "خانه و آشپزخانه", listOf(Offer("قهوه‌خانه", 680_000), Offer("هایپرکالا", 710_000))),
            Product(5, "جاروبرقی ۲۰۰۰ وات", "خانه و آشپزخانه", listOf(Offer("خانه‌مدرن", 6_800_000), Offer("دیجی‌کالا", 6_650_000)))
        )
    }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("همه") }
    var tab by remember { mutableIntStateOf(0) }
    var favorites by remember { mutableStateOf(setOf<Int>()) }
    var cart by remember { mutableStateOf(setOf<Int>()) }
    var expandedProduct by remember { mutableIntStateOf(-1) }
    val categories = listOf("همه", "موبایل و دیجیتال", "پوشاک", "خانه و آشپزخانه")
    val visible = products.filter { p ->
        (query.isBlank() || p.name.contains(query.trim(), ignoreCase = true)) &&
            (category == "همه" || p.category == category) &&
            (tab != 1 || p.id in favorites) && (tab != 2 || p.id in cart)
    }
    val green = Color(0xFF087F5B)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = lightColorScheme(primary = green, secondary = Color(0xFFFFB703), background = Color(0xFFF6F8F7))) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("خانه") })
                        NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.Favorite, null) }, label = { Text("علاقه‌مندی‌ها") })
                        NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.ShoppingCart, null) }, label = { Text("سبد خرید") })
                    }
                }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("ارزونی", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = green)
                                Text("هوشمندانه بخر، کمتر پول بده!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(shape = RoundedCornerShape(14.dp), color = green.copy(alpha = .10f)) {
                                Text("ارزان‌ترین قیمت", modifier = Modifier.padding(10.dp), color = green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                            singleLine = true, shape = RoundedCornerShape(16.dp),
                            placeholder = { Text("نام کالا را جست‌وجو کن...") },
                            leadingIcon = { Icon(Icons.Default.Search, null) }
                        )
                    }
                    if (tab == 0) {
                        item {
                            Text("دسته‌بندی کالاها", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                categories.forEach { c -> FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) }) }
                            }
                        }
                        item {
                            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = green)) {
                                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text("مقایسه قیمت در یک نگاه", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                                    Text("فروشنده‌ها و قیمت‌ها را کنار هم ببین و ارزان‌تر انتخاب کن.", color = Color.White)
                                }
                            }
                        }
                    }
                    item {
                        Text(when (tab) { 1 -> "علاقه‌مندی‌های من"; 2 -> "سبد خرید من"; else -> "کالاهای پیشنهادی" }, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                    items(visible, key = { it.id }) { product ->
                        Card(shape = RoundedCornerShape(18.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(product.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text(product.category, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                                    }
                                    IconButton(onClick = { favorites = if (product.id in favorites) favorites - product.id else favorites + product.id }) {
                                        Icon(if (product.id in favorites) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "علاقه‌مندی", tint = if (product.id in favorites) Color.Red else green)
                                    }
                                }
                                Text("از ${money(product.lowestPrice)} تومان", color = green, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                                Text("${product.offers.size} فروشنده برای مقایسه", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                OutlinedButton(onClick = { expandedProduct = if (expandedProduct == product.id) -1 else product.id }, modifier = Modifier.fillMaxWidth()) {
                                    Text(if (expandedProduct == product.id) "بستن قیمت‌ها" else "مقایسه قیمت فروشگاه‌ها")
                                }
                                if (expandedProduct == product.id) {
                                    product.offers.sortedBy { it.price }.forEachIndexed { index, offer ->
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(if (index == 0) "${offer.shop}  •  ارزان‌ترین" else offer.shop, fontSize = 13.sp)
                                            Text("${money(offer.price)} تومان", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        }
                                    }
                                }
                                Button(onClick = { cart = cart + product.id }, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Default.ShoppingCart, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(7.dp))
                                    Text(if (product.id in cart) "به سبد خرید اضافه شده" else "افزودن به سبد خرید")
                                }
                            }
                        }
                    }
                    if (visible.isEmpty()) item {
                        Text("موردی پیدا نشد.", modifier = Modifier.fillMaxWidth().padding(24.dp), textAlign = TextAlign.Center)
                    }
                    item {
                        Text("توجه: قیمت‌ها و فروشگاه‌های این نسخه نمونه و نمایشی هستند و هنوز به فروشگاه‌های واقعی متصل نشده‌اند.", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

private fun money(value: Long): String = "% ,d".format(value).replace(',', '٬').replace(" ", "")
